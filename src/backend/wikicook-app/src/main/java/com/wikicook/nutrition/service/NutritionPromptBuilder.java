package com.wikicook.nutrition.service;

import com.wikicook.ai.llm.LlmRequest;
import com.wikicook.nutrition.config.NutritionProperties;
import com.wikicook.nutrition.domain.DietLabel;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Builds the LLM request of one estimate (research R7): the servings and the counted ingredients only, as
 * {@code name | quantity | unit}. To-taste and optional ingredients are not sent (FR-012, FR-013), and the input holds
 * no title, author or id, so nothing personal reaches the provider (FR-004, NFR-004). The LLM returns the totals of the
 * whole recipe; dividing by the servings is left to code.
 */
@Component
public class NutritionPromptBuilder {

    static final double TEMPERATURE = 0.0;
    static final int NAME_LENGTH = 100;
    /** Gemini {@code responseSchema}; the label enum keeps the model inside the six labels (FR-010). */
    static final String RESPONSE_SCHEMA = """
            {"type":"OBJECT","properties":{\
            "kcal":{"type":"NUMBER"},"protein_g":{"type":"NUMBER"},"carbs_g":{"type":"NUMBER"},"fat_g":{"type":"NUMBER"},\
            "diet_labels":{"type":"ARRAY","items":{"type":"STRING","enum":[%s]}}},\
            "required":["kcal","protein_g","carbs_g","fat_g","diet_labels"]}""".formatted(
            Arrays.stream(DietLabel.values()).map(label -> '"' + label.name() + '"').collect(Collectors.joining(",")));

    /**
     * Several recipes; {@code n} is the number of the recipe in the prompt, not its id. The model gives the figures of
     * each ingredient and code adds them up: asked for a total directly, it was off by 20% and more (research R3).
     */
    static final String BATCH_SCHEMA = """
            {"type":"ARRAY","items":{"type":"OBJECT","properties":{\
            "n":{"type":"INTEGER"},\
            "items":{"type":"ARRAY","items":{"type":"OBJECT","properties":{"name":{"type":"STRING"},\
            "grams":{"type":"NUMBER"},"kcal":{"type":"NUMBER"},"protein_g":{"type":"NUMBER"},\
            "carbs_g":{"type":"NUMBER"},"fat_g":{"type":"NUMBER"}},\
            "propertyOrdering":["name","grams","protein_g","carbs_g","fat_g","kcal"],\
            "required":["name","grams","kcal","protein_g","carbs_g","fat_g"]}},\
            "diet_labels":{"type":"ARRAY","items":{"type":"STRING","enum":[%s]}}},\
            "propertyOrdering":["n","items","diet_labels"],"required":["n","items","diet_labels"]}}""".formatted(
            Arrays.stream(DietLabel.values()).map(label -> '"' + label.name() + '"').collect(Collectors.joining(",")));

    private final String systemPrompt;
    private final String batchPrompt;

    public NutritionPromptBuilder(NutritionProperties properties) {
        this.systemPrompt = load("prompts/nutrition." + properties.promptVersion() + ".txt");
        this.batchPrompt = load("prompts/nutrition-batch." + properties.promptVersion() + ".txt");
    }

    public LlmRequest build(EstimationInput input) {
        return new LlmRequest(systemPrompt, recipe(input), RESPONSE_SCHEMA, TEMPERATURE);
    }

    /** Several recipes in one request, numbered from 1 (research R3). */
    public LlmRequest buildBatch(List<EstimationInput> inputs) {
        StringBuilder prompt = new StringBuilder();
        for (int i = 0; i < inputs.size(); i++) {
            prompt.append("### Công thức ").append(i + 1).append('\n').append(recipe(inputs.get(i))).append("\n\n");
        }
        return new LlmRequest(systemPrompt + "\n\n" + batchPrompt, prompt.toString().stripTrailing(), BATCH_SCHEMA,
                TEMPERATURE);
    }

    private static String recipe(EstimationInput input) {
        StringBuilder prompt = new StringBuilder("Số khẩu phần: ").append(input.servings()).append('\n')
                .append("Nguyên liệu (tên | định lượng | đơn vị):\n");
        for (EstimationInput.IncludedIngredient ingredient : input.included()) {
            prompt.append(clean(ingredient.name())).append(" | ")
                    .append(quantity(ingredient.quantity())).append(" | ")
                    .append(clean(ingredient.unit())).append('\n');
        }
        return prompt.toString().stripTrailing();
    }

    /** One line, no column separator, at most {@link #NAME_LENGTH} characters. */
    static String clean(String text) {
        String flat = text.replace('|', '/').replaceAll("\\s+", " ").strip();
        return flat.length() <= NAME_LENGTH ? flat : flat.substring(0, NAME_LENGTH).strip();
    }

    private static String quantity(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static String load(String path) {
        try (InputStream in = NutritionPromptBuilder.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing prompt template " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
