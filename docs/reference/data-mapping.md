# Data mapping

Four representations stay distinct. A change to an API field stops at the mapper unless the product meaning changed.

```text
API DTO  →  domain model  →  presentation model  →  native view
```

DTOs and JSON live in feature `:data` and are `internal`. Domain types live in `:model` modules. Presentation types live in `:presenter`. The view formats strings.

## Where values live

| Concern | DTO | Domain | Presentation | UI |
|---|---|---|---|---|
| Identity | `String` | `@JvmInline value class` | same value class | string only inside a URL builder |
| Money | `priceMinor: Long`, `currency: String` | `Money` | `Money` | locale currency string |
| Quantity | `Int` | `Quantity` with a positive range | `Quantity` plus `canIncrement` | numeral |
| Instant | ISO-8601 `String` | `kotlinx.datetime.Instant` | `Instant` | locale date string |
| Freshness | absent | `Freshness.Network` or `Cached(savedAt)` | same | "Updated …" from `savedAt` |
| Page | `items`, `page`, `pageSize`, `totalCount` | `Page<T>` | `Page<Presentation>` | list plus trailing progress |
| Field error | `field`, `code` strings | `FieldError` code | code on that field | localized string |
| Failure | HTTP status and body | `AppError` sealed type | phase `Failed(AppError)` | title and retry |

`Money` is minor units and an ISO-4217 code ([ADR 0009](../decisions/0009-minor-unit-money.md)). Mappers reject an unknown currency code or a negative minor amount for a price. They do not correct it silently.

Relative phrases ("yesterday") are built in the UI from `Instant` and the user locale. Shared code does not prebuild them.

## Mapping ownership

| Boundary | Function | Module |
|---|---|---|
| JSON to DTO | Serializer | `:data` |
| DTO to domain | `internal` mapper | `:data` |
| Domain to DTO | `internal` mapper, writes only | `:data` |
| Domain to presentation | mapper called by the reducer result path | `:presenter` |
| Presentation to view text | formatter | Android or iOS UI |

Repository functions return domain types or `AppError`. Use cases see those types. Presenters see use-case results.

SQLDelight rows are DTOs as well. They are mapped at the data-source boundary, in the same module.

## Errors

`AppError` is a sealed type in `:core:model`: `Offline`, `Timeout`, `Unauthorized`, `Validation(List<FieldError>)`, `NotFound`, `Unexpected`.

The network layer classifies transport failures. The feature mapper classifies HTTP bodies. The presenter copies the domain error into the screen phase. The UI chooses the sentence.

Validation codes are stable identifiers such as `email.invalid` and `password.tooShort`. Copy lives in Android `strings.xml` and iOS `String Catalog` entries. The mock and a future server both emit those codes.

## Cart snapshot

Adding a product to the cart copies `CartProductSnapshot` (id, title, `Money`) at that moment. The cart later shows the snapshot. It does not read the catalog module. Stock is not part of the snapshot, because it changes. The cart asks `StockSource` when it opens, when a new line arrives, and before checkout. A future sync can refresh the snapshot from the API inside `:feature:cart:data`.

## Serialization

kotlinx.serialization is the JSON library once [ADR 0015](../decisions/0015-ktor-client.md) is accepted, because Ktor's client uses it. Unknown JSON keys are ignored. Missing required keys fail the mapper with `Unexpected` and a non-sensitive log event.
