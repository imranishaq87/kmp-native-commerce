# Decision index

Records use the Nygard shape: context, decision, consequences. Accepted records stay; a reversal is a new numbered file. API tables live in the reference pages, not in these files.

| ADR | Status | Decision |
|---|---|---|
| [0001](../decisions/0001-native-ui-toolkits.md) | Accepted | Compose on Android, SwiftUI on iOS |
| [0002](../decisions/0002-native-navigation-shells.md) | Accepted | Platform navigation shells, shared route values |
| [0003](../decisions/0003-bounded-context-modules.md) | Accepted | Bounded contexts, no feature-to-feature dependencies |
| [0004](../decisions/0004-feature-layer-modules.md) | Accepted | Separate Gradle modules per layer when a feature is built |
| [0005](../decisions/0005-mvi-store.md) | Accepted | Pure reducer, commands, one-shot effects |
| [0006](../decisions/0006-model-isolation.md) | Accepted | DTO, domain, presentation, and UI stay separate |
| [0007](../decisions/0007-mock-api-fixture.md) | Accepted | Mock API is a replaceable fixture |
| [0008](../decisions/0008-design-tokens.md) | Accepted | Shared tokens, native components |
| [0009](../decisions/0009-minor-unit-money.md) | Accepted | Money is minor units plus a currency code |
| [0010](../decisions/0010-sqldelight.md) | Accepted | SQLDelight for the local database |
| [0011](../decisions/0011-koin.md) | Accepted | Koin for dependency injection |
| [0012](../decisions/0012-secure-token-store.md) | Accepted | Token access goes through `SecureTokenStore` |
| [0013](../decisions/0013-swift-state-bridge.md) | Accepted | Hand-written Swift `StateFlow` collector |
| [0014](../decisions/0014-application-identity.md) | Accepted | Provisional application id and OS floors |
| [0015](../decisions/0015-ktor-client.md) | Accepted | Ktor 3 as the HTTP client |
| [0016](../decisions/0016-demo-store-api.md) | Accepted | mock.shop as the demo store API |
| [0017](../decisions/0017-coil.md) | Accepted | Coil for Android product photos |

Linked from [architecture](../architecture.md).
