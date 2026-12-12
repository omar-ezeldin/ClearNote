package com.omarezeldin.clearnote.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.omarezeldin.clearnote.data.AppThemeMode
import com.omarezeldin.clearnote.data.FontSizePreset
import com.omarezeldin.clearnote.data.NoteColor

private val WarmPaperColorScheme = lightColorScheme(
    primary = Color(0xFF2E6B5E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD4ECE5),
    onPrimaryContainer = Color(0xFF10382F),
    secondary = Color(0xFF7A5C3E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2E6D5),
    onSecondaryContainer = Color(0xFF2D1F12),
    background = Color(0xFFFAF6EE),
    onBackground = Color(0xFF241E19),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF241E19),
    surfaceVariant = Color(0xFFEFE7D8),
    onSurfaceVariant = Color(0xFF5D5347),
    outline = Color(0xFFBBAE99),
    outlineVariant = Color(0xFFD9CFC0),
    error = Color(0xFFB33B34),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFADAD7),
    onErrorContainer = Color(0xFF541410)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF236154),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFEBE3),
    onPrimaryContainer = Color(0xFF0D332B),
    secondary = Color(0xFF52626D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4ECF1),
    onSecondaryContainer = Color(0xFF1D2932),
    background = Color(0xFFF6F7F9),
    onBackground = Color(0xFF1A1D21),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1D21),
    surfaceVariant = Color(0xFFE9EDF0),
    onSurfaceVariant = Color(0xFF525A62),
    outline = Color(0xFFB8C0C8),
    outlineVariant = Color(0xFFDCE1E6),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6BC4B0),
    onPrimary = Color(0xFF0A332A),
    primaryContainer = Color(0xFF1C4F44),
    onPrimaryContainer = Color(0xFFC8EFE5),
    secondary = Color(0xFFD0B89E),
    onSecondary = Color(0xFF332618),
    secondaryContainer = Color(0xFF453729),
    onSecondaryContainer = Color(0xFFF1E3D4),
    background = Color(0xFF161514),
    onBackground = Color(0xFFEFEAE2),
    surface = Color(0xFF22201E),
    onSurface = Color(0xFFEFEAE2),
    surfaceVariant = Color(0xFF2E2B28),
    onSurfaceVariant = Color(0xFFB8B0A4),
    outline = Color(0xFF6E675E),
    outlineVariant = Color(0xFF3B3732),
    error = Color(0xFFF28B82),
    onError = Color(0xFF4D100C),
    errorContainer = Color(0xFF681E19),
    onErrorContainer = Color(0xFFFFDAD6)
)

data class NoteCardPalette(
    val container: Color,
    val border: Color,
    val swatch: Color
)

fun noteCardPalette(
    color: NoteColor,
    isDark: Boolean,
    isWarmPaper: Boolean
): NoteCardPalette {
    return if (isDark) {
        when (color) {
            NoteColor.NONE -> NoteCardPalette(
                container = Color(0xFF22201E),
                border = Color(0xFF3B3732),
                swatch = Color(0xFF3E3B37)
            )
            NoteColor.SAND -> NoteCardPalette(
                container = Color(0xFF332B1E),
                border = Color(0xFF53452E),
                swatch = Color(0xFFD4B475)
            )
            NoteColor.SAGE -> NoteCardPalette(
                container = Color(0xFF213028),
                border = Color(0xFF364F41),
                swatch = Color(0xFF7EB896)
            )
            NoteColor.SKY -> NoteCardPalette(
                container = Color(0xFF1E2D38),
                border = Color(0xFF334C5E),
                swatch = Color(0xFF79AED4)
            )
            NoteColor.BLUSH -> NoteCardPalette(
                container = Color(0xFF362427),
                border = Color(0xFF593B40),
                swatch = Color(0xFFD68D98)
            )
            NoteColor.LAVENDER -> NoteCardPalette(
                container = Color(0xFF2B2538),
                border = Color(0xFF483E5C),
                swatch = Color(0xFFA796D4)
            )
        }
    } else if (isWarmPaper) {
        when (color) {
            NoteColor.NONE -> NoteCardPalette(
                container = Color(0xFFFFFDF8),
                border = Color(0xFFD9CFC0),
                swatch = Color(0xFFFAF6EE)
            )
            NoteColor.SAND -> NoteCardPalette(
                container = Color(0xFFF9EED7),
                border = Color(0xFFE0CCA4),
                swatch = Color(0xFFEBD2A0)
            )
            NoteColor.SAGE -> NoteCardPalette(
                container = Color(0xFFE5F0E6),
                border = Color(0xFFBBD3BE),
                swatch = Color(0xFFA9CCA9)
            )
            NoteColor.SKY -> NoteCardPalette(
                container = Color(0xFFE3EEF6),
                border = Color(0xFFBACFE0),
                swatch = Color(0xFFA6C8E3)
            )
            NoteColor.BLUSH -> NoteCardPalette(
                container = Color(0xFFF9E6E8),
                border = Color(0xFFE2BDC2),
                swatch = Color(0xFFE6AFB6)
            )
            NoteColor.LAVENDER -> NoteCardPalette(
                container = Color(0xFFEDE8F7),
                border = Color(0xFFCBBEE3),
                swatch = Color(0xFFBFAEE0)
            )
        }
    } else {
        when (color) {
            NoteColor.NONE -> NoteCardPalette(
                container = Color(0xFFFFFFFF),
                border = Color(0xFFDCE1E6),
                swatch = Color(0xFFF1F3F5)
            )
            NoteColor.SAND -> NoteCardPalette(
                container = Color(0xFFFFF4DC),
                border = Color(0xFFE5D1A6),
                swatch = Color(0xFFEBD2A0)
            )
            NoteColor.SAGE -> NoteCardPalette(
                container = Color(0xFFE8F4EA),
                border = Color(0xFFBDD8C2),
                swatch = Color(0xFFA9CCA9)
            )
            NoteColor.SKY -> NoteCardPalette(
                container = Color(0xFFE6F1FA),
                border = Color(0xFFBDD4E8),
                swatch = Color(0xFFA6C8E3)
            )
            NoteColor.BLUSH -> NoteCardPalette(
                container = Color(0xFFFCE9EC),
                border = Color(0xFFE6C0C6),
                swatch = Color(0xFFE6AFB6)
            )
            NoteColor.LAVENDER -> NoteCardPalette(
                container = Color(0xFFF0ECFA),
                border = Color(0xFFCFC3E6),
                swatch = Color(0xFFBFAEE0)
            )
        }
    }
}

data class ThemeStyleFlags(
    val isDark: Boolean = false,
    val isWarmPaper: Boolean = true,
    val fontScale: Float = 1.05f
)

val LocalThemeFlags = staticCompositionLocalOf { ThemeStyleFlags() }

private fun buildScaledTypography(scale: Float): Typography {
    return Typography(
        headlineMedium = TextStyle(
            fontSize = (26f * scale).sp,
            lineHeight = (33f * scale).sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleLarge = TextStyle(
            fontSize = (21f * scale).sp,
            lineHeight = (28f * scale).sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleMedium = TextStyle(
            fontSize = (17f * scale).sp,
            lineHeight = (23f * scale).sp,
            fontWeight = FontWeight.SemiBold
        ),
        bodyLarge = TextStyle(
            fontSize = (16.5f * scale).sp,
            lineHeight = (25f * scale).sp,
            fontWeight = FontWeight.Normal
        ),
        bodyMedium = TextStyle(
            fontSize = (14.5f * scale).sp,
            lineHeight = (21f * scale).sp,
            fontWeight = FontWeight.Normal
        ),
        labelLarge = TextStyle(
            fontSize = (14.5f * scale).sp,
            lineHeight = (20f * scale).sp,
            fontWeight = FontWeight.Medium
        ),
        labelMedium = TextStyle(
            fontSize = (12.5f * scale).sp,
            lineHeight = (16f * scale).sp,
            fontWeight = FontWeight.Medium
        )
    )
}

@Composable
fun ClearNoteTheme(
    themeMode: AppThemeMode,
    fontSizePreset: FontSizePreset,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.WARM_PAPER, AppThemeMode.LIGHT -> false
    }
    val isWarmPaper = themeMode == AppThemeMode.WARM_PAPER

    val colorScheme = when {
        isDark -> DarkColorScheme
        isWarmPaper -> WarmPaperColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    val flags = ThemeStyleFlags(
        isDark = isDark,
        isWarmPaper = isWarmPaper,
        fontScale = fontSizePreset.scale
    )

    CompositionLocalProvider(LocalThemeFlags provides flags) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildScaledTypography(fontSizePreset.scale),
            content = content
        )
    }
}
