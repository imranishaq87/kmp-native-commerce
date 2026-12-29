# Testing strategy

This page is the target. Several of its tests do not exist yet, including every UI test. What exists today is listed in [testing](../testing.md).

## Shared JVM tests

| Kind | What it proves | Where |
|---|---|---|
| Domain | Pricing, quantity, validation, cart totals | feature `:domain` `commonTest` |
| Reducer | Each intent's state, commands, and effects, including the ignored second submit | feature `:presenter` `commonTest` |
| Cancellation | A superseded search does not apply its result; `close()` prevents a late result from writing state | `:core:mvi` and the feature store |
| Repository | Fake API results become domain models or `AppError` | feature `:data` |
| Mapping | DTO fixtures, including missing fields and unknown currency | feature `:data` |
| Mock contract | Scenario table in [mock API](mock-api.md) | feature `:data` |
| Navigation | Parser and session guard | `:core:navigation` |
| Security | Fake store save, read, clear; expiry becomes `Expired` | `:core:security` |

Tests use `runTest` and a test dispatcher. Flow assertions use Turbine where a flow is the subject. Reducer tests call `reduce` directly and do not start coroutines.

A price test must show that line totals use integer minor units and a single currency. Adding an item in a new currency replaces the lines in the old one.

## Android

| Kind | What it proves |
|---|---|
| Compose UI test | A screen renders `Loading`, `Empty`, `Content`, and `Failed` from a fake store and sends the expected intent |
| Navigation test | Tab stacks, back, logout clearing, and a product deep link |

UI tests inject a store fake. They do not call the network.

## iOS

| Kind | What it proves |
|---|---|
| `XCTest` of the Swift bridge | A state emission updates the observed value; disappear cancels collection; an effect is delivered once |
| View tests | The same four phases as Android, against a fake store |
| UI test | Login success reaches the home tab |

Swift tests follow the auth slice, the first slice with a real view.

## Security-sensitive cases

- The Android instrumented test asserts the stored blob differs from the raw token.
- The iOS test asserts the token is in the Keychain item and not in `UserDefaults`.
- A log test, or a code-level redaction test, asserts the token and email are absent from the formatted event.
- Session expiry clears the token and emits the shell redirect.

## What is not required for phase 0

Screenshot baselines, performance benchmarks, and CI runs start in the tasks that introduce those tools. Their absence is not a hidden pass.
