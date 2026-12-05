package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.wikicook.profile.support.ProfileFixtures;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T110, T116, FR-042, NFR-005: each profile action leaves exactly one audit entry through the adapter over
 * {@code AuditWriter}, and the entries hold no email, no name and no dietary value (an allergen added is health data: that
 * save writes no details at all).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class ProfileAuditIT extends AbstractPostgresIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    private SignedIn me;

    @BeforeEach
    void setUp() {
        me = support.signedInMember();
    }

    private List<Map<String, Object>> entries(String action) {
        return jdbc.queryForList("SELECT actor_id, target_id, details::text AS details FROM audit_logs WHERE action = ? AND target_id = ?",
                action, me.userId());
    }

    @Test
    @DisplayName("FR-042: saving the public profile writes one PROFILE_UPDATED with field names only, never a value")
    void profileSaveIsAudited() throws Exception {
        String json = "{\"displayName\":\"Tên rất riêng tư\",\"bio\":\"Tiểu sử riêng\",\"removeAvatar\":false,\"version\":0}";

        mvc.perform(multipart("/api/v1/me/profile").file(new MockMultipartFile("profile", "", "application/json",
                json.getBytes(StandardCharsets.UTF_8))).header("Authorization", me.bearer()));

        List<Map<String, Object>> rows = entries("PROFILE_UPDATED");
        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).get("actor_id")).isEqualTo(me.userId());
        assertThat(rows.get(0).get("details").toString()).contains("displayName").doesNotContain("Tên rất riêng tư")
                .doesNotContain("Tiểu sử riêng");
    }

    @Test
    @DisplayName("FR-042, NFR-005: saving the dietary profile writes one DIETARY_PROFILE_UPDATED without any details")
    void dietarySaveIsAuditedWithoutDetails() throws Exception {
        ProfileFixtures fixtures = new ProfileFixtures(jdbc);
        long peanut = fixtures.allergen("PEANUT");

        mvc.perform(put("/api/v1/me/dietary-profile").header("Authorization", me.bearer()).contentType("application/json")
                .content(ProfileFixtures.body(Set.of(peanut), Set.of(), "VEGAN", Set.of(), 4, 45, 0)));

        List<Map<String, Object>> rows = entries("DIETARY_PROFILE_UPDATED");
        assertThat(rows).hasSize(1);
        assertThat(String.valueOf(rows.get(0).get("details"))).isIn("null", "{}");
        assertThat(jdbc.queryForList("SELECT details::text FROM audit_logs WHERE target_id = ?", String.class, me.userId()).toString())
                .doesNotContain("VEGAN").doesNotContain("PEANUT").doesNotContain("@");
    }
}
