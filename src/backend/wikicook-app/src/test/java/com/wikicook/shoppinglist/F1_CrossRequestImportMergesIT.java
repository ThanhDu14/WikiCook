package com.wikicook.shoppinglist;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.wikicook.support.HeaderCurrentUser;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.ArrayList;
import java.util.List;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(HeaderCurrentUser.class)
class F1_CrossRequestImportMergesIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"));

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private final Long testUserId = 9101L;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM shopping_lists WHERE user_id = ?", testUserId);
        jdbcTemplate.update("INSERT INTO users (id, email, display_name) OVERRIDING SYSTEM VALUE VALUES (?, 'f1_user@example.com', 'F1 User') ON CONFLICT (id) DO NOTHING", testUserId);

        // Ensure baseline lookups and catalogue fixtures exist for the test
        jdbcTemplate.update("""
            INSERT INTO aisle_categories (id, code, name_vi, position) OVERRIDING SYSTEM VALUE
            VALUES
                (1, 'PRODUCE', 'Rau củ & Trái cây', 1),
                (2, 'MEAT_SEAFOOD', 'Thịt & Thủy hải sản', 2),
                (3, 'DAIRY_EGGS', 'Trứng & Sữa', 3),
                (4, 'PANTRY_SPICES', 'Gia vị & Đồ khô', 4),
                (5, 'FROZEN', 'Đồ đông lạnh', 5),
                (6, 'GENERAL', 'Đồ dùng khác', 6)
            ON CONFLICT (id) DO NOTHING
        """);

        jdbcTemplate.update("""
            INSERT INTO units (id, code, name_vi, unit_type) OVERRIDING SYSTEM VALUE
            VALUES
                (1, 'g', 'g', 'MASS'),
                (2, 'kg', 'kg', 'MASS'),
                (3, 'ml', 'ml', 'VOLUME'),
                (4, 'l', 'l', 'VOLUME'),
                (5, 'qua', 'quả', 'COUNT'),
                (6, 'cu', 'củ', 'COUNT'),
                (7, 'cay', 'cây', 'COUNT')
            ON CONFLICT (id) DO NOTHING
        """);

        jdbcTemplate.update("""
            INSERT INTO ingredients (id, name, name_normalized, kind, status) OVERRIDING SYSTEM VALUE
            VALUES
                (1, 'Thịt bò', 'thit bo', 'MEAT', 'APPROVED'),
                (2, 'Cà rốt', 'ca rot', 'PLANT', 'APPROVED'),
                (3, 'Sả', 'sa', 'PLANT', 'APPROVED'),
                (4, 'Cần tây', 'can tay', 'PLANT', 'APPROVED'),
                (5, 'Tỏi', 'toi', 'PLANT', 'APPROVED')
            ON CONFLICT (id) DO NOTHING
        """);

        // a published recipe needs a cuisine (seeded by migration) and a category (not seeded)
        jdbcTemplate.update("""
            INSERT INTO categories (name, slug) VALUES ('Món mặn F1', 'f1-mon-man')
            ON CONFLICT (slug) DO NOTHING
        """);
        jdbcTemplate.update("""
            INSERT INTO recipes (id, title, status, servings, cuisine_id, category_id, difficulty,
                                 cook_time_minutes, published_at) OVERRIDING SYSTEM VALUE
            SELECT v.id, v.title, 'PUBLISHED', v.servings,
                   (SELECT MIN(id) FROM cuisines), (SELECT MIN(id) FROM categories), 'EASY', 30, now()
              FROM (VALUES (1, 'Bò kho', 2), (2, 'Bò xào cần tây', 4)) AS v(id, title, servings)
            ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, servings = EXCLUDED.servings,
                status = EXCLUDED.status, cuisine_id = EXCLUDED.cuisine_id, category_id = EXCLUDED.category_id,
                difficulty = EXCLUDED.difficulty, cook_time_minutes = EXCLUDED.cook_time_minutes,
                published_at = EXCLUDED.published_at
        """);
        // someone's private draft: importing it must read as not found (060 FR-002)
        jdbcTemplate.update("""
            INSERT INTO recipes (id, title, status, servings) OVERRIDING SYSTEM VALUE
            VALUES (3, 'Món nháp riêng tư', 'DRAFT', 2)
            ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, status = 'DRAFT', published_at = NULL
        """);
        // the recipes are read from the database by 060's JdbcRecipeImportAdapter
        jdbcTemplate.update("DELETE FROM recipe_ingredients WHERE recipe_id IN (1, 2, 3)");
        jdbcTemplate.update("""
            INSERT INTO recipe_ingredients (recipe_id, ingredient_id, unit_id, quantity, position)
            VALUES
                (1, 1, 1, 300, 1), (1, 2, 6, 2, 2), (1, 3, 7, 3, 3),
                (2, 1, 1, 400, 1), (2, 4, 1, 200, 2), (2, 5, 6, 1, 3),
                (3, 1, 1, 500, 1)
        """);
    }

    @Test
    @DisplayName("F1: cross-request recipe imports must merge identical ingredients (600g + 400g = 1 kg) without null displayUnit")
    void crossRequestImportMergesIngredientWithDisplayUnit() throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HeaderCurrentUser.HEADER, String.valueOf(testUserId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Request 1: Import recipe 1 (Bò kho, base 2 servings, scaled x4 -> 600g Thịt bò)
        String body1 = "{\"recipeId\": 1, \"targetServings\": 4}";
        ResponseEntity<String> resp1 = http.exchange(
                "/api/v1/shopping-lists/import/recipe",
                HttpMethod.POST,
                new HttpEntity<>(body1, headers),
                String.class
        );
        assertThat(resp1.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Request 2: Import recipe 2 (Bò xào cần tây, base 4 servings, scaled x4 -> 400g Thịt bò)
        String body2 = "{\"recipeId\": 2, \"targetServings\": 4}";
        ResponseEntity<String> resp2 = http.exchange(
                "/api/v1/shopping-lists/import/recipe",
                HttpMethod.POST,
                new HttpEntity<>(body2, headers),
                String.class
        );
        assertThat(resp2.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Retrieve active list and inspect items
        ResponseEntity<String> activeResp = http.exchange(
                "/api/v1/shopping-lists/active",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );
        assertThat(activeResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        JsonNode root = objectMapper.readTree(activeResp.getBody());
        List<JsonNode> beefItems = new ArrayList<>();
        for (JsonNode group : root.path("aisleGroups")) {
            for (JsonNode item : group.path("items")) {
                if (item.path("ingredientId").asLong() == 1L) {
                    beefItems.add(item);
                }
            }
        }

        // Assert consolidation: exactly 1 merged item of 1 kg Thịt bò
        assertThat(beefItems).as("Thịt bò should be merged into exactly 1 item across requests").hasSize(1);
        JsonNode beef = beefItems.get(0);
        assertThat(beef.path("displayQuantity").asDouble()).as("600g + 400g should aggregate to 1 kg").isEqualTo(1.0);
        assertThat(beef.path("displayUnit").asText()).as("displayUnit must not be null or empty").isEqualTo("kg");
    }

    @Test
    @DisplayName("Importing someone's DRAFT recipe is 404 and adds nothing to the list (060 FR-002)")
    void importingUnpublishedRecipeIsNotFound() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HeaderCurrentUser.HEADER, String.valueOf(testUserId));
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> resp = http.exchange(
                "/api/v1/shopping-lists/import/recipe",
                HttpMethod.POST,
                new HttpEntity<>("{\"recipeId\": 3, \"targetServings\": 2}", headers),
                String.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(resp.getBody()).doesNotContain("Món nháp riêng tư");
        Integer items = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM shopping_list_items i JOIN shopping_lists l ON l.id = i.list_id"
                        + " WHERE l.user_id = ?", Integer.class, testUserId);
        assertThat(items).isZero();
    }
}
