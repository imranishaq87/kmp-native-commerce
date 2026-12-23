# 10. Profile, offline catalog, and deep links

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Deliver profile read and update, cached catalog display, and deep links into product and order details.

## Scope

`:feature:profile` layers and UIs. Offline catalog behavior from the product-quality spec. Deep-link handling on both platforms using the shared parser.

## Dependencies

Phase 9. ADR 0010 accepted before cached catalog is claimed. ADR 0014 accepted before a public host is registered.

## Acceptance criteria

- Given a signed-in user, when profile loads, then name and email are shown from presentation state.
- Given a cached catalog and a failed refresh, when the list is shown, then cached rows remain and freshness is `Cached`.
- Given no cache and no network, when the catalog opens, then the failed offline state is shown.
- Given a product deep link and a valid session, when the app opens, then product details are shown.
- Given the same link and no session, when login succeeds, then the pending product route opens once.

## Files and modules

Profile feature layers and UIs, catalog cache path, platform deep-link entry points.

## Tests required

Profile reducer and mapper tests, cache freshness tests, deep-link and pending-route tests on both platforms. Record commands and results.

## Completion

Not started.
