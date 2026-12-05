package com.wikicook.recipe.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Reads the quantity a user typed (research R5): {@code "2"}, {@code "0.5"}, {@code "0,5"}, {@code "1/2"},
 * {@code "1 1/2"}. The value is rounded to {@code recipe_ingredients.quantity NUMERIC(10, 3)} and must be &gt; 0.
 */
@Component
public class QuantityParser {

    /** Largest value that fits NUMERIC(10, 3). */
    private static final BigDecimal MAX = new BigDecimal("9999999.999");
    private static final Pattern DECIMAL = Pattern.compile("(\\d{1,10})(?:[.,](\\d{1,10}))?");
    private static final Pattern FRACTION = Pattern.compile("(?:(\\d{1,7})\\s+)?(\\d{1,7})/(\\d{1,7})");

    public enum Kind {
        /** Nothing typed: allowed only for units with {@code requires_quantity = false}. */
        EMPTY,
        NUMBER,
        INVALID
    }

    /** {@code value} is set only for {@link Kind#NUMBER}. */
    public record Result(Kind kind, BigDecimal value) {

        static final Result EMPTY = new Result(Kind.EMPTY, null);
        static final Result INVALID = new Result(Kind.INVALID, null);

        public boolean isValidFor(boolean unitRequiresQuantity) {
            return kind == Kind.NUMBER || (kind == Kind.EMPTY && !unitRequiresQuantity);
        }
    }

    public Result parse(String text) {
        if (text == null || text.isBlank()) {
            return Result.EMPTY;
        }
        String value = text.strip();
        Matcher decimal = DECIMAL.matcher(value);
        if (decimal.matches()) {
            String fraction = decimal.group(2);
            return number(new BigDecimal(decimal.group(1) + (fraction == null ? "" : "." + fraction)));
        }
        Matcher fraction = FRACTION.matcher(value);
        if (fraction.matches()) {
            BigDecimal denominator = new BigDecimal(fraction.group(3));
            if (denominator.signum() == 0) {
                return Result.INVALID;
            }
            BigDecimal whole = fraction.group(1) == null ? BigDecimal.ZERO : new BigDecimal(fraction.group(1));
            BigDecimal part = new BigDecimal(fraction.group(2)).divide(denominator, 6, RoundingMode.HALF_UP);
            return number(whole.add(part));
        }
        return Result.INVALID;
    }

    private static Result number(BigDecimal raw) {
        BigDecimal rounded = raw.setScale(3, RoundingMode.HALF_UP);
        if (rounded.signum() <= 0 || rounded.compareTo(MAX) > 0) {
            return Result.INVALID;
        }
        return new Result(Kind.NUMBER, rounded);
    }
}
