# Auth boundary

Login and signup are one bounded context, `:feature:auth`. They are separate screens and separate stores. They are not separate Gradle module groups.

## Why they stay together

Both screens create the same session. A successful login and a successful signup each validate credentials, call an auth repository, persist the access token through `SecureTokenStore`, and move `SessionState` to `Authenticated`. Logout and expiry reverse that same session.

If login and signup were separate features, one of these would follow:

- both modules would depend on a third session module, which is the auth context under another name
- one feature would depend on the other, which the dependency rule forbids
- each feature would persist the token and update session state on its own, which duplicates the aggregate

The shared work is the session, the token write, and the credential rules. The screens differ in the fields they collect and the repository call they make. That difference is two stores inside one presenter module, not two features.

## What is shared

| Concern | Owner |
|---|---|
| Email and password rules | `:feature:auth:domain` |
| `AuthRepository` login and signup | `:feature:auth:api` and `:feature:auth:data` |
| Token persistence and session state | auth use cases, using `:core:security` |
| Login state and intents | login store in `:feature:auth:presenter` |
| Signup state and intents | signup store in `:feature:auth:presenter` |
| Login and signup screens | `:android:feature:auth` and the iOS auth views |

The auth UI module may contain both screens. The navigation shell shows one or the other. Neither screen writes the token itself.

## What stays outside auth

Profile fields, addresses, and order history are not session creation. They belong to `:feature:profile` and `:feature:orders`. Those features read session state through the shell and `:core` session observation. They do not depend on `:feature:auth`.

Catalog, cart, and checkout likewise do not depend on auth. A protected route is redirected by the shell guard. See [navigation](navigation.md) and [bootstrap](bootstrap.md).

## When this would be split

Split signup only if it gains an independent aggregate, such as a multi-step merchant onboarding that does not create the shopper session. A second form on the same session is not that case.

Linked from [module inventory](module-inventory.md) and [ADR 0003](../decisions/0003-bounded-context-modules.md).
