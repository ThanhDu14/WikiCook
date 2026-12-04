package com.wikicook.recipe.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

/** {@code GET /api/v1/recipes/editor/options}: active rows only, ordered by position then name (T014). */
@SpringBootTest
@Import(AuthTestSupport.class)
@AutoConfigureMockMvc
class EditorOptionsControllerIT extends AbstractPostgresIT {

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

    private JsonNode options() throws Exception {
        String body = mvc.perform(get("/api/v1/recipes/editor/options")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body);
    }

    private static List<Long> ids(JsonNode list) {
        List<Long> ids = new ArrayList<>();
        list.forEach(node -> ids.add(node.get("id").asLong()));
        return ids;
    }

    private static JsonNode byId(JsonNode list, long id) {
        for (JsonNode node : list) {
            if (node.get("id").asLong() == id) {
                return node;
            }
        }
        return null;
    }

    @Test
    void listsActiveOptionsOfEveryKind() throws Exception {
        JsonNode body = options();

        assertThat(ids(body.get("cuisines"))).contains(fx.vietnam).doesNotContain(fx.inactiveCuisine);
        assertThat(ids(body.get("categories"))).contains(fx.soup);
        assertThat(ids(body.get("methods"))).contains(fx.boil, fx.fry).doesNotContain(fx.inactiveMethod, fx.quickTag);
        assertThat(ids(body.get("tags"))).contains(fx.quickTag).doesNotContain(fx.boil, fx.riceCooker);
        assertThat(ids(body.get("equipment"))).contains(fx.riceCooker).doesNotContain(fx.quickTag);
        assertThat(ids(body.get("units"))).contains(fx.gram, fx.toTaste).doesNotContain(fx.inactiveUnit);

        JsonNode boil = byId(body.get("methods"), fx.boil);
        assertThat(boil.get("slug").asText()).isEqualTo(fx.slug("luoc"));
        assertThat(boil.get("name").asText()).isEqualTo("Luộc");
        JsonNode toTaste = byId(body.get("units"), fx.toTaste);
        assertThat(toTaste.get("code").asText()).isEqualTo("vd-" + fx.slug("").substring(1));
        assertThat(toTaste.get("name").asText()).isEqualTo("vd");
        assertThat(toTaste.get("requiresQuantity").asBoolean()).isFalse();
        assertThat(byId(body.get("units"), fx.gram).get("requiresQuantity").asBoolean()).isTrue();
    }

    @Test
    void seededListsArePresent() throws Exception {
        JsonNode body = options();
        List<String> methodSlugs = new ArrayList<>();
        body.get("methods").forEach(node -> methodSlugs.add(node.get("slug").asText()));
        assertThat(methodSlugs).contains("luoc", "chien", "kho");
    }

    @Test
    void orderedByPositionThenName() throws Exception {
        long late = fx.tag("EQUIPMENT", "A lò", "a-lo", true);
        long early = fx.tag("EQUIPMENT", "Z bếp", "z-bep", true);
        jdbc.update("UPDATE tags SET position = -2 WHERE id = ?", early);
        jdbc.update("UPDATE tags SET position = -1 WHERE id = ?", late);
        long first = fx.tag("EQUIPMENT", "B bếp", "b-bep", true);
        long second = fx.tag("EQUIPMENT", "C bếp", "c-bep", true);
        jdbc.update("UPDATE tags SET position = -1 WHERE id IN (?, ?)", first, second);

        List<Long> equipment = ids(options().get("equipment"));

        assertThat(equipment.indexOf(early)).isLessThan(equipment.indexOf(late));
        assertThat(equipment.indexOf(late)).isLessThan(equipment.indexOf(first));
        assertThat(equipment.indexOf(first)).isLessThan(equipment.indexOf(second));
    }

    @Test
    void guestsMayReadOptions() throws Exception {
        mvc.perform(get("/api/v1/recipes/editor/options")).andExpect(status().isOk());
    }
}
