package com.martorell.albert.meteomartocompose.ui.designsystem.components

import androidx.compose.ui.graphics.Color
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.DayBaselinePalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.ExtremeAlertPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.FndColors
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.NightPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.RainPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SimpleWeatherPalette
import com.martorell.albert.meteomartocompose.ui.designsystem.foundation.SunnyPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class MmAtmosphericBackdropTest {

    @Test
    fun `resolveAtmosphericGlowColors calibrates light dark and extreme alert tokens with WCAG AA contrast`() {
        val customLight = SimpleWeatherPalette(
            background = Color(0xFFF5F7FA),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF111827),
            primary = Color(0xFF1D4ED8),
        )
        val customDark = SimpleWeatherPalette(
            background = Color(0xFF101820),
            surface = Color(0xFF1A242F),
            onSurface = Color(0xFFF0F4F8),
            primary = Color(0xFF8AB4F8),
        )

        listOf(
            "DayBaseline" to DayBaselinePalette,
            "Sunny" to SunnyPalette,
            "Rain" to RainPalette,
            "CustomLight" to customLight,
        ).forEach { (name, palette) ->
            val colors = FndColors.fromPalette(palette)
            val glow = resolveAtmosphericGlowColors(palette = palette, colors = colors)
            assertEquals("$name primaryGlow", colors.primaryContainer.copy(alpha = LIGHT_TOP_ALPHA), glow.primaryGlow)
            assertEquals("$name secondaryGlow", colors.secondaryContainer.copy(alpha = LIGHT_SECONDARY_ALPHA), glow.secondaryGlow)
        }

        listOf(
            "Night" to NightPalette,
            "CustomDark" to customDark,
        ).forEach { (name, palette) ->
            val colors = FndColors.fromPalette(palette)
            val glow = resolveAtmosphericGlowColors(palette = palette, colors = colors)
            assertEquals("$name primaryGlow", colors.primaryContainer.copy(alpha = NOCTURNAL_TOP_ALPHA), glow.primaryGlow)
            assertEquals("$name secondaryGlow", colors.secondary.copy(alpha = NOCTURNAL_SECONDARY_ALPHA), glow.secondaryGlow)
        }

        val extremeColors = FndColors.fromPalette(ExtremeAlertPalette)
        val extremeGlow = resolveAtmosphericGlowColors(palette = ExtremeAlertPalette, colors = extremeColors)
        assertEquals(
            "ExtremeAlert primaryGlow must use crimson surfaceContainerHigh",
            extremeColors.surfaceContainerHigh.copy(alpha = EXTREME_ALERT_TOP_ALPHA),
            extremeGlow.primaryGlow,
        )
        assertEquals(
            "ExtremeAlert secondaryGlow",
            extremeColors.secondaryContainer.copy(alpha = EXTREME_ALERT_SECONDARY_ALPHA),
            extremeGlow.secondaryGlow,
        )

        listOf(
            "DayBaseline" to DayBaselinePalette,
            "Sunny" to SunnyPalette,
            "Rain" to RainPalette,
            "Night" to NightPalette,
            "ExtremeAlert" to ExtremeAlertPalette,
        ).forEach { (name, palette) ->
            val colors = FndColors.fromPalette(palette)
            val glow = resolveAtmosphericGlowColors(palette = palette, colors = colors)
            val primaryPeakBg = compositeOver(foreground = glow.primaryGlow, background = colors.background)
            val secondaryPeakBg = compositeOver(foreground = glow.secondaryGlow, background = colors.background)

            listOf("primaryPeak" to primaryPeakBg, "secondaryPeak" to secondaryPeakBg).forEach { (peakName, peakBg) ->
                assertContrastAtLeast("$name onSurface over $peakName", colors.onSurface, peakBg)
                assertContrastAtLeast("$name onSurfaceVariant over $peakName", colors.onSurfaceVariant, peakBg)
                if (!colors.isLight) {
                    assertContrastAtLeast("$name hot over $peakName", colors.hot, peakBg)
                    assertContrastAtLeast("$name cold over $peakName", colors.cold, peakBg)
                }
            }
        }
    }

    private fun compositeOver(foreground: Color, background: Color): Color {
        val alpha = foreground.alpha
        val invAlpha = 1f - alpha
        return Color(
            red = foreground.red * alpha + background.red * invAlpha,
            green = foreground.green * alpha + background.green * invAlpha,
            blue = foreground.blue * alpha + background.blue * invAlpha,
            alpha = 1f,
        )
    }

    private fun assertContrastAtLeast(label: String, foreground: Color, background: Color) {
        val ratio = contrastRatio(foreground, background)
        assertTrue(
            "$label contrast ratio was %.2f:1, expected >= %.1f:1".format(ratio, WCAG_AA_MIN_CONTRAST),
            ratio >= WCAG_AA_MIN_CONTRAST,
        )
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val l1 = relativeLuminance(first)
        val l2 = relativeLuminance(second)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + CONTRAST_OFFSET) / (darker + CONTRAST_OFFSET)
    }

    private fun relativeLuminance(color: Color): Double {
        val r = linearizeChannel(color.red.toDouble())
        val g = linearizeChannel(color.green.toDouble())
        val b = linearizeChannel(color.blue.toDouble())
        return RED_LUMINANCE_WEIGHT * r + GREEN_LUMINANCE_WEIGHT * g + BLUE_LUMINANCE_WEIGHT * b
    }

    private fun linearizeChannel(channel: Double): Double =
        if (channel <= SRGB_LINEAR_THRESHOLD) {
            channel / SRGB_LINEAR_SCALE
        } else {
            ((channel + SRGB_GAMMA_OFFSET) / SRGB_GAMMA_SCALE).pow(SRGB_GAMMA_EXPONENT)
        }

    companion object {
        private const val LIGHT_TOP_ALPHA = 0.85f
        private const val LIGHT_SECONDARY_ALPHA = 0.65f
        private const val NOCTURNAL_TOP_ALPHA = 0.95f
        private const val NOCTURNAL_SECONDARY_ALPHA = 0.22f
        private const val EXTREME_ALERT_TOP_ALPHA = 0.85f
        private const val EXTREME_ALERT_SECONDARY_ALPHA = 0.85f
        private const val WCAG_AA_MIN_CONTRAST = 4.5
        private const val CONTRAST_OFFSET = 0.05
        private const val RED_LUMINANCE_WEIGHT = 0.2126
        private const val GREEN_LUMINANCE_WEIGHT = 0.7152
        private const val BLUE_LUMINANCE_WEIGHT = 0.0722
        private const val SRGB_LINEAR_THRESHOLD = 0.03928
        private const val SRGB_LINEAR_SCALE = 12.92
        private const val SRGB_GAMMA_OFFSET = 0.055
        private const val SRGB_GAMMA_SCALE = 1.055
        private const val SRGB_GAMMA_EXPONENT = 2.4
    }
}
