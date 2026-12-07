package com.team2.pos.data.repository;

import com.team2.pos.data.model.CashierSales;
import com.team2.pos.data.model.CategorySales;
import com.team2.pos.data.model.ProductSales;
import com.team2.pos.data.model.SalesSummary;

import java.util.List;

/**
 * Proposal 6.6 - Reports and Dashboard.
 * USED BY: ui/reports/ReportsFragment (through viewmodel/ReportViewModel).
 *
 * All methods take a time range: fromMillis <= transactions.dateTime < toMillis.
 * The UI decides the range (today / this week / this month), the backend only filters and sums.
 * Every method answers with an empty list / zero totals when there are no sales (never onError for "no data").
 */
public interface ReportRepository {

    /** Totals + cash vs e-wallet split for the period. See SalesSummary for what each field means. */
    void getSalesSummary(long fromMillis, long toMillis, Callback<SalesSummary> callback);

    /** Top products by quantity sold, highest first, at most `limit` rows. (JOIN transaction_items + products) */
    void getBestSellers(long fromMillis, long toMillis, int limit, Callback<List<ProductSales>> callback);

    /** Revenue per category, highest first. (JOIN transaction_items + products + categories) */
    void getSalesByCategory(long fromMillis, long toMillis, Callback<List<CategorySales>> callback);

    /** Sales per cashier, highest total first. (JOIN transactions + users) */
    void getSalesByCashier(long fromMillis, long toMillis, Callback<List<CashierSales>> callback);
}
