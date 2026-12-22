package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class JaxionExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val alert: Color,
    val alertContainer: Color,
    val onAlertContainer: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val ratingBadge: Color
)

private val LightExtendedColors = JaxionExtendedColors(
    success = EmeraldSuccess,
    onSuccess = Color.White,
    successContainer = EmeraldContainer,
    onSuccessContainer = EmeraldOnContainer,
    warning = AmberDark,
    warningContainer = AmberContainer,
    onWarningContainer = AmberOnContainer,
    alert = CrimsonAlert,
    alertContainer = CrimsonContainer,
    onAlertContainer = CrimsonOnContainer,
    headerStart = CobaltDark,
    headerEnd = CobaltPrimary,
    ratingBadge = EmeraldSuccess
)

private val DarkExtendedColors = JaxionExtendedColors(
    success = Color(0xFF34D399),
    onSuccess = Color(0xFF064E3B),
    successContainer = Color(0xFF064E3B),
    onSuccessContainer = Color(0xFFA7F3D0),
    warning = DarkAmber,
    warningContainer = DarkAmberContainer,
    onWarningContainer = Color(0xFFFDE68A),
    alert = Color(0xFFF87171),
    alertContainer = Color(0xFF7F1D1D),
    onAlertContainer = Color(0xFFFECACA),
    headerStart = CobaltDeep,
    headerEnd = Color(0xFF1E3A8A),
    ratingBadge = Color(0xFF059669)
)

val LocalJaxionColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltOnContainer,
    secondary = AmberAccent,
    onSecondary = Color(0xFF1E293B),
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberOnContainer,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldOnContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonOnContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF0B1120),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = DarkAmber,
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF064E3B),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA)
)

val JaxionShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object JaxionTheme {
    val extended: JaxionExtendedColors
        @Composable get() = LocalJaxionColors.current
}

@Composable
fun JaxionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalJaxionColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JaxionTypography,
            shapes = JaxionShapes,
            content = content
        )
    }
}
