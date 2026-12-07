package com.team2.pos.data.fake;

import androidx.lifecycle.MutableLiveData;

import com.team2.pos.data.model.Category;
import com.team2.pos.data.model.PaymentType;
import com.team2.pos.data.model.Product;
import com.team2.pos.data.model.Role;
import com.team2.pos.data.model.SaleTransaction;
import com.team2.pos.data.model.StockMovement;
import com.team2.pos.data.model.TransactionItem;
import com.team2.pos.data.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * In-memory fake "database" so the UI can be built and demoed before the real one exists.
 * Data resets every time the app restarts. NOT used when ServiceLocator.USE_FAKE_DATA = false.
 *
 * It also creates ~40 sample sales over the last 2 weeks so the Reports screen has something to show.
 */
final class FakeStore {

    static final FakeStore INSTANCE = new FakeStore();

    final List<User> users = new ArrayList<>();
    final List<StockMovement> movements = new ArrayList<>();
    final List<TransactionItem> transactionItems = new ArrayList<>();
    final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    final MutableLiveData<List<SaleTransaction>> transactions = new MutableLiveData<>(new ArrayList<>());

    long nextProductId = 100;
    long nextCategoryId = 100;
    long nextTransactionId = 1;
    long nextItemId = 1;
    long nextMovementId = 1;

    private FakeStore() {
        // Demo logins. In the fake data the "passwordHash" is just the PIN in plain text.
        users.add(user(1, "Admin Manager", "admin", "1234", Role.ADMIN));
        users.add(user(2, "Juan Cashier", "cashier", "1111", Role.CASHIER));
        users.add(user(3, "Maria Cashier", "maria", "2222", Role.CASHIER));

        categories.setValue(new ArrayList<>(Arrays.asList(
                new Category(1, "Drinks"),
                new Category(2, "Snacks"),
                new Category(3, "Hot Foods"),
                new Category(4, "Load"),
                new Category(5, "Toiletries"),
                new Category(6, "Household"))));

        products.setValue(new ArrayList<>(Arrays.asList(
                new Product(1, "4800001", "Coke 500ml", 1, 25.00, 18.00, 40, 10),
                new Product(2, "4800002", "Bottled Water 500ml", 1, 15.00, 9.00, 60, 15),
                new Product(3, "4800003", "Iced Coffee", 1, 45.00, 30.00, 8, 10),
                new Product(4, "4800004", "Piattos Cheese", 2, 22.00, 15.00, 30, 10),
                new Product(5, "4800005", "Oishi Prawn Crackers", 2, 12.00, 8.00, 3, 10),
                new Product(6, "4800006", "Hotdog on Stick", 3, 35.00, 20.00, 20, 5),
                new Product(7, "4800007", "Siopao Asado", 3, 40.00, 25.00, 0, 5),
                new Product(8, "4800008", "Globe Load 50", 4, 50.00, 47.00, 100, 20),
                new Product(9, "4800009", "Toothpaste Small", 5, 38.00, 28.00, 15, 5),
                new Product(10, "4800010", "Dishwashing Liquid", 6, 55.00, 40.00, 12, 5))));

        seedSales();
    }

    private static User user(long id, String name, String username, String pin, String role) {
        User u = new User();
        u.userId = id;
        u.fullName = name;
        u.username = username;
        u.passwordHash = pin;
        u.role = role;
        u.isActive = true;
        return u;
    }

    List<Product> productsCopy() {
        List<Product> current = products.getValue();
        return current == null ? new ArrayList<>() : new ArrayList<>(current);
    }

    /** Sample history so reports are not empty. Does not change stock. */
    private void seedSales() {
        Random random = new Random(7);
        List<Product> catalog = products.getValue();
        List<SaleTransaction> sales = new ArrayList<>();
        long now = System.currentTimeMillis();
        long hour = 60L * 60 * 1000;
        long day = 24 * hour;

        for (int i = 0; i < 40; i++) {
            SaleTransaction t = new SaleTransaction();
            t.transactionId = nextTransactionId++;
            t.userId = i % 3 == 0 ? 3 : 2;
            // the first 5 sales are "today" (a few hours ago), the rest are spread over the last 14 days
            t.dateTime = i < 5 ? now - (i + 1) * hour : now - day - random.nextInt(13 * 24) * hour;

            double subtotal = 0;
            int lines = 1 + random.nextInt(3);
            for (int l = 0; l < lines; l++) {
                Product p = catalog.get(random.nextInt(catalog.size()));
                TransactionItem item = new TransactionItem();
                item.itemId = nextItemId++;
                item.transactionId = t.transactionId;
                item.productId = p.productId;
                item.quantity = 1 + random.nextInt(3);
                item.unitPrice = p.price;
                item.lineTotal = p.price * item.quantity;
                subtotal += item.lineTotal;
                transactionItems.add(item);
            }
            t.subtotal = round(subtotal);
            t.vat = round(subtotal * 0.12);
            t.discount = random.nextInt(8) == 0 ? round(subtotal * 0.20) : 0;
            t.total = round(t.subtotal + t.vat - t.discount);
            t.paymentType = random.nextInt(4) == 0 ? PaymentType.E_WALLET : PaymentType.CASH;
            t.amountPaid = t.paymentType.equals(PaymentType.CASH) ? Math.ceil(t.total / 50.0) * 50 : t.total;
            t.changeDue = round(t.amountPaid - t.total);
            sales.add(t);
        }
        sales.sort((a, b) -> Long.compare(b.dateTime, a.dateTime)); // newest first
        transactions.setValue(sales);
    }

    static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
