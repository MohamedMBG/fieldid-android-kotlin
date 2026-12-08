package com.mohamedmbg.fieldid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Palette from the "FieldID - Android UI" design file.
object FieldIdColors {
    val Ink = Color(0xFF162B27)
    val InkMuted = Color(0xFF4D6259)
    val Forest = Color(0xFF143932)
    val Moss = Color(0xFF33634E)
    val MossLight = Color(0xFF83AB71)
    val Lime = Color(0xFFDDF6A3)
    val Mint = Color(0xFFE7EFE2)
    val Canvas = Color(0xFFF5F7F0)
    val Line = Color(0xFFD8E1D7)
    val Danger = Color(0xFF982D27)
    val DangerSoft = Color(0xFFFBE9E4)

    // Dark "orbit" hero cards.
    val Hero = Color(0xFF102D28)
    val HeroTag = Color(0xFF264940)
    val HeroText = Color(0xFFD0E2D8)
    val HeroOrbit = Color(0xFF3C5A4B)
    val HeroDot = Color(0xFFA8CC7E)

    // Sync status badges: background to foreground.
    val Waiting = Color(0xFFFFF0C9) to Color(0xFF715112)
    val Synced = Color(0xFFE0F1E4) to Color(0xFF256042)
    val Attention = DangerSoft to Danger
    val Draft = Color(0xFFE8EDE7) to Color(0xFF4C5D55)
}

private val Colors = with(FieldIdColors) {
    lightColorScheme(
        primary = Forest,
        onPrimary = Color.White,
        primaryContainer = Mint,
        onPrimaryContainer = Forest,
        secondary = Moss,
        secondaryContainer = Lime,
        onSecondaryContainer = Forest,
        background = Canvas,
        onBackground = Ink,
        surface = Canvas,
        onSurface = Ink,
        surfaceVariant = Mint,
        onSurfaceVariant = InkMuted,
        surfaceContainerLowest = Color.White,
        outline = Line,
        outlineVariant = Line,
        error = Danger,
        errorContainer = DangerSoft,
        onErrorContainer = Danger,
    )
}

private fun style(size: Int, weight: FontWeight) = TextStyle(fontSize = size.sp, fontWeight = weight)

private val Type = Typography(
    headlineLarge = style(40, FontWeight.Bold),
    headlineMedium = style(34, FontWeight.Bold),
    headlineSmall = style(28, FontWeight.Bold),
    titleLarge = style(24, FontWeight.Bold),
    titleMedium = style(18, FontWeight.Bold),
    titleSmall = style(16, FontWeight.SemiBold),
    bodyLarge = style(15, FontWeight.Normal),
    bodyMedium = style(13, FontWeight.Normal),
    bodySmall = style(12, FontWeight.Normal),
    labelLarge = style(15, FontWeight.SemiBold),
    labelMedium = style(13, FontWeight.SemiBold),
    labelSmall = style(12, FontWeight.SemiBold),
)

// The design defines a light theme only.
@Composable
fun FieldIdTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)
}
