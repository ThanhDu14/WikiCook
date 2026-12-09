package com.wikicook.collection;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.wikicook.collection.support.CollectionFixtures;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.HeaderCurrentUser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

/** The HTTP contract of contracts/openapi.yaml: status codes, the RFC 7807 {@code code}, ownership. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(HeaderCurrentUser.class)
class CollectionApiIT extends AbstractPostgresIT {

    @Autowired
    TestRestTemplate http;
    @Autowired
    JdbcTemplate jdbc;

    CollectionFixtures fx;
    long me;
    long recipe;

    @BeforeEach
    void setUp() {
        fx = new CollectionFixtures(jdbc);
        me = fx.user();
        recipe = fx.published("Bánh xèo");
    }

    private ResponseEntity<JsonNode> call(long user, HttpMethod method, String path, Object body) {
        HttpHeaders headers = new HttpHeaders();
        if (user > 0) {
            headers.set(HeaderCurrentUser.HEADER, String.valueOf(user));
        }
        headers.setContentType(MediaType.APPLICATION_JSON);
        return http.exchange("/api/v1" + path, method, new HttpEntity<>(body, headers), JsonNode.class);
    }

    @Test
    @DisplayName("A guest gets 401 on every route")
    void guest() {
        assertThat(call(0, HttpMethod.GET, "/collections", null).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(call(0, HttpMethod.PUT, "/saved-recipes/" + recipe, null).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("US1-US3 over HTTP: save, create, tick, list, rename, delete")
    void happyPath() {
        assertThat(call(me, HttpMethod.PUT, "/saved-recipes/" + recipe, null).getBody().get("saved").asBoolean()).isTrue();

        ResponseEntity<JsonNode> created = call(me, HttpMethod.POST, "/collections", Map.of("name", "Món chay"));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long id = created.getBody().get("id").asLong();

        ResponseEntity<JsonNode> set = call(me, HttpMethod.PUT, "/saved-recipes/" + recipe + "/collections",
                Map.of("collectionIds", List.of(id)));
        assertThat(set.getBody().get("collectionIds").get(0).asLong()).isEqualTo(id);

        JsonNode list = call(me, HttpMethod.GET, "/collections?recipeId=" + recipe, null).getBody();
        assertThat(list.get("items").get(0).get("isDefault").asBoolean()).isTrue();
        assertThat(list.get("items").get(1).get("containsRecipe").asBoolean()).isTrue();
        assertThat(list.get("limits").get("maxCollections").asInt()).isEqualTo(50);

        JsonNode page = call(me, HttpMethod.GET, "/collections/" + id + "/recipes", null).getBody();
        assertThat(page.get("items").get(0).get("title").asText()).isEqualTo("Bánh xèo");
        assertThat(page.get("totalItems").asInt()).isEqualTo(1);

        assertThat(call(me, HttpMethod.PATCH, "/collections/" + id, Map.of("name", "Chay")).getBody().get("name").asText())
                .isEqualTo("Chay");
        assertThat(call(me, HttpMethod.PUT, "/collections/" + id + "/recipes/" + recipe, null).getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(call(me, HttpMethod.DELETE, "/collections/" + id, null).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(call(me, HttpMethod.DELETE, "/collections/" + id, null).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        JsonNode status = call(me, HttpMethod.GET, "/saved-recipes/status?recipeIds=" + recipe + ",999999999", null).getBody();
        assertThat(status.get(0).get("saved").asBoolean()).isTrue();
        assertThat(status.get(1).get("saved").asBoolean()).isFalse();
    }

    @Test
    @DisplayName("Unsave returns the snapshot and POST restore puts it back (path wins over body)")
    void undoOverHttp() {
        call(me, HttpMethod.PUT, "/saved-recipes/" + recipe, null);
        JsonNode snapshot = call(me, HttpMethod.DELETE, "/saved-recipes/" + recipe, null).getBody();
        assertThat(snapshot.get("savedAt").isNull()).isFalse();

        ResponseEntity<JsonNode> back = call(me, HttpMethod.POST, "/saved-recipes/" + recipe + "/restore", snapshot);
        assertThat(back.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(back.getBody().get("saved").asBoolean()).isTrue();
    }

    @Test
    @DisplayName("Errors are RFC 7807 with a code: 404 for another user's collection, 409, 400, 422")
    void errorCodes() {
        long other = fx.user();
        long theirs = call(other, HttpMethod.POST, "/collections", Map.of("name", "Của họ")).getBody().get("id").asLong();

        ResponseEntity<JsonNode> foreign = call(me, HttpMethod.GET, "/collections/" + theirs + "/recipes", null);
        ResponseEntity<JsonNode> unknown = call(me, HttpMethod.GET, "/collections/999999999/recipes", null);
        assertThat(foreign.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(foreign.getBody().get("code").asText()).isEqualTo("COLLECTION_NOT_FOUND");
        assertThat(foreign.getBody().get("detail")).isEqualTo(unknown.getBody().get("detail"));
        assertThat(call(me, HttpMethod.PATCH, "/collections/" + theirs, Map.of("name", "X")).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(call(me, HttpMethod.DELETE, "/collections/" + theirs, null).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        call(me, HttpMethod.POST, "/collections", Map.of("name", "Trùng"));
        ResponseEntity<JsonNode> dup = call(me, HttpMethod.POST, "/collections", Map.of("name", "trùng"));
        assertThat(dup.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(dup.getBody().get("code").asText()).isEqualTo("COLLECTION_NAME_DUPLICATE");

        ResponseEntity<JsonNode> invalid = call(me, HttpMethod.POST, "/collections", Map.of("name", " "));
        assertThat(invalid.getBody().get("code").asText()).isEqualTo("COLLECTION_NAME_INVALID");
        assertThat(call(me, HttpMethod.POST, "/collections", Map.of()).getBody().get("code").asText())
                .isEqualTo("VALIDATION_ERROR");
        assertThat(call(me, HttpMethod.GET, "/saved-recipes/status?recipeIds=abc", null).getBody().get("code").asText())
                .isEqualTo("VALIDATION_ERROR");

        long archived = fx.recipe("Món đã gỡ", "ARCHIVED");
        ResponseEntity<JsonNode> gone = call(me, HttpMethod.PUT, "/saved-recipes/" + archived, null);
        assertThat(gone.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(gone.getBody().get("code").asText()).isEqualTo("RECIPE_UNAVAILABLE");

        long def = call(me, HttpMethod.GET, "/collections", null).getBody().get("items").get(0).get("id").asLong();
        assertThat(call(me, HttpMethod.DELETE, "/collections/" + def, null).getBody().get("code").asText())
                .isEqualTo("DEFAULT_COLLECTION_IMMUTABLE");
    }
}
