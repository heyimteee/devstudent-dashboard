package com.devstudent.feature.focustimeanalysis.view.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.devstudent.feature.focustimeanalysis.R

object FocusColors {
    val Paper = Color(0xFFF4EFE6)
    val Raised = Color(0xFFFBF7F0)
    val Ink = Color(0xFF1A1712)
    val Muted = Color(0xFF6E6659)
    val MutedStrong = Color(0xFF655E52)
    val Hairline = Color(0xFFE1D8C9)
    val Accent = Color(0xFFBF4527)
    val AccentText = Color(0xFF9C361D)
    val AccentSoft = Color(0x14BF4527)
    val OnAccent = Color(0xFFFFF9F2)
}

val FocusEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
)

private val FocusColorScheme = lightColorScheme(
    primary = FocusColors.Accent,
    onPrimary = FocusColors.OnAccent,
    secondary = FocusColors.Ink,
    onSecondary = FocusColors.Paper,
    background = FocusColors.Paper,
    onBackground = FocusColors.Ink,
    surface = FocusColors.Paper,
    onSurface = FocusColors.Ink,
    surfaceVariant = FocusColors.Raised,
    onSurfaceVariant = FocusColors.Muted,
    outline = FocusColors.Hairline,
    outlineVariant = FocusColors.Hairline,
)

private val BaseTypography = Typography()

private fun TextStyle.geist(): TextStyle = copy(fontFamily = Geist)

private val FocusTypography = Typography(
    displayLarge = BaseTypography.displayLarge.geist(),
    displayMedium = BaseTypography.displayMedium.geist(),
    displaySmall = BaseTypography.displaySmall.geist(),
    headlineLarge = BaseTypography.headlineLarge.geist(),
    headlineMedium = BaseTypography.headlineMedium.geist(),
    headlineSmall = BaseTypography.headlineSmall.geist(),
    titleLarge = BaseTypography.titleLarge.geist(),
    titleMedium = BaseTypography.titleMedium.geist(),
    titleSmall = BaseTypography.titleSmall.geist(),
    bodyLarge = BaseTypography.bodyLarge.geist(),
    bodyMedium = BaseTypography.bodyMedium.geist(),
    bodySmall = BaseTypography.bodySmall.geist(),
    labelLarge = BaseTypography.labelLarge.geist(),
    labelMedium = BaseTypography.labelMedium.geist(),
    labelSmall = BaseTypography.labelSmall.geist(),
)

@Composable
fun FocusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FocusColorScheme,
        typography = FocusTypography,
        content = content,
    )
}
