package com.team2.pos.data.fake;

import com.team2.pos.data.model.CashierSales;
import com.team2.pos.data.model.Category;
import com.team2.pos.data.model.CategorySales;
import com.team2.pos.data.model.PaymentType;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.ProductSales;
import com.team2.pos.data.model.SaleTransaction;
import com.team2.pos.data.model.SalesSummary;
import com.team2.pos.data.model.TransactionItem;
import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.data.repository.ReportRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fake of ReportRepository. The real one does the same with SQL (SUM / GROUP BY / JOIN).
 * Compare each method here with the comment in the interface.
 */
public class FakeReportRepository implements ReportRepository {

    private final FakeStore store = FakeStore.INSTANCE;

    @Override
    public void getSalesSummary(long from, long to, Callback<SalesSummary> callback) {
        SalesSummary s = new SalesSummary();
        for (SaleTransaction t : inRange(from, to)) {
            s.totalSales += t.total;
            s.transactionCount++;
            s.totalVat += t.vat;
            s.totalDiscount += t.discount;
            if (PaymentType.CASH.equals(t.paymentType)) s.cashSales += t.total;
            else s.eWalletSales += t.total;
        }
        callback.onSuccess(s);
    }

    @Override
    public void getBestSellers(long from, long to, int limit, Callback<List<ProductSales>> callback) {
        Map<Long, ProductSales> byProduct = new HashMap<>();
        for (TransactionItem item : itemsInRange(from, to)) {
            Product p = product(item.productId);
            ProductSales row = byProduct.get(item.productId);
            if (row == null) {
                row = new ProductSales(p == null ? "Unknown" : p.name, 0, 0);
                byProduct.put(item.productId, row);
            }
            row.quantitySold += item.quantity;
            row.revenue += item.lineTotal;
        }
        List<ProductSales> rows = new ArrayList<>(byProduct.values());
        rows.sort((a, b) -> Integer.compare(b.quantitySold, a.quantitySold));
        callback.onSuccess(rows.size() > limit ? new ArrayList<>(rows.subList(0, limit)) : rows);
    }

    @Override
    public void getSalesByCategory(long from, long to, Callback<List<CategorySales>> callback) {
        Map<Long, CategorySales> byCategory = new HashMap<>();
        for (TransactionItem item : itemsInRange(from, to)) {
            Product p = product(item.productId);
            long categoryId = p == null ? 0 : p.categoryId;
            CategorySales row = byCategory.get(categoryId);
            if (row == null) {
                row = new CategorySales(categoryName(categoryId), 0);
                byCategory.put(categoryId, row);
            }
            row.revenue += item.lineTotal;
        }
        List<CategorySales> rows = new ArrayList<>(byCategory.values());
        rows.sort((a, b) -> Double.compare(b.revenue, a.revenue));
        callback.onSuccess(rows);
    }

    @Override
    public void getSalesByCashier(long from, long to, Callback<List<CashierSales>> callback) {
        Map<Long, CashierSales> byUser = new HashMap<>();
        for (SaleTransaction t : inRange(from, to)) {
            CashierSales row = byUser.get(t.userId);
            if (row == null) {
                row = new CashierSales(userName(t.userId), 0, 0);
                byUser.put(t.userId, row);
            }
            row.transactionCount++;
            row.total += t.total;
        }
        List<CashierSales> rows = new ArrayList<>(byUser.values());
        rows.sort((a, b) -> Double.compare(b.total, a.total));
        callback.onSuccess(rows);
    }

    // ---------- helpers ----------

    private List<SaleTransaction> inRange(long from, long to) {
        List<SaleTransaction> result = new ArrayList<>();
        List<SaleTransaction> all = store.transactions.getValue();
        if (all != null) {
            for (SaleTransaction t : all) {
                if (t.dateTime >= from && t.dateTime < to) result.add(t);
            }
        }
        return result;
    }

    private List<TransactionItem> itemsInRange(long from, long to) {
        Map<Long, Boolean> ids = new HashMap<>();
        for (SaleTransaction t : inRange(from, to)) ids.put(t.transactionId, true);
        List<TransactionItem> result = new ArrayList<>();
        for (TransactionItem i : store.transactionItems) {
            if (ids.containsKey(i.transactionId)) result.add(i);
        }
        return result;
    }

    private Product product(long id) {
        for (Product p : store.productsCopy()) {
            if (p.productId == id) return p;
        }
        return null;
    }

    private String categoryName(long id) {
        for (Category c : store.categories.getValue()) {
            if (c.categoryId == id) return c.categoryName;
        }
        return "Other";
    }

    private String userName(long id) {
        for (User u : store.users) {
            if (u.userId == id) return u.fullName;
        }
        return "Unknown";
    }
}
