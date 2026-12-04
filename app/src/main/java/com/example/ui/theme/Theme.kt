package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val HistoriosColorScheme = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = Color.White,
    primaryContainer = RoyalNavyMid,
    onPrimaryContainer = TorchGoldLight,
    secondary = TorchGold,
    onSecondary = InkBrown,
    secondaryContainer = ParchmentCard,
    onSecondaryContainer = InkBrown,
    tertiary = SeaTurquoise,
    onTertiary = Color.White,
    tertiaryContainer = SeaTurquoiseSoft,
    onTertiaryContainer = SeaTurquoiseDeep,
    background = ParchmentBg,
    onBackground = InkBrown,
    surface = ParchmentSurface,
    onSurface = InkBrown,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = InkMuted,
    outline = ParchmentBorder,
    error = OttomanCrimson,
    onError = Color.White,
    errorContainer = OttomanCrimsonSoft,
    onErrorContainer = OttomanCrimsonDeep
)

private val HistoriosShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun HistoriosTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = HistoriosColorScheme,
            typography = HistoriosTypography,
            shapes = HistoriosShapes,
            content = content
        )
    }
}
