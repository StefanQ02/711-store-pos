# UI guide (current state)

The UI is complete for the proposal, running on fake data. Screenshots: `docs/screenshots/`.

## Screens

| Screen | Who | Proposal | How to open |
|---|---|---|---|
| Login | everyone | 6.1 | App start. Demo buttons while fake data is on. |
| Home (Dashboard) | admin | 6.6 | First screen after admin login; bottom nav Home |
| Checkout | cashier + admin | 6.3 | Bottom nav / only screen for cashiers |
| Log out | everyone | 6.1 | Toolbar logout icon (always visible) |
| Order sheet | cashier + admin | 6.3 | Phone: "View order". Tablet: right panel always visible |
| Payment + receipt | cashier + admin | 6.3, 6.4 | Pay button. PDF share on receipt |
| Barcode scanner | cashier + admin | 6.3 | Scan button |
| Products + add/edit | admin | 6.2 | Bottom nav → Products → row or Add |
| Inventory | admin | 6.5 | Bottom nav |
| Reports + cash check | admin | 6.6 | Bottom nav |
| Users | admin | 6.1 | Toolbar ⋮ → Manage users |

## New-user flow (cashier)

1. Demo **Cashier** on login (or `cashier` / `1111`)
2. Tip banner: tap a product or Scan
3. Sticky bar shows count + total → **View order**
4. Adjust qty (+/−), swipe to remove, optional Senior/PWD
5. **Pay** → Exact / bill chips → Confirm → receipt → New sale

Admin also gets Products / Inventory / Reports / Users.

## UX rules we followed (POS research + Material)

- Large touch targets (48dp min, 64dp primary actions)
- Sticky total + Pay always visible
- One primary action per step (green Pay / Confirm)
- Stock status uses colour **and** text (ok / low / out)
- Phone: catalog first, order in a sheet. Tablet: split panes
- All user-facing text lives in `strings.xml`

## Where to edit

| Change | File |
|---|---|
| Colours | `res/values/colors.xml` |
| Wording | `res/values/strings.xml` |
| Button / text styles | `res/values/themes.xml` |
| Checkout layout | `res/layout/fragment_checkout.xml` (+ `layout-sw600dp/`) |
| Order panel | `res/layout/view_cart_panel.xml` + `ui/checkout/CartPanel.java` |
| Price math (VAT) | `viewmodel/PricingCalculator.java` |
| Receipt text | `ui/receipt/ReceiptFormatter.java` |
| New data the UI needs | `data/repository` interface (contract PR) |

## Naming

- Layouts: `activity_`, `fragment_`, `item_`, `dialog_`, `view_`
- Ids: `btn`, `et`, `tv`, `rv`, `chip`, `sw`, `til`
- ViewBinding: `fragment_checkout.xml` → `FragmentCheckoutBinding`
