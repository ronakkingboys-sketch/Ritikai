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
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

@Immutable
data class RitikSemanticColors(
    val healthy: Color,
    val healthyContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val critical: Color,
    val criticalContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val codeSurface: Color,
    val codeOnSurface: Color,
    val borderSubtle: Color,
    val diffAddedBg: Color,
    val diffAddedText: Color,
    val diffRemovedBg: Color,
    val diffRemovedText: Color
)

private val DarkSemanticColors = RitikSemanticColors(
    healthy = EmeraldSecondary,
    healthyContainer = EmeraldContainer,
    warning = AmberWarning,
    warningContainer = AmberContainer,
    critical = CoralError,
    criticalContainer = CoralContainer,
    info = IndigoTertiary,
    infoContainer = IndigoContainer,
    codeSurface = TerminalRecessed,
    codeOnSurface = TextPrimaryDark,
    borderSubtle = BorderHairlineDark,
    diffAddedBg = Color(0xFF0A2E22),
    diffAddedText = Color(0xFF6EE7B7),
    diffRemovedBg = Color(0xFF3A121C),
    diffRemovedText = Color(0xFFFDA4AF)
)

private val LightSemanticColors = RitikSemanticColors(
    healthy = EmeraldSecondaryLight,
    healthyContainer = EmeraldContainerLight,
    warning = AmberWarningLight,
    warningContainer = AmberContainerLight,
    critical = CoralErrorLight,
    criticalContainer = CoralContainerLight,
    info = IndigoTertiaryLight,
    infoContainer = IndigoContainerLight,
    codeSurface = TerminalLight,
    codeOnSurface = Color(0xFFE2E8F0),
    borderSubtle = BorderHairlineLight,
    diffAddedBg = Color(0xFF0A2E22),
    diffAddedText = Color(0xFF6EE7B7),
    diffRemovedBg = Color(0xFF3A121C),
    diffRemovedText = Color(0xFFFDA4AF)
)

val LocalRitikColors = staticCompositionLocalOf { DarkSemanticColors }

private val DarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = OnCyanPrimary,
    primaryContainer = CyanPrimaryContainer,
    onPrimaryContainer = CyanPrimary,
    secondary = EmeraldSecondary,
    onSecondary = OnEmeraldSecondary,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldSecondary,
    tertiary = IndigoTertiary,
    onTertiary = OnIndigoTertiary,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = IndigoTertiary,
    background = MidnightCanvas,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = TerminalRecessed,
    surfaceContainerLow = MidnightCanvas,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = SlateSurfaceVariant,
    surfaceContainerHighest = SlateElevated,
    outline = BorderHairlineDark,
    outlineVariant = Color(0xFF1B2436),
    error = CoralError,
    onError = Color(0xFF2D040D),
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

private val LightColorScheme = lightColorScheme(
    primary = CyanPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = Color(0xFF003647),
    secondary = EmeraldSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = IndigoTertiaryLight,
    onTertiary = Color.White,
    tertiaryContainer = IndigoContainerLight,
    onTertiaryContainer = Color(0xFF1E1B4B),
    background = DaylightCanvas,
    onBackground = TextPrimaryLight,
    surface = DaylightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = DaylightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = DaylightSurface,
    surfaceContainerHigh = DaylightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFDDE6F2),
    outline = BorderHairlineLight,
    outlineVariant = Color(0xFFE2E8F0),
    error = CoralErrorLight,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF881337)
)

private val RitikShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object RitikTheme {
    val colors: RitikSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalRitikColors.current
}

@Composable
fun RitikAiTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val semanticColors = if (isDark) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalRitikColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RitikTypography,
            shapes = RitikShapes,
            content = content
        )
    }
}
