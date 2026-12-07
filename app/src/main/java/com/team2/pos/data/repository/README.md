# data/repository — THE CONTRACT (both devs)

These interfaces are the only thing the UI knows about data.
If a method is here, the backend must implement it. If it is not here, the UI cannot call it.

| Interface | Fake reference | Used by |
|---|---|---|
| `AuthRepository` | `FakeAuthRepository` | Login, Users, MainActivity role check, CartViewModel cashier |
| `ProductRepository` | `FakeProductRepository` | Checkout grid, Products list, Product edit form |
| `SalesRepository` | `FakeSalesRepository` | CartViewModel.checkout (Pay button) |
| `InventoryRepository` | `FakeInventoryRepository` | Inventory screen |
| `ReportRepository` | `FakeReportRepository` | Reports screen |
| `Callback` | — | Result of one-shot actions (login, save, checkout) |

## Rules for changing this folder

1. Talk to your partner first.
2. Update the interface **and** the fake implementation in the same PR so the app still compiles.
3. Title the PR `CONTRACT: ...`.
4. Backend then implements the same method in `data/local`.

## For an AI writing Room code

- Read every method comment. They describe required behaviour, error messages, and threading.
- Match the fake class behaviour, especially `FakeSalesRepository.completeSale`.
- Return `LiveData` for lists that auto-refresh; use `Callback` for one-shot actions answered on the main thread.
