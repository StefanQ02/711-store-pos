# ui — UI DEV's folder

Screens the user sees. One sub-folder per feature:

| Folder | Proposal | Main class |
|---|---|---|
| `auth/` | 6.1 | `LoginActivity` |
| `checkout/` | 6.3 | `CheckoutFragment`, `CartPanel`, `PaymentFlow` |
| `scanner/` | 6.3 | `ScannerActivity` (CameraX + ML Kit) |
| `receipt/` | 6.4 | `ReceiptFormatter` |
| `products/` | 6.2 | `ProductsFragment`, `ProductEditFragment` |
| `inventory/` | 6.5 | `InventoryFragment` |
| `reports/` | 6.6 | `ReportsFragment` |
| `users/` | 6.1 | `UsersFragment` |
| `common/` | — | shared helpers (Money, chips, adapters) |
| `MainActivity` | — | toolbar + navigation after login |

Rule: screens never touch the database. They talk to ViewModels, which talk to repository interfaces through `ServiceLocator`.

Backend / AI: do not edit this folder.
