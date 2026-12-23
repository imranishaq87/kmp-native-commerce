# Coding standards

These thresholds are the ones the Kotlin toolchain in this project's skill baseline already uses, plus the Swift mirrors of the same numbers. They are review limits, not aesthetic guesses. Generated code, SQLDelight, and lockfiles are excluded.

## Kotlin

| Rule | Limit | Why this number |
|---|---|---|
| Line length | 120 | [kotlinlang.org coding conventions](https://kotlinlang.org/docs/coding-conventions.html). The Android style guide says 100. This project follows the Kotlin language site and Ktlint's usual `.editorconfig`, and records the deviation here. |
| Function length | 60 lines | Detekt `LongMethod`. A function past a screenful is doing more than one job. |
| Cyclomatic complexity | 15 | Detekt `CyclomaticComplexMethod`. A sealed-intent `when` is tabular, so the limit is 15 rather than McCabe's stricter warning of 10. Past 15, split the reducer by region of state. |
| Class length | 400 lines | Detekt `LargeClass`. Several 60-line functions fit; unbounded growth does not. |
| File length | 400 lines | One primary type per file. The file cap matches the class cap so a contract file cannot hide a god object. |
| Function parameters | 6 | Detekt `LongParameterList`. More than that should be a parameter object. |
| Constructor parameters | 7 | Same rule, with room for a dispatcher provider plus the collaborators a store needs. |
| Functions per class | 15 | Detekt `TooManyFunctions`. |

Ktlint formats. Detekt enforces the table with `maxIssues: 0`. `allWarningsAsErrors` turns on in the CI task once the build is warning-clean, not on the first commit that creates the build.

Names follow the [Android Kotlin style guide](https://developer.android.com/kotlin/style-guide): `PascalCase` types, `camelCase` functions, `SCREAMING_SNAKE` constants only for real constants. Packages match directories. Package root is the namespace in [ADR 0014](../decisions/0014-application-identity.md).

Use cases are one class with `operator fun invoke`. Repository implementations and DTOs are `internal`. Interfaces are preferred to abstract classes that only declare abstract members.

## Swift

When `iosApp` exists, SwiftFormat or `swift-format` formats Swift, and SwiftLint warns at the same limits: line length 120, function body 60, type body 400, cyclomatic complexity 15. One set of numbers keeps review consistent across the two languages. SwiftLint's defaults differ; the project config sets these explicitly rather than inheriting a second standard.

Types are `PascalCase`. Views that render a screen are named `CatalogHomeView`. Token mappings live in `DesignSystem`.

## Dependencies

Versions live in `gradle/libs.versions.toml`. A new library needs an accepted ADR before it is added. Gradle dependency verification metadata is generated in the CI phase, after dependencies exist.

## Tests

Kotlin test names are backtick sentences: `` `second submit while loading emits no command` ``. Files end in `Test`. Shared tests sit in `commonTest`. Android UI tests sit in `androidTest` or the UI module's test source set. Swift tests use `XCTest` method names that read as sentences.

## Comments

Comments explain a constraint the next reader cannot see in the types. They do not restate the architecture pages.
