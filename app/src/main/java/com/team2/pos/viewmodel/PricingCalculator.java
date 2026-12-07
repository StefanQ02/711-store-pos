package com.team2.pos.viewmodel;

import java.util.List;

/**
 * All price math in one place (proposal 6.3). Change the rules here only.
 * ASSUMPTION to confirm with your instructor: VAT (12%) is ADDED on top of the shelf price.
 * (In the Philippines shelf prices usually already include VAT. If so, change calculate().)
 */
public final class PricingCalculator {

    public static final double VAT_RATE = 0.12;
    public static final double SENIOR_PWD_DISCOUNT_RATE = 0.20;

    private PricingCalculator() {}

    public static CartTotals calculate(List<CartItem> items, double discountRate) {
        double subtotal = 0;
        for (CartItem item : items) {
            subtotal += item.getLineTotal();
        }
        subtotal = round(subtotal);
        double vat = round(subtotal * VAT_RATE);
        double discount = round(subtotal * discountRate);
        double total = round(subtotal + vat - discount);
        return new CartTotals(subtotal, vat, discount, total);
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
