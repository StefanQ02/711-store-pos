# data/local — BACKEND DEV only

This folder is empty on purpose. Put the real Room (SQLite) database here.

**Full step-by-step + AI prompt:** `docs/BACKEND_HANDOFF.md`

## Expected layout

```
data/local/
  AppDatabase.java
  PasswordHasher.java
  dao/           UserDao, CategoryDao, ProductDao, SalesDao, StockMovementDao
  repository/    RoomAuthRepository, RoomProductRepository, RoomSalesRepository,
                 RoomInventoryRepository, RoomReportRepository
```

## Rules

1. Implement the interfaces in `data/repository/` — method comments are the contract.
2. Copy behaviour from the matching class in `data/fake/`.
3. `completeSale` = one `@Transaction` (save sale + deduct stock + OUT movements).
4. Answer every `Callback` on the **main thread**.
5. When ready: fill `ServiceLocator`'s `else` branch, set `USE_FAKE_DATA = false`.

Do not import anything from `ui/` or `viewmodel/`.
