package com.team2.pos.ui.common;

import com.team2.pos.data.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Search + category filtering done in memory (fast, works offline). Used by Checkout and Products. */
public final class ProductFilter {
    private ProductFilter() {}

    /**
     * @param categoryId 0 = all categories
     * @param query      matches part of the name or part of the barcode, ignoring case
     */
    public static List<Product> apply(List<Product> all, String query, long categoryId) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        List<Product> result = new ArrayList<>();
        for (Product p : all) {
            if (categoryId != 0 && p.categoryId != categoryId) continue;
            if (!q.isEmpty() && !p.name.toLowerCase(Locale.US).contains(q) && !p.barcode.contains(q)) continue;
            result.add(p);
        }
        return result;
    }
}
