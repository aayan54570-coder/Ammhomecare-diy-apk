package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LuxuryDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldContainer,
    onPrimaryContainer = BrightGold,
    secondary = SapphireTracking,
    onSecondary = ObsidianBlack,
    secondaryContainer = SapphireContainer,
    onSecondaryContainer = AlabasterWhite,
    tertiary = EmeraldLive,
    onTertiary = ObsidianBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = AlabasterWhite,
    background = ObsidianBlack,
    onBackground = AlabasterWhite,
    surface = SlateSurface,
    onSurface = AlabasterWhite,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSlateText,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = SurfaceHighlight,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder.copy(alpha = 0.55f),
    error = CrimsonAlert,
    onError = ObsidianBlack,
    errorContainer = CrimsonContainer,
    onErrorContainer = AlabasterWhite
)

private val LuxuryLightColorScheme = lightColorScheme(
    primary = DarkGoldAccent,
    onPrimary = LightCardSurface,
    primaryContainer = ColorTokens.LightGoldWash,
    onPrimaryContainer = DeepCharcoal,
    secondary = SapphireTracking,
    onSecondary = LightCardSurface,
    background = LightAlabaster,
    onBackground = DeepCharcoal,
    surface = LightCardSurface,
    onSurface = DeepCharcoal,
    surfaceVariant = LightElevated,
    onSurfaceVariant = MutedSlateText,
    outline = HairlineBorder.copy(alpha = 0.25f)
)

private object ColorTokens {
    val LightGoldWash = androidx.compose.ui.graphics.Color(0xFFF3E9CC)
}

val AamShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AamHomeCareTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LuxuryDarkColorScheme else LuxuryLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AamTypography,
        shapes = AamShapes,
        content = content
    )
}
