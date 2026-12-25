# Mock API

The mock is an in-process implementation of the same internal API interfaces the remote implementation will use. Feature presenters and use cases bind to repositories, not to the mock. Replacing it is a `:bootstrap` binding change.

Sign-in always uses it. The catalog, stock, and order check use the online [store API](store-api.md), and use this fixture only when `storeFixture` is set in `:bootstrap`.

This fixture does not authenticate a person, authorize an action, or protect a payment. See [security](security.md).

## Contracts

Each feature `:data` module owns its request and response DTOs. Example shapes the auth and catalog tasks must implement:

| Operation | Request | Success body |
|---|---|---|
| Login | email, password | `accessToken`, `expiresInSeconds`, user id, display name |
| Signup | name, email, password | same as login |
| Product page | `page`, `pageSize` | `items`, `page`, `pageSize`, `totalCount` |
| Product | product id or variant id | product fields, including `priceMinor`, `currency`, `options`, and `variants` |
| Stock | variant ids | `variantId` and `available` for each id |
| Place order | cart id, address id, shipping id | order id and total |

### Variants

`options` lists what the shopper chooses, each with a `name` and its `values` in display order. `variants` lists what can be bought. A variant has an `id`, one entry in `values` for each option in the same order, its own `priceMinor`, `imageKey`, and `inStock`, and an optional `compareAtMinor`. The product's `priceMinor` is the lowest variant price.

A product with nothing to choose sends both lists empty. The mapper then creates one variant with the product id, so every later layer handles variants only. A variant with the wrong number of values or an invalid price is dropped.

A cart line, checkout line, and order line copy the variant id, label, price, and image. Two variants of one product are two lines. The wishlist saves the product, not a variant.

### Stock

The stock fixture returns zero for a sold-out or unknown variant and 20 for the rest, except `sku-11-natural-large` with 3 and `sku-4-forest` with 2, so the limits can be seen in the app. The levels are fixed. Placing an order does not lower them.

The app checks stock before it places an order, but only a server can reserve it. A real place-order endpoint must check again and refuse an order it cannot fill.

`accessToken` for the mock is the literal `mock.access.<scenario>`. `expiresInSeconds` is 3600 in the success scenario.

Pagination is 1-based. Default `pageSize` is 8, so the 13 fixture products fill two pages. A page past the end returns an empty `items` array and the same `totalCount`. An empty catalog returns `items: []` and `totalCount: 0`.

## Scenarios

The test or the debug binding selects one scenario. Production-shaped bindings of the mock use `Success`. Delays are fixed so tests can advance a scheduler.

| Scenario | Behavior |
|---|---|
| `Success` | 200 after 200 ms |
| `Empty` | 200 with an empty page after 200 ms |
| `Unauthorized` | 401 after 200 ms |
| `Validation` | 422 with field codes after 200 ms |
| `Server` | 500 after 200 ms |
| `Timeout` | suspends until the caller cancels |
| `Slow` | 200 after 1500 ms |

## Retry

Idempotent reads retry twice on timeout and on 503, with 200 ms then 400 ms of delay, and only while the coroutine is active. Login, signup, cart mutation, and place-order do not retry. A retried place-order could create a second order once a real server exists, so the client shows the failure and waits for the user.

## Errors the repository surfaces

| Transport or HTTP | `AppError` |
|---|---|
| No connection | `Offline` |
| `Timeout` scenario or client timeout | `Timeout` |
| 401 | `Unauthorized` |
| 422 | `Validation` |
| 404 | `NotFound` |
| Other | `Unexpected` |

## Tests

Contract tests parse fixture JSON into DTOs and fail when a required field is absent. Mapper tests cover each scenario above. A repository test injects the fake and asserts the `AppError`. Those tests arrive in [phase 4](../tasks/roadmap/04-api-security-contracts-todo.md) for the shared envelope, and again with each feature slice for that feature's fixtures.

Latency in the running app uses the same fake with a test dispatcher replaced by real time. The UI shows `Loading` until the delay completes. `Slow` is how the progress state is checked manually.
