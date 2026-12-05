package com.wikicook.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.recipe.domain.Difficulty;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.dto.RecipeDraftInput;
import com.wikicook.recipe.dto.RecipeDraftInput.GeneralInput;
import com.wikicook.recipe.dto.RecipeDraftInput.IngredientRowInput;
import com.wikicook.recipe.dto.RecipeDraftInput.StepInput;
import com.wikicook.recipe.dto.RecipeDraftInput.VideoInput;
import com.wikicook.recipe.service.RecipeLookups.TagKind;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Save level (shape and limits, FR-015) and submit level (FR-005, FR-006, FR-010, FR-025) of research R5. */
class RecipeValidatorTest {

    static final long VN = 1, OLD_CUISINE = 2, SOUP = 3, OLD_CATEGORY = 4;
    static final long BOIL = 10, OLD_METHOD = 11, QUICK = 30, COOKER = 20;
    static final long GRAM = 100, TO_TASTE = 101, OLD_UNIT = 102;
    static final long FISH = 500, SALT = 501, OTHERS_PROPOSAL = 502, LIME = 503;

    final RecipeValidator validator = new RecipeValidator(new QuantityParser(), new VideoLinkParser());

    final RecipeLookups lookups = new RecipeLookups()
            .cuisine(VN, true).cuisine(OLD_CUISINE, false)
            .category(SOUP, true).category(OLD_CATEGORY, false)
            .tag(BOIL, TagKind.METHOD, true).tag(OLD_METHOD, TagKind.METHOD, false)
            .tag(QUICK, TagKind.TAG, true).tag(COOKER, TagKind.EQUIPMENT, true)
            .unit(GRAM, true, true).unit(TO_TASTE, true, false).unit(OLD_UNIT, false, true)
            .ingredient(FISH).ingredient(SALT).ingredient(LIME);

    static GeneralInput general() {
        return new GeneralInput("Canh chua cá lóc", "Canh chua miền Tây", VN, SOUP, List.of(BOIL), List.of(QUICK),
                Difficulty.MEDIUM, 15, 25, 4);
    }

    static IngredientRowInput row(Long ingredientId, String quantity, Long unitId) {
        return new IngredientRowInput(null, ingredientId, null, quantity, unitId, null, false);
    }

    static RecipeDraftInput complete() {
        return new RecipeDraftInput(0, 6, general(),
                List.of(row(FISH, "500", GRAM), row(SALT, "", TO_TASTE)),
                List.of(COOKER),
                List.of(new StepInput("Sơ chế cá.", null), new StepInput("Nấu nước dùng.", 900)),
                new VideoInput("https://youtu.be/dQw4w9WgXcQ"));
    }

    static RecipeDraftInput empty() {
        return new RecipeDraftInput(0, 1,
                new GeneralInput(null, null, null, null, null, null, null, null, null, null),
                List.of(), List.of(), List.of(), null);
    }

    static RecipeDraftInput withGeneral(UnaryOperator<GeneralBuilder> change) {
        RecipeDraftInput doc = complete();
        GeneralInput g = change.apply(new GeneralBuilder(general())).build();
        return new RecipeDraftInput(doc.version(), doc.lastWizardStep(), g, doc.ingredients(), doc.equipmentIds(),
                doc.steps(), doc.video());
    }

    static RecipeDraftInput withIngredients(List<IngredientRowInput> rows) {
        RecipeDraftInput doc = complete();
        return new RecipeDraftInput(doc.version(), doc.lastWizardStep(), doc.general(), rows, doc.equipmentIds(),
                doc.steps(), doc.video());
    }

    static RecipeDraftInput withSteps(List<StepInput> steps) {
        RecipeDraftInput doc = complete();
        return new RecipeDraftInput(doc.version(), doc.lastWizardStep(), doc.general(), doc.ingredients(),
                doc.equipmentIds(), steps, doc.video());
    }

    static RecipeDraftInput withEquipment(List<Long> ids) {
        RecipeDraftInput doc = complete();
        return new RecipeDraftInput(doc.version(), doc.lastWizardStep(), doc.general(), doc.ingredients(), ids,
                doc.steps(), doc.video());
    }

    static RecipeDraftInput withVideo(VideoInput video) {
        RecipeDraftInput doc = complete();
        return new RecipeDraftInput(doc.version(), doc.lastWizardStep(), doc.general(), doc.ingredients(),
                doc.equipmentIds(), doc.steps(), video);
    }

    List<IssueDto> save(RecipeDraftInput doc) {
        return validator.saveErrors(doc, lookups);
    }

    List<IssueDto> submit(RecipeDraftInput doc) {
        return validator.submitIssues(doc, lookups, true);
    }

    static IssueDto issue(int step, String field, String code) {
        return new IssueDto(step, field, code);
    }

    @Test
    void completeDocumentHasNoIssue() {
        assertThat(save(complete())).isEmpty();
        assertThat(submit(complete())).isEmpty();
        assertThat(RecipeValidator.blocksSubmit(List.of())).isFalse();
    }

    @Nested
    class SaveLevel {

        @Test
        void emptyDraftCanBeSaved() {
            assertThat(save(empty())).isEmpty();
        }

        @Test
        void generalLengthsAndRanges() {
            assertThat(save(withGeneral(g -> g.title("x".repeat(101)).description("d".repeat(501)))))
                    .containsExactly(issue(1, "general.title", "TOO_LONG"), issue(1, "general.description", "TOO_LONG"));
            assertThat(save(withGeneral(g -> g.title("x".repeat(100)).description("d".repeat(500))))).isEmpty();
            assertThat(save(withGeneral(g -> g.prep(-1).cook(1441).servings(0))))
                    .containsExactly(issue(1, "general.prepTimeMinutes", "OUT_OF_RANGE"),
                            issue(1, "general.cookTimeMinutes", "OUT_OF_RANGE"),
                            issue(1, "general.servings", "OUT_OF_RANGE"));
            assertThat(save(withGeneral(g -> g.prep(1440).cook(0).servings(50)))).isEmpty();
            assertThat(save(withGeneral(g -> g.servings(51)))).containsExactly(issue(1, "general.servings", "OUT_OF_RANGE"));
            assertThat(save(withGeneral(g -> g.prep(1441)))).containsExactly(issue(1, "general.prepTimeMinutes", "OUT_OF_RANGE"));
            assertThat(save(withGeneral(g -> g.cook(-1)))).containsExactly(issue(1, "general.cookTimeMinutes", "OUT_OF_RANGE"));
        }

        @Test
        void lookupIdsMustExistWithTheRightKindAndBeActive() {
            assertThat(save(withGeneral(g -> g.cuisine(999L).category(OLD_CATEGORY))))
                    .containsExactly(issue(1, "general.cuisineId", "UNKNOWN_OPTION"),
                            issue(1, "general.categoryId", "INACTIVE_OPTION"));
            assertThat(save(withGeneral(g -> g.cuisine(OLD_CUISINE).category(999L))))
                    .containsExactly(issue(1, "general.cuisineId", "INACTIVE_OPTION"),
                            issue(1, "general.categoryId", "UNKNOWN_OPTION"));
            assertThat(save(withGeneral(g -> g.methods(List.of(BOIL, QUICK, OLD_METHOD, 999L)).tags(List.of(BOIL)))))
                    .containsExactly(issue(1, "general.methodIds[1]", "UNKNOWN_OPTION"),
                            issue(1, "general.methodIds[2]", "INACTIVE_OPTION"),
                            issue(1, "general.methodIds[3]", "UNKNOWN_OPTION"),
                            issue(1, "general.tagIds[0]", "UNKNOWN_OPTION"));
            assertThat(save(withEquipment(List.of(COOKER, BOIL))))
                    .containsExactly(issue(3, "equipmentIds[1]", "UNKNOWN_OPTION"));
        }

        @Test
        void atMostTenTags() {
            List<Long> eleven = Collections.nCopies(11, QUICK);
            assertThat(save(withGeneral(g -> g.tags(eleven)))).containsExactly(issue(1, "general.tagIds", "TOO_MANY"));
            assertThat(save(withGeneral(g -> g.tags(Collections.nCopies(10, QUICK))))).isEmpty();
        }

        @Test
        void atMostFiftyIngredientsAndThirtySteps() {
            List<IngredientRowInput> rows = new ArrayList<>(Collections.nCopies(51, row(FISH, "1", GRAM)));
            assertThat(save(withIngredients(rows))).containsExactly(issue(2, "ingredients", "TOO_MANY"));
            assertThat(save(withIngredients(rows.subList(0, 50)))).isEmpty();
            List<StepInput> steps = Collections.nCopies(31, new StepInput("Nấu", null));
            assertThat(save(withSteps(steps))).containsExactly(issue(4, "steps", "TOO_MANY"));
            assertThat(save(withSteps(steps.subList(0, 30)))).isEmpty();
        }

        @Test
        void ingredientRowShape() {
            assertThat(save(withIngredients(List.of(
                    new IngredientRowInput("g".repeat(61), FISH, null, "1", GRAM, "n".repeat(101), false),
                    new IngredientRowInput(null, null, null, "1", GRAM, null, false),
                    new IngredientRowInput(null, FISH, "Bạc hà", "1", GRAM, null, false),
                    new IngredientRowInput(null, null, "b".repeat(101), "1", GRAM, null, false),
                    new IngredientRowInput(null, OTHERS_PROPOSAL, null, "1", GRAM, null, false),
                    new IngredientRowInput(null, FISH, null, "1", null, null, false),
                    new IngredientRowInput(null, FISH, null, "1", 999L, null, false),
                    new IngredientRowInput(null, FISH, null, "1", OLD_UNIT, null, false),
                    new IngredientRowInput(null, FISH, null, "abc", GRAM, null, false),
                    new IngredientRowInput(null, FISH, null, "1".repeat(21), GRAM, null, false),
                    new IngredientRowInput(null, null, "  ", "1", GRAM, null, false)))))
                    .containsExactly(
                            issue(2, "ingredients[0].groupName", "TOO_LONG"),
                            issue(2, "ingredients[0].note", "TOO_LONG"),
                            issue(2, "ingredients[1].ingredientId", "REQUIRED"),
                            issue(2, "ingredients[2].proposedName", "TOO_MANY"),
                            issue(2, "ingredients[3].proposedName", "TOO_LONG"),
                            issue(2, "ingredients[4].ingredientId", "UNKNOWN_OPTION"),
                            issue(2, "ingredients[5].unitId", "REQUIRED"),
                            issue(2, "ingredients[6].unitId", "UNKNOWN_OPTION"),
                            issue(2, "ingredients[7].unitId", "INACTIVE_OPTION"),
                            issue(2, "ingredients[8].quantityText", "INVALID_QUANTITY"),
                            issue(2, "ingredients[9].quantityText", "TOO_LONG"),
                            issue(2, "ingredients[10].ingredientId", "REQUIRED"));
        }

        @Test
        void proposedNameAloneIsFine() {
            assertThat(save(withIngredients(List.of(
                    new IngredientRowInput("Phần nước dùng", null, "Bạc hà (dọc mùng)", "2", GRAM, "tước vỏ", false)))))
                    .isEmpty();
        }

        @Test
        void emptyQuantityIsAllowedWhileDrafting() {
            assertThat(save(withIngredients(List.of(row(FISH, "", GRAM), row(FISH, null, GRAM))))).isEmpty();
        }

        @Test
        void stepLimits() {
            assertThat(save(withSteps(List.of(
                    new StepInput("c".repeat(1001), null),
                    new StepInput("c".repeat(1000), 9),
                    new StepInput(null, 86401),
                    new StepInput("ok", 10),
                    new StepInput("ok", 86400)))))
                    .containsExactly(issue(4, "steps[0].content", "TOO_LONG"),
                            issue(4, "steps[1].timerSeconds", "OUT_OF_RANGE"),
                            issue(4, "steps[2].timerSeconds", "OUT_OF_RANGE"));
        }

        @Test
        void videoMustBeYoutubeOrTiktok() {
            assertThat(save(withVideo(new VideoInput("https://vimeo.com/1"))))
                    .containsExactly(issue(5, "video.url", "INVALID_VIDEO_URL"));
            assertThat(save(withVideo(new VideoInput("  ")))).isEmpty();
            assertThat(save(withVideo(new VideoInput(null)))).isEmpty();
            assertThat(save(withVideo(null))).isEmpty();
        }

        @Test
        void duplicateIngredientIsNotASaveError() {
            assertThat(save(withIngredients(List.of(row(FISH, "1", GRAM), row(FISH, "2", GRAM))))).isEmpty();
        }
    }

    @Nested
    class SubmitLevel {

        @Test
        void generalRequiredFields() {
            assertThat(validator.submitIssues(empty(), lookups, false)).containsExactly(
                    issue(1, "general.title", "REQUIRED"),
                    issue(1, "cover", "REQUIRED"),
                    issue(1, "general.cuisineId", "REQUIRED"),
                    issue(1, "general.categoryId", "REQUIRED"),
                    issue(1, "general.methodIds", "REQUIRED"),
                    issue(1, "general.difficulty", "REQUIRED"),
                    issue(1, "general.prepTimeMinutes", "REQUIRED"),
                    issue(1, "general.cookTimeMinutes", "REQUIRED"),
                    issue(1, "general.servings", "REQUIRED"),
                    issue(2, "ingredients", "REQUIRED"),
                    issue(4, "steps", "REQUIRED"));
            assertThat(RecipeValidator.blocksSubmit(validator.submitIssues(empty(), lookups, false))).isTrue();
        }

        @Test
        void titleBetweenFiveAndHundredCharacters() {
            assertThat(submit(withGeneral(g -> g.title("Canh")))).containsExactly(issue(1, "general.title", "TOO_SHORT"));
            assertThat(submit(withGeneral(g -> g.title("  Canh  ")))).containsExactly(issue(1, "general.title", "TOO_SHORT"));
            assertThat(submit(withGeneral(g -> g.title("   ")))).containsExactly(issue(1, "general.title", "REQUIRED"));
            assertThat(submit(withGeneral(g -> g.title("Canhs")))).isEmpty();
            assertThat(submit(withGeneral(g -> g.title("x".repeat(101))))).containsExactly(issue(1, "general.title", "TOO_LONG"));
        }

        @Test
        void totalTimeMustBePositive() {
            assertThat(submit(withGeneral(g -> g.prep(0).cook(0))))
                    .containsExactly(issue(1, "general.cookTimeMinutes", "TOTAL_TIME_ZERO"));
            assertThat(submit(withGeneral(g -> g.prep(0).cook(1)))).isEmpty();
        }

        @Test
        void saveErrorsAlsoBlockSubmit() {
            assertThat(submit(withGeneral(g -> g.cuisine(OLD_CUISINE))))
                    .containsExactly(issue(1, "general.cuisineId", "INACTIVE_OPTION"));
        }

        @Test
        void ingredientsNeedAValidQuantityForTheirUnit() {
            assertThat(submit(withIngredients(List.of(row(FISH, "", GRAM), row(SALT, null, TO_TASTE),
                    row(LIME, "1/2", TO_TASTE)))))
                    .containsExactly(issue(2, "ingredients[0].quantityText", "REQUIRED"));
        }

        @Test
        void stepsNeedContent() {
            assertThat(submit(withSteps(List.of(new StepInput("ok", null), new StepInput("  ", 60),
                    new StepInput(null, null)))))
                    .containsExactly(issue(4, "steps[1].content", "REQUIRED"), issue(4, "steps[2].content", "REQUIRED"));
        }

        @Test
        void duplicateIngredientInOneGroupIsAWarning() {
            List<IssueDto> issues = submit(withIngredients(List.of(
                    new IngredientRowInput("A", FISH, null, "1", GRAM, null, false),
                    new IngredientRowInput("B", FISH, null, "1", GRAM, null, false),
                    new IngredientRowInput("A", FISH, null, "2", GRAM, null, false),
                    new IngredientRowInput(null, null, "Bạc hà", "1", GRAM, null, false),
                    new IngredientRowInput(null, null, " bac ha ", "1", GRAM, null, false))));

            assertThat(issues).containsExactly(issue(2, "ingredients[2].ingredientId", "DUPLICATE_INGREDIENT"),
                    issue(2, "ingredients[4].proposedName", "DUPLICATE_INGREDIENT"));
            assertThat(RecipeValidator.blocksSubmit(issues)).isFalse();
        }

        @Test
        void eachIssueNamesTheStepThatFixesIt() {
            RecipeDraftInput doc = new RecipeDraftInput(0, 6, general(), List.of(row(FISH, "1", GRAM)), List.of(999L),
                    List.of(new StepInput("ok", 1)), new VideoInput("https://www.facebook.com/x"));
            assertThat(submit(doc)).extracting(IssueDto::step).containsExactly(3, 4, 5);
        }
    }

    /** Copy of {@link GeneralInput} with one field changed. */
    static final class GeneralBuilder {
        String title;
        String description;
        Long cuisineId;
        Long categoryId;
        List<Long> methodIds;
        List<Long> tagIds;
        Difficulty difficulty;
        Integer prep;
        Integer cook;
        Integer servings;

        GeneralBuilder(GeneralInput g) {
            title = g.title();
            description = g.description();
            cuisineId = g.cuisineId();
            categoryId = g.categoryId();
            methodIds = g.methodIds();
            tagIds = g.tagIds();
            difficulty = g.difficulty();
            prep = g.prepTimeMinutes();
            cook = g.cookTimeMinutes();
            servings = g.servings();
        }

        GeneralBuilder title(String v) {
            title = v;
            return this;
        }

        GeneralBuilder description(String v) {
            description = v;
            return this;
        }

        GeneralBuilder cuisine(Long v) {
            cuisineId = v;
            return this;
        }

        GeneralBuilder category(Long v) {
            categoryId = v;
            return this;
        }

        GeneralBuilder methods(List<Long> v) {
            methodIds = v;
            return this;
        }

        GeneralBuilder tags(List<Long> v) {
            tagIds = v;
            return this;
        }

        GeneralBuilder prep(Integer v) {
            prep = v;
            return this;
        }

        GeneralBuilder cook(Integer v) {
            cook = v;
            return this;
        }

        GeneralBuilder servings(Integer v) {
            servings = v;
            return this;
        }

        GeneralInput build() {
            return new GeneralInput(title, description, cuisineId, categoryId, methodIds, tagIds, difficulty, prep,
                    cook, servings);
        }
    }
}
