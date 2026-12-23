# 09. Checkout and orders

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Deliver checkout validation, mock order placement, and order history on both platforms.

## Scope

`:feature:checkout` and `:feature:orders`. Payment is a mock method id. Raw card numbers are out of scope. Place-order does not auto-retry.

## Dependencies

Phase 8. ADR 0007.

## Acceptance criteria

- Given an empty cart, when checkout opens, then place-order is unavailable.
- Given a valid checkout, when place-order is submitted twice, then one command runs.
- Given the timeout scenario, when place-order fails, then the user sees the error and no second automatic attempt is made.
- Given a successful placement, when the orders tab opens, then the new order is listed with a formatted total.
- Given offline, when place-order is attempted, then the order is not queued.

## Files and modules

Checkout and orders feature layers, Android feature modules, iOS views.

## Tests required

Validation, single-flight, no-retry, mapper, and UI tests for success and failure. Record commands and results.

## Completion

Not started.
