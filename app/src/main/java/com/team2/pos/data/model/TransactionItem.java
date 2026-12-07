package com.team2.pos.data.model;

/** Table: transaction_items (one line of a sale). */
public class TransactionItem {
    public long itemId;
    public long transactionId;
    public long productId;
    public int quantity;
    public double unitPrice;
    public double lineTotal;
}
