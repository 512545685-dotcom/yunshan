package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class SwimSemanticColors(
    val freestyle: Color,
    val breaststroke: Color,
    val backstroke: Color,
    val butterfly: Color,
    val mixed: Color,
    val streakAccent: Color,
    val streakContainer: Color,
    val onStreakContainer: Color,
    val success: Color,
    val heroScrimTop: Color,
    val heroScrimBottom: Color,
)

private val LightSwimSemanticColors = SwimSemanticColors(
    freestyle = StrokeFreestyleLight,
    breaststroke = StrokeBreaststrokeLight,
    backstroke = StrokeBackstrokeLight,
    butterfly = StrokeButterflyLight,
    mixed = StrokeMixedLight,
    streakAccent = PoolCoral,
    streakContainer = PoolCoralContainer,
    onStreakContainer = PoolCoralOnContainer,
    success = SuccessMintLight,
    heroScrimTop = Color(0x66003A52),
    heroScrimBottom = Color(0xCC003147),
)

private val DarkSwimSemanticColors = SwimSemanticColors(
    freestyle = StrokeFreestyleDark,
    breaststroke = StrokeBreaststrokeDark,
    backstroke = StrokeBackstrokeDark,
    butterfly = StrokeButterflyDark,
    mixed = StrokeMixedDark,
    streakAccent = NightCoral,
    streakContainer = NightCoralContainer,
    onStreakContainer = NightCoralOnContainer,
    success = SuccessMintDark,
    heroScrimTop = Color(0x88041C29),
    heroScrimBottom = Color(0xE004141E),
)

val LocalSwimColors = staticCompositionLocalOf { LightSwimSemanticColors }

private val DarkColorScheme = darkColorScheme(
    primary = NightAquaPrimary,
    onPrimary = NightAquaOnPrimary,
    primaryContainer = NightAquaContainer,
    onPrimaryContainer = NightAquaOnContainer,
    secondary = PoolAquaBright,
    onSecondary = Color(0xFF002D38),
    secondaryContainer = Color(0xFF0B3C4E),
    onSecondaryContainer = Color(0xFFC5F2FF),
    tertiary = NightCoral,
    onTertiary = Color(0xFF471104),
    tertiaryContainer = NightCoralContainer,
    onTertiaryContainer = NightCoralOnContainer,
    background = NightPoolBackground,
    onBackground = NightTextPrimary,
    surface = NightPoolSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightPoolSurfaceHigh,
    onSurfaceVariant = NightTextMuted,
    surfaceContainerLow = Color(0xFF0B1F2B),
    surfaceContainer = NightPoolSurface,
    surfaceContainerHigh = NightPoolSurfaceHigh,
    outline = NightOutline,
    outlineVariant = Color(0xFF1D3947),
)

private val LightColorScheme = lightColorScheme(
    primary = PoolCerulean,
    onPrimary = Color.White,
    primaryContainer = PoolAquaTint,
    onPrimaryContainer = PoolCeruleanDark,
    secondary = PoolAquaBright,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7FA),
    onSecondaryContainer = Color(0xFF004A59),
    tertiary = PoolCoral,
    onTertiary = Color.White,
    tertiaryContainer = PoolCoralContainer,
    onTertiaryContainer = PoolCoralOnContainer,
    background = PoolIceSurface,
    onBackground = PoolInkDeep,
    surface = PoolCardWhite,
    onSurface = PoolInkDeep,
    surfaceVariant = PoolDeckVariant,
    onSurfaceVariant = PoolInkMuted,
    surfaceContainerLow = Color(0xFFF7FCFD),
    surfaceContainer = PoolCardWhite,
    surfaceContainerHigh = PoolDeckVariant,
    outline = PoolOutline,
    outlineVariant = Color(0xFFD7E7ED),
)

val SwimShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SwimLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val semanticColors = if (darkTheme) DarkSwimSemanticColors else LightSwimSemanticColors

    CompositionLocalProvider(LocalSwimColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SwimTypography,
            shapes = SwimShapes,
            content = content,
        )
    }
}
