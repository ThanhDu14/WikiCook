package com.wikicook.nutrition.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;

/**
 * {@code recipe_nutrition.input_fingerprint}: SHA-256 (64 hex characters) of the servings and, in position order, each
 * {@code ingredient_id|quantity|unit_id|is_optional} (research R5). Same fingerprint means same estimate, so it is
 * neither asked for again nor overwritten by a result that started from another one.
 */
public final class Fingerprint {

    private Fingerprint() {
    }

    public static String of(Integer servings, List<IngredientLine> lines) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(canonical(servings, lines).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is part of every JDK", e);
        }
    }

    /** The hashed text; {@code 1.500} and {@code 1.5} write the same, a missing quantity writes {@code -}. */
    static String canonical(Integer servings, List<IngredientLine> lines) {
        StringBuilder text = new StringBuilder(servings == null ? "-" : servings.toString());
        lines.stream().sorted(Comparator.comparingInt(IngredientLine::position)).forEach(line -> text.append('\n')
                .append(line.ingredientId()).append('|')
                .append(quantity(line.quantity())).append('|')
                .append(line.unitId()).append('|')
                .append(line.optional()));
        return text.toString();
    }

    private static String quantity(BigDecimal value) {
        return value == null ? "-" : value.stripTrailingZeros().toPlainString();
    }
}
