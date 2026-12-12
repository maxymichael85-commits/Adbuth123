package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CompanioDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = Midnight,
    primaryContainer = Color(0xFF2B2418),
    onPrimaryContainer = ChampagneGoldBright,
    secondary = CharcoalLight,
    onSecondary = WarmWhite,
    secondaryContainer = Charcoal,
    onSecondaryContainer = WarmWhite,
    tertiary = VerifiedEmerald,
    onTertiary = Midnight,
    background = Midnight,
    onBackground = WarmWhite,
    surface = Charcoal,
    onSurface = WarmWhite,
    surfaceVariant = CharcoalLight,
    onSurfaceVariant = MutedSilver,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF1F273D),
    error = CrimsonSos,
    onError = WarmWhite
)

private val CompanioHighContrastColorScheme = CompanioDarkColorScheme.copy(
    background = Color(0xFF03050B),
    surface = Color(0xFF0E1424),
    surfaceVariant = Color(0xFF18223A),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFD6DCE8),
    outline = ChampagneGold,
    primary = ChampagneGoldBright
)

val CompanioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CompanioTheme(
    highContrast: Boolean = false,
    fontScaleMultiplier: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (highContrast) CompanioHighContrastColorScheme else CompanioDarkColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildCompanioTypography(fontScaleMultiplier),
        shapes = CompanioShapes,
        content = content
    )
}
