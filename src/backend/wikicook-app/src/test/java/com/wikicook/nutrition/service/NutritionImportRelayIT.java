package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.ai.quota.AiTrigger;
import com.wikicook.ai.testing.FakeLlmClient;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;
import org.testcontainers.images.builder.Transferable;

/** Run the actual psql script on an isolated DB: its lookup seeds must not affect other tests. */
@Import(EstimationFlowIT.FakeLlm.class)
@Testcontainers
@DirtiesContext
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class NutritionImportRelayIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> DB = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"));

    @Autowired NutritionImportRelay relay;
    @Autowired JdbcTemplate jdbc;
    @Autowired NutritionQueue queue;
    @Autowired NutritionWorker worker;
    @Autowired FakeLlmClient llm;
    @Autowired TransactionTemplate transaction;

    private void runImport() throws Exception {
        var result = DB.execInContainer("psql", "-U", DB.getUsername(), "-d", DB.getDatabaseName(),
                "-f", "/tmp/wikicook-import/import.sql");
        assertThat(result.getExitCode()).as(result.getStderr()).isZero();
    }

    @Test
    void onlyCommittedPublishedImportsStartAnEstimateOnce() throws Exception {
        Path scraper = Path.of("../../../tools/angingon-scraper").toAbsolutePath().normalize();
        String dir = "/tmp/wikicook-import/";
        for (String file : new String[]{"mappings/categories.csv", "mappings/units.csv"}) {
            DB.copyFileToContainer(MountableFile.forHostPath(scraper.resolve(file)), dir + Path.of(file).getFileName());
        }
        DB.copyFileToContainer(Transferable.of("""
                {"source":"demo","source_url":"https://example.org/a","category_slug":"mon-canh","title":"Canh rau","difficulty":"Dễ","cook_time_minutes":10,"servings":2,"ingredients":[{"name":"Rau","quantity":200,"unit":"g"}]}
                {"source":"demo","source_url":"https://example.org/b","category_slug":"mon-canh","title":"Draft"}
                """), dir + "recipes.jsonl");
        String sql = Files.readString(scraper.resolve("import.sql"));
        DB.copyFileToContainer(Transferable.of(sql.replace("COMMIT;", "ROLLBACK;")), dir + "import.sql");
        runImport();
        assertThat(jdbc.queryForList("SELECT recipe_id FROM nutrition_import_outbox", Long.class)).isEmpty();
        DB.copyFileToContainer(Transferable.of(sql), dir + "import.sql");
        runImport();
        long id = jdbc.queryForObject("SELECT id FROM recipes WHERE status = 'PUBLISHED'", Long.class);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipes WHERE status = 'DRAFT'", Integer.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForList("SELECT recipe_id FROM nutrition_import_outbox", Long.class)).containsExactly(id);

        transaction.executeWithoutResult(status -> {
            relay.dispatchBatch();
            assertThat(queue.pending()).isEmpty();
            status.setRollbackOnly();
        });
        assertThat(queue.pending()).isEmpty();
        relay.dispatchBatch();
        assertThat(queue.pending()).singleElement().satisfies(task -> {
            assertThat(task.recipeId()).isEqualTo(id);
            assertThat(task.trigger()).isEqualTo(AiTrigger.IMPORT);
        });
        assertThat(jdbc.queryForObject("SELECT status FROM recipe_nutrition WHERE recipe_id = ?", String.class, id))
                .isEqualTo("CALCULATING");
        llm.thenReply(Files.readString(Path.of("src/test/resources/nutrition/llm-responses/valid.json")));
        worker.runOnce();
        assertThat(jdbc.queryForList("SELECT trigger FROM ai_requests WHERE recipe_id = ?", String.class, id))
                .containsExactly("IMPORT");
        assertThat(jdbc.queryForObject("SELECT status FROM recipe_nutrition WHERE recipe_id = ?", String.class, id))
                .isEqualTo("AVAILABLE");
        relay.dispatchBatch();
        runImport();
        assertThat(jdbc.queryForList("SELECT recipe_id FROM nutrition_import_outbox", Long.class)).isEmpty();
        relay.dispatchBatch();
        assertThat(queue.pending()).isEmpty();
    }
}
