package com.team2.pos;

import android.content.Context;

import com.team2.pos.data.fake.FakeAuthRepository;
import com.team2.pos.data.fake.FakeInventoryRepository;
import com.team2.pos.data.fake.FakeProductRepository;
import com.team2.pos.data.fake.FakeReportRepository;
import com.team2.pos.data.fake.FakeSalesRepository;
import com.team2.pos.data.repository.AuthRepository;
import com.team2.pos.data.repository.InventoryRepository;
import com.team2.pos.data.repository.ProductRepository;
import com.team2.pos.data.repository.ReportRepository;
import com.team2.pos.data.repository.SalesRepository;

/**
 * THE ONE PLACE that decides where data comes from.
 * UI code always calls ServiceLocator.auth() / .products() / ... and never cares if data is fake or real.
 *
 * === BACKEND / AI: how to switch to Room ===
 * 1. Build AppDatabase + Room*Repository classes in data/local/ (see docs/BACKEND_HANDOFF.md).
 * 2. Replace the throw below with your wiring (example is commented).
 * 3. Set USE_FAKE_DATA = false.
 * You can flip one repository at a time if you want (mix fake + Room) — just assign each field.
 */
public final class ServiceLocator {

    /** true = in-memory fake data (UI can run alone). false = real Room database. */
    public static final boolean USE_FAKE_DATA = true;

    private static AuthRepository auth;
    private static ProductRepository products;
    private static SalesRepository sales;
    private static InventoryRepository inventory;
    private static ReportRepository reports;

    private ServiceLocator() {}

    /** Called once from PosApp.onCreate. Backend needs appContext for Room. */
    public static void init(Context appContext) {
        if (USE_FAKE_DATA) {
            auth = new FakeAuthRepository();
            products = new FakeProductRepository();
            sales = new FakeSalesRepository();
            inventory = new FakeInventoryRepository();
            reports = new FakeReportRepository();
        } else {
            // ---- BACKEND: replace this throw with your Room wiring ----
            // AppDatabase db = AppDatabase.getInstance(appContext);
            // auth = new RoomAuthRepository(db.userDao(), new PasswordHasher());
            // products = new RoomProductRepository(db.productDao(), db.categoryDao());
            // sales = new RoomSalesRepository(db);
            // inventory = new RoomInventoryRepository(db);
            // reports = new RoomReportRepository(db.salesDao());
            throw new IllegalStateException(
                    "Real database not wired yet. Implement data/local, then set USE_FAKE_DATA = false. "
                            + "See docs/BACKEND_HANDOFF.md");
        }
    }

    public static AuthRepository auth() {
        return auth;
    }

    public static ProductRepository products() {
        return products;
    }

    public static SalesRepository sales() {
        return sales;
    }

    public static InventoryRepository inventory() {
        return inventory;
    }

    public static ReportRepository reports() {
        return reports;
    }
}
