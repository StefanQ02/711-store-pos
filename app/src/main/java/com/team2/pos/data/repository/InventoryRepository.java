package com.team2.pos.data.repository;

import androidx.lifecycle.LiveData;

import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.StockMovement;

import java.util.List;

/**
 * Proposal 6.5 - Inventory Management.
 * USED BY: ui/inventory/InventoryFragment (through viewmodel/InventoryViewModel).
 * (Stock going DOWN because of a sale is done inside SalesRepository.completeSale, not here.)
 */
public interface InventoryRepository {

    /** Products where stockQty <= lowStockLevel (this includes out of stock). Lowest stock first. Live updates. */
    LiveData<List<Product>> getLowStockProducts();

    /**
     * Restock. Add `quantity` (always > 0) to stockQty AND insert a stock_movements row: type IN, reason "Restock".
     * Both in one database transaction. Returns the updated product.
     */
    void addStock(long productId, int quantity, long userId, Callback<Product> callback);

    /**
     * Manual correction. Set stockQty = newQty (>= 0) AND insert a stock_movements row: type ADJUST,
     * quantity = the DIFFERENCE (newQty - oldQty, can be negative), reason = the given text (never empty).
     * Both in one database transaction. Returns the updated product.
     */
    void adjustStock(long productId, int newQty, String reason, long userId, Callback<Product> callback);

    /** History of one product, newest first. */
    LiveData<List<StockMovement>> getMovements(long productId);
}
