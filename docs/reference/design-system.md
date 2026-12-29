# Design system

`:core:designsystem` owns semantic tokens. `:android:designsystem` maps them to Compose. `iosApp/DesignSystem` maps them to SwiftUI. Feature screens use those components and roles.

The hex values are the initial working palette. Changing a brand color means editing the token module and its two mappings together. Feature modules do not declare a replacement hex, spacing, or radius when a token exists.

A licensed font is unresolved. Until one is chosen, Android uses the platform sans and iOS uses the system font. Roles and sizes stay as specified here.

## Color roles

Every role has a light and a dark value. Text on `accent`, `danger`, and their dark equivalents uses the matching `on*` role.

| Role | Light | Dark |
|---|---|---|
| background | `#F7F7F5` | `#121211` |
| surface | `#FFFFFF` | `#1C1C1A` |
| surfaceVariant | `#EEECEA` | `#2A2A27` |
| textPrimary | `#1A1A1A` | `#F4F3F1` |
| textSecondary | `#5C5A57` | `#C2BFB8` |
| textDisabled | `#8A8884` | `#8A8884` |
| border | `#D9D6D1` | `#3A3936` |
| divider | `#E6E3DE` | `#2E2D2A` |
| accent | `#0F6E56` | `#3DDC97` |
| onAccent | `#FFFFFF` | `#06281F` |
| accentContainer | `#DDEDE5` | `#1D3B30` |
| onAccentContainer | `#0A4C3B` | `#B9F2D6` |
| danger | `#9F2D2D` | `#FFB4AB` |
| onDanger | `#FFFFFF` | `#690005` |
| warning | `#8A5A00` | `#F5C16C` |
| success | `#1F7A4D` | `#8BD5A8` |
| scrim | `#1A1A1A` at 40% | `#000000` at 60% |

Text pairs must meet WCAG AA for body text, which is 4.5. Ratios computed from the token values on 2026-12-24:

| Pair | Light | Dark |
|---|---|---|
| textPrimary on background | 16.23 | 16.90 |
| textSecondary on background | 6.41 | 10.21 |
| textSecondary on surfaceVariant | 5.83 | 7.84 |
| onAccent on accent | 6.20 | 8.93 |
| onAccentContainer on accentContainer | 8.21 | 9.73 |
| danger on accentContainer | 6.00 | 7.19 |
| onDanger on danger | 7.27 | 7.72 |

## Type

| Role | Size | Weight | Line height |
|---|---|---|---|
| display | 32 | 700 | 1.25 |
| headline | 24 | 500 | 1.25 |
| title | 20 | 500 | 1.25 |
| body | 16 | 400 | 1.40 |
| bodySmall | 14 | 400 | 1.40 |
| label | 12 | 500 | 1.25 |

Weights are 400, 500, and 700. 700 is for `display` only, so screens do not promote every title to bold. Sizes are sp on Android and points on iOS. They scale with the system text-size setting.

## Spacing, radii, elevation

Spacing is a 4-point scale: 0, 4, 8, 12, 16, 24, 32, 48, 64. Names: `none`, `xs`, `sm`, `md`, `lg`, `xl`, `xxl`, `xxxl`, `huge`. Four points is the shared increment of the Android density grid and iOS layout.

Radii: `none` 0, `sm` 4, `md` 8, `lg` 12, `xl` 20, `full` 999.

Elevation levels are 0, 1, and 2. Android maps them to 0 dp, 1 dp, and 3 dp. iOS maps them to no shadow, a 4-point blur at 8% black, and an 8-point blur at 12% black. Hairline borders are 1 dp / 1 pt in the `border` role.

## Icons and images

Icon sizes are 16, 20, and 24. Interactive controls use a minimum 48 by 48 point target, including icon buttons.

Image ratios: product tile 1:1, product hero 4:5, banner 16:9. The layout requests the ratio. The image loader resolves the pixel size from the laid-out view.

Product images, Android icons, and the app icons are bundled. `tools/generate_artwork.py` writes them for both platforms. A product carries an `imageKey` such as `chair_sage`, which maps to the asset `product_chair_sage`. An unknown key shows a neutral placeholder. iOS uses SF Symbols for icons. Store photos arrive as web addresses. Android loads them with Coil ([ADR 0017](../decisions/0017-coil.md)), and iOS with a small loader over `URLSession`.

## Components

Both platforms implement the same states for: button (`primary`, `secondary`, `text`; enabled, disabled, loading), text field (label, value, error code, obscured), text, product image, price, progress indicator, empty view, error view with retry, divider, top bar, and tab item.

| Component | Android (`:android:designsystem`) | iOS (`iosApp/DesignSystem`) |
|---|---|---|
| Buttons, heart, quantity stepper | `Buttons.kt` | `Controls.swift` |
| Text field | `TextFields.kt` | `CommerceTextField.swift` |
| Product image, card, price, rating, sale badge | `Product.kt`, `ProductImage.kt` | `ProductViews.swift` |
| Empty and error views, error-code text | `Messages.kt` | `Messages.swift` |
| Section card, bottom action bar, summary row, skeleton | `Layout.kt` | `Controls.swift`, `CommerceTheme.swift`, `Messages.swift` |

A text field owns its text while it has focus and sends each change to the store. It adopts the store's value only when it is not focused. On iOS it also ignores late echoes of its own edits, and sends edits from the binding's setter, because `onChange` can skip edits made within one frame. Stores apply intents on another thread, so a field bound directly to store state loses characters. A field error shows after the field loses focus.

Every iOS button sets an explicit style. A default-style button in a `List` row fires for a tap anywhere in that row.

User-facing text lives in each Android module's `strings.xml` and in `iosApp/iosApp/Localizable.xcstrings`.

Price formatting is not a token. The component receives `Money` and formats it with the platform locale. See [data mapping](data-mapping.md).
