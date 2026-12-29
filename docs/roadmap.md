# Roadmap

Phases 0 to 10 are built. Phase 11 is partly done: the workflow exists but is switched off, and the other quality gates are not set up. The task files keep their original names and text as a record of the plan. The current state is in [tasks](tasks.md).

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

## Ideas for later

None of these is built. The order is the owner's choice.

- Handle a session that expires while the app is open
- Automated UI tests on both platforms
- Tests for the wishlist, orders, and profile stores, and for the repositories
- Accessibility review with TalkBack and VoiceOver
- Tablet and iPad layouts
- Signed release builds
- A real server for accounts, orders, and payment
