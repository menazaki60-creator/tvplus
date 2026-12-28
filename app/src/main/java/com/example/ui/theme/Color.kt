package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.ThemeConfig
import com.example.data.ThemePresets

@Immutable
data class TvResolvedPalette(
    val config: ThemeConfig,
    val isLight: Boolean,
    val background: Color,
    val backgroundDeep: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceTranslucent: Color,
    val panelDark: Color,
    val panelOpaque: Color,
    val cardSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val borderSubtle: Color,
    val borderMuted: Color,
    val pillSurface: Color,
    val toggleTrackOff: Color,
    val scrimOverlay: Color,
    val gold: Color,
    val mint: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val accentSoft: Color,
    val focusGlow: Color,
    val accentGradient: Brush,
    val accentGradientDiagonal: Brush,
    val accentGradientVertical: Brush,
    val accentFillSubtle: Brush,
    val accentFillRail: Brush,
    val focusGlowGradient: Brush,
)

fun resolveTvPalette(config: ThemeConfig): TvResolvedPalette {
    val bg = Color(config.backgroundArgb.toInt())
    val panelBase = Color(config.panelArgb.toInt())
    val isLight = config.presetId.equals("crimson_light", ignoreCase = true) ||
        panelBase.luminance() > 0.5f ||
        bg.luminance() > 0.5f
    val bgDeep = if (isLight) lerp(bg, Color(0xFFDDE2EB), 0.35f) else lerp(bg, Color.Black, 0.35f)
    val alpha = config.panelAlpha.coerceIn(0.35f, 1.0f)
    val surface = if (isLight) lerp(panelBase, Color(0xFFE2E8F0), 0.22f) else lerp(panelBase, Color.White, 0.06f)
    val surfaceElevated = if (isLight) lerp(panelBase, Color(0xFFCBD5E1), 0.30f) else lerp(panelBase, Color.White, 0.11f)
    val accent = Color(config.accentArgb.toInt())
    val secondary = Color(config.secondaryAccentArgb.toInt())
    val glow = Color(config.focusGlowArgb.toInt())
    val glowPartner = if (config.focusGlowArgb == config.accentArgb) secondary else lerp(glow, Color.White, 0.25f)

    val textPrimary = if (isLight) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val textSecondary = if (isLight) Color(0xFF334155) else Color(0xFFCBD5E1)
    val textMuted = if (isLight) Color(0xFF64748B) else Color(0xFF94A3B8)
    val borderSubtle = if (isLight) Color(0x280F172A) else Color(0x28CBD5E1)
    val borderMuted = if (isLight) Color(0x1C334155) else Color(0x1C94A3B8)
    val pillSurface = if (isLight) Color(0x160F172A) else Color(0x33334155)
    val toggleTrackOff = if (isLight) Color(0xFFCBD5E1) else Color(0xFF334155)
    val scrimOverlay = if (isLight) Color(0x660F172A) else Color(0x99020617)

    return TvResolvedPalette(
        config = config,
        isLight = isLight,
        background = bg,
        backgroundDeep = bgDeep,
        surface = surface,
        surfaceElevated = surfaceElevated,
        surfaceTranslucent = if (isLight) {
            panelBase.copy(alpha = (alpha * 0.96f).coerceIn(0.65f, 0.98f))
        } else {
            surface.copy(alpha = (alpha * 0.90f).coerceIn(0.30f, 0.96f))
        },
        panelDark = panelBase.copy(alpha = alpha),
        panelOpaque = panelBase,
        cardSubtle = surface.copy(alpha = if (isLight) 0.78f else (alpha * 0.68f).coerceIn(0.24f, 0.85f)),
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        textMuted = textMuted,
        borderSubtle = borderSubtle,
        borderMuted = borderMuted,
        pillSurface = pillSurface,
        toggleTrackOff = toggleTrackOff,
        scrimOverlay = scrimOverlay,
        gold = if (isLight) Color(0xFFD97706) else Color(0xFFFBBF24),
        mint = if (isLight) Color(0xFF059669) else Color(0xFF34D399),
        accent = accent,
        secondaryAccent = secondary,
        accentSoft = if (isLight) lerp(secondary, Color.Black, 0.10f) else lerp(secondary, Color.White, 0.28f),
        focusGlow = glow,
        accentGradient = Brush.horizontalGradient(listOf(accent, secondary)),
        accentGradientDiagonal = Brush.linearGradient(listOf(accent, secondary)),
        accentGradientVertical = Brush.verticalGradient(listOf(accent, secondary)),
        accentFillSubtle = Brush.horizontalGradient(
            listOf(
                accent.copy(alpha = if (isLight) 0.14f else 0.22f),
                secondary.copy(alpha = if (isLight) 0.16f else 0.26f),
            ),
        ),
        accentFillRail = Brush.verticalGradient(
            listOf(
                accent.copy(alpha = if (isLight) 0.16f else 0.24f),
                secondary.copy(alpha = if (isLight) 0.18f else 0.28f),
            ),
        ),
        focusGlowGradient = Brush.linearGradient(listOf(glow, glowPartner)),
    )
}

/**
 * Live Compose-State backed theme holder. Updating [apply] invalidates every composable
 * and Canvas draw pass immediately with zero restart.
 */
object TvThemeController {
    var current by mutableStateOf(resolveTvPalette(ThemePresets.CRIMSON_DARK))
        private set

    fun apply(config: ThemeConfig) {
        if (current.config != config) {
            current = resolveTvPalette(config)
        }
    }
}

// Reactive core palette tokens (defaults to Crimson Dark theme)
val TvIsLightTheme: Boolean get() = TvThemeController.current.isLight
val TvBackground: Color get() = TvThemeController.current.background
val TvBackgroundDeep: Color get() = TvThemeController.current.backgroundDeep
val TvSurface: Color get() = TvThemeController.current.surface
val TvSurfaceElevated: Color get() = TvThemeController.current.surfaceElevated
val TvSurfaceTranslucent: Color get() = TvThemeController.current.surfaceTranslucent
val TvPanelDark: Color get() = TvThemeController.current.panelDark
val TvPanelOpaque: Color get() = TvThemeController.current.panelOpaque
val TvCardSubtle: Color get() = TvThemeController.current.cardSubtle
val TvPillSurface: Color get() = TvThemeController.current.pillSurface
val TvToggleTrackOff: Color get() = TvThemeController.current.toggleTrackOff
val TvScrimOverlay: Color get() = TvThemeController.current.scrimOverlay

// Reactive brand & focus accents
val TvCyan: Color get() = TvThemeController.current.accent
val TvViolet: Color get() = TvThemeController.current.secondaryAccent
val TvVioletSoft: Color get() = TvThemeController.current.accentSoft
val TvFocusGlow: Color get() = TvThemeController.current.focusGlow

// Reactive borders & dividers (flip dark/light automatically)
val TvBorderSubtle: Color get() = TvThemeController.current.borderSubtle
val TvBorderMuted: Color get() = TvThemeController.current.borderMuted

// Reactive typography colors (flip dark/light automatically)
val TvTextPrimary: Color get() = TvThemeController.current.textPrimary
val TvTextSecondary: Color get() = TvThemeController.current.textSecondary
val TvTextMuted: Color get() = TvThemeController.current.textMuted

// Semantic / rail / category colors
val TvLiveRed = Color(0xFFEF4444)           // Live TV rail & live dot
val TvGuideCyan: Color get() = TvThemeController.current.accent
val TvSportsGreen = Color(0xFF22C55E)       // Sports category
val TvMoviesPurple = Color(0xFFA855F7)      // Movies rail & category
val TvEntertainmentPink = Color(0xFFEC4899) // Entertainment category
val TvNewsBlue = Color(0xFF3B82F6)          // News category
val TvSeriesOrange = Color(0xFFF97316)      // Series rail & Kids category
val TvMint: Color get() = TvThemeController.current.mint
val TvGold: Color get() = TvThemeController.current.gold
val TvDotInactive = Color(0xFF64748B)       // Inactive multi-view dot
