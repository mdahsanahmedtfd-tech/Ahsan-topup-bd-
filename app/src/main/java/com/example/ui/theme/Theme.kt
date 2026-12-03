package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AhsanLightColorScheme = lightColorScheme(
    primary = CrimsonRed,
    onPrimary = Color.White,
    primaryContainer = SoftRedBg,
    onPrimaryContainer = CrimsonDark,
    secondary = DarkCharcoal,
    onSecondary = Color.White,
    secondaryContainer = SoftFieldBg,
    onSecondaryContainer = DarkCharcoal,
    tertiary = LiveChatBlue,
    onTertiary = Color.White,
    background = PageGray,
    onBackground = DarkCharcoal,
    surface = CardWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftFieldBg,
    onSurfaceVariant = MutedText,
    outline = LightBorder,
    error = CrimsonRed,
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun AhsanTopUpTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AhsanLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
