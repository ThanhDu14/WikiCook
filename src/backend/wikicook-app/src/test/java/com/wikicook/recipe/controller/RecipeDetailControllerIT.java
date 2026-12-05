package com.wikicook.recipe.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wikicook.recipe.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** {@code GET /api/v1/recipes/{id}}: content of the recipe detail page (research R12, NFR-004; T035). */
@SpringBootTest
@Import(AuthTestSupport.class)
@AutoConfigureMockMvc
class RecipeDetailControllerIT extends AbstractPostgresIT {

    @Autowired
    AuthTestSupport auth;


    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper json;

    RecipeFixtures fx;

    @BeforeEach
    void setUp() {
        fx = new RecipeFixtures(jdbc);
    }

    ResultActions detail(long id, Long user) throws Exception {
        return user == null ? mvc.perform(get("/api/v1/recipes/{id}", id))
                : mvc.perform(get("/api/v1/recipes/{id}", id).header(HttpHeaders.AUTHORIZATION, auth.bearer(user)));
    }

    JsonNode problemWithoutInstance(ResultActions result) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(result.andReturn().getResponse().getContentAsString());
        body.remove("instance");
        return body;
    }

    @Test
    void publishedForGuest() throws Exception {
        long id = fx.publishedImported("Gà kho gừng");

        detail(id, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.title").value("Gà kho gừng"))
                .andExpect(jsonPath("$.cuisine.id").value(fx.vietnam))
                .andExpect(jsonPath("$.cuisine.name").value("Việt Nam"))
                .andExpect(jsonPath("$.category.slug").value(fx.slug("canh")))
                .andExpect(jsonPath("$.difficulty").value("EASY"))
                .andExpect(jsonPath("$.prepTimeMinutes").value(10))
                .andExpect(jsonPath("$.cookTimeMinutes").value(15))
                .andExpect(jsonPath("$.totalTimeMinutes").value(25))
                .andExpect(jsonPath("$.servings").value(3))
                .andExpect(jsonPath("$.isOwner").value(false))
                .andExpect(jsonPath("$.source.name").value("angingon.com"))
                .andExpect(jsonPath("$.source.url").value(org.hamcrest.Matchers.startsWith("https://angingon.com/")))
                .andExpect(jsonPath("$.author.id").isEmpty())
                .andExpect(jsonPath("$.author.displayName").value("angingon.com"))
                .andExpect(jsonPath("$.ingredientGroups[0].name").isEmpty())
                .andExpect(jsonPath("$.ingredientGroups[0].items[0].ingredientId").value(fx.fish))
                .andExpect(jsonPath("$.ingredientGroups[0].items[0].name").value("Cá lóc"))
                .andExpect(jsonPath("$.ingredientGroups[0].items[0].quantity").value(500))
                .andExpect(jsonPath("$.ingredientGroups[0].items[0].unit.code").value("g-" + fx.slug("").substring(1)))
                .andExpect(jsonPath("$.ingredientGroups[0].items[0].amountText").value("500"))
                .andExpect(jsonPath("$.ingredientGroups[0].items[0].optional").value(false))
                .andExpect(jsonPath("$.steps[0].position").value(1))
                .andExpect(jsonPath("$.steps[0].content").value("Kho"))
                .andExpect(jsonPath("$.steps[0].timerSeconds").value(900))
                .andExpect(jsonPath("$.steps[0].imageUrls").isEmpty())
                .andExpect(jsonPath("$.methods").isArray())
                .andExpect(jsonPath("$.video").isEmpty())
                .andExpect(jsonPath("$.publishedAt").isNotEmpty());
    }

    @Test
    void draftHiddenFromOthers() throws Exception {
        long draft = fx.draft(fx.user1).title("Bí mật gia truyền").create();

        JsonNode asOther = problemWithoutInstance(detail(draft, fx.user2).andExpect(status().isNotFound()));
        JsonNode asGuest = problemWithoutInstance(detail(draft, null).andExpect(status().isNotFound()));
        JsonNode missing = problemWithoutInstance(detail(999_999_999L, fx.user2).andExpect(status().isNotFound()));

        assertThat(asOther).isEqualTo(missing);
        assertThat(asGuest).isEqualTo(missing);
        assertThat(asOther.get("code").asText()).isEqualTo("NOT_FOUND");
        for (String status : new String[] {"PENDING", "REJECTED", "ARCHIVED"}) {
            long hidden = fx.draft(fx.user1).status(status).create();
            detail(hidden, fx.user2).andExpect(status().isNotFound());
            detail(hidden, fx.user1).andExpect(status().isOk());
        }
    }

    @Test
    void draftVisibleToAuthor() throws Exception {
        long draft = fx.draft(fx.user1).title("Bản nháp").create();

        detail(draft, fx.user1).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.title").value("Bản nháp"))
                .andExpect(jsonPath("$.isOwner").value(true))
                .andExpect(jsonPath("$.author.id").value(fx.user1))
                .andExpect(jsonPath("$.author.displayName").value("Duy"))
                .andExpect(jsonPath("$.ingredientGroups").isEmpty())
                .andExpect(jsonPath("$.source").isEmpty())
                .andExpect(jsonPath("$.publishedAt").isEmpty());
    }

    @Test
    void ownPublishedRecipeIsMarkedAsOwner() throws Exception {
        long id = fx.draft(fx.user1).status("PUBLISHED").create();
        detail(id, fx.user1).andExpect(status().isOk()).andExpect(jsonPath("$.isOwner").value(true))
                .andExpect(jsonPath("$.coverImageUrl").value(org.hamcrest.Matchers.startsWith("/api/v1/media/")))
                .andExpect(jsonPath("$.methods[0].id").value(fx.boil))
                .andExpect(jsonPath("$.methods[0].name").value("Luộc"));
        detail(id, fx.user2).andExpect(status().isOk()).andExpect(jsonPath("$.isOwner").value(false));
    }

    @Test
    void groupsIngredients() throws Exception {
        long id = fx.draft(fx.user1).status("PUBLISHED").create();
        jdbc.update("DELETE FROM recipe_ingredients WHERE recipe_id = ?", id);
        Object[][] rows = {{"Nước dùng", fx.fish}, {null, fx.salt}, {"Rau", fx.onion}, {"Nước dùng", fx.salt},
                {null, fx.onion}};
        for (int i = 0; i < rows.length; i++) {
            jdbc.update("""
                    INSERT INTO recipe_ingredients (recipe_id, group_name, ingredient_id, unit_id, position, is_optional)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """, id, rows[i][0], rows[i][1], fx.toTaste, i + 1, i == 4);
        }

        detail(id, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredientGroups.length()").value(3))
                .andExpect(jsonPath("$.ingredientGroups[0].name").isEmpty())
                .andExpect(jsonPath("$.ingredientGroups[0].items[0].ingredientId").value(fx.salt))
                .andExpect(jsonPath("$.ingredientGroups[0].items[1].ingredientId").value(fx.onion))
                .andExpect(jsonPath("$.ingredientGroups[0].items[1].optional").value(true))
                .andExpect(jsonPath("$.ingredientGroups[0].items[1].quantity").isEmpty())
                .andExpect(jsonPath("$.ingredientGroups[1].name").value("Nước dùng"))
                .andExpect(jsonPath("$.ingredientGroups[1].items.length()").value(2))
                .andExpect(jsonPath("$.ingredientGroups[1].items[1].ingredientId").value(fx.salt))
                .andExpect(jsonPath("$.ingredientGroups[2].name").value("Rau"));
    }

    @Test
    void ratingNullWithoutReviews() throws Exception {
        long id = fx.publishedImported("Canh bí");
        detail(id, null).andExpect(jsonPath("$.ratingAvg").isEmpty()).andExpect(jsonPath("$.reviewCount").value(0));

        jdbc.update("UPDATE recipes SET rating_avg = 4.70, review_count = 88 WHERE id = ?", id);
        detail(id, null).andExpect(jsonPath("$.ratingAvg").value(4.7)).andExpect(jsonPath("$.reviewCount").value(88));
    }

    @Test
    void videoAndStepImages() throws Exception {
        long id = fx.publishedImported("Cá kho tộ");
        jdbc.update("UPDATE recipes SET video_url = 'https://www.youtube.com/watch?v=dQw4w9WgXcQ', "
                + "video_platform = 'YOUTUBE' WHERE id = ?", id);
        long step = jdbc.queryForObject("SELECT id FROM recipe_steps WHERE recipe_id = ?", Long.class, id);
        String key = UUID.randomUUID() + ".jpg";
        jdbc.update("""
                INSERT INTO recipe_media (recipe_id, step_id, role, position, storage_key, content_type, size_bytes)
                VALUES (?, ?, 'STEP', 0, ?, 'image/jpeg', 10)
                """, id, step, key);

        detail(id, null).andExpect(jsonPath("$.video.url").value("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
                .andExpect(jsonPath("$.video.platform").value("YOUTUBE"))
                .andExpect(jsonPath("$.steps[0].imageUrls[0]").value("/api/v1/media/" + key));
    }

    @Test
    void searchRoutesStillWin() throws Exception {
        mvc.perform(get("/api/v1/recipes/featured")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/recipes/search")).andExpect(status().isOk());
    }
}
