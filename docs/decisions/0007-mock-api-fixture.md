# 0007. Treat the mock API as a fixture

**Status:** Accepted

## Context

The app needs realistic responses before a backend exists. A mock that is described as a server invites false claims about authentication and authorization.

## Decision

Feature data modules depend on internal API interfaces. The first implementation is an in-process fixture with fixed scenarios, delays, and errors. A remote implementation can replace it in `:bootstrap` without changing presenters.

## Consequences

The fixture can simulate latency, empty pages, timeouts, and HTTP failures. It does not authenticate a person or protect a payment. The behavior is specified in [mock API](../reference/mock-api.md).
