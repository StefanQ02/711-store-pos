package com.team2.pos.data.model;

/** One row of the "Sales per cashier" report. Not a table (result of a GROUP BY query). */
public class CashierSales {
    public String cashierName;
    public int transactionCount;
    public double total; // SUM(transactions.total)

    public CashierSales() {}

    public CashierSales(String cashierName, int transactionCount, double total) {
        this.cashierName = cashierName;
        this.transactionCount = transactionCount;
        this.total = total;
    }
}
