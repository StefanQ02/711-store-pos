package com.team2.pos.data.repository;

import androidx.lifecycle.LiveData;

import com.team2.pos.data.model.SaleTransaction;
import com.team2.pos.data.model.TransactionItem;

import java.util.List;

/**
 * Proposal 6.3 / section 10 - Checkout.
 * USED BY: viewmodel/CartViewModel.checkout() (the Pay button).
 */
public interface SalesRepository {

    /**
     * Save one finished sale. The UI has already calculated subtotal, vat, discount, total and change
     * (see viewmodel/PricingCalculator), the backend only stores them. Do NOT recalculate prices.
     *
     * BACKEND must do ALL of this in ONE database transaction (all or nothing):
     *   1. set transaction.transactionId and transaction.dateTime (now)
     *   2. insert the transaction and its items (set each item's transactionId)
     *   3. subtract each item's quantity from products.stockQty
     *   4. insert one stock_movements row of type OUT per item (reason "Sale #<id>")
     * Returns the saved transaction. Fail with onError("Not enough stock for <name>") and save NOTHING
     * if any item has not enough stock.
     */
    void completeSale(SaleTransaction transaction, List<TransactionItem> items,
                      Callback<SaleTransaction> callback);

    /** Newest first. */
    LiveData<List<SaleTransaction>> getAllTransactions();
}
