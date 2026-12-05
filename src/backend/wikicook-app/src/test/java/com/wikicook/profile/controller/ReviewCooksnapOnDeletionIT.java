package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.wikicook.common.media.MediaStorage;
import com.wikicook.profile.support.DeletionFixtures;
import com.wikicook.profile.support.DeletionFixtures.Seeded;
import com.wikicook.review.service.StorageService;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T088 (US4-6, FR-035, 🕓 #4), against the real tables of spec 070 ({@code V501}): the reviews stay, anonymous, and
 * the rating and the review count of the recipe do not change; the Cooksnaps of the user are deleted, rows and files; the
 * Cooksnaps of other people stay. {@code cooksnaps.user_id} is {@code ON DELETE SET NULL}, so without the cleanup port the
 * pictures would outlive the account.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class ReviewCooksnapOnDeletionIT extends AbstractPostgresIT {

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

    @Test
    @DisplayName("US4-6: the review stays anonymous, the stored rating and review count of the recipe do not change")
    void reviewStaysAnonymous() throws Exception {
        Seeded seeded = fixtures.seed();

        int status = mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer())
                .contentType("application/json").content("{\"confirmation\":\"DELETE\"}")).andReturn().getResponse().getStatus();

        assertThat(status).isEqualTo(204);
        assertThat(jdbc.queryForObject("SELECT user_id IS NULL FROM reviews WHERE id = ?", Boolean.class, seeded.review())).isTrue();
        assertThat(jdbc.queryForObject("SELECT rating FROM reviews WHERE id = ?", Integer.class, seeded.review())).isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT rating_avg FROM recipes WHERE id = ?", BigDecimal.class, seeded.othersRecipe()))
                .isEqualByComparingTo("4.50");
        assertThat(jdbc.queryForObject("SELECT review_count FROM recipes WHERE id = ?", Integer.class, seeded.othersRecipe()))
                .isEqualTo(3);
    }

    @Test
    @DisplayName("US4-6, FR-035: the Cooksnaps of the user are deleted with their files; those of other people stay")
    void cooksnapsAreDeleted() throws Exception {
        Seeded seeded = fixtures.seed();
        assertThat(fixtures.cooksnapFileExists(seeded.cooksnapKey())).isTrue();

        mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer()).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}"));

        assertThat(fixtures.count("SELECT count(*) FROM cooksnaps WHERE id = ?", seeded.cooksnap())).isZero();
        assertThat(fixtures.cooksnapFileExists(seeded.cooksnapKey())).isFalse();
        assertThat(fixtures.count("SELECT count(*) FROM cooksnaps WHERE storage_key = ?", seeded.otherCooksnapKey())).isEqualTo(1);
        assertThat(fixtures.cooksnapFileExists(seeded.otherCooksnapKey())).isTrue();
    }

    @Test
    @DisplayName("no Cooksnap row is left that points to nobody (user_id NULL) for this user's pictures")
    void noOrphanedPicture() throws Exception {
        Seeded seeded = fixtures.seed();

        mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer()).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}"));

        assertThat(fixtures.count("SELECT count(*) FROM cooksnaps WHERE storage_key = ?", seeded.cooksnapKey())).isZero();
    }
}
