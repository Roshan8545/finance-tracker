package com.fintrack.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

/**
 * Utility functions for precise, immutable financial calculations using BigDecimal.
 * Ensures no double/float floating-point errors occur anywhere in the system.
 */
public final class MoneyUtils {

    public static final int STORAGE_SCALE = 4;
    public static final int DISPLAY_SCALE = 2;
    public static final RoundingMode DEFAULT_ROUNDING = RoundingMode.HALF_UP;

    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(STORAGE_SCALE, DEFAULT_ROUNDING);
    public static final BigDecimal ONE_HUNDRED = new BigDecimal("100.00").setScale(STORAGE_SCALE, DEFAULT_ROUNDING);

    private MoneyUtils() {
        // Prevent instantiation
    }

    /**
     * Normalizes a monetary amount to standard storage scale (4 decimal places).
     */
    public static BigDecimal roundForStorage(BigDecimal amount) {
        if (amount == null) {
            return ZERO;
        }
        return amount.setScale(STORAGE_SCALE, DEFAULT_ROUNDING);
    }

    /**
     * Normalizes a monetary amount to standard display scale (2 decimal places).
     */
    public static BigDecimal roundForDisplay(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO.setScale(DISPLAY_SCALE, DEFAULT_ROUNDING);
        }
        return amount.setScale(DISPLAY_SCALE, DEFAULT_ROUNDING);
    }

    /**
     * Computes percentage: (part / total) * 100
     * Returns 0.00 if total is null or zero.
     */
    public static BigDecimal calculatePercentage(BigDecimal part, BigDecimal total) {
        if (part == null || total == null || total.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(DISPLAY_SCALE, DEFAULT_ROUNDING);
        }
        return part.divide(total, STORAGE_SCALE, DEFAULT_ROUNDING)
                .multiply(ONE_HUNDRED)
                .setScale(DISPLAY_SCALE, DEFAULT_ROUNDING);
    }

    /**
     * Validates an ISO 4217 currency code.
     */
    public static boolean isValidCurrencyCode(String code) {
        if (code == null || code.length() != 3) {
            return false;
        }
        try {
            Currency.getInstance(code.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
