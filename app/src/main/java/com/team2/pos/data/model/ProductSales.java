package com.team2.pos.data.model;

/** One row of the "Best-selling products" report. Not a table (result of a GROUP BY query). */
public class ProductSales {
    public String productName;
    public int quantitySold; // SUM(transaction_items.quantity)
    public double revenue;   // SUM(transaction_items.lineTotal)

    public ProductSales() {}

    public ProductSales(String productName, int quantitySold, double revenue) {
        this.productName = productName;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }
}
