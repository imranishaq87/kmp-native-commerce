# 0010. Use SQLDelight for local persistence

**Status:** Accepted

Owner accepted this default on 2026-12-23.

## Context

Catalog pages, carts, and order history need a local store that works on Android and iOS. The choice affects drivers, migrations, and test setup.

## Decision

If accepted, `:core:database` uses SQLDelight. Feature `:data` modules map generated rows to domain models at the data-source boundary. Tokens stay in `SecureTokenStore`, not in this database.

## Consequences

Queries are typed and shared. Schema changes need migrations. Until this record is `Accepted`, no database module or SQLDelight dependency is added.
