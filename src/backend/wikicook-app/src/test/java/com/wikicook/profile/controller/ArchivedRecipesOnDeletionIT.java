package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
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
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T087 (US4-5, FR-033, 🕓 #6): {@code ARCHIVED} recipes stay, hidden, with no author, because deleting them would
 * take the reviews and saved references of other people with them ({@code ON DELETE CASCADE}). The open revisions of a
 * recipe that stays are deleted; the approved one is history and stays.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class ArchivedRecipesOnDeletionIT extends AbstractPostgresIT {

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
    @DisplayName("FR-033: an archived recipe stays archived, without author; the reviews of other people on it stay")
    void archivedRecipeKeepsItsReviews() throws Exception {
        Seeded seeded = fixtures.seed();
        long reviewer = support.createUser(com.wikicook.common.security.Role.MEMBER, com.wikicook.common.security.AccountStatus.ACTIVE, true);
        jdbc.update("INSERT INTO reviews (recipe_id, user_id, rating, comment) VALUES (?, ?, 5, 'Món này vẫn rất đáng nhớ nhé')",
                seeded.archived(), reviewer);

        int status = mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer())
                .contentType("application/json").content("{\"confirmation\":\"DELETE\"}")).andReturn().getResponse().getStatus();

        assertThat(status).isEqualTo(204);
        assertThat(jdbc.queryForObject("SELECT status || ':' || (author_id IS NULL) FROM recipes WHERE id = ?", String.class,
                seeded.archived())).isEqualTo("ARCHIVED:true");
        assertThat(fixtures.count("SELECT count(*) FROM reviews WHERE recipe_id = ? AND user_id = ?", seeded.archived(), reviewer))
                .isEqualTo(1);
    }

    @Test
    @DisplayName("FR-034: the open revision of a recipe that stays is deleted, the approved one is kept")
    void openRevisionsAreDeleted() throws Exception {
        Seeded seeded = fixtures.seed();
        jdbc.update("UPDATE recipe_revisions SET status = 'REVISION_REQUESTED' WHERE id = ?", seeded.openRevisionOfPublished());

        mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer()).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}"));

        assertThat(fixtures.count("SELECT count(*) FROM recipe_revisions WHERE id = ?", seeded.openRevisionOfPublished())).isZero();
        assertThat(fixtures.count("SELECT count(*) FROM recipe_revisions WHERE id = ?", seeded.approvedRevisionOfPublished()))
                .isEqualTo(1);
        assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE id = ?", seeded.published())).isEqualTo(1);
    }

    @Test
    @DisplayName("the recipes of other people and the system account are not touched")
    void otherPeoplesRecipesAreUntouched() throws Exception {
        Seeded seeded = fixtures.seed();
        long before = fixtures.count("SELECT count(*) FROM recipes WHERE id = ?", seeded.strangersRecipe());

        mvc.perform(post("/api/v1/me/deletion").header("Authorization", seeded.me().bearer()).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}"));

        assertThat(fixtures.count("SELECT count(*) FROM recipes WHERE id = ? AND author_id IS NOT NULL", seeded.strangersRecipe()))
                .isEqualTo(before);
    }
}
