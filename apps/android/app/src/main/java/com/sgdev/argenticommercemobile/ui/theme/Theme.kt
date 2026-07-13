package com.sgdev.argenticommercemobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ArgentiColorScheme = lightColorScheme(
    primary = ArgentiBrand,
    onPrimary = ArgentiPanel,
    secondary = ArgentiBrand2,
    onSecondary = ArgentiInk,
    tertiary = ArgentiBrand3,
    onTertiary = ArgentiPanel,
    background = ArgentiBg,
    onBackground = ArgentiInk,
    surface = ArgentiPanel,
    onSurface = ArgentiInk,
    surfaceVariant = ArgentiSurfaceVariant,
    onSurfaceVariant = ArgentiMuted,
    outline = ArgentiLine,
    error = ArgentiDanger,
)

@Composable
fun ArgentiCommerceMobileTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArgentiColorScheme,
        typography = Typography,
        content = content,
    )
}