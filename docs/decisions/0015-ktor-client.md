# 0015. Use Ktor 3 as the HTTP client

**Status:** Accepted

Owner accepted this default on 2026-12-23.

## Context

The remote API, when it exists, needs a Kotlin Multiplatform HTTP client with coroutines, timeouts, and JSON. The mock must sit behind the same repository boundary as that client.

## Decision

If accepted, `:core:network` uses Ktor 3 and kotlinx.serialization. Feature `:data` modules own their DTOs. The mock implements the same internal API interfaces and does not require Ktor to run feature tests.

## Consequences

One client configuration covers timeouts and error classification. Engine setup differs on Android and iOS. Until this record is `Accepted`, no Ktor dependency is added.
