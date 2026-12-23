# 04. API and security contracts

**Date:** 2026-12-23
**Status:** blocked
**Parent:** roadmap

## Objective

Implement the shared network envelope, mock scenarios, error classification, and the `SecureTokenStore` contract with fakes.

## Scope

`:core:network` after ADR 0015 is accepted. `:core:security` interface, in-memory fake, and platform actuals if the skeleton can compile them. No login screen.

## Dependencies

Phase 1. ADR 0015 accepted before Ktor is added. ADR 0012.

## Acceptance criteria

- Given each mock scenario, when the fixture runs, then delay, status, and body match the mock-API spec.
- Given a timeout or 503 on a read, when retry runs, then it retries twice and then surfaces the error.
- Given place-order or login, when the call fails, then the client does not retry automatically.
- Given the fake token store, when save, read, and clear run, then the values match and clear removes the token.
- Given a log of a token operation, when the message is inspected, then the raw token is absent.

## Files and modules

`:core:network`, `:core:security`, fixture JSON under the test source set.

## Tests required

Contract, retry, mapping-to-`AppError`, and fake-store tests. Platform keystore tests wait for the auth slice if the shells cannot host them yet. Record commands and results.

## Completion

Implemented. Waiting for owner approval.

```text
./gradlew :core:model:allTests :core:security:allTests :core:network:allTests :core:model:compileAndroidMain :core:security:compileAndroidMain :core:network:compileAndroidMain :core:model:compileKotlinIosArm64 :core:security:compileKotlinIosArm64 :core:network:compileKotlinIosArm64 :bootstrap:compileAndroidMain :bootstrap:compileKotlinIosSimulatorArm64
BUILD SUCCESSFUL
```

Network tests: 9 passed on Android host and 9 on the iOS simulator. Security tests: 4 passed on each of those targets.
