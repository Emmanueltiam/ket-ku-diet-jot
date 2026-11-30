package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KetDarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyCardElevated,
    onPrimaryContainer = GoldSoft,
    secondary = RoyalBlueBright,
    onSecondary = Color.White,
    secondaryContainer = NavyCard,
    onSecondaryContainer = LightOnDark,
    tertiary = SacredGold,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = LightOnDark,
    surface = NavySurface,
    onSurface = LightOnDark,
    surfaceVariant = NavyCard,
    onSurfaceVariant = MutedOnDark,
    outline = Color(0xFF2B457A),
    outlineVariant = Color(0xFF1D335E),
    error = Color(0xFFF87171),
    onError = NavyDeep
)

private val KetLightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = SoftBlueTint,
    onPrimaryContainer = RoyalBlueDark,
    secondary = SacredGold,
    onSecondary = NavyDeep,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldMuted,
    tertiary = RoyalBlueBright,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = WhiteSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftBlueTint,
    onSurfaceVariant = InkSecondary,
    outline = SlateBorder,
    outlineVariant = Color(0xFFE3EAF5),
    error = StatusError,
    onError = Color.White
)

val KetShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KetKuDietJotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KetDarkColorScheme else KetLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KetTypography,
        shapes = KetShapes,
        content = content
    )
}
