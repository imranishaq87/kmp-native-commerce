# Store API

Products, categories, search, stock, and the check before an order come from the Shopify Storefront API. The app uses [mock.shop](https://mock.shop), a public demo that needs no key. [ADR 0016](../decisions/0016-demo-store-api.md) records the choice. Sign-in is still the [fixture](mock-api.md).

## Operations

| Operation | Storefront API | Notes |
|---|---|---|
| Product page | `products` | 8 per page |
| Category page | `collection.products` | The `featured` collection picks the banner and is not listed as a category |
| Search | `search` | With a category as well, the best 50 matches are filtered on the device |
| Product | `product` | |
| Stock | `product.variants` | One request for all products in the cart |
| Check before an order | `cartCreate` | Sends variant ids and quantities only |

## Mapping

- A product id is the number at the end of the Shopify id. A variant id is `<product>-<variant>`, because the demo store cannot look up a variant alone.
- An option value that no variant has is dropped.
- Shopify marks a product without choices with the option value `Default Title`. The app then shows no picker.
- The store pages by cursor. `ShopCatalogApi` keeps the cursor of each next page.
- Prices are in Canadian dollars. The store has no ratings and no sale prices, so the apps hide those parts.

## What the demo store does not do

- It answers an unknown id with a different product. Every answer is compared with the requested id.
- Its cart accepts a sold-out item. The app therefore reads stock before it creates the cart.
- It does not lower stock, take a payment, or keep an order. An order is saved on the device.

## Errors

GraphQL reports failures inside a 200 response. `GraphQlClient` turns them into an `AppError`. A throttled read is retried like a 503. `cartCreate` is never repeated.

## Use another store

For a Shopify store, change `STORE_API_URL` in `CommerceBootstrap.kt` to `https://<store>.myshopify.com/api/<version>/graphql.json`, and pass the public Storefront token to `jsonPost` as the `X-Shopify-Storefront-Access-Token` header. This has not been tried against a real store. Never put an Admin API token in an app.

For another backend, implement `CatalogApi` in `:feature:catalog:data` and `OrderApi` in `:feature:checkout:data`.

To run without a network, set `storeFixture` in `CommerceBootstrap.kt` to `MockScenario.Success`.
