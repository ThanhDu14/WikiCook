package com.wikicook.nutrition.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.nutrition.domain.DietLabel;
import com.wikicook.nutrition.domain.FailureReason;
import com.wikicook.nutrition.domain.IngredientKind;
import com.wikicook.nutrition.service.ValidationResult.Accepted;
import com.wikicook.nutrition.service.ValidationResult.Rejected;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Checks an LLM reply before anything is stored (research R8, FR-009 – FR-011). Plain Java on purpose: no Spring, no
 * database, so every rule is a unit test (SC-003). The AI output is untrusted. Rules run in order and the first one that
 * fails gives the reason:
 * <ol>
 * <li>{@code MALFORMED}: not a JSON object, one of the four numbers missing, not a JSON number, or not finite;</li>
 * <li>{@code NEGATIVE}: a value below 0;</li>
 * <li>{@code OUT_OF_RANGE}: per serving above 3,000 kcal or 300 g of a macro;</li>
 * <li>{@code MACRO_MISMATCH}: kcal more than 20% away from {@code 4P + 4C + 9F}, unless both are below 20 kcal;</li>
 * <li>labels: normalised, unknown ones dropped (FR-010), ones that contradict the catalogue dropped (FR-011).</li>
 * </ol>
 * Checks use the unrounded per-serving values; the result is rounded (FR-015).
 */
public class NutritionValidator {

    static final double MAX_KCAL = 3000;
    static final double MAX_MACRO_G = 300;
    static final double MACRO_TOLERANCE = 0.2;
    static final double SMALL_KCAL = 20;

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Pattern FENCE = Pattern.compile("^```(?:json)?\\s*|\\s*```$", Pattern.CASE_INSENSITIVE);
    private static final Pattern SEPARATORS = Pattern.compile("[\\s-]+");

    /**
     * @param rawJson  the reply text: totals of the whole recipe (research R7)
     * @param servings {@code recipes.servings}, at least 1; the caller handles a recipe without servings
     */
    public ValidationResult validate(String rawJson, int servings, CatalogueFacts facts) {
        if (servings < 1) {
            throw new IllegalArgumentException("servings must be at least 1");
        }
        Optional<JsonNode> parsed = parse(rawJson);
        if (parsed.isEmpty()) {
            return new Rejected(FailureReason.MALFORMED);
        }
        JsonNode reply = parsed.get();
        double[] totals = new double[4];
        String[] fields = {"kcal", "protein_g", "carbs_g", "fat_g"};
        for (int i = 0; i < fields.length; i++) {
            JsonNode value = reply.get(fields[i]);
            if (value == null || !value.isNumber() || !Double.isFinite(value.asDouble())) {
                return new Rejected(FailureReason.MALFORMED);
            }
            totals[i] = value.asDouble();
        }
        for (double total : totals) {
            if (total < 0) {
                return new Rejected(FailureReason.NEGATIVE);
            }
        }
        double kcal = totals[0] / servings;
        double protein = totals[1] / servings;
        double carbs = totals[2] / servings;
        double fat = totals[3] / servings;
        if (kcal > MAX_KCAL || protein > MAX_MACRO_G || carbs > MAX_MACRO_G || fat > MAX_MACRO_G) {
            return new Rejected(FailureReason.OUT_OF_RANGE);
        }
        if (!macrosMatch(kcal, protein, carbs, fat)) {
            return new Rejected(FailureReason.MACRO_MISMATCH);
        }
        List<DietLabel> labels = new ArrayList<>();
        List<String> dropped = new ArrayList<>();
        readLabels(reply.get("diet_labels"), facts, labels, dropped);
        return new Accepted((int) Math.round(kcal), (int) Math.round(protein), (int) Math.round(carbs),
                (int) Math.round(fat), labels, dropped);
    }

    private static Optional<JsonNode> parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode node = JSON.readTree(FENCE.matcher(raw.strip()).replaceAll(""));
            return node != null && node.isObject() ? Optional.of(node) : Optional.empty();
        } catch (JsonProcessingException e) {
            return Optional.empty();
        }
    }

    static boolean macrosMatch(double kcal, double protein, double carbs, double fat) {
        double energy = 4 * protein + 4 * carbs + 9 * fat;
        if (kcal < SMALL_KCAL && energy < SMALL_KCAL) {
            return true; // tea, thin broth: a ratio of tiny numbers means nothing
        }
        return Math.abs(kcal - energy) <= MACRO_TOLERANCE * energy + 1e-9;
    }

    private static void readLabels(JsonNode node, CatalogueFacts facts, List<DietLabel> labels, List<String> dropped) {
        if (node == null || !node.isArray()) {
            return;
        }
        Set<DietLabel> seen = new LinkedHashSet<>();
        for (JsonNode item : node) {
            if (!item.isTextual()) {
                continue;
            }
            Optional<DietLabel> label = normalise(item.asText());
            if (label.isEmpty()) {
                dropped.add(item.asText());
            } else if (seen.add(label.get())) {
                if (contradicts(label.get(), facts)) {
                    dropped.add(label.get().name());
                } else {
                    labels.add(label.get());
                }
            }
        }
    }

    /** {@code "Gluten-Free"}, {@code "gluten free"} and {@code "GLUTEN_FREE"} are the same label. */
    static Optional<DietLabel> normalise(String raw) {
        String key = SEPARATORS.matcher(raw.strip().toUpperCase(Locale.ROOT)).replaceAll("_");
        for (DietLabel label : DietLabel.values()) {
            if (label.name().equals(key)) {
                return Optional.of(label);
            }
        }
        return Optional.empty();
    }

    /** The table of research R8; LOW_SODIUM cannot be known while an ingredient has no amount. */
    static boolean contradicts(DietLabel label, CatalogueFacts facts) {
        Set<String> allergens = facts.allergenCodes();
        Set<IngredientKind> kinds = facts.kinds();
        return switch (label) {
            case GLUTEN_FREE -> allergens.contains("GLUTEN");
            case DAIRY_FREE -> allergens.contains("MILK") || kinds.contains(IngredientKind.DAIRY);
            case NUT_FREE -> allergens.contains("PEANUT") || allergens.contains("TREE_NUT");
            case VEGETARIAN -> hasMeatOrSeafood(facts);
            case VEGAN -> hasMeatOrSeafood(facts) || allergens.contains("MILK") || allergens.contains("EGG")
                    || kinds.contains(IngredientKind.EGG) || kinds.contains(IngredientKind.DAIRY)
                    || kinds.contains(IngredientKind.HONEY);
            case LOW_SODIUM -> facts.unmeasured();
        };
    }

    /** Imported ingredients have kind OTHER; for fish sauce or oyster sauce only the allergen link tells. */
    private static boolean hasMeatOrSeafood(CatalogueFacts facts) {
        return facts.kinds().contains(IngredientKind.MEAT) || facts.kinds().contains(IngredientKind.SEAFOOD)
                || facts.allergenCodes().contains("FISH") || facts.allergenCodes().contains("CRUSTACEAN")
                || facts.allergenCodes().contains("MOLLUSC");
    }
}
