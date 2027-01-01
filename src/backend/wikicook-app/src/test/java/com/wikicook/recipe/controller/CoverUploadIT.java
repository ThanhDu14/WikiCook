package com.wikicook.recipe.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.recipe.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** {@code POST /recipes/{id}/cover} and {@code GET /media/{storageKey}} (FR-014, NFR-003, research R7; T018). */
@SpringBootTest
@Import(AuthTestSupport.class)
@AutoConfigureMockMvc
class CoverUploadIT extends AbstractPostgresIT {

    @Autowired
    AuthTestSupport auth;

    static final int FIVE_MB = 5 * 1024 * 1024;

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper json;

    @Value("${wikicook.media.dir}")
    Path mediaDir;

    RecipeFixtures fx;
    long draft;

    @BeforeEach
    void setUp() {
        fx = new RecipeFixtures(jdbc);
        draft = fx.draft(fx.user1).create();
    }

    static byte[] sample(String name) throws IOException {
        return Files.readAllBytes(Path.of("src/test/resources/avatars", name));
    }

    /** A real photo with zeros after its end, so it has exactly this size. */
    static byte[] jpeg(int size) throws IOException {
        return Arrays.copyOf(sample("plain.jpg"), size);
    }

    ResultActions upload(long recipeId, String name, byte[] bytes, long user) throws Exception {
        return mvc.perform(multipart("/api/v1/recipes/{id}/cover", recipeId)
                .file(new MockMultipartFile("file", name, "image/jpeg", bytes)).header(HttpHeaders.AUTHORIZATION, auth.bearer(user)));
    }

    String coverKey(long recipeId) {
        return jdbc.queryForObject("SELECT storage_key FROM recipe_media WHERE recipe_id = ? AND role = 'COVER'",
                String.class, recipeId);
    }

    @Test
    void validImageIsStored() throws Exception {
        String body = upload(draft, "anh.jpg", sample("gps.jpg"), fx.user1).andExpect(status().isOk())
                .andExpect(jsonPath("$.coverImageUrl").value(matchesPattern(
                        "^/api/v1/media/[0-9a-f-]{36}\\.jpg$")))
                .andReturn().getResponse().getContentAsString();

        String key = coverKey(draft);
        assertThat(json.readValue(body, Map.class).get("coverImageUrl")).isEqualTo("/api/v1/media/" + key);
        byte[] stored = Files.readAllBytes(mediaDir.resolve(key));
        assertThat(new String(stored, StandardCharsets.ISO_8859_1)).as("the GPS position is gone").doesNotContain("Exif");
        Map<String, Object> row = jdbc.queryForMap("""
                SELECT content_type, size_bytes, uploaded_by, external_url FROM recipe_media
                WHERE recipe_id = ? AND role = 'COVER'
                """, draft);
        assertThat(row.get("content_type")).isEqualTo("image/jpeg");
        assertThat(row.get("size_bytes")).isEqualTo(stored.length);
        assertThat(((Number) row.get("uploaded_by")).longValue()).isEqualTo(fx.user1);
        assertThat(row.get("external_url")).isNull();

        mvc.perform(get("/api/v1/recipes/{id}/draft", draft).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(jsonPath("$.coverImageUrl").value("/api/v1/media/" + key))
                .andExpect(jsonPath("$.issues[*].field").value(not(hasItem("cover"))));
    }

    @Test
    void replacingDeletesTheOldFile() throws Exception {
        upload(draft, "a.jpg", jpeg(2048), fx.user1).andExpect(status().isOk());
        String first = coverKey(draft);

        upload(draft, "b.png", sample("alpha.png"), fx.user1).andExpect(status().isOk())
                .andExpect(jsonPath("$.coverImageUrl").value(matchesPattern(".*\\.jpg$")));

        String second = coverKey(draft);
        assertThat(second).isNotEqualTo(first);
        assertThat(Files.exists(mediaDir.resolve(first))).isFalse();
        assertThat(Files.exists(mediaDir.resolve(second))).isTrue();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipe_media WHERE recipe_id = ?", Integer.class, draft))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT content_type FROM recipe_media WHERE recipe_id = ?", String.class,
                draft)).isEqualTo("image/jpeg");
    }

    @Test
    void largerThanFiveMegabytesIs413() throws Exception {
        upload(draft, "big.jpg", jpeg(FIVE_MB + 1), fx.user1).andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.code").value("FILE_TOO_LARGE"));
        upload(draft, "max.jpg", jpeg(FIVE_MB), fx.user1).andExpect(status().isOk());
    }

    @Test
    void wrongTypeIs415() throws Exception {
        upload(draft, "anh.jpg", "chỉ là chữ".getBytes(StandardCharsets.UTF_8), fx.user1)
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
        byte[] broken = Arrays.copyOf(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}, 200);
        upload(draft, "broken.jpg", broken, fx.user1).andExpect(status().isUnsupportedMediaType());
        upload(draft, "empty.jpg", new byte[0], fx.user1).andExpect(status().isUnsupportedMediaType());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipe_media WHERE recipe_id = ?", Integer.class, draft))
                .isZero();
    }

    @Test
    void onlyTheAuthorOfAnEditableDraft() throws Exception {
        upload(draft, "a.jpg", jpeg(2048), fx.user2).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        long pending = fx.draft(fx.user1).status("PENDING").create();
        upload(pending, "a.jpg", jpeg(2048), fx.user1).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_EDITABLE"));
    }

    @Test
    void missingFilePartIs400() throws Exception {
        mvc.perform(multipart("/api/v1/recipes/{id}/cover", draft).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void mediaIsServedWithLongCache() throws Exception {
        upload(draft, "a.jpg", jpeg(2048), fx.user1).andExpect(status().isOk());
        String key = coverKey(draft);

        mvc.perform(get("/api/v1/media/{key}", key)).andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/jpeg"))
                .andExpect(header().string("Cache-Control", "public, max-age=31536000, immutable"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(Files.readAllBytes(mediaDir.resolve(key))));
    }

    @Test
    void unknownOrMalformedKeysAre404() throws Exception {
        mvc.perform(get("/api/v1/media/{key}", "00000000-0000-0000-0000-000000000000.jpg"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        // an encoded slash never reaches the controller: Spring Security's firewall refuses it with 400
        mvc.perform(get("/api/v1/media/{key}", "..%2F..%2Fetc%2Fpasswd")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/media/{key}", "abc.gif")).andExpect(status().isNotFound());
    }
}
