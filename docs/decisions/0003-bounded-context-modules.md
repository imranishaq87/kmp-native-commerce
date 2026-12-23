# 0003. One module group per bounded context

**Status:** Accepted

## Context

Login and signup share a session. Home and product details share the product read model. Making every screen its own Gradle graph would duplicate those contracts or create feature-to-feature dependencies.

## Decision

The bounded contexts are auth, catalog, cart, wishlist, checkout, orders, and profile. A feature module does not depend on another feature module. The app shell connects them by passing values across intents.

Home is the catalog root. Product details stay in catalog until a write-side product aggregate would force the list to recompile. The tab bar is platform shell code.

## Consequences

The screen list and the module list differ on purpose. Cross-feature types such as a cart line snapshot are owned by the feature that stores them. The shell is the only place that sees two features at once.
