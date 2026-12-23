# 0009. Represent money as minor units

**Status:** Accepted

## Context

Binary floating point cannot represent common currency amounts exactly. `BigDecimal` is awkward on Kotlin/Native and is unnecessary when every amount is an integer number of minor units.

## Decision

`Money` is a `Long` minor-unit amount plus an ISO-4217 currency code. Mappers reject an unknown code and a negative price. Totals stay in minor units until the UI formats them.

## Consequences

Cart arithmetic is integer arithmetic and is testable without a formatter. Currencies with a non-100 minor unit must be handled by the formatter using the currency code, not by assuming cents. Mixed-currency carts fail rather than convert.
