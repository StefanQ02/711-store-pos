package com.team2.pos.data.repository;

import androidx.lifecycle.LiveData;

import com.team2.pos.data.model.Category;
import com.team2.pos.data.model.Product;

import java.util.List;

/**
 * Proposal 6.2 - Product and Category Management.
 * USED BY: Checkout (product grid, barcode lookup), Products screen, Product form, Inventory screen.
 */
public interface ProductRepository {

    /**
     * All products, A-Z by name. Must update automatically when stock/price changes
     * (a Room DAO returning LiveData does this for free). The Checkout grid relies on it.
     */
    LiveData<List<Product>> getAllProducts();

    /** All categories, A-Z. Used for the filter chips and the category dropdown. */
    LiveData<List<Category>> getCategories();

    /** Called after a barcode scan. onSuccess(product) or onError("Product not found"). */
    void findByBarcode(String barcode, Callback<Product> callback);

    /**
     * Insert when productId == 0, otherwise update. Returns the saved product (with its new id).
     * onError("Barcode already used by <product name>") if another product has the same barcode.
     */
    void saveProduct(Product product, Callback<Product> callback);

    /**
     * Delete a product. Products that already appear in past sales must NOT break old receipts/reports:
     * either block with onError("This product has sales history and cannot be deleted") or soft-delete.
     */
    void deleteProduct(long productId, Callback<Void> callback);

    /** Insert when categoryId == 0. onError("Category already exists") for a duplicate name (ignore case). */
    void saveCategory(Category category, Callback<Category> callback);
}
