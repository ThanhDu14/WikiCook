package com.wikicook.recipe.controller;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wikicook.recipe.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** {@code GET /api/v1/me/recipes} (FR-031, data-model 5; T036). */
@SpringBootTest
@Import(AuthTestSupport.class)
@AutoConfigureMockMvc
class MyRecipesControllerIT extends AbstractPostgresIT {

    @Autowired
    AuthTestSupport auth;


    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    RecipeFixtures fx;
    long me;

    @BeforeEach
    void setUp() {
        fx = new RecipeFixtures(jdbc);
        me = fx.newUser("Tác giả");
    }

    ResultActions mine(String query) throws Exception {
        return mvc.perform(get("/api/v1/me/recipes" + query).header(HttpHeaders.AUTHORIZATION, auth.bearer(me)));
    }

    @Test
    void onlyTheCallersRecipesNewestFirst() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        long old = fx.draft(me).title("Cũ").updatedAt(now.minusDays(2)).create();
        long newest = fx.draft(me).title("Mới").updatedAt(now).create();
        long middle = fx.draft(me).status("PENDING").updatedAt(now.minusDays(1)).create();
        fx.draft(fx.user2).title("Của người khác").create();

        mine("").andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) newest, (int) middle, (int) old)))
                .andExpect(jsonPath("$.items[0].title").value("Mới"))
                .andExpect(jsonPath("$.items[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.items[0].lastWizardStep").value(1))
                .andExpect(jsonPath("$.items[0].coverImageUrl").isEmpty())
                .andExpect(jsonPath("$.items[0].lastMessage").isEmpty())
                .andExpect(jsonPath("$.items[0].updatedAt").isNotEmpty())
                .andExpect(jsonPath("$.items[1].coverImageUrl").isNotEmpty())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void untitledDraftHasNullTitle() throws Exception {
        fx.draft(me).create();
        mine("").andExpect(jsonPath("$.items[0].title").isEmpty());
    }

    @Test
    void twentyPerPage() throws Exception {
        OffsetDateTime now = OffsetDateTime.now();
        for (int i = 0; i < 21; i++) {
            fx.draft(me).title("Món " + i).updatedAt(now.minusMinutes(i)).create();
        }

        mine("").andExpect(jsonPath("$.items.length()").value(20)).andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.items[0].title").value("Món 0"));
        mine("?page=2").andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.items[0].title").value("Món 20"));
        mine("?page=3").andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void filtersByStatusAndCountsEveryStatus() throws Exception {
        fx.draft(me).create();
        fx.draft(me).create();
        fx.draft(me).status("PENDING").create();

        mine("?status=PENDING").andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].status").value("PENDING"))
                .andExpect(jsonPath("$.counts.DRAFT").value(2))
                .andExpect(jsonPath("$.counts.PENDING").value(1))
                .andExpect(jsonPath("$.counts.PUBLISHED").value(0))
                .andExpect(jsonPath("$.counts.REJECTED").value(0))
                .andExpect(jsonPath("$.counts.REVISION_REQUESTED").value(0))
                .andExpect(jsonPath("$.counts.ARCHIVED").value(0));
    }

    @Test
    void emptyListHasAllCountsAtZero() throws Exception {
        mine("").andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.counts.DRAFT").value(0))
                .andExpect(jsonPath("$.counts.ARCHIVED").value(0));
    }

    @Test
    void lastMessageIsTheLatestHistoryMessage() throws Exception {
        fx.draft(me).status("REVISION_REQUESTED").historyMessage("Thiếu ảnh bìa").historyMessage("Ghi rõ lượng muối")
                .create();

        mine("").andExpect(jsonPath("$.items[0].lastMessage").value("Ghi rõ lượng muối"));
    }

    @Test
    void invalidParametersAre400() throws Exception {
        mine("?page=0").andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mine("?page=abc").andExpect(status().isBadRequest());
        mine("?status=NOPE").andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
