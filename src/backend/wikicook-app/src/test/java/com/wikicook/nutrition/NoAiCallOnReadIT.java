package com.wikicook.nutrition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wikicook.ai.testing.FakeLlmClient;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.mealplan.port.DayNutritionPort;
import com.wikicook.nutrition.domain.EstimateValues;
import com.wikicook.nutrition.repository.RecipeNutritionRepository;
import com.wikicook.nutrition.service.EstimationInputBuilder;
import com.wikicook.search.domain.CalorieRange;
import com.wikicook.search.domain.Keyword;
import com.wikicook.search.domain.SearchCriteria;
import com.wikicook.search.domain.SearchSort;
import com.wikicook.search.repository.RecipeSearchQueryRepository;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * T069: reading an estimate never asks the AI (US2-3, FR-007, SC-005), and publishing never waits for it (NFR-002).
 * Every read path of the module — recipe page, allergens, admin list, planner day totals and the calorie filter of
 * search — is called 100 times against the fake LLM, which must see no request.
 */
@SpringBootTest(properties = {
        "wikicook.ai.llm.timeout=10s",
        "wikicook.ai.nutrition.min-interval=0s"})
@AutoConfigureMockMvc
@Import({AuthTestSupport.class, NoAiCallOnReadIT.FakeLlm.class})
class NoAiCallOnReadIT extends AbstractPostgresIT {

    private static final int READS = 100;
    private static final String VALID = "{\"kcal\": 2400, \"protein_g\": 120, \"carbs_g\": 300, \"fat_g\": 60,"
            + " \"diet_labels\": []}";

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
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    RecipeNutritionRepository rows;

    @Autowired
    EstimationInputBuilder inputs;

    @Autowired
    DayNutritionPort days;

    @Autowired
    RecipeSearchQueryRepository search;

    @Autowired
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transaction;

    private NutritionSeed seed;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM ai_requests WHERE feature = 'NUTRITION'");
        seed = new NutritionSeed(jdbc);
    }

    private long estimated(int kcal) {
        long id = seed.recipeA();
        String fp = inputs.build(id).orElseThrow().fingerprint();
        rows.upsertCalculating(id, fp);
        rows.writeResultIfFingerprint(id, fp, new EstimateValues(kcal, 20, 40, 10, List.of(), false, "{}"),
                Instant.now());
        return id;
    }

    @Test
    void readsNeverCallTheAi() throws Exception {
        long withEstimate = estimated(450);
        long withoutEstimate = seed.recipeA();
        SignedIn admin = support.signedIn(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        SearchCriteria calories = new SearchCriteria(Keyword.of(null), null, List.of(), List.of(), Set.of(),
                List.of(), null, CalorieRange.FROM_300_TO_500, SearchSort.NEWEST, 1, false);
        int before = llm.requests().size();

        for (int i = 0; i < READS; i++) {
            for (long id : new long[] {withEstimate, withoutEstimate}) {
                mvc.perform(get("/api/v1/recipes/{id}/nutrition", id)).andExpect(status().isOk());
                mvc.perform(get("/api/v1/recipes/{id}/allergens", id)).andExpect(status().isOk());
            }
            mvc.perform(get("/api/v1/admin/nutrition").header("Authorization", admin.bearer()))
                    .andExpect(status().isOk());
            days.totals(Map.of(DayOfWeek.MONDAY, List.of(withEstimate, withoutEstimate)));
            search.page(calories, null, 0, 20);
        }

        assertThat(llm.requests()).hasSize(before);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ai_requests WHERE feature = 'NUTRITION'", Long.class))
                .isZero();
    }

    @Test
    void publishingDoesNotWaitForTheAi() { // NFR-002, SC-005
        long recipe = seed.recipeA();
        llm.thenSleep(Duration.ofSeconds(3), VALID);
        int before = llm.requests().size();

        long started = System.nanoTime();
        transaction.executeWithoutResult(status -> events.publishEvent(new RecipePublishedEvent(recipe)));
        Duration publish = Duration.ofNanos(System.nanoTime() - started);

        assertThat(publish).isLessThan(Duration.ofSeconds(1));
        // The estimate still happens, in the background.
        await().atMost(Duration.ofSeconds(20)).until(() -> llm.requests().size() == before + 1);
    }
}
