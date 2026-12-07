package com.team2.pos.viewmodel;

import java.util.List;

/** A sale the cashier put on hold ("Hold" button) to serve another customer first. Memory only, never saved. */
public class HeldSale {
    public final List<CartItem> items;
    public final double discountRate;
    public final long heldAt;

    public HeldSale(List<CartItem> items, double discountRate, long heldAt) {
        this.items = items;
        this.discountRate = discountRate;
        this.heldAt = heldAt;
    }

    public int itemCount() {
        int n = 0;
        for (CartItem i : items) n += i.quantity;
        return n;
    }

    public double total() {
        return PricingCalculator.calculate(items, discountRate).total;
    }
}
