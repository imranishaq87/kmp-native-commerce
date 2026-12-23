# 03. MVI core

**Date:** 2026-12-23
**Status:** done
**Parent:** roadmap

## Objective

Implement the shared store, reducer contract, mutex, command execution, and effect channel, and prove them with tests.

## Scope

`:core:mvi` only. No feature screen. Android and iOS lifecycle adapters wait for the first screen slice, except a minimal collector if ADR 0013 is accepted and needed to compile the bridge.

## Dependencies

Phase 1. ADR 0005.

## Acceptance criteria

- Given a reducer, when an intent is reduced, then the test asserts state, commands, and effects without a coroutine.
- Given a submit already in `Loading`, when submit is reduced again, then no second command is returned.
- Given a running command, when `close()` is called, then a late result does not change state.
- Given an effect, when a collector is attached after the effect was sent, then the effect is delivered once.
- Given two concurrent dispatches, when both reduce, then the second sees the state written by the first.

## Files and modules

`:core:mvi`, `:core:testing` if a fake dispatcher is introduced there.

## Tests required

The cases in the acceptance criteria, using `runTest` and a test dispatcher. Record the command and the result.

## Completion

Implemented in `:core:mvi`. Waiting for owner approval.

```text
./gradlew :core:mvi:allTests :core:mvi:compileAndroidMain :core:mvi:compileKotlinIosArm64
BUILD SUCCESSFUL
```

Android host tests: 8 passed. iOS simulator tests: 8 passed.
