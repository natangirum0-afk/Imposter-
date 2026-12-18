package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ImposterColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = BoneWhite,
    primaryContainer = DeepRed,
    onPrimaryContainer = BoneWhite,
    secondary = ScarletGlow,
    onSecondary = ObsidianBlack,
    secondaryContainer = CrimsonSoftContainer,
    onSecondaryContainer = BoneWhite,
    tertiary = GoldAccent,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = BoneWhite,
    surface = DeepCharcoal,
    onSurface = BoneWhite,
    surfaceVariant = SlateCard,
    onSurfaceVariant = MutedAsh,
    surfaceContainerHigh = ElevatedCard,
    outline = SubtleOutline,
    outlineVariant = CrimsonOutline,
    error = ScarletGlow,
    onError = ObsidianBlack,
)

private val ImposterShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun ImposterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ImposterColorScheme,
        typography = ImposterTypography,
        shapes = ImposterShapes,
        content = content,
    )
}
