package com.wikicook.nutrition.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.support.AbstractPostgresIT;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.yaml.snakeyaml.Yaml;

/**
 * T076: the OpenAPI that springdoc builds from the controllers matches specs/090-nutrition-analysis/contracts/openapi.yaml
 * on what a client relies on: every path and method, the success status, the query parameters and the property names
 * of each response and request body.
 */
@SpringBootTest
@AutoConfigureMockMvc
class NutritionContractIT extends AbstractPostgresIT {

    private static final Path CONTRACT = Path.of("../../../specs/090-nutrition-analysis/contracts/openapi.yaml");

    /** Contract schema → record that springdoc names after its Java class. */
    private static final Map<String, String> SCHEMAS = Map.of(
            "RecipeNutrition", "RecipeNutritionDto",
            "RecipeAllergens", "RecipeAllergensDto",
            "EstimateRow", "AdminEstimateRowDto",
            "EstimatePage", "AdminEstimatePageDto",
            "Attempt", "AttemptDto",
            "HideRequest", "HideRequest");

    private static final ObjectMapper JSON = new ObjectMapper();

    @Autowired
    MockMvc mvc;

    private JsonNode contract;
    private JsonNode generated;

    @BeforeEach
    void load() throws Exception {
        assertThat(CONTRACT).exists();
        try (InputStream in = Files.newInputStream(CONTRACT)) {
            Object yaml = new Yaml().load(in);
            contract = JSON.valueToTree(yaml);
        }
        String body = mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString();
        generated = JSON.readTree(body);
    }

    private static Set<String> names(JsonNode object) {
        Set<String> names = new TreeSet<>();
        if (object != null) {
            object.fieldNames().forEachRemaining(names::add);
        }
        return names;
    }

    /** Resolves {@code $ref} and {@code allOf} wrappers of a schema to its object node. */
    private static JsonNode resolve(JsonNode root, JsonNode schema) {
        if (schema == null) {
            return null;
        }
        if (schema.has("$ref")) {
            String name = schema.get("$ref").asText().replaceAll(".*/", "");
            return resolve(root, root.path("components").path("schemas").get(name));
        }
        return schema;
    }

    private static Map<String, JsonNode> operations(JsonNode paths, String prefix) {
        Map<String, JsonNode> result = new LinkedHashMap<>();
        Iterator<Map.Entry<String, JsonNode>> it = paths.fields();
        while (it.hasNext()) {
            Map.Entry<String, JsonNode> path = it.next();
            path.getValue().fields().forEachRemaining(op -> {
                if (!"parameters".equals(op.getKey())) {
                    result.put(op.getKey().toUpperCase() + " " + prefix + path.getKey(), op.getValue());
                }
            });
        }
        return result;
    }

    @Test
    void everyPathMethodAndSuccessStatusOfTheContractIsServed() {
        Map<String, JsonNode> expected = operations(contract.path("paths"), "/api/v1");
        Map<String, JsonNode> actual = operations(generated.path("paths"), "");

        assertThat(actual.keySet()).containsAll(expected.keySet());
        expected.forEach((key, op) -> {
            String success = names(op.path("responses")).stream().filter(code -> code.startsWith("2")).findFirst()
                    .orElseThrow();
            assertThat(names(actual.get(key).path("responses"))).as(key).contains(success);
        });
    }

    @Test
    void queryParametersMatch() {
        JsonNode list = generated.path("paths").path("/api/v1/admin/nutrition").path("get").path("parameters");
        Set<String> params = new TreeSet<>();
        list.forEach(p -> params.add(p.path("name").asText()));
        assertThat(params).containsExactlyInAnyOrder("status", "q", "page", "size");
    }

    @Test
    void schemaPropertiesMatch() throws IOException {
        SCHEMAS.forEach((contractName, javaName) -> {
            JsonNode expected = contract.path("components").path("schemas").path(contractName).path("properties");
            JsonNode actual = resolve(generated, generated.path("components").path("schemas").get(javaName));
            assertThat(actual).as(javaName + " in /v3/api-docs").isNotNull();
            assertThat(names(actual.path("properties"))).as(contractName).isEqualTo(names(expected));
        });
    }
}
