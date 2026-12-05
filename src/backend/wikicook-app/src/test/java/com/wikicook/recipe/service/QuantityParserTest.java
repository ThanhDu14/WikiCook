package com.wikicook.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.recipe.service.QuantityParser.Kind;
import com.wikicook.recipe.service.QuantityParser.Result;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** The text a user types as a quantity (research R5, edge "Quantity"). */
class QuantityParserTest {

    private final QuantityParser parser = new QuantityParser();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "1/2    | 0.5",
            "0,5    | 0.5",
            "0.5    | 0.5",
            "1 1/2  | 1.5",
            "2      | 2",
            " 3 ,25 | ",
            "  250  | 250",
            "1/3    | 0.333",
            "2/3    | 0.667",
            "1,5    | 1.5"})
    void parsesNumbers(String text, String expected) {
        Result result = parser.parse(text);
        if (expected == null) {
            assertThat(result.kind()).isEqualTo(Kind.INVALID);
            return;
        }
        assertThat(result.kind()).isEqualTo(Kind.NUMBER);
        assertThat(result.value()).isEqualByComparingTo(new BigDecimal(expected));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "abc", "1/0", "0/2", "1/2/3", "1..5", "1,5,5", "1 1", "1 1/0", ".5x", "1e3",
            "10000000", "0,0001", "½"})
    void refusesInvalidText(String text) {
        Result result = parser.parse(text);
        assertThat(result.kind()).isEqualTo(Kind.INVALID);
        assertThat(result.value()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void emptyIsNull(String text) {
        Result result = parser.parse(text);
        assertThat(result.kind()).isEqualTo(Kind.EMPTY);
        assertThat(result.value()).isNull();
    }

    @Test
    void emptyIsValidOnlyForUnitsWithoutQuantity() {
        assertThat(parser.parse("").isValidFor(false)).isTrue();
        assertThat(parser.parse("").isValidFor(true)).isFalse();
        assertThat(parser.parse("1/2").isValidFor(true)).isTrue();
        assertThat(parser.parse("1/2").isValidFor(false)).isTrue();
        assertThat(parser.parse("abc").isValidFor(false)).isFalse();
    }

    @Test
    void valueFitsNumericTenThree() {
        assertThat(parser.parse("9999999.999").value()).isEqualByComparingTo("9999999.999");
        assertThat(parser.parse("0.001").value()).isEqualByComparingTo("0.001");
        assertThat(parser.parse("1.2345").value()).isEqualByComparingTo("1.235");
    }
}
