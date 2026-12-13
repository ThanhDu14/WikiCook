package com.wikicook.nutrition.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** T007: research R5, FR-005, FR-008. */
class FingerprintTest {

    private static IngredientLine line(long ingredient, String quantity, long unit, boolean optional, int position) {
        return new IngredientLine(ingredient, quantity == null ? null : new BigDecimal(quantity), unit, optional,
                position);
    }

    private static final List<IngredientLine> BASE = List.of(
            line(10, "400", 1, false, 1),
            line(11, "1.5", 2, false, 2),
            line(12, null, 3, true, 3));

    private static String base() {
        return Fingerprint.of(4, BASE);
    }

    @Test
    void isSixtyFourHexCharacters() {
        assertThat(base()).hasSize(64).matches("[0-9a-f]{64}");
    }

    @Test
    void sameInputSameHash() {
        assertThat(Fingerprint.of(4, List.copyOf(BASE))).isEqualTo(base());
    }

    @Test
    void trailingZerosDoNotMatter() {
        List<IngredientLine> padded = List.of(line(10, "400.000", 1, false, 1), line(11, "1.500", 2, false, 2),
                line(12, null, 3, true, 3));
        assertThat(Fingerprint.of(4, padded)).isEqualTo(base());
    }

    @Test
    void inputOrderOfTheListDoesNotMatterOnlyPosition() {
        assertThat(Fingerprint.of(4, List.of(BASE.get(2), BASE.get(0), BASE.get(1)))).isEqualTo(base());
    }

    @Test
    void everyCountedFieldChangesTheHash() {
        assertThat(Fingerprint.of(4, List.of(line(10, "401", 1, false, 1), BASE.get(1), BASE.get(2))))
                .as("quantity").isNotEqualTo(base());
        assertThat(Fingerprint.of(4, List.of(line(10, "400", 9, false, 1), BASE.get(1), BASE.get(2))))
                .as("unit_id").isNotEqualTo(base());
        assertThat(Fingerprint.of(4, List.of(line(99, "400", 1, false, 1), BASE.get(1), BASE.get(2))))
                .as("ingredient_id").isNotEqualTo(base());
        assertThat(Fingerprint.of(4, List.of(line(10, "400", 1, true, 1), BASE.get(1), BASE.get(2))))
                .as("is_optional").isNotEqualTo(base());
        assertThat(Fingerprint.of(5, BASE)).as("servings").isNotEqualTo(base());
    }

    @Test
    void swappingPositionsChangesTheHash() {
        List<IngredientLine> swapped = List.of(line(10, "400", 1, false, 2), line(11, "1.5", 2, false, 1),
                line(12, null, 3, true, 3));
        assertThat(Fingerprint.of(4, swapped)).isNotEqualTo(base());
    }

    @Test
    void nullQuantityIsEncodedAndDiffersFromAValue() {
        List<IngredientLine> withValue = List.of(BASE.get(0), BASE.get(1), line(12, "1", 3, true, 3));
        assertThat(Fingerprint.of(4, withValue)).isNotEqualTo(base());
        assertThat(Fingerprint.canonical(4, BASE)).contains("12|-|3|true");
    }

    @Test
    void nullServingsIsAllowed() {
        assertThat(Fingerprint.of(null, BASE)).hasSize(64).isNotEqualTo(base());
    }
}
