# Tasks

## Current objective

The owner approved fixing the reproduced bugs and then rebuilding the UI on both platforms. The owner then asked for size and color options through cart, checkout, and orders. All of it is committed on the local branch `feature/native-ui-and-variants` and waits for owner review. The branch is not pushed.

## Active phase

UI rebuild and product variants review. The CI workflow is on `main`. It has not run on this branch.

## Open questions

Brand font and checkout outbox stay deferred. Provisional application identifiers remain in `gradle.properties`. Logout keeps the local cart and wishlist for the same shopper. A later login with a different email clears cart, wishlist, and local orders.

## Fix lanes

- Dev: bug fixes and native UI rebuild, and product variants awaiting review
- Beta:
- Stable:

## Task log

| Task | Status | Parent |
|---|---|---|
| [01-governance](tasks/foundation/01-governance-blocked.md) | blocked | foundation |
| [02-handover](tasks/foundation/02-handover-doing.md) | doing | foundation |
| [01-gradle-skeleton](tasks/roadmap/01-gradle-skeleton-todo.md) | done | roadmap |
| [02-design-tokens](tasks/roadmap/02-design-tokens-todo.md) | done | roadmap |
| [03-mvi-core](tasks/roadmap/03-mvi-core-todo.md) | done | roadmap |
| [04-api-security-contracts](tasks/roadmap/04-api-security-contracts-todo.md) | done | roadmap |
| [05-navigation-shells](tasks/roadmap/05-navigation-shells-todo.md) | done | roadmap |
| [06-auth-slice](tasks/roadmap/06-auth-slice-todo.md) | done | roadmap |
| [07-catalog-slice](tasks/roadmap/07-catalog-slice-todo.md) | done | roadmap |
| [08-cart-wishlist](tasks/roadmap/08-cart-wishlist-todo.md) | done | roadmap |
| [09-checkout-orders](tasks/roadmap/09-checkout-orders-todo.md) | done | roadmap |
| [10-profile-offline-links](tasks/roadmap/10-profile-offline-links-todo.md) | done | roadmap |
| [11-ci-quality-gates](tasks/roadmap/11-ci-quality-gates-todo.md) | blocked | roadmap |
