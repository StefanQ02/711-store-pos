package com.team2.pos.data.model;

/** Table: transactions (the header of one sale). Its lines are TransactionItem. */
public class SaleTransaction {
    public long transactionId; // set by the backend when saved
    public long userId;        // the cashier
    public long dateTime;      // epoch millis, set by the backend when saved
    public double subtotal;
    public double vat;
    public double discount;
    public double total;
    public String paymentType; // see PaymentType
    public double amountPaid;
    public double changeDue;
}
