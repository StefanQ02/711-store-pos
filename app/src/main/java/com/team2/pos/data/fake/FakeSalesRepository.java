package com.team2.pos.data.fake;

import androidx.lifecycle.LiveData;

import com.team2.pos.data.model.MovementType;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.SaleTransaction;
import com.team2.pos.data.model.StockMovement;
import com.team2.pos.data.model.TransactionItem;
import com.team2.pos.data.repository.Callback;
import com.team2.pos.data.repository.SalesRepository;

import java.util.ArrayList;
import java.util.List;

/** Fake of SalesRepository. Read completeSale(): it shows the exact steps the real one must do. */
public class FakeSalesRepository implements SalesRepository {

    private final FakeStore store = FakeStore.INSTANCE;

    @Override
    public void completeSale(SaleTransaction transaction, List<TransactionItem> items,
                             Callback<SaleTransaction> callback) {
        List<Product> products = store.productsCopy();

        // 1. check stock first so we never half-save a sale
        for (TransactionItem item : items) {
            Product p = find(products, item.productId);
            if (p == null || p.stockQty < item.quantity) {
                callback.onError("Not enough stock for " + (p == null ? "an item" : p.name));
                return;
            }
        }

        // 2. save the sale, deduct stock, log the movement
        transaction.transactionId = store.nextTransactionId++;
        transaction.dateTime = System.currentTimeMillis();
        for (TransactionItem item : items) {
            item.itemId = store.nextItemId++;
            item.transactionId = transaction.transactionId;
            store.transactionItems.add(item);

            Product p = find(products, item.productId);
            p.stockQty -= item.quantity;

            StockMovement m = new StockMovement();
            m.movementId = store.nextMovementId++;
            m.productId = p.productId;
            m.type = MovementType.OUT;
            m.quantity = item.quantity;
            m.reason = "Sale #" + transaction.transactionId;
            m.userId = transaction.userId;
            m.dateTime = transaction.dateTime;
            store.movements.add(m);
        }
        store.products.setValue(products);

        List<SaleTransaction> all = new ArrayList<>(store.transactions.getValue());
        all.add(0, transaction);
        store.transactions.setValue(all);

        callback.onSuccess(transaction);
    }

    @Override
    public LiveData<List<SaleTransaction>> getAllTransactions() {
        return store.transactions;
    }

    private static Product find(List<Product> products, long id) {
        for (Product p : products) {
            if (p.productId == id) return p;
        }
        return null;
    }
}
