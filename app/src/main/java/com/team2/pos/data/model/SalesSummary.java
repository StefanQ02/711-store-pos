package com.team2.pos.data.model;

/**
 * Totals for a period. NOT a table - the backend calculates it from `transactions`.
 * Used by: Reports screen (summary cards + end-of-day cash check).
 */
public class SalesSummary {
    public double totalSales;      // SUM(transactions.total)
    public int transactionCount;   // COUNT(*)
    public double cashSales;       // SUM(total) where paymentType = CASH   (used for the cash drawer check)
    public double eWalletSales;    // SUM(total) where paymentType = E_WALLET
    public double totalVat;        // SUM(vat)
    public double totalDiscount;   // SUM(discount)

    public double averageSale() {
        return transactionCount == 0 ? 0 : totalSales / transactionCount;
    }
}
