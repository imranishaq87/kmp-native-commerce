# 0005. Use a pure reducer and a command channel

**Status:** Accepted

## Context

A ViewModel that both mutates state and calls repositories hides transitions inside coroutines. iOS has no `androidx.lifecycle.ViewModel`. `StateFlow.update` may rerun its lambda, so commands launched from inside `update` can fire twice.

## Decision

Screen behavior lives in a shared store. A pure reducer returns the next state, commands, and one-shot effects. The store applies the reducer under a mutex, then runs commands and sends effects on a `Channel`. Android `ViewModel` and SwiftUI only own lifecycle and rendering.

## Consequences

Reducer tests need no coroutine. Async behavior is tested at the store. Effects are not stored in state. The spec is [MVI](../reference/mvi.md).
