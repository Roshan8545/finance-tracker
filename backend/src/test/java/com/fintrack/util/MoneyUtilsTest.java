package com.fintrack.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MoneyUtils Unit Tests")
class MoneyUtilsTest {

    @Test
    @DisplayName("Should round monetary amount to 4 decimal places for storage")
    void testRoundForStorage() {
        BigDecimal input = new BigDecimal("123.456789");
        BigDecimal result = MoneyUtils.roundForStorage(input);

        assertEquals(new BigDecimal("123.4568"), result);
        assertEquals(4, result.scale());
    }

    @Test
    @DisplayName("Should round monetary amount to 2 decimal places for display")
    void testRoundForDisplay() {
        BigDecimal input = new BigDecimal("123.456");
        BigDecimal result = MoneyUtils.roundForDisplay(input);

        assertEquals(new BigDecimal("123.46"), result);
        assertEquals(2, result.scale());
    }

    @Test
    @DisplayName("Should compute accurate percentage without floating point errors")
    void testCalculatePercentage() {
        BigDecimal part = new BigDecimal("25.00");
        BigDecimal total = new BigDecimal("100.00");

        BigDecimal percentage = MoneyUtils.calculatePercentage(part, total);
        assertEquals(new BigDecimal("25.00"), percentage);

        // Test division with repeating decimals (1 / 3 * 100 = 33.33)
        BigDecimal oneThird = MoneyUtils.calculatePercentage(new BigDecimal("1.00"), new BigDecimal("3.00"));
        assertEquals(new BigDecimal("33.33"), oneThird);
    }

    @Test
    @DisplayName("Should handle zero or null in calculatePercentage safely")
    void testCalculatePercentageZeroOrNull() {
        assertEquals(new BigDecimal("0.00"), MoneyUtils.calculatePercentage(null, new BigDecimal("100")));
        assertEquals(new BigDecimal("0.00"), MoneyUtils.calculatePercentage(new BigDecimal("50"), null));
        assertEquals(new BigDecimal("0.00"), MoneyUtils.calculatePercentage(new BigDecimal("50"), BigDecimal.ZERO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"USD", "INR", "EUR", "GBP", "JPY"})
    @DisplayName("Should accept valid ISO-4217 currency codes")
    void testValidCurrencyCodes(String code) {
        assertTrue(MoneyUtils.isValidCurrencyCode(code));
    }

    @ParameterizedTest
    @ValueSource(strings = {"INVALID", "US", "123", "", "XYZ9"})
    @DisplayName("Should reject invalid currency codes")
    void testInvalidCurrencyCodes(String code) {
        assertFalse(MoneyUtils.isValidCurrencyCode(code));
    }
}
