# 0013. Choose the Swift StateFlow bridge

**Status:** Accepted

Owner accepted the hand-written collector on 2026-12-23. The collector itself is added with the first screen slice.

## Context

SwiftUI must observe shared `StateFlow` values and send intents without importing Compose. Kotlin/Native does not give Swift a direct `async` sequence for `StateFlow` without a bridge.

## Decision

The recommendation is a small hand-written collector in the shared framework: subscribe, deliver the current value and later values on the main queue, and cancel on disappear. SKIE and KMP-NativeCoroutines remain alternatives if the hand-written bridge proves too thin for effects and generics.

## Consequences

A hand-written bridge adds no dependency and must be tested on iOS. A library reduces boilerplate and adds a version to track. No bridge is implemented until this record is `Accepted`.
