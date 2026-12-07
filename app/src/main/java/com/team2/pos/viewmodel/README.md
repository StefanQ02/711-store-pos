# viewmodel  -  UI DEV's folder

Holds what the screens show (cart, totals, messages) and the checkout rules.
Talks to the data layer ONLY through `ServiceLocator.xxx()` repositories (the interfaces in data/repository).

Backend dev: you normally don't edit here. Read `CartViewModel.checkout()` to see exactly what is sent to
`SalesRepository.completeSale()`.
