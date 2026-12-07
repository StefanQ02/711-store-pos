package com.team2.pos.data.model;

/** One row of the "Sales by category" report. Not a table (result of a GROUP BY query). */
public class CategorySales {
    public String categoryName;
    public double revenue; // SUM(transaction_items.lineTotal) of products in that category

    public CategorySales() {}

    public CategorySales(String categoryName, double revenue) {
        this.categoryName = categoryName;
        this.revenue = revenue;
    }
}
