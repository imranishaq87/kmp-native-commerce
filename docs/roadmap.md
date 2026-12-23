# Roadmap

Each phase is one task with its own acceptance criteria. A later phase starts only after the earlier task is approved and its file is removed from the tracker.

| Phase | Task | Produces |
|---|---|---|
| 0 | [Governance](tasks/foundation/01-governance-blocked.md) | This blueprint |
| 1 | [Gradle skeleton](tasks/roadmap/01-gradle-skeleton-todo.md) | Compiling core modules and empty app shells |
| 2 | [Design tokens](tasks/roadmap/02-design-tokens-todo.md) | Shared tokens and native theme mappings |
| 3 | [MVI core](tasks/roadmap/03-mvi-core-todo.md) | Tested store, reducer, effects |
| 4 | [Contracts](tasks/roadmap/04-api-security-contracts-todo.md) | Mock API scenarios and token-store contract |
| 5 | [Shells](tasks/roadmap/05-navigation-shells-todo.md) | Tabs, back stacks, route guards |
| 6 | [Auth](tasks/roadmap/06-auth-slice-todo.md) | Login, signup, logout |
| 7 | [Catalog](tasks/roadmap/07-catalog-slice-todo.md) | List, product details, paging, cache |
| 8 | [Cart and wishlist](tasks/roadmap/08-cart-wishlist-todo.md) | Line math and saved products |
| 9 | [Checkout and orders](tasks/roadmap/09-checkout-orders-todo.md) | Place order and order history |
| 10 | [Profile and links](tasks/roadmap/10-profile-offline-links-todo.md) | Profile, deep links, offline catalog |
| 11 | [CI](tasks/roadmap/11-ci-quality-gates-todo.md) | Automated quality gates |

Library modules for Ktor, SQLDelight, and Koin wait until [ADR 0015](decisions/0015-ktor-client.md), [ADR 0010](decisions/0010-sqldelight.md), and [ADR 0011](decisions/0011-koin.md) are `Accepted`.

The first product slice that a person can use is phase 6, on top of phases 1–5. Catalog through profile follow one bounded context at a time.
