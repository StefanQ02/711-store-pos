package com.team2.pos.ui.common;

import java.util.Locale;

/** Formats money the same way on every screen. */
public final class Money {
    private Money() {}

    /** For on-screen text: ₱1,234.50 */
    public static String format(double amount) {
        return String.format(Locale.US, "\u20B1%,.2f", amount); // peso sign
    }

    /** For receipts, PDF and CSV: P1,234.50 (the peso sign is missing in some monospace fonts). */
    public static String formatPlain(double amount) {
        return String.format(Locale.US, "P%,.2f", amount);
    }

    /** For filling a text box: 1234.50 (no symbol, no thousands separator). */
    public static String formatInput(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    /** Reads a text box. Returns 0 when empty or invalid. */
    public static double parse(CharSequence text) {
        try {
            return Double.parseDouble(text.toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
