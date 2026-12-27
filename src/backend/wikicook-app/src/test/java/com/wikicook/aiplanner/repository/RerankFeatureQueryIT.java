package com.wikicook.aiplanner.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.aiplanner.domain.RankedRecipe;
import com.wikicook.aiplanner.support.AiPlannerItBeans;
import com.wikicook.aiplanner.support.RecipeEmbeddingFixtures;
import com.wikicook.aiplanner.support.RecipeFixtures;
import com.wikicook.support.AbstractPostgresIT;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

/** What {@code SlotReranker} needs from the database, and the wide pool of a slot's suggestions (research R15). */
@SpringBootTest(properties = {"wikicook.dev-stubs.enabled=true", "wikicook.ai.mode=mock"})
@Import(AiPlannerItBeans.class)
class RerankFeatureQueryIT extends AbstractPostgresIT {

    private static final String MODEL = "test-model";
    private static final int DIMENSIONS = 768;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    NamedParameterJdbcTemplate named;

    @Autowired
    RerankFeatureQuery query;

    private RecipeFixtures f;
    private RecipeEmbeddingFixtures vectors;
    private long viet;
    private long japan;

    @BeforeEach
    void seed() {
        RecipeFixtures.clear(jdbc);
        f = new RecipeFixtures(jdbc);
        vectors = new RecipeEmbeddingFixtures(named);
        viet = f.cuisine("Việt Nam");
        japan = f.cuisine("Nhật Bản");
    }

    private List<RankedRecipe> pool(List<Long> ids, Set<Long> preferred, float[] taste, String model, int k) {
        return query.pools(ids, preferred, taste, model, k, 1L, Set.of(DayOfWeek.MONDAY)).get(DayOfWeek.MONDAY);
    }

    @Test
    void featuresCarryRatingIngredientsInOrderAndOnlyTheModelsVector() {
        long noodle = f.category("Món nước");
        long beef = f.ingredient("thịt bò thăn xào", "MEAT");
        long pho = f.ingredient("bánh phở tươi Nam Định", "PLANT");
        long onion = f.ingredient("hành lá thái nhỏ", "PLANT");
        long a = f.newRecipe("Phở bò").cuisine(viet).category(noodle).rating(4.6).reviews(200)
                .ingredients(beef, pho, onion).create();
        long b = f.newRecipe("Phở gà").cuisine(viet).category(noodle).ingredients(pho).create();
        vectors.vector(a, MODEL, DIMENSIONS, 1, 0);
        vectors.vector(b, "other-model", DIMENSIONS, 0, 1);

        Map<Long, RankedRecipe> features = query.features(List.of(a, b), MODEL);

        RankedRecipe phoBo = features.get(a);
        assertThat(phoBo.title()).isEqualTo("Phở bò");
        assertThat(phoBo.cuisineName()).isEqualTo("Việt Nam");
        assertThat(phoBo.categoryId()).isEqualTo(noodle);
        assertThat(phoBo.mainIngredientIds()).containsExactly(beef, pho, onion);
        assertThat(phoBo.mainIngredientNames())
                .containsExactly("thịt bò thăn xào", "bánh phở tươi Nam Định", "hành lá thái nhỏ");
        assertThat(phoBo.ratingAvg()).isEqualTo(4.6);
        assertThat(phoBo.reviewCount()).isEqualTo(200);
        assertThat(phoBo.embedding()).hasSize(DIMENSIONS);
        assertThat(phoBo.embedding()[0]).isEqualTo(1f);
        assertThat(features.get(b).embedding()).as("another model's vector does not count").isNull();
        assertThat(query.features(List.of(), MODEL)).isEmpty();
    }

    @Test
    void poolWithoutTastePutsPreferredCuisineFirstThenTheSmoothedRating() {
        long once = f.newRecipe("5 sao một lượt").cuisine(viet).rating(5).reviews(1).create();
        long many = f.newRecipe("4.6 sao 200 lượt").cuisine(viet).rating(4.6).reviews(200).create();
        long japanese = f.newRecipe("Nhật 4.9").cuisine(japan).rating(4.9).reviews(500).create();
        long left = f.newRecipe("Không thuộc tập hợp lệ").cuisine(viet).rating(5).reviews(900).create();

        List<Long> pool = pool(List.of(once, many, japanese), Set.of(viet), null, MODEL, 10).stream()
                .map(RankedRecipe::recipeId).toList();

        assertThat(pool).containsExactly(many, once, japanese).doesNotContain(left);
        assertThat(pool(List.of(once, many, japanese), Set.of(viet), null, MODEL, 2)).hasSize(2);
    }

    @Test
    void poolWithoutTasteTakesTheBestOfEachCategoryInTurnSoOneKindDoesNotFillIt() {
        long porridge = f.category("Cháo các loại");
        long stickyRice = f.category("Xôi các loại");
        long chao1 = f.newRecipe("Cháo 4.9 sao").cuisine(viet).category(porridge).rating(4.9).reviews(300).create();
        long chao2 = f.newRecipe("Cháo 4.3 sao").cuisine(viet).category(porridge).rating(4.3).reviews(300).create();
        long chao3 = f.newRecipe("Cháo 3.7 sao").cuisine(viet).category(porridge).rating(3.7).reviews(300).create();
        long xoi = f.newRecipe("Xôi 4.0 sao").cuisine(viet).category(stickyRice).rating(4.0).reviews(300).create();

        List<Long> pool = pool(List.of(chao1, chao2, chao3, xoi), Set.of(), null, MODEL, 3).stream()
                .map(RankedRecipe::recipeId).toList();

        assertThat(pool).containsExactly(chao1, xoi, chao2);
    }

    @Test
    void poolWithTasteIsNearestFirstPlusRecipesNotEmbeddedYet_FR_029() {
        long near = f.newRecipe("Món gần khẩu vị").cuisine(viet).create();
        long far = f.newRecipe("Món xa khẩu vị").cuisine(viet).rating(5).reviews(100).create();
        long notEmbedded = f.newRecipe("Chưa có vector").cuisine(viet).create();
        vectors.vector(near, MODEL, DIMENSIONS, 1, 0);
        vectors.vector(far, MODEL, DIMENSIONS, 0, 1);
        float[] taste = new float[DIMENSIONS];
        taste[0] = 1;

        List<Long> pool = pool(List.of(near, far, notEmbedded), Set.of(), taste, MODEL, 10).stream()
                .map(RankedRecipe::recipeId).toList();

        assertThat(pool).containsExactly(near, far, notEmbedded);
    }

    /** 140 unrated dishes; the first {@code near} close to the taste (1, 0), the others far from it. */
    private List<Long> dishes(int near) {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 140; i++) {
            long id = f.newRecipe("Món thử số " + i).cuisine(viet).create();
            vectors.vector(id, MODEL, DIMENSIONS, 1, i < near ? 0.001f * i : 3);
            ids.add(id);
        }
        return ids;
    }

    private static float[] taste() {
        float[] taste = new float[DIMENSIONS];
        taste[0] = 1;
        return taste;
    }

    @Test
    void daysShareTheNearestDishesWithoutReachingForFarOnes_FR_034a() {
        List<Long> ids = dishes(100);

        var pools = query.pools(ids, Set.of(), taste(), MODEL, 5, 3L, EnumSet.allOf(DayOfWeek.class));

        assertThat(pools).hasSize(7);
        assertThat(pools.values()).allSatisfy(pool -> assertThat(pool).hasSize(5).allSatisfy(
                recipe -> assertThat(ids.indexOf(recipe.recipeId())).as("near the taste").isLessThan(100)));
    }

    @Test
    void eachDishHasOneDaySoPoolsOnlyShareWhenTheyRunShort_FR_034a() {
        List<Long> ids = dishes(0);

        var pools = query.pools(ids, Set.of(), null, MODEL, 100, 3L, EnumSet.allOf(DayOfWeek.class));

        List<Long> firstTurn = pools.values().stream().flatMap(List::stream).filter(r -> r.turn() % 7 == 0)
                .map(RankedRecipe::recipeId).toList();
        assertThat(new HashSet<>(firstTurn)).hasSameSizeAs(firstTurn).hasSize(140);
        assertThat(pools).isEqualTo(query.pools(ids, Set.of(), null, MODEL, 100, 3L, EnumSet.allOf(DayOfWeek.class)));
    }

    @Test
    void aSmallCatalogueIsGivenWholeEveryDay_US7_6() {
        List<Long> three = dishes(0).subList(0, 3);

        assertThat(query.pools(three, Set.of(), null, MODEL, 30, 9L, EnumSet.allOf(DayOfWeek.class)).values())
                .allSatisfy(pool -> assertThat(pool).extracting(RankedRecipe::recipeId)
                        .containsExactlyInAnyOrderElementsOf(three));
    }
}
