package com.wikicook.aiplanner.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.aiplanner.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Covers on the AI planner cards: imported links as they are, uploaded files through the media endpoint. */
@SpringBootTest
class RecipeCardQueryIT extends AbstractPostgresIT {

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    RecipeCardQuery query;

    @Test
    void readsImportedAndUploadedCovers() {
        RecipeFixtures f = new RecipeFixtures(jdbc);
        long imported = f.newRecipe("Bún riêu cua").ingredients(f.ingredient("Riêu cua đồng", "SEAFOOD")).create();
        jdbc.update("INSERT INTO recipe_media (recipe_id, role, external_url) VALUES (?, 'COVER', ?)", imported,
                "https://img.example/bun-rieu.jpg");
        long uploaded = f.newRecipe("Canh chua cá lóc").ingredients(f.ingredient("Cá lóc đồng", "SEAFOOD")).create();
        jdbc.update("INSERT INTO recipe_media (recipe_id, role, storage_key, content_type, size_bytes) "
                + "VALUES (?, 'COVER', ?, 'image/png', 1024)", uploaded, "9f1c-canh-chua.png");

        var cards = query.cards(List.of(imported, uploaded));

        assertThat(cards.get(imported).coverImageUrl()).isEqualTo("https://img.example/bun-rieu.jpg");
        assertThat(cards.get(uploaded).coverImageUrl()).isEqualTo("/api/v1/media/9f1c-canh-chua.png");
    }
}
