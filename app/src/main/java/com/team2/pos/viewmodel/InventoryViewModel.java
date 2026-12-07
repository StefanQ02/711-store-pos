package com.team2.pos.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.StockMovement;
import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.Callback;

import java.util.List;

/** Inventory screen (proposal 6.5): low stock list, restock, manual adjustment, history. */
public class InventoryViewModel extends ViewModel {

    public LiveData<List<Product>> getAllProducts() {
        return ServiceLocator.products().getAllProducts();
    }

    public LiveData<List<Product>> getLowStock() {
        return ServiceLocator.inventory().getLowStockProducts();
    }

    public LiveData<List<StockMovement>> getMovements(long productId) {
        return ServiceLocator.inventory().getMovements(productId);
    }

    public void restock(Product product, int quantity, Callback<Product> callback) {
        ServiceLocator.inventory().addStock(product.productId, quantity, currentUserId(), callback);
    }

    public void adjust(Product product, int newQty, String reason, Callback<Product> callback) {
        ServiceLocator.inventory().adjustStock(product.productId, newQty, reason, currentUserId(), callback);
    }

    private long currentUserId() {
        User u = ServiceLocator.auth().getCurrentUser();
        return u == null ? 0 : u.userId;
    }
}
