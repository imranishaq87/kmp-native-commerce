# 0012. Store tokens behind SecureTokenStore

**Status:** Accepted

## Context

An access token in preferences, logs, or source control is readable by other apps and by anyone with the repository. Android and iOS protect secrets differently.

## Decision

All token reads and writes go through `SecureTokenStore`. Android encrypts with a key held in the Android Keystore. iOS stores the token in the Keychain, accessible when unlocked on this device only. A third-party storage library is not selected.

## Consequences

Feature code never sees the platform storage API. Tests use an in-memory fake. The mock token is not a credential. Details are in [security](../reference/security.md).
