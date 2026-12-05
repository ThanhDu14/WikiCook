package com.wikicook.recipe.service;

import com.wikicook.recipe.domain.WizardStep;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.dto.RecipeDraftInput;
import com.wikicook.recipe.dto.RecipeDraftInput.GeneralInput;
import com.wikicook.recipe.dto.RecipeDraftInput.IngredientRowInput;
import com.wikicook.recipe.dto.RecipeDraftInput.StepInput;
import com.wikicook.recipe.service.QuantityParser.Kind;
import com.wikicook.recipe.service.RecipeLookups.TagInfo;
import com.wikicook.recipe.service.RecipeLookups.TagKind;
import com.wikicook.recipe.service.RecipeLookups.UnitInfo;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * The one validator of the wizard document (research R5). <b>Save level</b> checks only shape and limits, so an
 * unfinished draft can always be saved (FR-015). <b>Submit level</b> adds everything "Gửi duyệt" needs and mirrors
 * {@code chk_recipes_complete}; it also feeds {@code issues} of the draft response (FR-012). Every issue names the
 * wizard step that fixes it. {@code DUPLICATE_INGREDIENT} is a warning and never blocks submit.
 */
@Component
public class RecipeValidator {

    public static final int TITLE_MIN = 5;
    public static final int TITLE_MAX = 100;
    public static final int DESCRIPTION_MAX = 500;
    public static final int MINUTES_MAX = 1440;
    public static final int SERVINGS_MAX = 50;
    public static final int TAGS_MAX = 10;
    public static final int INGREDIENTS_MAX = 50;
    public static final int GROUP_MAX = 60;
    public static final int PROPOSED_NAME_MAX = 100;
    public static final int QUANTITY_TEXT_MAX = 20;
    public static final int NOTE_MAX = 100;
    public static final int STEPS_MAX = 30;
    public static final int STEP_CONTENT_MAX = 1000;
    public static final int TIMER_MIN = 10;
    public static final int TIMER_MAX = 86_400;

    public static final String REQUIRED = "REQUIRED";
    public static final String TOO_SHORT = "TOO_SHORT";
    public static final String TOO_LONG = "TOO_LONG";
    public static final String OUT_OF_RANGE = "OUT_OF_RANGE";
    public static final String INVALID_QUANTITY = "INVALID_QUANTITY";
    public static final String UNKNOWN_OPTION = "UNKNOWN_OPTION";
    public static final String INACTIVE_OPTION = "INACTIVE_OPTION";
    public static final String INVALID_VIDEO_URL = "INVALID_VIDEO_URL";
    public static final String TOO_MANY = "TOO_MANY";
    public static final String TOTAL_TIME_ZERO = "TOTAL_TIME_ZERO";
    public static final String DUPLICATE_INGREDIENT = "DUPLICATE_INGREDIENT";

    private final QuantityParser quantities;
    private final VideoLinkParser videos;

    public RecipeValidator(QuantityParser quantities, VideoLinkParser videos) {
        this.quantities = quantities;
        this.videos = videos;
    }

    /** Problems that refuse a save (400 {@code VALIDATION_ERROR}). Missing fields are not problems here. */
    public List<IssueDto> saveErrors(RecipeDraftInput doc, RecipeLookups lookups) {
        return new Run(doc, lookups, false, true).issues;
    }

    /** Everything that still blocks "Gửi duyệt", plus warnings; empty = ready. */
    public List<IssueDto> submitIssues(RecipeDraftInput doc, RecipeLookups lookups, boolean hasCover) {
        return new Run(doc, lookups, true, hasCover).issues;
    }

    /** {@code true} when at least one issue is not a warning. */
    public static boolean blocksSubmit(List<IssueDto> issues) {
        return issues.stream().anyMatch(issue -> !DUPLICATE_INGREDIENT.equals(issue.code()));
    }

    /** One validation pass; {@code submit} switches the required-field checks on. */
    private final class Run {

        private final RecipeLookups lookups;
        private final boolean submit;
        private final List<IssueDto> issues = new ArrayList<>();

        Run(RecipeDraftInput doc, RecipeLookups lookups, boolean submit, boolean hasCover) {
            this.lookups = lookups;
            this.submit = submit;
            general(doc.general(), hasCover);
            ingredients(doc.ingredients());
            equipment(doc.equipmentIds());
            steps(doc.steps());
            video(doc.videoUrl());
        }

        private void general(GeneralInput g, boolean hasCover) {
            WizardStep step = WizardStep.GENERAL;
            String title = g.title() == null ? "" : g.title().strip();
            if (title.isEmpty()) {
                required(step, "general.title");
            } else if (g.title().length() > TITLE_MAX) {
                add(step, "general.title", TOO_LONG);
            } else if (submit && title.length() < TITLE_MIN) {
                add(step, "general.title", TOO_SHORT);
            }
            if (!hasCover) {
                required(step, "cover");
            }
            if (g.description() != null && g.description().length() > DESCRIPTION_MAX) {
                add(step, "general.description", TOO_LONG);
            }
            if (g.cuisineId() == null) {
                required(step, "general.cuisineId");
            } else {
                option(step, "general.cuisineId", lookups.cuisineActive(g.cuisineId()));
            }
            if (g.categoryId() == null) {
                required(step, "general.categoryId");
            } else {
                option(step, "general.categoryId", lookups.categoryActive(g.categoryId()));
            }
            if (g.methodIds().isEmpty()) {
                required(step, "general.methodIds");
            }
            tags(step, "general.methodIds", g.methodIds(), TagKind.METHOD);
            if (g.tagIds().size() > TAGS_MAX) {
                add(step, "general.tagIds", TOO_MANY);
            } else {
                tags(step, "general.tagIds", g.tagIds(), TagKind.TAG);
            }
            if (g.difficulty() == null) {
                required(step, "general.difficulty");
            }
            boolean prepOk = range(step, "general.prepTimeMinutes", g.prepTimeMinutes(), 0, MINUTES_MAX);
            boolean cookOk = range(step, "general.cookTimeMinutes", g.cookTimeMinutes(), 0, MINUTES_MAX);
            if (submit && prepOk && cookOk && g.prepTimeMinutes() + g.cookTimeMinutes() == 0) {
                add(step, "general.cookTimeMinutes", TOTAL_TIME_ZERO);
            }
            range(step, "general.servings", g.servings(), 1, SERVINGS_MAX);
        }

        private void ingredients(List<IngredientRowInput> rows) {
            WizardStep step = WizardStep.INGREDIENTS;
            if (rows.isEmpty()) {
                required(step, "ingredients");
                return;
            }
            if (rows.size() > INGREDIENTS_MAX) {
                add(step, "ingredients", TOO_MANY);
                return;
            }
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < rows.size(); i++) {
                ingredientRow(step, "ingredients[" + i + "].", rows.get(i), seen);
            }
        }

        private void ingredientRow(WizardStep step, String path, IngredientRowInput row, Set<String> seen) {
            if (row.groupName() != null && row.groupName().length() > GROUP_MAX) {
                add(step, path + "groupName", TOO_LONG);
            }
            boolean hasName = row.proposedName() != null && !row.proposedName().isBlank();
            String duplicateKey = null;
            String duplicateField = null;
            if (row.ingredientId() == null && !hasName) {
                add(step, path + "ingredientId", REQUIRED);
            } else if (row.ingredientId() != null && hasName) {
                add(step, path + "proposedName", TOO_MANY);
            } else if (hasName) {
                if (row.proposedName().length() > PROPOSED_NAME_MAX) {
                    add(step, path + "proposedName", TOO_LONG);
                }
                duplicateKey = "name:" + normalize(row.proposedName());
                duplicateField = path + "proposedName";
            } else if (!lookups.ingredientUsable(row.ingredientId())) {
                add(step, path + "ingredientId", UNKNOWN_OPTION);
            } else {
                duplicateKey = "id:" + row.ingredientId();
                duplicateField = path + "ingredientId";
            }
            UnitInfo unit = null;
            if (row.unitId() == null) {
                add(step, path + "unitId", REQUIRED);
            } else {
                unit = lookups.unit(row.unitId());
                option(step, path + "unitId", unit == null ? null : unit.active());
            }
            quantity(step, path + "quantityText", row.quantityText(), unit);
            if (row.note() != null && row.note().length() > NOTE_MAX) {
                add(step, path + "note", TOO_LONG);
            }
            if (submit && duplicateKey != null) {
                String group = row.groupName() == null ? "" : row.groupName().strip();
                if (!seen.add(group + "\u0000" + duplicateKey)) {
                    add(step, duplicateField, DUPLICATE_INGREDIENT);
                }
            }
        }

        private void quantity(WizardStep step, String field, String text, UnitInfo unit) {
            if (text != null && text.length() > QUANTITY_TEXT_MAX) {
                add(step, field, TOO_LONG);
                return;
            }
            Kind kind = quantities.parse(text).kind();
            if (kind == Kind.INVALID) {
                add(step, field, INVALID_QUANTITY);
            } else if (submit && kind == Kind.EMPTY && unit != null && unit.requiresQuantity()) {
                add(step, field, REQUIRED);
            }
        }

        private void equipment(List<Long> ids) {
            tags(WizardStep.EQUIPMENT, "equipmentIds", ids, TagKind.EQUIPMENT);
        }

        private void steps(List<StepInput> steps) {
            WizardStep step = WizardStep.STEPS;
            if (steps.isEmpty()) {
                required(step, "steps");
                return;
            }
            if (steps.size() > STEPS_MAX) {
                add(step, "steps", TOO_MANY);
                return;
            }
            for (int i = 0; i < steps.size(); i++) {
                StepInput s = steps.get(i);
                String path = "steps[" + i + "].";
                if (s.content() == null || s.content().isBlank()) {
                    required(step, path + "content");
                } else if (s.content().length() > STEP_CONTENT_MAX) {
                    add(step, path + "content", TOO_LONG);
                }
                if (s.timerSeconds() != null && (s.timerSeconds() < TIMER_MIN || s.timerSeconds() > TIMER_MAX)) {
                    add(step, path + "timerSeconds", OUT_OF_RANGE);
                }
            }
        }

        private void video(String url) {
            if (url != null && !url.isBlank() && videos.parse(url).isEmpty()) {
                add(WizardStep.VIDEO, "video.url", INVALID_VIDEO_URL);
            }
        }

        private void tags(WizardStep step, String path, List<Long> ids, TagKind kind) {
            for (int i = 0; i < ids.size(); i++) {
                TagInfo tag = lookups.tag(ids.get(i));
                option(step, path + "[" + i + "]", tag == null || tag.kind() != kind ? null : tag.active());
            }
        }

        /** {@code active == null}: unknown id (or wrong kind). */
        private void option(WizardStep step, String field, Boolean active) {
            if (active == null) {
                add(step, field, UNKNOWN_OPTION);
            } else if (!active) {
                add(step, field, INACTIVE_OPTION);
            }
        }

        /** Required (submit only) and range; {@code true} when present and inside the range. */
        private boolean range(WizardStep step, String field, Integer value, int min, int max) {
            if (value == null) {
                required(step, field);
                return false;
            }
            if (value < min || value > max) {
                add(step, field, OUT_OF_RANGE);
                return false;
            }
            return true;
        }

        private void required(WizardStep step, String field) {
            if (submit) {
                add(step, field, REQUIRED);
            }
        }

        private void add(WizardStep step, String field, String code) {
            issues.add(new IssueDto(step.number(), field, code));
        }
    }

    /** Accent- and case-free form of a typed name, for the duplicate warning. */
    static String normalize(String name) {
        String lower = name.strip().toLowerCase(Locale.ROOT).replace('đ', 'd');
        return Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}", "").replaceAll("\\s+", " ");
    }
}
