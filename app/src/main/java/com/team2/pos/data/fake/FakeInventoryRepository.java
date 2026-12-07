package com.team2.pos.data.fake;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.team2.pos.data.model.MovementType;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.StockMovement;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.data.repository.InventoryRepository;

import java.util.ArrayList;
import java.util.List;

/** Fake of InventoryRepository. */
public class FakeInventoryRepository implements InventoryRepository {

    private final FakeStore store = FakeStore.INSTANCE;

    @Override
    public LiveData<List<Product>> getLowStockProducts() {
        MediatorLiveData<List<Product>> result = new MediatorLiveData<>();
        result.addSource(store.products, all -> {
            List<Product> low = new ArrayList<>();
            for (Product p : all) {
                if (p.stockQty <= p.lowStockLevel) low.add(p);
            }
            low.sort((a, b) -> Integer.compare(a.stockQty, b.stockQty)); // lowest first
            result.setValue(low);
        });
        return result;
    }

    @Override
    public void addStock(long productId, int quantity, long userId, Callback<Product> callback) {
        change(productId, quantity, true, MovementType.IN, "Restock", userId, callback);
    }

    @Override
    public void adjustStock(long productId, int newQty, String reason, long userId, Callback<Product> callback) {
        change(productId, newQty, false, MovementType.ADJUST, reason, userId, callback);
    }

    @Override
    public LiveData<List<StockMovement>> getMovements(long productId) {
        List<StockMovement> filtered = new ArrayList<>();
        for (StockMovement m : store.movements) {
            if (m.productId == productId) filtered.add(m);
        }
        filtered.sort((a, b) -> Long.compare(b.dateTime, a.dateTime)); // newest first
        return new MutableLiveData<>(filtered);
    }

    private void change(long productId, int qty, boolean relative, String type, String reason,
                        long userId, Callback<Product> callback) {
        if (qty < (relative ? 1 : 0)) {
            callback.onError("Invalid quantity");
            return;
        }
        List<Product> all = store.productsCopy();
        for (Product p : all) {
            if (p.productId == productId) {
                int newStock = relative ? p.stockQty + qty : qty;
                StockMovement m = new StockMovement();
                m.movementId = store.nextMovementId++;
                m.productId = productId;
                m.type = type;
                m.quantity = newStock - p.stockQty; // ADJUST stores the difference (can be negative)
                m.reason = reason;
                m.userId = userId;
                m.dateTime = System.currentTimeMillis();
                store.movements.add(m);

                p.stockQty = newStock;
                store.products.setValue(all);
                callback.onSuccess(p);
                return;
            }
        }
        callback.onError("Product not found");
    }
}
