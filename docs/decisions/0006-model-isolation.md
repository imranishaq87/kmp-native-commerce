# 0006. Keep four model layers

**Status:** Accepted

## Context

Commerce payloads change independently of how a price is displayed. Passing DTOs into SwiftUI or Compose ties both UIs to the wire format.

## Decision

Map API DTO to domain, domain to presentation, and presentation to native view text. Format currency and dates in the UI. Carry error codes, not sentences, below the UI.

## Consequences

Mappers are mandatory at each boundary. A label change does not touch domain tests. The mapping table is [data mapping](../reference/data-mapping.md).
