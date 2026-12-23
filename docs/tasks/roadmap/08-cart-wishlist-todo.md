# 08. Cart and wishlist

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Deliver cart line math, quantity changes, and wishlist membership on both platforms, without a feature-to-feature dependency.

## Scope

`:feature:cart` and `:feature:wishlist` layers and UIs. The shell passes `CartProductSnapshot` from catalog. Decide and record whether logout clears the local cart.

## Dependencies

Phase 7. ADR 0003 and ADR 0009.

## Acceptance criteria

- Given two lines in one currency, when totals are calculated, then the sum uses minor units and matches the domain test.
- Given mixed currencies, when a line is added, then the domain returns an error and the cart is unchanged.
- Given quantity zero, when the change is reduced, then the line is removed.
- Given a product added from details, when the cart opens, then the snapshot title and price are shown and the cart module does not depend on catalog.
- Given a wishlist toggle, when it succeeds, then membership is reflected in wishlist state.

## Files and modules

Cart and wishlist feature layers, Android feature modules, iOS views.

## Tests required

Cart total tests, mixed-currency test, reducer tests, mapping tests, UI tests for empty cart and a populated cart. Record commands and results.

## Completion

Not started.
