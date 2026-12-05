package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.auth.api.BlockedEmails;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.profile.port.AuthoredRecipeCleanupPort;
import com.wikicook.profile.port.CooksnapCleanupPort;
import com.wikicook.profile.repository.AccountRowRepository;
import com.wikicook.profile.support.DeletionFixtures;
import com.wikicook.profile.support.DeletionFixtures.Seeded;
import com.wikicook.review.service.StorageService;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T091, <b>SC-006</b>, US4-9, FR-032: all or nothing. Each step of the deletion that can fail is made to fail in
 * turn (the two cleanup ports, the block list, the {@code DELETE} itself): every row and file of the account is still there,
 * the closure token is not spent, no audit entry or block-list row remains, and the same request then works. A final run
 * checks FR-033 - FR-036 on the tables that exist (recipes, reviews, Cooksnaps, dietary profile, meal plans, shopping lists;
 * {@code collections} come with spec 080, T130a).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AccountDeletionFailureIT extends AbstractPostgresIT {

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

    @Autowired
    ObjectMapper json;

    @MockitoSpyBean
    AuthoredRecipeCleanupPort recipePort;

    @MockitoSpyBean
    CooksnapCleanupPort cooksnapPort;

    @MockitoSpyBean
    BlockedEmails blockedEmails;

    @MockitoSpyBean
    AccountRowRepository rows;

    private DeletionFixtures fixtures;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        fixtures = new DeletionFixtures(jdbc, support, avatars, cooksnapFiles);
    }

    @AfterEach
    void healTheSpies() {
        Mockito.reset(recipePort, cooksnapPort, blockedEmails, rows);
    }

    private MockHttpServletResponse delete(Seeded seeded) throws Exception {
        return mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer()).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}")).andReturn().getResponse();
    }

    /** Everything the account owns is as seeded (FR-033 - FR-036 not yet applied). */
    private void assertIntact(Seeded seeded) {
        long id = seeded.me().userId();
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", id)).as("the account").isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM user_sessions WHERE user_id = ? AND revoked_at IS NULL", id)).as("sessions")
                .isPositive();
        for (long recipe : new long[] {seeded.published(), seeded.archived(), seeded.draft(), seeded.pending(),
                seeded.revisionRequested(), seeded.rejected()}) {
            assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE id = ? AND author_id = ?", recipe, id)).as("recipe " + recipe)
                    .isEqualTo(1);
        }
        assertThat(fixtures.count("SELECT count(*) FROM recipe_revisions WHERE id = ?", seeded.openRevisionOfPublished())).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM reviews WHERE id = ? AND user_id = ?", seeded.review(), id)).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM cooksnaps WHERE id = ? AND user_id = ?", seeded.cooksnap(), id)).isEqualTo(1);
        assertThat(fixtures.cooksnapFileExists(seeded.cooksnapKey())).as("cooksnap file").isTrue();
        assertThat(fixtures.avatarFileExists(seeded.avatarKey())).as("avatar file").isTrue();
        assertThat(fixtures.count("SELECT count(*) FROM user_allergens WHERE user_id = ?", id)).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM meal_plans WHERE user_id = ?", id)).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM shopping_lists WHERE user_id = ?", id)).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM audit_logs WHERE action = 'ACCOUNT_DELETED' AND target_id = ?", id))
                .as("no audit entry of a deletion that did not happen").isZero();
    }

    @Test
    @DisplayName("SC-006, US4-9: the recipe cleanup fails - everything is intact, and the retry deletes")
    void recipeCleanupFails() throws Exception {
        Seeded seeded = fixtures.seed();
        doThrow(new IllegalStateException("recipe cleanup broke")).when(recipePort).deleteUnpublished(anyLong());

        assertThat(delete(seeded).getStatus()).isEqualTo(500);

        assertIntact(seeded);
        Mockito.reset(recipePort);
        assertThat(delete(seeded).getStatus()).isEqualTo(204);
    }

    @Test
    @DisplayName("SC-006, US4-9: the Cooksnap cleanup fails - everything is intact, files included")
    void cooksnapCleanupFails() throws Exception {
        Seeded seeded = fixtures.seed();
        doThrow(new IllegalStateException("cooksnap cleanup broke")).when(cooksnapPort).deleteAll(anyLong());

        assertThat(delete(seeded).getStatus()).isEqualTo(500);

        assertIntact(seeded);
        Mockito.reset(cooksnapPort);
        assertThat(delete(seeded).getStatus()).isEqualTo(204);
        assertThat(fixtures.cooksnapFileExists(seeded.cooksnapKey())).isFalse();
    }

    @Test
    @DisplayName("SC-006, US4-9: the DELETE of the row fails after the ports ran - the recipes and Cooksnaps they deleted are back")
    void deleteFails() throws Exception {
        Seeded seeded = fixtures.seed();
        doThrow(new IllegalStateException("delete broke")).when(rows).delete(anyLong());

        assertThat(delete(seeded).getStatus()).isEqualTo(500);

        assertIntact(seeded);
        Mockito.reset(rows);
        assertThat(delete(seeded).getStatus()).isEqualTo(204);
    }

    @Test
    @DisplayName("SC-006, US4-9, FR-037b: the block list fails for a banned account - nothing is deleted and the closure token is not spent")
    void blockListFails() throws Exception {
        String email = AuthTestSupport.uniqueEmail();
        long id = support.userWithPassword(email, DeletionFixtures.PASSWORD, Role.MEMBER, AccountStatus.BANNED, true);
        support.sanction(id, "Spam", null);
        jdbc.update("INSERT INTO recipes (author_id, status) VALUES (?, 'DRAFT')", id);
        String token = json.readTree(mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                .content("{\"email\":\"%s\",\"password\":\"%s\",\"rememberMe\":false}".formatted(email, DeletionFixtures.PASSWORD)))
                .andReturn().getResponse().getContentAsString()).path("closureToken").asText();
        long blockedBefore = fixtures.count("SELECT count(*) FROM blocked_emails");
        doThrow(new IllegalStateException("block list broke")).when(blockedEmails).block(anyString());

        MockHttpServletResponse failed = mvc.perform(post("/api/v1/account-closure").contentType("application/json")
                .content("{\"closureToken\":\"%s\",\"confirmation\":\"DELETE\"}".formatted(token))).andReturn().getResponse();

        assertThat(failed.getStatus()).isEqualTo(500);
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", id)).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE author_id = ?", id)).isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM blocked_emails")).isEqualTo(blockedBefore);
        Mockito.reset(blockedEmails);
        MockHttpServletResponse retry = mvc.perform(post("/api/v1/account-closure").contentType("application/json")
                .content("{\"closureToken\":\"%s\",\"confirmation\":\"DELETE\"}".formatted(token))).andReturn().getResponse();
        assertThat(retry.getStatus()).as("the token was not spent by the failed run").isEqualTo(204);
        assertThat(fixtures.count("SELECT count(*) FROM blocked_emails")).isEqualTo(blockedBefore + 1);
    }

    @Test
    @DisplayName("SC-006, FR-033 - FR-036: after a clean deletion every item is in the state the spec names")
    void everyItemEndsInItsState() throws Exception {
        Seeded seeded = fixtures.seed();
        long id = seeded.me().userId();

        assertThat(delete(seeded).getStatus()).isEqualTo(204);

        // FR-033 published and archived stay without author
        assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE id IN (?, ?) AND author_id IS NULL", seeded.published(),
                seeded.archived())).isEqualTo(2);
        // FR-034 the others and the open revision go
        assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE id IN (?, ?, ?, ?)", seeded.draft(), seeded.pending(),
                seeded.revisionRequested(), seeded.rejected())).isZero();
        assertThat(fixtures.count("SELECT count(*) FROM recipe_revisions WHERE id = ?", seeded.openRevisionOfPublished())).isZero();
        // FR-035 the review stays, anonymous, the numbers do not move; the Cooksnap goes
        assertThat(fixtures.count("SELECT count(*) FROM reviews WHERE id = ? AND user_id IS NULL", seeded.review())).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT rating_avg FROM recipes WHERE id = ?", BigDecimal.class, seeded.othersRecipe()))
                .isEqualByComparingTo("4.50");
        assertThat(fixtures.count("SELECT count(*) FROM cooksnaps WHERE id = ?", seeded.cooksnap())).isZero();
        // FR-036 personal data
        assertThat(fixtures.count("SELECT count(*) FROM user_allergens WHERE user_id = ?", id)).isZero();
        assertThat(fixtures.count("SELECT count(*) FROM meal_plans WHERE user_id = ?", id)).isZero();
        assertThat(fixtures.count("SELECT count(*) FROM shopping_lists WHERE user_id = ?", id)).isZero();
    }
}
