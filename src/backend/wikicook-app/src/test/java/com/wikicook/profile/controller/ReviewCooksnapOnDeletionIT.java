package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
 * Spec 011 T088, T098a (US4-6, FR-035), against the real tables of spec 070 ({@code V501}): the reviews stay, anonymous, and
 * the rating and the review count of the recipe do not change; the Cooksnaps of the user stay too, rows and files, with no
 * author ({@code cooksnaps.user_id} is {@code ON DELETE SET NULL}), and are shown as written by a deleted user.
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
    @DisplayName("US4-6, FR-035: the Cooksnaps of the user stay with their files and have no author")
    void cooksnapsStayAnonymous() throws Exception {
        Seeded seeded = fixtures.seed();

        delete(seeded);

        assertThat(fixtures.count("SELECT count(*) FROM cooksnaps WHERE id = ? AND user_id IS NULL", seeded.cooksnap())).isEqualTo(1);
        assertThat(fixtures.cooksnapFileExists(seeded.cooksnapKey())).isTrue();
        assertThat(fixtures.count("SELECT count(*) FROM cooksnaps WHERE storage_key = ?", seeded.otherCooksnapKey())).isEqualTo(1);
        mvc.perform(get("/api/v1/media/cooksnaps/{key}", seeded.cooksnapKey())).andExpect(status().isOk());
        mvc.perform(get("/api/v1/media/cooksnaps/{key}", seeded.cooksnapKey()).param("thumbnail", "true"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("US4-6, 070 FR-019: the public review list shows the photo, by \"Người dùng đã xóa\" with no id or avatar")
    void publicListShowsDeletedUser() throws Exception {
        Seeded seeded = fixtures.seed();

        delete(seeded);

        String mine = "$.items[?(@.id == " + seeded.review() + ")]";
        mvc.perform(get("/api/v1/recipes/{id}/reviews", seeded.othersRecipe()))
                .andExpect(status().isOk())
                .andExpect(jsonPath(mine + ".author.displayName").value("Người dùng đã xóa"))
                .andExpect(jsonPath(mine + ".author.isDeleted").value(true))
                .andExpect(jsonPath(mine + ".author.id").value(org.hamcrest.Matchers.contains(org.hamcrest.Matchers.nullValue())))
                .andExpect(jsonPath(mine + ".author.avatarUrl")
                        .value(org.hamcrest.Matchers.contains(org.hamcrest.Matchers.nullValue())))
                .andExpect(jsonPath(mine + ".cooksnaps[0].id").value(org.hamcrest.Matchers.contains((int) seeded.cooksnap())));
    }

    private void delete(Seeded seeded) throws Exception {
        mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer()).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}")).andExpect(status().isNoContent());
    }
}
