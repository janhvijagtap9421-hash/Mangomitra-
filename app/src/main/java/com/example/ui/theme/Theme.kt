package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MangoLightColorScheme = lightColorScheme(
    primary = OrchardGreen,
    onPrimary = Color.White,
    primaryContainer = OrchardGreenContainer,
    onPrimaryContainer = OnOrchardGreenContainer,
    secondary = MangoYellow,
    onSecondary = Color(0xFF281900),
    secondaryContainer = MangoYellowContainer,
    onSecondaryContainer = OnMangoYellowContainer,
    tertiary = SoilTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = SoilContainer,
    onTertiaryContainer = OnSoilContainer,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CreamSurface,
    onSurface = TextPrimary,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = CreamSurface,
    surfaceContainer = CreamSurfaceVariant,
    outline = OutlineSubtle,
    error = AlertRed,
    errorContainer = AlertRedContainer
)

private val MangoDarkColorScheme = darkColorScheme(
    primary = DarkOrchardPrimary,
    onPrimary = Color(0xFF042107),
    primaryContainer = DarkOrchardPrimaryContainer,
    onPrimaryContainer = OrchardGreenContainer,
    secondary = DarkMangoSecondary,
    onSecondary = Color(0xFF2A1B00),
    secondaryContainer = DarkMangoSecondaryContainer,
    onSecondaryContainer = MangoYellowContainer,
    background = DarkOrchardBackground,
    onBackground = Color(0xFFEAF2EA),
    surface = DarkOrchardSurface,
    onSurface = Color(0xFFEAF2EA),
    surfaceVariant = Color(0xFF223323),
    onSurfaceVariant = Color(0xFFB5C7B6),
    outline = Color(0xFF3E5240)
)

val MangoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MangoMitraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MangoDarkColorScheme
    } else {
        MangoLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MangoMitraTypography,
        shapes = MangoShapes,
        content = content
    )
}
