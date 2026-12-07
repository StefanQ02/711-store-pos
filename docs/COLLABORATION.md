# Collaboration guide (UI dev + Backend dev)

**Co-dev starting the database?** Open `docs/BACKEND_HANDOFF.md` first.

## 1. The idea
You work in **different folders** and agree on **one contract** (`data/model` + `data/repository`).
If the contract does not change, you never conflict and never wait for each other.
The UI is already built on fake data, so the backend can start immediately without blocking demos.

## 2. Step 0 - things to decide together first (30 minutes)
1. **Database: use Room (SQLite).** The proposal's tech stack says "PostgreSQL" but everything else says local/offline storage and Room, so PostgreSQL looks like a typo. Confirm and fix the docx.
2. **Read `data/repository/*.java` together.** Every method has a comment on what it must do. Change anything you disagree with NOW.
3. **VAT rule:** is 12% added on top of the shelf price, or already included? (`viewmodel/PricingCalculator.java`)
4. **Money = `double`, dates = epoch `long`.** Fine for a school project, just stay consistent.

## 3. Git setup
One person creates the GitHub repo and adds the other as collaborator.

```
git init
git add .
git commit -m "Initial project structure"
git branch -M main
git remote add origin <repo-url>
git push -u origin main
```
The partner runs `git clone <repo-url>`.

GitHub settings (Settings > Branches): protect `main`, require 1 Pull Request approval.

## 4. Daily workflow
- Never commit straight to `main`.
- Branch names: `ui/checkout-screen`, `backend/product-dao` (prefix = whose work it is).
- Small, frequent PRs (one feature each). The other person reviews quickly.

```
git checkout main
git pull
git checkout -b ui/checkout-screen
... work ...
git add .
git commit -m "Checkout: add cart list"
git push -u origin ui/checkout-screen      # then open a Pull Request on GitHub
```
Before starting work each day: `git checkout main` + `git pull`.

## 5. Who may edit what
| Folder | UI dev | Backend dev |
|---|---|---|
| `ui/`, `viewmodel/`, `res/`, `data/fake/` | edits | read only (ask first) |
| `data/local/` | read only | edits |
| `data/model/`, `data/repository/`, `ServiceLocator.java` | PR + other approves | PR + other approves |
| `app/build.gradle` | tell each other (dependency changes) | tell each other |

## 6. Typical sequence
1. Week 1: finalize the contract (this doc, section 2). Merge it.
2. UI dev builds screens against `data/fake`. Backend dev builds Room + the real repositories.
3. Backend dev finishes one repository (e.g. `RoomAuthRepository`) -> wires it in `ServiceLocator` -> UI dev tests with real data.
   (You can wire repositories one at a time; mixing fake and real is fine.)
4. When all are real, set `USE_FAKE_DATA = false`.

## 7. Contract change checklist
Need a new method (e.g. "get best-selling products")?
1. Whoever needs it adds the method to the interface in `data/repository` and a quick fake version in `data/fake` so the app still compiles.
2. Open a PR titled `CONTRACT: ...`. The other approves.
3. Backend implements it in `data/local`.

## 8. Rules that prevent most pain
- UI code never imports anything from `data/local`.
- Backend code never imports anything from `ui` or `viewmodel`.
- Callbacks are always answered on the main thread.
- Don't rename model fields without a message to your partner.
- Commit messages in plain English, say what and where.
- Tell your partner on chat before touching a shared file.
