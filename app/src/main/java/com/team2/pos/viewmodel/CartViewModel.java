package com.team2.pos.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.team2.pos.ServiceLocator;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.SaleTransaction;
import com.team2.pos.data.model.TransactionItem;
import com.team2.pos.data.model.User;
import com.team2.pos.data.repository.Callback;

import java.util.ArrayList;
import java.util.List;

/**
 * Cart + checkout logic (proposal 6.3). The cart lives in memory until the sale is paid.
 * One instance is shared by the whole Activity so the cart survives switching tabs.
 *
 * BACKEND DEV: the only data call is checkout() -> SalesRepository.completeSale().
 */
public class CartViewModel extends ViewModel {

    private final List<CartItem> cart = new ArrayList<>();
    private final List<HeldSale> held = new ArrayList<>();

    private final MutableLiveData<List<CartItem>> items = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<CartTotals> totals = new MutableLiveData<>(new CartTotals(0, 0, 0, 0));
    private final MutableLiveData<Boolean> seniorDiscountOn = new MutableLiveData<>(false);
    private final MutableLiveData<List<HeldSale>> heldSales = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private double discountRate = 0;

    // ---------- what the screens observe ----------

    public LiveData<List<CartItem>> getItems() { return items; }

    public LiveData<CartTotals> getTotals() { return totals; }

    public LiveData<Boolean> getSeniorDiscountOn() { return seniorDiscountOn; }

    public LiveData<List<HeldSale>> getHeldSales() { return heldSales; }

    /** One-line messages for a Toast (e.g. "Out of stock"). Call consumeMessage() after showing. */
    public LiveData<String> getMessage() { return message; }

    public void consumeMessage() {
        message.setValue(null);
    }

    /** Total number of pieces in the cart (3 x Coke + 1 x Water = 4). */
    public int getPieceCount() {
        int n = 0;
        for (CartItem c : cart) n += c.quantity;
        return n;
    }

    /** How many of this product are in the cart (0 if none). Used for the badge on the product tile. */
    public int getQuantityInCart(long productId) {
        for (CartItem c : cart) {
            if (c.product.productId == productId) return c.quantity;
        }
        return 0;
    }

    // ---------- cart actions ----------

    /** From the barcode scanner. Shows "Product not found" if the barcode is unknown. */
    public void addByBarcode(String barcode) {
        ServiceLocator.products().findByBarcode(barcode.trim(), new Callback<Product>() {
            @Override
            public void onSuccess(Product product) {
                addProduct(product);
            }

            @Override
            public void onError(String msg) {
                message.setValue(msg);
            }
        });
    }

    public void addProduct(Product product) {
        CartItem existing = find(product);
        int wanted = existing == null ? 1 : existing.quantity + 1;
        if (product.isOutOfStock()) {
            message.setValue(product.name + " is out of stock");
            return;
        }
        if (wanted > product.stockQty) {
            message.setValue(product.name + ": only " + product.stockQty + " in stock");
            return;
        }
        if (existing == null) {
            cart.add(new CartItem(product, 1));
        } else {
            existing.quantity = wanted;
        }
        refresh();
    }

    public void increase(CartItem item) {
        if (item.quantity + 1 > item.product.stockQty) {
            message.setValue(item.product.name + ": only " + item.product.stockQty + " in stock");
            return;
        }
        item.quantity++;
        refresh();
    }

    public void decrease(CartItem item) {
        item.quantity--;
        if (item.quantity <= 0) cart.remove(item);
        refresh();
    }

    public void remove(CartItem item) {
        cart.remove(item);
        refresh();
    }

    public void clear() {
        cart.clear();
        discountRate = 0;
        refresh();
    }

    public void setSeniorPwdDiscount(boolean on) {
        discountRate = on ? PricingCalculator.SENIOR_PWD_DISCOUNT_RATE : 0;
        refresh();
    }

    // ---------- hold / resume (proposal 6.3) ----------

    /** Put the current order aside and start with an empty cart. */
    public void holdCurrent() {
        if (cart.isEmpty()) return;
        held.add(new HeldSale(new ArrayList<>(cart), discountRate, System.currentTimeMillis()));
        heldSales.setValue(new ArrayList<>(held));
        clear();
        message.setValue("Order put on hold");
    }

    /** Bring a held order back. The current cart must be empty (hold or clear it first). */
    public void resume(HeldSale sale) {
        if (!cart.isEmpty()) {
            message.setValue("Hold or clear the current order first");
            return;
        }
        held.remove(sale);
        heldSales.setValue(new ArrayList<>(held));
        cart.addAll(sale.items);
        discountRate = sale.discountRate;
        refresh();
    }

    // ---------- checkout ----------

    /**
     * Pay and save. On success the cart is cleared and the receipt data is returned.
     * @param paymentType see PaymentType
     */
    public void checkout(String paymentType, double amountPaid, Callback<ReceiptData> callback) {
        if (cart.isEmpty()) {
            callback.onError("The cart is empty");
            return;
        }
        CartTotals t = PricingCalculator.calculate(cart, discountRate);
        if (amountPaid < t.total) {
            callback.onError("Amount paid is less than the total");
            return;
        }
        User cashier = ServiceLocator.auth().getCurrentUser();
        if (cashier == null) {
            callback.onError("Please log in again");
            return;
        }

        final SaleTransaction txn = new SaleTransaction();
        txn.userId = cashier.userId;
        txn.subtotal = t.subtotal;
        txn.vat = t.vat;
        txn.discount = t.discount;
        txn.total = t.total;
        txn.paymentType = paymentType;
        txn.amountPaid = amountPaid;
        txn.changeDue = Math.round((amountPaid - t.total) * 100.0) / 100.0;

        List<TransactionItem> lines = new ArrayList<>();
        for (CartItem c : cart) {
            TransactionItem line = new TransactionItem();
            line.productId = c.product.productId;
            line.quantity = c.quantity;
            line.unitPrice = c.product.price;
            line.lineTotal = c.getLineTotal();
            lines.add(line);
        }

        final List<CartItem> snapshot = new ArrayList<>(cart);
        ServiceLocator.sales().completeSale(txn, lines, new Callback<SaleTransaction>() {
            @Override
            public void onSuccess(SaleTransaction saved) {
                clear();
                callback.onSuccess(new ReceiptData(saved, snapshot, cashier.fullName));
            }

            @Override
            public void onError(String msg) {
                callback.onError(msg);
            }
        });
    }

    // ---------- helpers ----------

    private CartItem find(Product product) {
        for (CartItem c : cart) {
            if (c.product.productId == product.productId) return c;
        }
        return null;
    }

    private void refresh() {
        items.setValue(new ArrayList<>(cart));
        totals.setValue(PricingCalculator.calculate(cart, discountRate));
        seniorDiscountOn.setValue(discountRate > 0);
    }
}
