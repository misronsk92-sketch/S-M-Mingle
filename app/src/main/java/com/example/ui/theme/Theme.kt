package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SSMingleDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = IceWhite,
    primaryContainer = DeepCobaltContainer,
    onPrimaryContainer = LuminousCyan,
    secondary = LuminousCyan,
    onSecondary = ObsidianBlack,
    secondaryContainer = IceCyanContainer,
    onSecondaryContainer = SoftIce,
    tertiary = AmberNearby,
    onTertiary = ObsidianBlack,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = IceWhite,
    background = ObsidianBlack,
    onBackground = IceWhite,
    surface = MidnightBase,
    onSurface = IceWhite,
    surfaceVariant = DeepNavySurface,
    onSurfaceVariant = SlateSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = MidnightBase,
    surfaceContainer = DeepNavySurface,
    surfaceContainerHigh = CobaltSurfaceElevated,
    surfaceContainerHighest = CobaltSurfaceHighest,
    outline = MidnightOutline,
    outlineVariant = MidnightOutlineSubtle,
    error = CrimsonAlert,
    onError = IceWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = IceWhite
)

val SSMingleShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SSMingleChatTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SSMingleDarkColorScheme,
        typography = AppTypography,
        shapes = SSMingleShapes,
        content = content
    )
}
