package com.glassdeck.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.glassdeck.launcher.data.LauncherFont

data class GlassTokens(
    val frostAlpha: Float = 0.20f,
    val primaryText: Color = Color.White,
    val secondaryText: Color = Color.White.copy(alpha = 0.74f),
    val accentCyan: Color = Color(0xFF7DD3FC),
    val accentViolet: Color = Color(0xFFC4B5FD),
    val accentAmber: Color = Color(0xFFFDE68A),
    val accentEmerald: Color = Color(0xFF6EE7B7)
)

val LocalGlassTokens = compositionLocalOf { GlassTokens() }

private val GlassColorScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF082F49),
    secondary = Color(0xFFC4B5FD),
    background = Color.Transparent,
    surface = Color(0x28FFFFFF),
    onSurface = Color.White,
    onBackground = Color.White
)

private fun buildTypography(font: LauncherFont): Typography {
    val family = when (font) {
        LauncherFont.MODERN -> FontFamily.SansSerif
        LauncherFont.SERIF -> FontFamily.Serif
        LauncherFont.MONO -> FontFamily.Monospace
    }
    return Typography(
        displayLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Light,
            fontSize = 52.sp,
            lineHeight = 56.sp,
            letterSpacing = (-1.5).sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}

@Composable
fun LiquidGlassTheme(
    fontStyle: LauncherFont,
    frostAlpha: Float,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalGlassTokens provides GlassTokens(frostAlpha = frostAlpha)) {
        MaterialTheme(
            colorScheme = GlassColorScheme,
            typography = buildTypography(fontStyle),
            content = content
        )
    }
}
