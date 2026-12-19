package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LaraXDarkColorScheme = darkColorScheme(
    primary = ChromeBright,
    onPrimary = VoidBlack,
    primaryContainer = ChromeDark,
    onPrimaryContainer = PureWhite,
    secondary = ChromeLight,
    onSecondary = VoidBlack,
    secondaryContainer = PanelBgElevated,
    onSecondaryContainer = SoftWhite,
    tertiary = ChromeMid,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = PureWhite,
    surface = PanelBg,
    onSurface = PureWhite,
    surfaceVariant = PanelBgElevated,
    onSurfaceVariant = SubtleWhite,
    outline = ChromeMid,
    outlineVariant = ChromeDark,
)

@Composable
fun PainelLaraXTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LaraXDarkColorScheme,
        typography = AppTypography,
        content = content,
    )
}
