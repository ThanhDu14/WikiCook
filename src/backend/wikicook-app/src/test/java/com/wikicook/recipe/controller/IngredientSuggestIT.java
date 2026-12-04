package com.wikicook.recipe.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.recipe.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** {@code GET /api/v1/ingredients/suggest} (FR-007, research R6, T015). */
@SpringBootTest
@Import(AuthTestSupport.class)
@AutoConfigureMockMvc
class IngredientSuggestIT extends AbstractPostgresIT {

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

    private JsonNode suggest(String q, long user) throws Exception {
        String body = mvc.perform(get("/api/v1/ingredients/suggest").param("q", q)
                        .header(HttpHeaders.AUTHORIZATION, auth.bearer(user)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("items");
    }

    private static List<Long> ids(JsonNode items) {
        List<Long> ids = new ArrayList<>();
        items.forEach(item -> ids.add(item.get("id").asLong()));
        return ids;
    }

    @Test
    void ignoresDiacriticsAndCase() throws Exception {
        fx.ingredient("Hành tây");
        JsonNode items = suggest("hanh la", fx.user1);

        assertThat(items.get(0).get("id").asLong()).isEqualTo(fx.onion);
        assertThat(items.get(0).get("name").asText()).isEqualTo("Hành lá");
        assertThat(items.get(0).get("proposed").asBoolean()).isFalse();
        assertThat(ids(suggest("  HÀNH LÁ ", fx.user1)).getFirst()).isEqualTo(fx.onion);
    }

    @Test
    void prefixMatchesComeBeforeTrigramMatches() throws Exception {
        long prefix = fx.ingredient("Gừng tươi băm nhuyễn kiểu nhà làm " + fx.slug("x"));
        long similar = fx.ingredient("Củ gừng tươi");

        List<Long> ids = ids(suggest("gung tuoi", fx.user1));

        assertThat(ids).contains(prefix, similar);
        assertThat(ids.indexOf(prefix)).isLessThan(ids.indexOf(similar));
    }

    @Test
    void atMostTen() throws Exception {
        for (int i = 0; i < 12; i++) {
            fx.ingredient("Rau thơm " + i + " " + fx.slug("r"));
        }
        assertThat(suggest("rau thom", fx.user1)).hasSize(10);
    }

    @Test
    void showsOnlyTheCallersOwnProposals() throws Exception {
        long mine = fx.proposedIngredient("Lá é tím " + fx.slug("p"), fx.user1);
        long theirs = fx.proposedIngredient("Lá é rừng " + fx.slug("p"), fx.user2);

        JsonNode items = suggest("la e", fx.user1);

        assertThat(ids(items)).contains(mine).doesNotContain(theirs);
        for (JsonNode item : items) {
            if (item.get("id").asLong() == mine) {
                assertThat(item.get("proposed").asBoolean()).isTrue();
            }
        }
        assertThat(ids(suggest("la e", fx.user2))).contains(theirs).doesNotContain(mine);
    }

    @Test
    void likeWildcardsAreLiteral() throws Exception {
        assertThat(suggest("%", fx.user1)).isEmpty();
        assertThat(suggest("_", fx.user1)).isEmpty();
    }

    @Test
    void blankOrTooLongQueryIsRefused() throws Exception {
        mvc.perform(get("/api/v1/ingredients/suggest").param("q", "  ")
                        .header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/ingredients/suggest").header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(get("/api/v1/ingredients/suggest").param("q", "a".repeat(101))
                        .header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
