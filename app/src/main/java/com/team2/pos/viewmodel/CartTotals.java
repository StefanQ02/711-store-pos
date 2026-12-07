package com.team2.pos.viewmodel;

public class CartTotals {
    public final double subtotal;
    public final double vat;
    public final double discount;
    public final double total;

    public CartTotals(double subtotal, double vat, double discount, double total) {
        this.subtotal = subtotal;
        this.vat = vat;
        this.discount = discount;
        this.total = total;
    }
}
