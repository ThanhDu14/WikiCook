package com.wikicook.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.collection.dto.CollectionList;
import com.wikicook.collection.dto.CollectionRecipePage;
import com.wikicook.collection.dto.SavedStatus;
import com.wikicook.collection.dto.UnsaveSnapshot;
import com.wikicook.collection.exception.CollectionException;
import com.wikicook.collection.exception.ProblemCode;
import com.wikicook.collection.service.CollectionQueryService;
import com.wikicook.collection.service.CollectionService;
import com.wikicook.collection.service.SavedRecipeService;
import com.wikicook.collection.support.CollectionFixtures;
import com.wikicook.mealplan.port.CollectionRecipePort;
import com.wikicook.support.AbstractPostgresIT;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** US1-US5 rules on the real database: save, unsave, Undo, dialog, limits, unavailable items, privacy, port. */
@SpringBootTest
class SavedRecipeIT extends AbstractPostgresIT {

    @Autowired
    SavedRecipeService saved;
    @Autowired
    CollectionService collections;
    @Autowired
    CollectionQueryService queries;
    @Autowired
    CollectionRecipePort port;
    @Autowired
    JdbcTemplate jdbc;

    CollectionFixtures fx;
    long me;

    @BeforeEach
    void setUp() {
        fx = new CollectionFixtures(jdbc);
        me = fx.user();
    }

    private void assertInvariant(long userId) {
        Integer broken = jdbc.queryForObject("""
                SELECT count(*) FROM collection_recipes cr JOIN collections c ON c.id = cr.collection_id
                 WHERE c.user_id = ? AND NOT c.is_default AND NOT EXISTS (
                       SELECT 1 FROM collection_recipes d JOIN collections dc ON dc.id = d.collection_id
                        WHERE dc.user_id = c.user_id AND dc.is_default AND d.recipe_id = cr.recipe_id)
                """, Integer.class, userId);
        assertThat(broken).as("SC-008: every item of a collection is also in Đã lưu").isZero();
    }

    @Test
    @DisplayName("US1: saving twice leaves one item and the default list exists")
    void saveIsIdempotent() {
        long r = fx.published("Canh chua cá");
        saved.save(me, r);
        SavedStatus again = saved.save(me, r);

        assertThat(again.saved()).isTrue();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM collection_recipes WHERE recipe_id = ?", Integer.class, r))
                .isEqualTo(1);
        CollectionList list = queries.list(me, null);
        assertThat(list.items().get(0).isDefault()).isTrue();
        assertThat(list.items().get(0).name()).isEqualTo(CollectionService.DEFAULT_NAME);
        assertThat(list.items().get(0).recipeCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("FR-009: a recipe that is not PUBLISHED is refused and nothing is stored")
    void unpublishedRefused() {
        long draft = fx.recipe("Bản nháp món", "ARCHIVED");
        assertThatThrownBy(() -> saved.save(me, draft)).isInstanceOf(CollectionException.class)
                .extracting(e -> ((CollectionException) e).code()).isEqualTo(ProblemCode.RECIPE_UNAVAILABLE);
        assertThat(saved.status(me, draft).saved()).isFalse();
        assertThatThrownBy(() -> saved.save(me, 987_654_321L)).extracting(e -> ((CollectionException) e).code())
                .isEqualTo(ProblemCode.RECIPE_NOT_FOUND);
    }

    @Test
    @DisplayName("US2: the dialog sets the whole membership at once and saves first")
    void setCollectionsAtomic() {
        long r = fx.published("Bún chả");
        long a = collections.create(me, "Món tối").id();
        long b = collections.create(me, "Cuối tuần").id();

        SavedStatus s = saved.setCollections(me, r, List.of(a, b));
        assertThat(s.saved()).isTrue();
        assertThat(s.collectionIds()).containsExactlyInAnyOrder(a, b);

        s = saved.setCollections(me, r, List.of(b));
        assertThat(s.collectionIds()).containsExactly(b);

        s = saved.setCollections(me, r, List.of());
        assertThat(s.saved()).as("unticking everything keeps it saved").isTrue();
        assertThat(s.collectionIds()).isEmpty();
        assertInvariant(me);
    }

    @Test
    @DisplayName("US2: a foreign or unknown collection id fails the whole request and stores nothing")
    void foreignCollectionFailsAll() {
        long r = fx.published("Phở bò");
        long mine = collections.create(me, "Của tôi").id();
        long other = fx.user();
        long theirs = collections.create(other, "Của họ").id();

        assertThatThrownBy(() -> saved.setCollections(me, r, List.of(mine, theirs)))
                .extracting(e -> ((CollectionException) e).code()).isEqualTo(ProblemCode.COLLECTION_NOT_FOUND);
        assertThat(saved.status(me, r).saved()).isFalse();
        assertThat(saved.status(me, r).collectionIds()).isEmpty();
    }

    @Test
    @DisplayName("FR-006/FR-008: unsave leaves every list; Undo puts the same rows back with the same timestamps")
    void unsaveAndUndo() {
        long r = fx.published("Gỏi cuốn");
        long a = collections.create(me, "Khai vị").id();
        saved.setCollections(me, r, List.of(a));
        Object before = jdbc.queryForObject("SELECT added_at FROM collection_recipes WHERE collection_id = ? AND recipe_id = ?",
                java.sql.Timestamp.class, a, r);

        UnsaveSnapshot snapshot = saved.unsave(me, r);
        assertThat(saved.status(me, r).saved()).isFalse();
        assertThat(snapshot.memberships()).hasSize(1);

        // archived in the meantime: Undo still works and the item is then "no longer available"
        fx.setStatus(r, "ARCHIVED");
        SavedStatus back = saved.restore(me, snapshot);
        assertThat(back.saved()).isTrue();
        assertThat(back.collectionIds()).containsExactly(a);
        assertThat(jdbc.queryForObject("SELECT added_at FROM collection_recipes WHERE collection_id = ? AND recipe_id = ?",
                java.sql.Timestamp.class, a, r)).isEqualTo(before);
        assertInvariant(me);
    }

    @Test
    @DisplayName("Unsaving a recipe that was not saved is a no-op with nothing to undo")
    void unsaveNothing() {
        long r = fx.published("Chè đậu xanh");
        UnsaveSnapshot snapshot = saved.unsave(me, r);
        assertThat(snapshot.savedAt()).isNull();
        assertThat(saved.restore(me, snapshot).saved()).isFalse();
    }

    @Test
    @DisplayName("US3: name rules - trimmed, 1-50, case-insensitive duplicate, 'Đã lưu' reserved, plain text kept")
    void nameRules() {
        collections.create(me, "  Món chay  ");
        assertCode(ProblemCode.COLLECTION_NAME_DUPLICATE, () -> collections.create(me, "MÓN CHAY"));
        assertCode(ProblemCode.COLLECTION_NAME_DUPLICATE, () -> collections.create(me, "đã lưu"));
        assertCode(ProblemCode.COLLECTION_NAME_INVALID, () -> collections.create(me, "   "));
        assertCode(ProblemCode.COLLECTION_NAME_INVALID, () -> collections.create(me, "x".repeat(51)));
        assertThat(collections.create(me, "<b>Tết</b> 🎉 \"quote\"").name()).isEqualTo("<b>Tết</b> 🎉 \"quote\"");
        assertThat(collections.create(me, "x".repeat(50)).name()).hasSize(50);
        // another user may use the same name
        assertThat(collections.create(fx.user(), "Món chay").name()).isEqualTo("Món chay");
    }

    @Test
    @DisplayName("US3: rename and delete - the default list is protected and delete keeps recipes saved")
    void renameDeleteDefault() {
        long r = fx.published("Cá kho tộ");
        long c = collections.create(me, "Tạm").id();
        saved.setCollections(me, r, List.of(c));
        long def = collections.defaultFor(me).id();

        assertCode(ProblemCode.DEFAULT_COLLECTION_IMMUTABLE, () -> collections.rename(me, def, "Khác"));
        assertCode(ProblemCode.DEFAULT_COLLECTION_IMMUTABLE, () -> collections.delete(me, def));
        assertThat(collections.rename(me, c, "TẠM").name()).as("renaming to its own name in other case is allowed")
                .isEqualTo("TẠM");

        collections.delete(me, c);
        assertThat(saved.status(me, r).saved()).isTrue();
        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> collections.delete(me, c));
    }

    @Test
    @DisplayName("FR-011: the 51st collection is refused")
    void collectionLimit() {
        for (int i = 1; i <= 50; i++) {
            collections.create(me, "Bộ " + i);
        }
        assertCode(ProblemCode.COLLECTION_LIMIT_REACHED, () -> collections.create(me, "Bộ 51"));
    }

    @Test
    @DisplayName("FR-011: the 501st recipe of a collection and the 1,001st saved recipe are refused as a whole")
    void itemLimits() {
        List<Long> ids = fx.publishedRecipes(1001);
        long c = collections.create(me, "Đầy").id();
        long def = collections.defaultFor(me).id();
        // fill Đã lưu with 1,000 and the collection with 500 directly, then test the boundary through the service
        jdbc.update("INSERT INTO collection_recipes (collection_id, recipe_id, recipe_name) SELECT ?, id, 'n' FROM recipes WHERE id = ANY (?)",
                def, ids.subList(0, 1000).toArray(new Long[0]));
        jdbc.update("INSERT INTO collection_recipes (collection_id, recipe_id, recipe_name) SELECT ?, id, 'n' FROM recipes WHERE id = ANY (?)",
                c, ids.subList(0, 500).toArray(new Long[0]));

        assertCode(ProblemCode.SAVED_LIST_FULL, () -> saved.save(me, ids.get(1000)));
        assertCode(ProblemCode.COLLECTION_FULL, () -> saved.addToCollection(me, c, ids.get(500)));
        assertThat(queries.list(me, null).items().get(0).full()).isTrue();
        assertThat(saved.status(me, ids.get(1000)).saved()).isFalse();

        // Undo that would exceed the limit is refused and nothing is half-restored
        UnsaveSnapshot snapshot = saved.unsave(me, ids.get(0));
        saved.save(me, ids.get(1000));
        assertCode(ProblemCode.SAVED_LIST_FULL, () -> saved.restore(me, snapshot));
        assertThat(saved.status(me, ids.get(0)).saved()).isFalse();
        assertInvariant(me);
    }

    @Test
    @DisplayName("US5: an archived recipe stays in its place as 'no longer available', is removed by the user, comes back when restored")
    void unavailableItems() {
        long r1 = fx.published("Món một");
        long r2 = fx.published("Món hai");
        fx.cover(r1, "http://img/1.jpg");
        fx.cover(r2, "http://img/2.jpg");
        long c = collections.create(me, "Nhóm").id();
        saved.setCollections(me, r1, List.of(c));
        saved.setCollections(me, r2, List.of(c));
        long def = collections.defaultFor(me).id();

        fx.setStatus(r1, "ARCHIVED");
        CollectionRecipePage page = queries.page(me, c, "ADDED", 1, 20);
        var gone = page.items().stream().filter(i -> i.recipeId() == r1).findFirst().orElseThrow();
        assertThat(gone.available()).isFalse();
        assertThat(gone.title()).isEqualTo("Món một");
        assertThat(gone.coverImageUrl()).isNull();
        assertThat(page.collection().unavailableCount()).isEqualTo(1);
        assertThat(page.collection().recipeCount()).as("counts include unavailable items").isEqualTo(2);
        assertThat(page.collection().previewImageUrls()).containsExactly("http://img/2.jpg");

        fx.setStatus(r1, "PUBLISHED");
        assertThat(queries.page(me, c, "ADDED", 1, 20).items()).allMatch(i -> i.available());

        fx.setStatus(r1, "ARCHIVED");
        // in a collection: only there
        assertThat(saved.removeUnavailable(me, c).removed()).isEqualTo(1);
        assertThat(saved.status(me, r1).saved()).isTrue();
        // in Đã lưu: from everywhere
        saved.setCollections(me, r2, List.of(c));
        fx.setStatus(r2, "ARCHIVED");
        assertThat(saved.removeUnavailable(me, def).removed()).isEqualTo(2);
        assertThat(saved.status(me, r2).saved()).isFalse();
        assertThat(saved.status(me, r2).collectionIds()).isEmpty();
        assertInvariant(me);
    }

    @Test
    @DisplayName("FR-018: sorting by name and paging by 20")
    void sortAndPaging() {
        List<Long> ids = fx.publishedRecipes(45);
        for (Long id : ids) {
            saved.save(me, id);
        }
        long def = collections.defaultFor(me).id();
        CollectionRecipePage p3 = queries.page(me, def, "NAME", 3, 20);
        assertThat(p3.items()).hasSize(5);
        assertThat(p3.totalItems()).isEqualTo(45);
        assertThat(p3.totalPages()).isEqualTo(3);
        assertThat(queries.page(me, def, "NAME", 1, 20).items().get(0).title()).isEqualTo("Món số 1");
        assertThat(queries.page(me, def, "ADDED", 1, 20).items().get(0).recipeId()).isEqualTo(ids.get(44));
    }

    @Test
    @DisplayName("FR-002/003: nobody else reaches my collection; the answer is the same as for an unknown id")
    void privacy() {
        long r = fx.published("Riêng tư");
        long c = collections.create(me, "Bí mật").id();
        saved.setCollections(me, r, List.of(c));
        long stranger = fx.user();

        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> queries.page(stranger, c, "ADDED", 1, 20));
        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> collections.rename(stranger, c, "Hack"));
        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> collections.delete(stranger, c));
        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> saved.addToCollection(stranger, c, r));
        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> saved.removeFromCollection(stranger, c, r));
        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> saved.removeUnavailable(stranger, c));
        assertCode(ProblemCode.COLLECTION_NOT_FOUND, () -> queries.page(stranger, 999_999_999L, "ADDED", 1, 20));
        assertThat(queries.list(stranger, null).items()).extracting("name").doesNotContain("Bí mật");
        assertThat(saved.status(stranger, r).saved()).isFalse();
    }

    @Test
    @DisplayName("Account deletion removes every list and item; recipes stay")
    void accountDeletion() {
        long r = fx.published("Còn mãi");
        long c = collections.create(me, "Sẽ mất").id();
        saved.setCollections(me, r, List.of(c));
        jdbc.update("DELETE FROM users WHERE id = ?", me);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM collections WHERE user_id = ?", Integer.class, me)).isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM recipes WHERE id = ?", Integer.class, r)).isEqualTo(1);
    }

    @Test
    @DisplayName("R8: 030's port is the 080 adapter and returns only my saved recipes")
    void portIsImplemented() {
        long r = fx.published("Cho thực đơn");
        long other = fx.published("Của người khác");
        saved.save(me, r);
        saved.save(fx.user(), other);
        assertThat(port.getClass().getName()).startsWith("com.wikicook.collection.");
        assertThat(port.savedRecipeIds(me)).isEqualTo(Set.of(r));
    }

    @Test
    @DisplayName("Random sequence of operations keeps SC-008")
    void invariantUnderRandomOperations() {
        List<Long> ids = fx.publishedRecipes(6);
        long a = collections.create(me, "A").id();
        long b = collections.create(me, "B").id();
        java.util.Random rnd = new java.util.Random(80);
        for (int i = 0; i < 200; i++) {
            long r = ids.get(rnd.nextInt(ids.size()));
            switch (rnd.nextInt(5)) {
                case 0 -> saved.save(me, r);
                case 1 -> saved.unsave(me, r);
                case 2 -> saved.addToCollection(me, rnd.nextBoolean() ? a : b, r);
                case 3 -> saved.removeFromCollection(me, rnd.nextBoolean() ? a : b, r);
                default -> saved.setCollections(me, r, rnd.nextBoolean() ? List.of(a, b) : List.of(a));
            }
            assertInvariant(me);
        }
    }

    private static void assertCode(ProblemCode code, org.assertj.core.api.ThrowableAssert.ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOf(CollectionException.class)
                .extracting(e -> ((CollectionException) e).code()).isEqualTo(code);
    }
}
