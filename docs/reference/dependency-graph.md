# Dependency graph

Gradle project dependencies are the enforcement mechanism. `internal` visibility is the second line. Detekt import rules, added with the quality task, are the third.

## Allowed direction

```text
:core:model
    ↑
:core:mvi  :core:navigation  :core:designsystem  :core:security
    ↑
:feature:*:model → :feature:*:api → :feature:*:domain
                         ↘
                          :feature:*:data → :core:network :core:database :core:security
:feature:*:domain → :feature:*:presenter → :core:mvi :core:navigation
:core:designsystem → :android:designsystem → :android:feature:*
:feature:*:presenter → :android:feature:*
:android:feature:* + :android:navigation → :androidApp
:feature:*:data → :bootstrap → :androidApp and the iOS framework
```

`:feature:*:data` depends on that feature's `:api`, never on its `:domain` or `:presenter`. Per-layer allowed dependencies and public APIs are in [feature layers](feature-layers.md).

Use `api()` when a consumer must see the types. `:presenter` exports its contract to Android UI with `api(project(":feature:<name>:presenter"))` only if those types must appear in the UI module's public signatures. Otherwise `implementation` is enough. `:bootstrap` depends on `:data` with `implementation`, so repository implementations are not re-exported to app source.

## Auth slice

```mermaid
flowchart BT
  model["core:model"]
  mvi["core:mvi"]
  nav["core:navigation"]
  net["core:network"]
  sec["core:security"]
  api["feature:auth:api"]
  domain["feature:auth:domain"]
  data["feature:auth:data"]
  presenter["feature:auth:presenter"]
  ui["android:feature:auth"]
  theme["android:designsystem"]
  tokens["core:designsystem"]
  shell["android:navigation"]
  app["androidApp"]
  boot["bootstrap"]
  api --> model
  domain --> api
  data --> api
  data --> net
  data --> sec
  presenter --> domain
  presenter --> mvi
  presenter --> nav
  ui --> presenter
  ui --> theme
  theme --> tokens
  shell --> nav
  app --> ui
  app --> shell
  boot --> data
  app --> boot
```

Catalog, cart, wishlist, checkout, orders, and profile repeat this shape. They do not gain edges to each other. `:core:database` joins `:data` only after [ADR 0010](../decisions/0010-sqldelight.md).

## Dependency rules the build must keep

- Core modules depend on other core modules only, and only in the direction above.
- A feature layer depends on its own lower layer and on core.
- Platform UI depends on that feature's `:presenter`, `:android:designsystem`, and `:core:navigation`.
- `:bootstrap` is the production module that depends on `:data`.
- `:androidApp` calls `bootstrap.start()` and hosts the navigation shell.
- `:core:testing` appears only in test configurations.

## Configurations

Feature UI modules do not declare Ktor, SQLDelight, or Keystore dependencies. Those stay on `:data`, `:core:network`, `:core:database`, and `:core:security`.

Version numbers live in `gradle/libs.versions.toml`. Module build files use the version catalog and convention plugins. That wiring is [phase 1](../tasks/roadmap/01-gradle-skeleton-todo.md).
