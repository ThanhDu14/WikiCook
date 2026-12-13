package com.wikicook.nutrition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.wikicook.ai.llm.LlmRequest;
import com.wikicook.ai.testing.FakeLlmClient;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.nutrition.domain.NutritionStatus;
import com.wikicook.nutrition.domain.RecipeNutrition;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.support.AbstractPostgresIT;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T073: what leaves for the AI provider and what the logs keep. The prompt carries ingredients, quantities, units and
 * servings only: never the author's email or name, the title or an id (FR-004, NFR-004). The API key never reaches a
 * log, even at DEBUG (NFR-003). A label with HTML in it is dropped before it is stored (NFR-005).
 */
@SpringBootTest(properties = {
        "wikicook.ai.llm.timeout=5s",
        "wikicook.ai.nutrition.min-interval=0s",
        "wikicook.ai.api-key=" + NutritionPrivacyIT.API_KEY,
        "logging.level.com.wikicook=DEBUG"})
@Import(NutritionPrivacyIT.FakeLlm.class)
@ExtendWith(OutputCaptureExtension.class)
class NutritionPrivacyIT extends AbstractPostgresIT {

    static final String API_KEY = "AIzaTestKey-T073-do-not-log-4f1c9b";

    private static final Duration WAIT = Duration.ofSeconds(15);
    private static final String EMAIL = "tac-gia-t073@wikicook.test";
    private static final String AUTHOR = "Nguyễn Văn Riêng Tư";
    private static final String TITLE = "Bún riêu cua bí mật T073";

    @TestConfiguration
    static class FakeLlm {
        @Bean
        @Primary
        FakeLlmClient fakeLlmClient() {
            return new FakeLlmClient();
        }
    }

    @Autowired
    FakeLlmClient llm;

    @Autowired
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transaction;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeNutritionRepository rows;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM ai_requests WHERE feature = 'NUTRITION'");
        seed = new NutritionSeed(jdbc);
    }

    private static String fixture(String file) {
        try (InputStream in = NutritionPrivacyIT.class.getResourceAsStream("/nutrition/llm-responses/" + file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Publishes and waits until the worker stored its outcome. */
    private RecipeNutrition estimate(long recipeId) {
        transaction.executeWithoutResult(status -> events.publishEvent(new RecipePublishedEvent(recipeId)));
        await().atMost(WAIT).until(() -> rows.findById(recipeId).map(RecipeNutrition::status)
                .filter(s -> s != NutritionStatus.CALCULATING).isPresent());
        return rows.findById(recipeId).orElseThrow();
    }

    private long authoredRecipe() {
        long author = jdbc.queryForObject("INSERT INTO users (email, display_name) VALUES (?, ?) RETURNING id",
                Long.class, EMAIL + System.nanoTime(), AUTHOR);
        // An id no seed text could contain by chance, so finding it in the prompt can only mean the id leaked.
        jdbc.queryForObject("SELECT setval(pg_get_serial_sequence('recipes', 'id'),"
                + " greatest((SELECT coalesce(max(id), 0) FROM recipes), 730730730))", Long.class);
        long recipe = seed.recipeA();
        jdbc.update("UPDATE recipes SET title = ?, author_id = ?, description = ? WHERE id = ?", TITLE, author,
                "Liên hệ " + EMAIL, recipe);
        return recipe;
    }

    @Test
    void thePromptCarriesNoPersonalDataTitleOrId() {
        llm.thenReply(fixture("valid.json"));
        int before = llm.requests().size();
        long recipe = authoredRecipe();

        estimate(recipe);

        List<LlmRequest> sent = llm.requests().subList(before, llm.requests().size());
        assertThat(sent).hasSize(1);
        String prompt = sent.get(0).systemPrompt() + "\n" + sent.get(0).userPrompt();
        assertThat(prompt)
                .contains("Bánh phở") // ingredients do go out
                .doesNotContain(EMAIL, "@wikicook.test", AUTHOR, TITLE, "T073")
                .doesNotContainPattern("\\b" + recipe + "\\b");
    }

    @Test
    void theApiKeyNeverReachesTheLog(CapturedOutput output) {
        llm.thenReply(fixture("valid.json"));
        estimate(seed.recipeA());

        assertThat(output.getAll()).doesNotContain(API_KEY);
    }

    @Test
    void aLabelWithHtmlIsNeverStored() {
        llm.thenReply(fixture("html-label.json"));

        RecipeNutrition row = estimate(seed.recipeA());

        assertThat(row.dietLabels()).allSatisfy(label -> assertThat(label.name()).doesNotContain("<", ">"));
        Optional<String> raw = Optional.ofNullable(jdbc.queryForObject(
                "SELECT array_to_string(diet_labels, ',') FROM recipe_nutrition WHERE recipe_id = ?", String.class,
                row.recipeId()));
        assertThat(raw.orElse("")).doesNotContain("<", ">", "onerror");
    }
}
