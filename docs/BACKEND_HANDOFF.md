# Backend handoff (for the co-dev, or an AI helping them)

The UI is finished and runs on **fake in-memory data**. Your job is to replace that with a real **Room (SQLite)** database on the device. You do **not** build a web server or API.

## 0. Read these first (in this order)

1. This file
2. `docs/COLLABORATION.md` (who owns which folders)
3. Every interface in `app/src/main/java/com/team2/pos/data/repository/`
4. The matching fake class in `app/src/main/java/com/team2/pos/data/fake/` (living example of the expected behaviour)

## 1. What you own

| Path | What goes there |
|---|---|
| `data/local/` | Room database, DAOs, `Room*Repository` classes, password hasher |
| `app/build.gradle` | Uncomment the Room lines (tell the UI dev) |
| `ServiceLocator.java` | Fill the `else` branch, then set `USE_FAKE_DATA = false` |

Do **not** edit `ui/` or `viewmodel/` unless you ask first.
Do **not** rename fields in `data/model/` without a PR both of you approve.

## 2. Architecture (do not change this)

```
UI screen  ->  ViewModel  ->  Repository INTERFACE  ->  Fake* (today) OR Room* (you)
```

The UI only imports the interfaces. When your Room classes are wired in `ServiceLocator`, the app switches with no UI changes.

## 3. Exact files to create

```
data/local/
  AppDatabase.java
  PasswordHasher.java
  dao/
    UserDao.java
    CategoryDao.java
    ProductDao.java
    SalesDao.java
    StockMovementDao.java
  repository/
    RoomAuthRepository.java
    RoomProductRepository.java
    RoomSalesRepository.java
    RoomInventoryRepository.java
    RoomReportRepository.java
```

## 4. Tables (from the proposal + what the UI already uses)

| Table | Model class | Notes |
|---|---|---|
| `users` | `User` | Store `passwordHash`, never the plain PIN |
| `categories` | `Category` | |
| `products` | `Product` | `stockQty` changes on sale / restock / adjust |
| `transactions` | `SaleTransaction` | Header of one sale |
| `transaction_items` | `TransactionItem` | Lines of a sale |
| `stock_movements` | `StockMovement` | Audit trail: IN / OUT / ADJUST |
| `discounts` | (optional) | UI currently stores discount amount on the transaction itself |

Money = `double`. Dates = `long` (epoch millis). Role / payment / movement type constants are in `Role`, `PaymentType`, `MovementType`.

## 5. Critical rule: `completeSale` is one DB transaction

See `SalesRepository.completeSale` and copy `FakeSalesRepository.completeSale`.

In **one** Room `@Transaction` method:

1. Check stock for every item. If any is short, fail with `onError("Not enough stock for <name>")` and save nothing.
2. Insert `SaleTransaction` (set `transactionId`, `dateTime = now`).
3. Insert every `TransactionItem`.
4. Subtract quantities from `products.stockQty`.
5. Insert one `stock_movements` row of type `OUT` per item.

If step 4 fails halfway, the whole sale must roll back.

## 6. Threading (very important)

- Room queries that return `LiveData` are fine as-is.
- For `Callback` methods: run DB work on a **background Executor**, then call `callback.onSuccess` / `onError` on the **main thread** (`new Handler(Looper.getMainLooper()).post(...)`).
- If you answer a Callback off the main thread, the UI will crash when it updates views.

## 7. Wire-up checklist

1. Uncomment Room in `app/build.gradle`.
2. Annotate models (or map entities) and create DAOs.
3. Implement the five `Room*Repository` classes so they match the interfaces.
4. Seed starter categories + demo users on first launch (same as `FakeStore`: admin/1234, cashier/1111) OR document that the admin must create them.
5. In `ServiceLocator.init`:

```java
} else {
    AppDatabase db = AppDatabase.getInstance(appContext);
    auth = new RoomAuthRepository(db.userDao(), new PasswordHasher());
    products = new RoomProductRepository(db.productDao(), db.categoryDao());
    sales = new RoomSalesRepository(db);
    inventory = new RoomInventoryRepository(db);
    reports = new RoomReportRepository(db.salesDao());
}
```

6. Set `USE_FAKE_DATA = false`.
7. Run the app. Login, sell an item, check Inventory stock dropped, check Reports.

## 8. Prompt you can paste into an AI

> Implement Room (SQLite) for this Android Java POS app.
> - Only edit `data/local/`, Room deps in `app/build.gradle`, and the `else` branch of `ServiceLocator.java`.
> - Implement every method in `data/repository/*.java` exactly as documented in the comments.
> - Use `Fake*Repository` classes as behavioural reference.
> - `completeSale` must be one `@Transaction` that saves the sale, deducts stock, and writes OUT movements.
> - Callbacks must return on the main thread.
> - Do not change UI or ViewModel code.

## 9. What is already done (UI side)

Login, Checkout (scan / search / cart / hold / pay / receipt PDF), Products add-edit, Inventory restock-adjust-history, Reports + end-of-day cash, Users management. All screens talk only to the repository interfaces through ViewModels.
