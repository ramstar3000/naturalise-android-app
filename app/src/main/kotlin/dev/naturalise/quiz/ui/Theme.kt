package dev.naturalise.quiz.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightScheme = lightColorScheme(
    primary = Color(0xFF1B5E3F),
    onPrimary = Color(0xFFF7F4EC),
    secondary = Color(0xFF6B7A6E),
    onSecondary = Color(0xFFF7F4EC),
    background = Color(0xFFF7F4EC),
    onBackground = Color(0xFF14160F),
    surface = Color(0xFFFCFAF4),
    onSurface = Color(0xFF14160F),
    surfaceVariant = Color(0xFFEDE7D7),
    onSurfaceVariant = Color(0xFF54564C),
    outline = Color(0xFFCFC9B8),
    outlineVariant = Color(0xFFE3DECD),
    error = Color(0xFFA0334E),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFB8D7BF),
    onPrimary = Color(0xFF0F1A12),
    secondary = Color(0xFFA9B3AA),
    onSecondary = Color(0xFF0F1A12),
    background = Color(0xFF101210),
    onBackground = Color(0xFFE9E6DD),
    surface = Color(0xFF161A16),
    onSurface = Color(0xFFE9E6DD),
    surfaceVariant = Color(0xFF1E221E),
    onSurfaceVariant = Color(0xFFB5B6AC),
    outline = Color(0xFF353A35),
    outlineVariant = Color(0xFF252925),
    error = Color(0xFFE39AAA),
)

private val Serif = FontFamily.Serif

private val NaturaliseTypography = Typography(
    displayLarge = TextStyle(fontFamily = Serif, fontSize = 56.sp, lineHeight = 60.sp, fontWeight = FontWeight.Normal, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = Serif, fontSize = 44.sp, lineHeight = 48.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.5).sp),
    displaySmall = TextStyle(fontFamily = Serif, fontSize = 38.sp, lineHeight = 44.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.25).sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Normal),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.2.sp),
    labelMedium = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.6.sp),
    labelSmall = TextStyle(fontSize = 10.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.8.sp),
)

@Composable
fun NaturaliseTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = NaturaliseTypography,
        content = content,
    )
}
