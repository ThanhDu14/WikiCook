package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.wikicook.common.media.MediaStorage;
import com.wikicook.profile.support.DeletionFixtures;
import com.wikicook.profile.support.DeletionFixtures.Seeded;
import com.wikicook.review.service.StorageService;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T086 (US4-3, US4-4, US4-5, US4-7, US4-12, Edge: Other session): {@code POST /me/deletion} on an account that owns
 * one of everything. The deletion is immediate and complete; what has to stay stays without an author.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AccountDeletionIT extends AbstractPostgresIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    MediaStorage avatars;

    @Autowired
    StorageService cooksnapFiles;

    private DeletionFixtures fixtures;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        fixtures = new DeletionFixtures(jdbc, support, avatars, cooksnapFiles);
    }

    private MockHttpServletResponse delete(Seeded seeded, String confirmation) throws Exception {
        return mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer()).contentType("application/json")
                .content("{\"confirmation\":\"%s\"}".formatted(confirmation))).andReturn().getResponse();
    }

    private boolean userExists(long id) {
        return fixtures.count("SELECT count(*) FROM users WHERE id = ?", id) == 1;
    }

    @Test
    @DisplayName("US4-3, FR-032: 204; the account, every session and the credentials are gone at once")
    void accountIsGone() throws Exception {
        Seeded seeded = fixtures.seed();
        long otherSession = support.session(seeded.me().userId());
        String otherJwt = support.jwt(seeded.me().userId(), otherSession);

        MockHttpServletResponse response = delete(seeded, "DELETE");

        assertThat(response.getStatus()).isEqualTo(204);
        assertThat(userExists(seeded.me().userId())).isFalse();
        assertThat(fixtures.count("SELECT count(*) FROM user_sessions WHERE user_id = ?", seeded.me().userId())).isZero();
        assertThat(mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + otherJwt)).andReturn().getResponse()
                .getStatus()).as("Edge: Other session").isEqualTo(401);
        assertThat(mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"%s\",\"rememberMe\":false}".formatted(seeded.email(),
                        DeletionFixtures.PASSWORD))).andReturn().getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    @DisplayName("US4-4, FR-033: the published recipe stays, with no author")
    void publishedRecipeStays() throws Exception {
        Seeded seeded = fixtures.seed();

        delete(seeded, "DELETE");

        assertThat(jdbc.queryForObject("SELECT status FROM recipes WHERE id = ?", String.class, seeded.published()))
                .isEqualTo("PUBLISHED");
        assertThat(jdbc.queryForObject("SELECT author_id IS NULL FROM recipes WHERE id = ?", Boolean.class, seeded.published()))
                .isTrue();
    }

    @Test
    @DisplayName("US4-5, FR-034: the other statuses of the user's recipes are deleted, the archived one stays hidden without author")
    void unpublishedRecipesAreDeleted() throws Exception {
        Seeded seeded = fixtures.seed();

        delete(seeded, "DELETE");

        for (long id : new long[] {seeded.draft(), seeded.pending(), seeded.revisionRequested(), seeded.rejected()}) {
            assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE id = ?", id)).as("recipe " + id).isZero();
        }
        assertThat(jdbc.queryForObject("SELECT status FROM recipes WHERE id = ?", String.class, seeded.archived()))
                .isEqualTo("ARCHIVED");
        assertThat(jdbc.queryForObject("SELECT author_id IS NULL FROM recipes WHERE id = ?", Boolean.class, seeded.archived()))
                .isTrue();
    }

    @Test
    @DisplayName("US4-7, FR-036: dietary profile, meal plans, shopping lists are deleted; the avatar file is gone after the commit")
    void personalDataIsDeleted() throws Exception {
        Seeded seeded = fixtures.seed();
        long id = seeded.me().userId();
        assertThat(fixtures.avatarFileExists(seeded.avatarKey())).isTrue();

        delete(seeded, "DELETE");

        assertThat(fixtures.count("SELECT count(*) FROM user_allergens WHERE user_id = ?", id)).isZero();
        assertThat(fixtures.count("SELECT count(*) FROM meal_plans WHERE user_id = ?", id)).isZero();
        assertThat(fixtures.count("SELECT count(*) FROM shopping_lists WHERE user_id = ?", id)).isZero();
        assertThat(fixtures.avatarFileExists(seeded.avatarKey())).isFalse();
    }

    @Test
    @DisplayName("US4-12, FR-038: the same email registers again at once as a new account, and no hash of it is kept")
    void emailIsFreeAgain() throws Exception {
        Seeded seeded = fixtures.seed();
        long before = fixtures.count("SELECT count(*) FROM blocked_emails");

        delete(seeded, "DELETE");

        assertThat(fixtures.count("SELECT count(*) FROM blocked_emails")).isEqualTo(before);
        MockHttpServletResponse register = mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"Banhmi2026new\",\"confirmPassword\":\"Banhmi2026new\",\"displayName\":\"Người mới\"}".formatted(seeded.email())))
                .andReturn().getResponse();
        assertThat(register.getStatus()).isEqualTo(201);
        Long newId = jdbc.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, seeded.email());
        assertThat(newId).isNotEqualTo(seeded.me().userId());
        assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE author_id = ?", newId))
                .as("the new account has nothing of the old one").isZero();
    }

    @Test
    @DisplayName("FR-042: one audit entry ACCOUNT_DELETED with banned = false, and no email in it")
    void auditEntry() throws Exception {
        Seeded seeded = fixtures.seed();

        delete(seeded, "DELETE");

        var rows = jdbc.queryForList("SELECT details::text AS details FROM audit_logs WHERE action = 'ACCOUNT_DELETED' AND target_id = ?",
                seeded.me().userId());
        assertThat(rows).hasSize(1);
        assertThat(rows.get(0).get("details").toString()).contains("\"banned\": false").doesNotContain("@");
    }
}
