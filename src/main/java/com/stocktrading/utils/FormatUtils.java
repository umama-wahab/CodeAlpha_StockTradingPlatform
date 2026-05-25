package com.stocktrading.utils;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Formatting utilities for currency, percentages, and large numbers.
 */
public class FormatUtils {

    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(Locale.US);
    private static final NumberFormat NUMBER   = NumberFormat.getNumberInstance(Locale.US);

    private FormatUtils() {}

    public static String formatCurrency(double amount) {
        return CURRENCY.format(amount);
    }

    public static String formatPrice(double price) {
        return String.format("$%.2f", price);
    }

    public static String formatPercent(double pct) {
        return String.format("%+.2f%%", pct);
    }

    public static String formatVolume(long vol) {
        if (vol >= 1_000_000L) return String.format("%.1fM", vol / 1_000_000.0);
        if (vol >= 1_000L)     return String.format("%.1fK", vol / 1_000.0);
        return String.valueOf(vol);
    }

    public static String formatMarketCap(double cap) {
        if (cap >= 1e12) return String.format("$%.2fT", cap / 1e12);
        if (cap >= 1e9)  return String.format("$%.2fB", cap / 1e9);
        if (cap >= 1e6)  return String.format("$%.2fM", cap / 1e6);
        return CURRENCY.format(cap);
    }

    public static String formatProfitLoss(double pl) {
        return pl >= 0
                ? String.format("+$%.2f", pl)
                : String.format("-$%.2f", Math.abs(pl));
    }
}
