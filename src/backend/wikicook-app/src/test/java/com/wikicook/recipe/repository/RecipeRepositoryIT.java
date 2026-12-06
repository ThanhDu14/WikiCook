package com.wikicook.recipe.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.recipe.domain.MediaRole;
import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeIngredient;
import com.wikicook.recipe.domain.RecipeMedia;
import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.RecipeStatusHistory;
import com.wikicook.recipe.domain.RecipeStep;
import com.wikicook.recipe.domain.RecipeTag;
import com.wikicook.recipe.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/** Entities of data-model 2 against the real V202 / V203 / V205 schema (ddl-auto = validate). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class RecipeRepositoryIT extends AbstractPostgresIT {

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    TransactionTemplate tx;

    @Autowired
    RecipeRepository recipes;

    @Autowired
    RecipeIngredientRepository ingredients;

    @Autowired
    RecipeStepRepository steps;

    @Autowired
    RecipeTagRepository tags;

    @Autowired
    RecipeMediaRepository media;

    @Autowired
    RecipeStatusHistoryRepository history;

    RecipeFixtures fx;
    final Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);

    @BeforeEach
    void setUp() {
        fx = new RecipeFixtures(jdbc);
    }

    @Test
    void savesRecipeAndReadsBackGeneratedTotalTimeAndVersion() {
        long id = tx.execute(s -> {
            Recipe recipe = new Recipe(fx.user1, UUID.randomUUID(), now);
            recipe.setTitle("Canh chua");
            recipe.setPrepTimeMinutes(10);
            recipe.setCookTimeMinutes(25);
            return recipes.saveAndFlush(recipe).getId();
        });
        Recipe loaded = recipes.findById(id).orElseThrow();
        assertThat(loaded.getTotalTimeMinutes()).isEqualTo(35);
        assertThat(loaded.getStatus()).isEqualTo(RecipeStatus.DRAFT);
        assertThat(loaded.getVersion()).isZero();

        tx.executeWithoutResult(s -> {
            Recipe recipe = recipes.findById(id).orElseThrow();
            recipe.setCookTimeMinutes(5);
            recipe.touch(now.plusSeconds(1));
            recipes.flush();
            assertThat(recipe.getTotalTimeMinutes()).isEqualTo(15);
        });
        assertThat(recipes.findById(id).orElseThrow().getVersion()).isEqualTo(1);
    }

    @Test
    void findsDraftByClientDraftIdAndCountsDrafts() {
        UUID clientDraftId = UUID.randomUUID();
        long user = fx.newUser("counter");
        assertThat(recipes.insertIfAbsent(user, clientDraftId, now)).isEqualTo(1);
        assertThat(recipes.insertIfAbsent(user, clientDraftId, now)).isZero();

        assertThat(recipes.findByAuthorIdAndClientDraftId(user, clientDraftId)).isPresent();
        assertThat(recipes.countByAuthorIdAndStatus(user, RecipeStatus.DRAFT)).isEqualTo(1);
    }

    @Test
    void replacesChildRowsOfARecipe() {
        long recipeId = fx.draft(fx.user1).create();
        tx.executeWithoutResult(s -> {
            ingredients.save(new RecipeIngredient(recipeId, 1, "Nước dùng", fx.onion, new BigDecimal("0.5"), fx.gram,
                    "1/2", null, false, now));
            steps.save(new RecipeStep(recipeId, 1, "Sơ chế", 900, now));
            tags.save(new RecipeTag(recipeId, fx.boil, now));
            RecipeMedia cover = RecipeMedia.cover(recipeId, now);
            cover.useUpload(UUID.randomUUID() + ".jpg", "image/jpeg", 1234, fx.user1, now);
            media.save(cover);
            history.save(new RecipeStatusHistory(recipeId, null, RecipeStatus.DRAFT, fx.user1, now));
        });

        tx.executeWithoutResult(s -> {
            ingredients.deleteByRecipeId(recipeId);
            steps.deleteByRecipeId(recipeId);
            tags.deleteByRecipeId(recipeId);
            ingredients.save(new RecipeIngredient(recipeId, 1, null, fx.onion, null, fx.gram, null, null, true, now));
        });

        List<RecipeIngredient> rows = ingredients.findByRecipeIdOrderByPosition(recipeId);
        assertThat(rows).singleElement().satisfies(row -> {
            assertThat(row.isOptional()).isTrue();
            assertThat(row.getGroupName()).isNull();
        });
        assertThat(steps.findByRecipeIdOrderByPosition(recipeId)).isEmpty();
        assertThat(tags.findByRecipeId(recipeId)).isEmpty();
        assertThat(media.findByRecipeIdAndRole(recipeId, MediaRole.COVER)).get()
                .extracting(RecipeMedia::getContentType).isEqualTo("image/jpeg");
        assertThat(history.findByRecipeIdOrderByCreatedAtAscIdAsc(recipeId)).singleElement()
                .extracting(RecipeStatusHistory::getToStatus).isEqualTo(RecipeStatus.DRAFT);
    }
}
