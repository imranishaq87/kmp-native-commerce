package dev.imranishaq.commerce.core.designsystem

data class ColorToken(
    val lightArgb: Long,
    val darkArgb: Long,
)

object ColorRoles {
    val background = ColorToken(0xFFF7F7F5, 0xFF121211)
    val surface = ColorToken(0xFFFFFFFF, 0xFF1C1C1A)
    val surfaceVariant = ColorToken(0xFFEEECEA, 0xFF2A2A27)
    val textPrimary = ColorToken(0xFF1A1A1A, 0xFFF4F3F1)
    val textSecondary = ColorToken(0xFF5C5A57, 0xFFC2BFB8)
    val textDisabled = ColorToken(0xFF8A8884, 0xFF8A8884)
    val border = ColorToken(0xFFD9D6D1, 0xFF3A3936)
    val divider = ColorToken(0xFFE6E3DE, 0xFF2E2D2A)
    val accent = ColorToken(0xFF0F6E56, 0xFF3DDC97)
    val onAccent = ColorToken(0xFFFFFFFF, 0xFF06281F)
    val accentContainer = ColorToken(0xFFDDEDE5, 0xFF1D3B30)
    val onAccentContainer = ColorToken(0xFF0A4C3B, 0xFFB9F2D6)
    val danger = ColorToken(0xFF9F2D2D, 0xFFFFB4AB)
    val onDanger = ColorToken(0xFFFFFFFF, 0xFF690005)
    val warning = ColorToken(0xFF8A5A00, 0xFFF5C16C)
    val success = ColorToken(0xFF1F7A4D, 0xFF8BD5A8)
    val scrim = ColorToken(0x661A1A1A, 0x99000000)

    val all: List<Pair<String, ColorToken>> = listOf(
        "background" to background,
        "surface" to surface,
        "surfaceVariant" to surfaceVariant,
        "textPrimary" to textPrimary,
        "textSecondary" to textSecondary,
        "textDisabled" to textDisabled,
        "border" to border,
        "divider" to divider,
        "accent" to accent,
        "onAccent" to onAccent,
        "accentContainer" to accentContainer,
        "onAccentContainer" to onAccentContainer,
        "danger" to danger,
        "onDanger" to onDanger,
        "warning" to warning,
        "success" to success,
        "scrim" to scrim,
    )
}

object TypeRoles {
    data class Role(val sizeSp: Int, val weight: Int, val lineHeight: Float)

    val display = Role(32, 700, 1.25f)
    val headline = Role(24, 500, 1.25f)
    val title = Role(20, 500, 1.25f)
    val body = Role(16, 400, 1.40f)
    val bodySmall = Role(14, 400, 1.40f)
    val label = Role(12, 500, 1.25f)
}

object Spacing {
    val none = 0
    val xs = 4
    val sm = 8
    val md = 12
    val lg = 16
    val xl = 24
    val xxl = 32
    val xxxl = 48
    val huge = 64
}

object Radii {
    val none = 0
    val sm = 4
    val md = 8
    val lg = 12
    val xl = 20
    val full = 999
}

object Elevation {
    val level0 = 0
    val level1 = 1
    val level2 = 2
}
