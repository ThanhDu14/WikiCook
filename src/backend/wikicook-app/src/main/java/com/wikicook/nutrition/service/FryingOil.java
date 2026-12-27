package com.wikicook.nutrition.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Deep-frying oil stays mostly in the pan. A recipe that fries something and lists at least {@link #DEEP} ml or g of
 * cooking oil or lard counts only {@link #ABSORBED_PER_SERVING} of it per serving: about a tablespoon, a tenth of a
 * usual portion of fried food (research R7).
 */
final class FryingOil {

    private static final BigDecimal DEEP = BigDecimal.valueOf(100);
    private static final BigDecimal ABSORBED_PER_SERVING = BigDecimal.valueOf(15);
    private static final Pattern OIL = Pattern.compile(
            "^(dầu (ăn|thực vật|chiên)|mỡ (heo|lợn|nước)|shortening)\\b|^dầu$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern FRIES = Pattern.compile("\\b(chiên|rán|ngập dầu)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS);
    /** Size of a unit in ml or g; spoons never reach a frying quantity and stay as they are. */
    private static final Map<String, Integer> UNIT_SIZE = Map.of("ml", 1, "g", 1, "gam", 1, "l", 1000, "lít", 1000,
            "kg", 1000, "chén", 200);

    private FryingOil() {
    }

    static boolean fries(String steps) {
        return FRIES.matcher(steps).find();
    }

    /** The part of {@code quantity} that is eaten, in the same unit. */
    static BigDecimal eaten(String name, BigDecimal quantity, String unit, int servings) {
        Integer size = UNIT_SIZE.get(unit.strip().toLowerCase(java.util.Locale.ROOT));
        if (size == null || !OIL.matcher(name.strip()).find()) {
            return quantity;
        }
        BigDecimal unitSize = BigDecimal.valueOf(size);
        if (quantity.multiply(unitSize).compareTo(DEEP) < 0) {
            return quantity;
        }
        return quantity.min(ABSORBED_PER_SERVING.multiply(BigDecimal.valueOf(servings)).divide(unitSize));
    }
}
