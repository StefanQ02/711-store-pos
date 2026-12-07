# data/model  -  SHARED (both devs)

Plain Java classes that mirror the tables in the proposal (section 9).
Both the UI and the database use these same classes.

Rules
- Field names = column names from the proposal (camelCase).
- Money is `double`, dates are `long` (epoch millis), text constants live in `Role`, `PaymentType`, `MovementType`.
- Backend: you may add Room annotations (`@Entity`, `@PrimaryKey`, ...) directly on these classes.
- Do NOT rename/remove a field without telling the UI dev (the UI will stop compiling). Adding a field is fine.
- Changes to this folder go through a Pull Request that the other person approves.
