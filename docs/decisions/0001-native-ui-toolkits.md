# 0001. Use native UI toolkits

**Status:** Accepted

## Context

The product requirement is a serious Android app and a serious iOS app. Compose Multiplatform would put one UI toolkit on both, which conflicts with that requirement.

## Decision

Android UI is Kotlin and Jetpack Compose. iOS UI is Swift and SwiftUI. Shared modules do not depend on Compose Multiplatform UI.

## Consequences

Components and screens are implemented twice, from the same tokens and the same state. A single preview toolchain does not cover iOS. The shared presenter stays free of UI imports, which keeps its tests on the JVM.
