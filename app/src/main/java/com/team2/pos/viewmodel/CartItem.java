package com.team2.pos.viewmodel;

import com.team2.pos.data.model.Product;

/** One line in the cart. Lives only in memory until the sale is paid. */
public class CartItem {
    public final Product product;
    public int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public double getLineTotal() {
        return product.price * quantity;
    }
}
