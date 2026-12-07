# data/fake  -  UI DEV's folder (temporary)

In-memory fake implementations of the repository interfaces, with sample products and demo logins:
- admin / 1234
- cashier / 1111

Why: the UI dev can build and demo every screen without waiting for the database.
Backend dev: you can ignore this folder, but it is a handy example of what each method should do
(for example `FakeSalesRepository.completeSale` shows the exact sale steps).

When the real database is ready, set `USE_FAKE_DATA = false` in `ServiceLocator.java`. This folder is then unused.
