package com.team2.pos.viewmodel;

import com.team2.pos.data.model.SaleTransaction;

import java.util.List;

/** Everything needed to show/print a receipt after a sale. */
public class ReceiptData {
    public final SaleTransaction transaction;
    public final List<CartItem> items;
    public final String cashierName;

    public ReceiptData(SaleTransaction transaction, List<CartItem> items, String cashierName) {
        this.transaction = transaction;
        this.items = items;
        this.cashierName = cashierName;
    }
}
