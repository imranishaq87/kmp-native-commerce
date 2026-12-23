# Offline, accessibility, and localization

## Offline

| Data | First release behavior |
|---|---|
| Catalog list and product | Last successful page is stored after [ADR 0010](../decisions/0010-sqldelight.md). A later failure with a cache shows `Content` or `Empty` plus `Freshness.Cached`. With no cache, the phase is `Failed(Offline)`. |
| Cart and wishlist | Local source of truth on the device. They remain available offline. |
| Checkout | Requires the mock or the future server. Offline shows `Failed(Offline)` and does not queue the order. |
| Auth | A stored unexpired token restores the session. Login itself requires the API. |
| Orders | Last fetched list is shown as cached. Placement is not queued. |

An order outbox is intentionally later. Queuing a payment without server idempotency can double-charge once a real processor exists. Revisit that only with a server idempotency key.

Pull to refresh sets `Refreshing` and keeps the current rows.

## Accessibility

- Interactive targets are at least 48 by 48 dp or points.
- Icons that convey meaning have a content description or Swift accessibility label. Decorative icons are hidden from assistive tech.
- Text uses the type roles and scales with the system text size.
- Phase 2 checks body contrast against WCAG AA before feature screens use the palette.
- Errors are text, not color alone. The field shows the localized message and the control exposes it to accessibility.
- Loading indicators expose a busy state.

## Localization and RTL

User-facing sentences live in Android string resources and an iOS String Catalog. The shared layer stores error codes, `Money`, and `Instant`.

Layout direction follows the locale. Start and end padding are used instead of left and right. The tab order is mirrored by the platform when the locale is RTL.

The first catalogs are English. The resource structure must allow a second locale without moving strings into Kotlin or Swift literals. No second translation is required in the first UI slice.

Currency and dates use the device locale with the currency code from `Money`. A US locale and a EUR amount still show the euro symbol, not a dollar amount.

## Deep links and restoration

Behavior is specified in [navigation](navigation.md) and [MVI concurrency](mvi-concurrency.md).
