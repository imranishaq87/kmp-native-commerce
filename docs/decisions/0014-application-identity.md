# 0014. Set application identity and OS floors

**Status:** Accepted

Owner accepted these provisional values on 2026-12-23. The skeleton compiles against compile SDK 37.1 because the Compose libraries require it. `targetSdk` stays 36 until a release decision.

## Context

Gradle, the Android manifest, and the Xcode project need one application id, one Kotlin namespace, and minimum OS versions. Deep links also need a host. None of these were specified in the repository.

## Decision

The provisional values, pending owner confirmation, are:

- Namespace and application id: `dev.imranishaq.commerce`
- Android `minSdk` 26, `targetSdk` and `compileSdk` the current stable Android SDK at the time the skeleton is built
- iOS deployment target 16.0
- Deep-link host `commerce.imranishaq.dev`, used only after the owner confirms that host is controlled

The namespace is a single Gradle property so it can change before the first release.

## Consequences

Phase 1 can compile against these values only after this record is accepted or replaced. App Links and Associated Domains are not configured against an unconfirmed host.
