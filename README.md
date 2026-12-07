# 7/11 Store POS

Android (Java) point-of-sale app for a convenience store. Final project, Team 2 (Repompo & Sampang).
Proposal: `System App Proposal_ 7_11 Store POS.docx`.

This is a **native Android app**, not a website. Data stays on the device (offline-first).

## Status

| Layer | Status |
|---|---|
| UI (all proposal screens) | Done, runs on fake data |
| Contract (`data/model` + `data/repository`) | Frozen for handoff |
| Real database (Room) | **Co-dev's work** → start at `docs/BACKEND_HANDOFF.md` |

## Who owns what

| Person | Owns | Do not touch without asking |
|---|---|---|
| UI dev | `ui/`, `viewmodel/`, `res/`, `data/fake/` | `data/local/` |
| Backend / co-dev | `data/local/` | `ui/`, `viewmodel/` |
| Both (PR only) | `data/model/`, `data/repository/`, `ServiceLocator.java` | |

## Folder map

```
app/src/main/java/com/team2/pos/
  PosApp.java            app start → ServiceLocator.init()
  ServiceLocator.java    ONE switch: fake ↔ Room
  data/model/            SHARED  tables as plain Java classes
  data/repository/       SHARED  interfaces the UI calls
  data/fake/             UI      temporary in-memory backend
  data/local/            BACKEND Room DB goes here (empty until co-dev starts)
  viewmodel/             UI      cart, pricing, screen state
  ui/                    UI      screens by feature
docs/
  BACKEND_HANDOFF.md     ← co-dev / AI start here
  COLLABORATION.md       git + ownership rules
  UI_GUIDE.md            screens + UX notes
  screenshots/           how the app looks today
```

## Data flow

```
Screen → ViewModel → Repository interface → Fake* (now) or Room* (later)
```

## Run it

1. Open this folder in **Android Studio** (not Cursor).
2. Sync Gradle. Use the bundled JDK 17.
3. Run on an emulator (API 26+).
4. Demo logins: **Cashier** / `1111` (checkout only) · **Admin** / `1234` (all screens).

## For the co-dev

Read **`docs/BACKEND_HANDOFF.md`**. Implement Room behind the existing interfaces. Do not rebuild the UI.

## Docs

- `docs/FEATURE_CHECKLIST.md` — proposal features vs what the app has
- `docs/BACKEND_HANDOFF.md` — Room database handoff
- `docs/COLLABORATION.md` — git + ownership
- `docs/UI_GUIDE.md` — screens and navigation
