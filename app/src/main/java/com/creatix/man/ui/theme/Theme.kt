package com.creatix.man.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val RetroBlack = Color(0xFF070A12)
val Panel = Color(0xFF111727)
val PanelRaised = Color(0xFF171F33)
val Cyan = Color(0xFF00E5FF)
val Magenta = Color(0xFFFF3CAC)
val Lime = Color(0xFFB7FF3C)
val SoftWhite = Color(0xFFEAF7FF)
val Muted = Color(0xFF91A7B8)

private val CreatixColors = darkColorScheme(
    primary = Cyan,
    onPrimary = RetroBlack,
    secondary = Magenta,
    onSecondary = Color.White,
    tertiary = Lime,
    background = RetroBlack,
    onBackground = SoftWhite,
    surface = Panel,
    onSurface = SoftWhite,
    surfaceVariant = PanelRaised,
    onSurfaceVariant = Muted,
    outline = Color(0xFF38506A),
    error = Color(0xFFFF6B7A),
)

private val CreatixTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Black,
        fontSize = 35.sp,
        letterSpacing = (-1).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 0.4.sp,
    ),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp),
)

@Composable
fun CreatixTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CreatixColors,
        typography = CreatixTypography,
        content = content,
    )
}
