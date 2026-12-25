# 0016. Use mock.shop as the demo store API

**Status:** Accepted

The owner chose this service on 2026-12-25. It replaces the catalog and order part of [ADR 0007](0007-mock-api-fixture.md). Sign-in is still the in-process fixture.

## Context

The template has no server. The bundled fixture never used the network, so loading, failure, and paging were only simulated. Public dummy APIs were tried on 2026-12-25. DummyJSON has 194 products and test sign-in, but no sizes or colors. mock.shop is Shopify's public demo of its Storefront API. It has 29 clothing products with sizes, colors, photos, and stock counts, and needs no key.

## Decision

Catalog, stock, and the check before an order use the Shopify Storefront API at `https://mock.shop/api`, through a small GraphQL client over Ktor in `:core:network`. The fixture stays, as an offline choice in `:bootstrap`.

## Consequences

The apps need a network for their first start. A store on Shopify can be connected by changing the address and adding its public token. Another backend needs its own `CatalogApi` and `OrderApi`. The demo service belongs to Shopify and can change or stop. It cannot take a payment or keep an order, so orders are still saved on the device. The details are in [store API](../reference/store-api.md).
