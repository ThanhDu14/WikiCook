package com.wikicook.profile.support;

import com.wikicook.aiplanner.support.RecipeFixtures;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.review.service.StorageService;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * An account that owns one of everything that spec 011 FR-033 - FR-036 talks about, for the tests of account deletion
 * (T086 - T093): recipes in every status, an open and an approved revision of a published one, a review with a Cooksnap
 * (a real file), a dietary profile, a meal plan, a shopping list and an avatar file. A second account owns the recipe
 * that the review is written on, with the stored rating and review count that must not change.
 */
public final class DeletionFixtures {

    public static final String PASSWORD = "Current-pass-1";

    /** Everything that was created; the ids are what the tests look at afterwards. */
    public record Seeded(SignedIn me, String email, long published, long archived, long draft, long pending, long revisionRequested,
            long rejected, long openRevisionOfPublished, long approvedRevisionOfPublished, long othersRecipe, long review,
            long cooksnap, String cooksnapKey, String otherCooksnapKey, String avatarKey, long strangersRecipe) {
    }

    private final JdbcTemplate jdbc;
    private final AuthTestSupport support;
    private final MediaStorage avatars;
    private final StorageService cooksnapFiles;

    public DeletionFixtures(JdbcTemplate jdbc, AuthTestSupport support, MediaStorage avatars, StorageService cooksnapFiles) {
        this.jdbc = jdbc;
        this.support = support;
        this.avatars = avatars;
        this.cooksnapFiles = cooksnapFiles;
    }

    /** A Member with a password and an open session that is already re-authenticated. */
    public Seeded seed() {
        String email = AuthTestSupport.uniqueEmail();
        long id = support.userWithPassword(email, PASSWORD, Role.MEMBER, AccountStatus.ACTIVE, true);
        return seedFor(id, email);
    }

    public Seeded seedFor(long id, String email) {
        long session = support.session(id);
        support.reauthenticated(session, java.time.Instant.now());
        SignedIn me = new SignedIn(id, session, support.jwt(id, session));

        RecipeFixtures recipes = new RecipeFixtures(jdbc);
        long published = authored(recipes, id, "Bánh xèo của tôi", "PUBLISHED");
        long archived = authored(recipes, id, "Bún riêu cũ của tôi", "ARCHIVED");
        long draft = authored(recipes, id, "Bản nháp của tôi", "DRAFT");
        long pending = authored(recipes, id, "Món đang chờ duyệt", "PENDING");
        long revisionRequested = authored(recipes, id, "Món cần sửa lại", "REVISION_REQUESTED");
        long rejected = authored(recipes, id, "Món bị từ chối", "REJECTED");
        long openRevision = revision(published, "DRAFT");
        long approvedRevision = revision(published, "APPROVED");

        long stranger = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        long strangersRecipe = authored(recipes, stranger, "Công thức của người khác", "PUBLISHED");
        long othersRecipe = strangersRecipe;
        jdbc.update("UPDATE recipes SET rating_avg = 4.50, review_count = 3 WHERE id = ?", othersRecipe);
        long review = jdbc.queryForObject("""
                INSERT INTO reviews (recipe_id, user_id, rating, comment) VALUES (?, ?, 5, 'Rất ngon, cả nhà đều thích món này')
                RETURNING id
                """, Long.class, othersRecipe, id);
        long strangerReview = jdbc.queryForObject("""
                INSERT INTO reviews (recipe_id, user_id, rating, comment) VALUES (?, ?, 4, 'Cũng ổn, lần sau sẽ bớt mặn hơn')
                RETURNING id
                """, Long.class, othersRecipe, stranger);
        String cooksnapKey = "cs_mine_" + UUID.randomUUID() + ".webp";
        String otherKey = "cs_other_" + UUID.randomUUID() + ".webp";
        long cooksnap = cooksnap(othersRecipe, review, id, cooksnapKey);
        cooksnap(othersRecipe, strangerReview, stranger, otherKey);

        String avatarKey = "av_" + UUID.randomUUID() + ".webp";
        avatars.store(avatarKey, new byte[] {1, 2, 3});
        jdbc.update("UPDATE users SET avatar_storage_key = ?, bio = 'Tôi thích nấu ăn', diet_type = 'VEGETARIAN', household_size = 3 WHERE id = ?",
                avatarKey, id);
        jdbc.update("INSERT INTO user_allergens (user_id, allergen_id) SELECT ?, id FROM allergens WHERE code = 'PEANUT'", id);
        jdbc.update("INSERT INTO meal_plans (user_id, week_start) VALUES (?, ?)", id,
                LocalDate.now().with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)));
        jdbc.update("INSERT INTO shopping_lists (user_id, status) VALUES (?, 'ACTIVE')", id);
        return new Seeded(me, email, published, archived, draft, pending, revisionRequested, rejected, openRevision,
                approvedRevision, othersRecipe, review, cooksnap, cooksnapKey, otherKey, avatarKey, strangersRecipe);
    }

    private long authored(RecipeFixtures recipes, long author, String title, String status) {
        long id = recipes.recipe(title, status);
        jdbc.update("UPDATE recipes SET author_id = ? WHERE id = ?", author, id);
        return id;
    }

    private long revision(long recipeId, String status) {
        return jdbc.queryForObject("INSERT INTO recipe_revisions (recipe_id, status, content) VALUES (?, ?, '{}'::jsonb) RETURNING id",
                Long.class, recipeId, status);
    }

    private long cooksnap(long recipeId, long reviewId, long userId, String key) {
        try {
            cooksnapFiles.store(key, new byte[] {9, 9, 9}, new byte[] {8, 8});
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return jdbc.queryForObject("""
                INSERT INTO cooksnaps (recipe_id, review_id, user_id, storage_key, content_type, size_bytes)
                VALUES (?, ?, ?, ?, 'image/webp', 3) RETURNING id
                """, Long.class, recipeId, reviewId, userId, key);
    }

    public long count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    public boolean cooksnapFileExists(String key) {
        return cooksnapFiles.loadAsResource(key, false) != null;
    }

    public boolean avatarFileExists(String key) {
        return avatars.load(key).isPresent();
    }
}
