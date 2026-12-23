# 07. Catalog slice

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Deliver the home catalog, paging, empty and error states, and product details on both platforms.

## Scope

`:feature:catalog` layers and both UIs. Cache reads if ADR 0010 is accepted and the database module exists. Search cancellation if search is included in this slice; otherwise search is named as out of scope in the task update before work starts.

## Dependencies

Phase 6. ADR 0009 for prices.

## Acceptance criteria

- Given the success scenario, when the first page loads, then 20 items or fewer are shown and the next page loads on demand.
- Given the empty scenario, when load completes, then the empty state is shown.
- Given a failed first load with no cache, when the error is shown, then retry reloads.
- Given a product id, when details open, then price is formatted from `Money` in the UI and the DTO is not passed to the view.
- Given a new search query, when the previous query is in flight, then the previous result does not replace the newer one.

## Files and modules

`:feature:catalog` layers, `:android:feature:catalog`, iOS catalog views, `:core:database` only if ADR 0010 is accepted.

## Tests required

Paging, mapper, reducer phases, search cancellation, Android and iOS UI phase tests. Record commands and results.

## Completion

Not started.
