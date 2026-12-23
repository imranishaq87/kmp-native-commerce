package dev.imranishaq.commerce.core.designsystem

import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertTrue

class TokenContrastTest {
    @Test
    fun `every color role has light and dark values`() {
        ColorRoles.all.forEach { (name, token) ->
            assertTrue(token.lightArgb != 0L || name == "unused", name)
            assertTrue(token.darkArgb != 0L || name == "unused", name)
        }
    }

    @Test
    fun `body text contrast meets WCAG AA`() {
        val lightText = contrast(ColorRoles.textPrimary.lightArgb, ColorRoles.background.lightArgb)
        val darkText = contrast(ColorRoles.textPrimary.darkArgb, ColorRoles.background.darkArgb)
        val lightAccent = contrast(ColorRoles.onAccent.lightArgb, ColorRoles.accent.lightArgb)
        val darkAccent = contrast(ColorRoles.onAccent.darkArgb, ColorRoles.accent.darkArgb)
        assertTrue(lightText >= 4.5, "light text $lightText")
        assertTrue(darkText >= 4.5, "dark text $darkText")
        assertTrue(lightAccent >= 4.5, "light accent $lightAccent")
        assertTrue(darkAccent >= 4.5, "dark accent $darkAccent")
    }
}

private fun contrast(foreground: Long, background: Long): Double {
    val lighter = maxOf(luminance(foreground), luminance(background))
    val darker = minOf(luminance(foreground), luminance(background))
    return (lighter + 0.05) / (darker + 0.05)
}

private fun luminance(argb: Long): Double {
    fun channel(shift: Int): Double {
        val value = ((argb shr shift) and 0xFF) / 255.0
        return if (value <= 0.03928) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
}
