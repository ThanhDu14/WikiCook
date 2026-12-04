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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

    static byte[] jpeg(int size) {
        byte[] bytes = new byte[size];
        bytes[0] = (byte) 0xFF;
        bytes[1] = (byte) 0xD8;
        bytes[2] = (byte) 0xFF;
        bytes[3] = (byte) 0xE0;
        return bytes;
    }

    static byte[] png() {
        byte[] bytes = new byte[64];
        int[] head = {0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        for (int i = 0; i < head.length; i++) {
            bytes[i] = (byte) head[i];
        }
        return bytes;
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
        byte[] bytes = jpeg(2048);
        String body = upload(draft, "anh.jpg", bytes, fx.user1).andExpect(status().isOk())
                .andExpect(jsonPath("$.coverImageUrl").value(matchesPattern(
                        "^/api/v1/media/[0-9a-f-]{36}\\.jpg$")))
                .andReturn().getResponse().getContentAsString();

        String key = coverKey(draft);
        assertThat(json.readValue(body, Map.class).get("coverImageUrl")).isEqualTo("/api/v1/media/" + key);
        assertThat(Files.readAllBytes(mediaDir.resolve(key))).isEqualTo(bytes);
        Map<String, Object> row = jdbc.queryForMap("""
                SELECT content_type, size_bytes, uploaded_by, external_url FROM recipe_media
                WHERE recipe_id = ? AND role = 'COVER'
                """, draft);
        assertThat(row.get("content_type")).isEqualTo("image/jpeg");
        assertThat(row.get("size_bytes")).isEqualTo(2048);
        assertThat(((Number) row.get("uploaded_by")).longValue()).isEqualTo(fx.user1);
        assertThat(row.get("external_url")).isNull();

        mvc.perform(get("/api/v1/recipes/{id}/draft", draft).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(jsonPath("$.coverImageUrl").value("/api/v1/media/" + key))
                .andExpect(jsonPath("$.issues[*].field").value(not(hasItem("cover"))));
    }

    @Test
    void replacingDeletesTheOldFile() throws Exception {
        upload(draft, "a.jpg", jpeg(100), fx.user1).andExpect(status().isOk());
        String first = coverKey(draft);

        upload(draft, "b.png", png(), fx.user1).andExpect(status().isOk())
                .andExpect(jsonPath("$.coverImageUrl").value(matchesPattern(".*\\.png$")));

        String second = coverKey(draft);
        assertThat(second).isNotEqualTo(first).endsWith(".png");
        assertThat(Files.exists(mediaDir.resolve(first))).isFalse();
        assertThat(Files.exists(mediaDir.resolve(second))).isTrue();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipe_media WHERE recipe_id = ?", Integer.class, draft))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT content_type FROM recipe_media WHERE recipe_id = ?", String.class,
                draft)).isEqualTo("image/png");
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
        upload(draft, "empty.jpg", new byte[0], fx.user1).andExpect(status().isUnsupportedMediaType());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipe_media WHERE recipe_id = ?", Integer.class, draft))
                .isZero();
    }

    @Test
    void onlyTheAuthorOfAnEditableDraft() throws Exception {
        upload(draft, "a.jpg", jpeg(100), fx.user2).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        long pending = fx.draft(fx.user1).status("PENDING").create();
        upload(pending, "a.jpg", jpeg(100), fx.user1).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_EDITABLE"));
    }

    @Test
    void missingFilePartIs400() throws Exception {
        mvc.perform(multipart("/api/v1/recipes/{id}/cover", draft).header(HttpHeaders.AUTHORIZATION, auth.bearer(fx.user1)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void mediaIsServedWithLongCache() throws Exception {
        byte[] bytes = jpeg(300);
        upload(draft, "a.jpg", bytes, fx.user1).andExpect(status().isOk());
        String key = coverKey(draft);

        mvc.perform(get("/api/v1/media/{key}", key)).andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/jpeg"))
                .andExpect(header().string("Cache-Control", "public, max-age=31536000, immutable"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(bytes));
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
