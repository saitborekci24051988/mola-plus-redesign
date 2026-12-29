package com.molaplus.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class MolaAccentPreset(
    val id: String,
    val label: String,
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color = Color(0xFF1A110A)
)

object MolaPalette {
    val Background = Color(0xFF0E0F12)
    val Surface = Color(0xFF16181D)
    val SurfaceElevated = Color(0xFF1E2128)
    val SurfaceHighlight = Color(0xFF272B35)
    val Outline = Color(0xFF323744)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextSecondary = Color(0xFF9CA3AF)
    val StatusSuccess = Color(0xFF34D399)
    val StatusWarning = Color(0xFFFBBF24)
    val StatusError = Color(0xFFF87171)

    val DefaultCopper = MolaAccentPreset(
        id = "copper",
        label = "Bakır",
        primary = Color(0xFFE07A38),
        primaryContainer = Color(0xFF43230F)
    )

    val AccentPresets = listOf(
        DefaultCopper,
        MolaAccentPreset("ocean", "Okyanus", Color(0xFF38BDF8), Color(0xFF0C364B), Color(0xFF081A24)),
        MolaAccentPreset("emerald", "Zümrüt", Color(0xFF34D399), Color(0xFF0B3B2B), Color(0xFF072118)),
        MolaAccentPreset("amber", "Kehribar", Color(0xFFFBBF24), Color(0xFF423007), Color(0xFF211703)),
        MolaAccentPreset("ruby", "Yakut", Color(0xFFFB7185), Color(0xFF4C1420), Color(0xFF260910))
    )
}

fun molaDarkColorScheme(accent: Color = MolaPalette.DefaultCopper.primary): ColorScheme {
    val container = Color(
        red = accent.red * 0.28f,
        green = accent.green * 0.28f,
        blue = accent.blue * 0.28f,
        alpha = 1f
    )
    return darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF140D08),
        primaryContainer = container,
        onPrimaryContainer = Color(0xFFF9FAFB),
        secondary = accent.copy(alpha = 0.85f),
        onSecondary = Color(0xFF140D08),
        background = MolaPalette.Background,
        onBackground = MolaPalette.TextPrimary,
        surface = MolaPalette.Surface,
        onSurface = MolaPalette.TextPrimary,
        surfaceVariant = MolaPalette.SurfaceElevated,
        onSurfaceVariant = MolaPalette.TextSecondary,
        outline = MolaPalette.Outline,
        error = MolaPalette.StatusError
    )
}

private val MolaTypography = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp)
)

@Composable
fun MolaPlusTheme(
    accentColor: Color = MolaPalette.DefaultCopper.primary,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = molaDarkColorScheme(accentColor),
        typography = MolaTypography,
        content = content
    )
}
