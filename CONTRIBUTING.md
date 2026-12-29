# Contributing

Thank you for your interest. This is a personal portfolio project, so replies may take a while.

The project uses the [Apache License 2.0](LICENSE). Unless you say otherwise, a contribution you submit is under the same license, as its section 5 describes. Only submit work you have the right to share.

## Report a bug or suggest something

Use the [issue forms](https://github.com/imranishaq87/kmp-native-commerce/issues/new/choose). First check the [known issues](docs/tasks/foundation/02-handover-doing.md#known-issues). Report security problems as described in [SECURITY.md](SECURITY.md), not in a public issue.

## Set up

Follow the [build guide](docs/development.md). No keys or accounts are needed.

## Make a change

1. Agree on the change in an issue.
2. Create a branch from `main`.
3. Keep the change small and about one thing.
4. Follow the rules below and add tests for shared logic.
5. Run the checks, then open a pull request and fill in the template.

### Rules that keep the project in shape

- Shared code has no Compose, SwiftUI, Android view, or UIKit imports.
- A feature never depends on another feature.
- A screen renders state and sends intents. Business rules belong in shared Kotlin.
- DTOs and repository implementations stay `internal` to `:data`.
- Screens are changed on both platforms, unless the issue is about one of them.
- A new library or a new module needs a [decision record](docs/reference/decision-index.md) first.
- Never commit secrets, signing files, `.env`, or `local.properties`.

The details are in [feature layers](docs/reference/feature-layers.md) and [coding standards](docs/reference/coding-standards.md).

### Checks

```bash
./gradlew allTests testAndroidHostTest :androidApp:assembleDebug
```

Build the `iosApp` scheme in Xcode too. GitHub Actions is switched off at the moment, so these local results matter. Say in the pull request what you ran and what you did not.

### Commit messages

One line that says what the change does, in the style of the existing history: `Keep the delivery address when going back to the cart.`

### AI coding agents

Agents follow [AGENTS.md](AGENTS.md). The person who opens the pull request is responsible for its content.
