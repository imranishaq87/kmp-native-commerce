# 06. Auth slice

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Deliver login, signup, and logout on Android and iOS against the mock API, with shared validation and session state.

## Scope

`:feature:auth` layer modules, `:android:feature:auth`, and the iOS auth views. Token persistence through `SecureTokenStore`. No catalog content beyond the empty home tab.

## Dependencies

Phases 2 through 5. ADRs 0005, 0006, 0007, and 0012.

## Acceptance criteria

- Given invalid email or a short password, when the field is submitted, then the reducer returns the field code and no login command.
- Given a valid form, when submit is tapped twice quickly, then one login command runs.
- Given the success scenario, when login completes, then the token is stored and the shell opens the pending route or home.
- Given the unauthorized scenario, when login completes, then the screen shows the error phase and stores no token.
- Given logout, when it completes, then the token is cleared and back cannot return to the tab shell.
- Given both platforms, when the same intents are sent, then the shared state matches.

## Files and modules

`:feature:auth:model`, `:api`, `:domain`, `:data`, `:presenter`, `:android:feature:auth`, iOS auth views, bootstrap bindings.

## Tests required

Domain validation, reducer, cancellation of an in-flight login on `close()`, DTO mapping, mock scenarios, Android UI phase tests, iOS bridge and view tests, and the token-storage checks in the testing strategy. Record commands and results.

## Completion

Not started.
