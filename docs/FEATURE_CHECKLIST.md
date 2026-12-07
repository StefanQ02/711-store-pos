# Proposal vs current app (feature checklist)

Source: `System App Proposal_ 7_11 Store POS.docx`

Legend: **Done** = in the UI (fake data). **Partial** = mostly there. **Missing** = not built yet. **Backend** = UI ready, needs Room from co-dev.

## Login / logout

| Item | Status | Where |
|---|---|---|
| Login screen (username + PIN) | **Done** | First screen of the app |
| Log out | **Done** | Toolbar logout icon (top-right) + button on Admin Home |
| Role-based screens (Cashier vs Admin) | **Done** | Cashiers: Checkout only. Admins: Home + all tabs |

## 6.1 Authentication and User Management

| Feature | Status | Notes |
|---|---|---|
| Secure login with username and PIN | **Partial** | Works; fake data stores PIN in plain text. Real hashing = backend |
| Admin create / edit / deactivate cashiers | **Done** | Home → Manage users, or toolbar ⋮ |
| Session log (who processed each sale) | **Partial** | Each sale stores `userId`; Reports shows sales per cashier. No separate “session log” screen |

## 6.2 Product and Category Management

| Feature | Status | Notes |
|---|---|---|
| Add / edit / delete products | **Done** | Products tab |
| Categories (Drinks, Snacks, …) | **Done** | Seeded categories; can add new ones in the form |
| Barcode, price, cost, stock, low-stock level | **Done** | Product form |
| Product image (optional) | **Missing** | Marked optional in the proposal; not built |

## 6.3 Point-of-Sale Checkout

| Feature | Status | Notes |
|---|---|---|
| Barcode scan (camera) | **Done** | Scan button → CameraX + ML Kit |
| Search by name | **Done** | Checkout search box |
| Adjust qty / remove / clear cart | **Done** | Order sheet (+/−, swipe, Clear) |
| Subtotal, 12% VAT, discount, total | **Done** | Senior/PWD 20% switch |
| Payment + change | **Done** | Cash / E-wallet dialog |
| Hold and resume | **Done** | Hold / Held on the order panel |

## 6.4 Receipts

| Feature | Status | Notes |
|---|---|---|
| Itemized on-screen receipt | **Done** | After payment |
| Export as PDF | **Done** | Share PDF on receipt |

## 6.5 Inventory Management

| Feature | Status | Notes |
|---|---|---|
| Auto stock deduction after sale | **Done** (fake) / **Backend** (Room) | Fake does it; Room must too |
| Stock-in (restock) | **Done** | Inventory → Restock |
| Manual adjust with reason | **Done** | Inventory → Adjust |
| Low / out of stock alerts | **Done** | Inventory + Admin Home cards |

## 6.6 Reports and Dashboard

| Feature | Status | Notes |
|---|---|---|
| Admin dashboard / home | **Done** | **Home** tab (admins only): today’s sales, stock alerts, shortcuts |
| Daily / weekly / monthly totals | **Done** | Reports tab |
| Best-selling products | **Done** | Reports |
| Sales by category | **Done** | Reports |
| Sales per cashier | **Done** | Reports |
| End-of-day cash reconciliation | **Done** | Reports |
| Export PDF or CSV | **Done** | Reports → Export |

## Scope / tech notes from the proposal

| Item | Status | Notes |
|---|---|---|
| Offline / local storage | **Partial** | App is offline-first by design; real DB = Room (co-dev). Proposal tech table says PostgreSQL — treat as typo |
| No live payment gateways | **Done** | E-wallet is recorded only |
| No multi-branch cloud sync | **Done** | Out of scope |
| MVVM | **Done** | UI / ViewModel / Repository split |
| Room entities / DAOs | **Missing** | Co-dev (`docs/BACKEND_HANDOFF.md`) |

## Intentionally not built (optional / out of scope)

- Product photos
- Live GCash / Maya / card terminals
- Cloud multi-branch sync
- Supplier / accounting integrations
- Dedicated “session audit log” screen (data is on each transaction)

## How to try it now

1. **Login**: open the app → Cashier or Admin demo buttons (or type credentials).
2. **Log out**: tap the logout icon in the top-right toolbar (or the Log out button on Home).
3. **Admin dashboard**: log in as Admin → you land on **Home**.
