package com.manekelsa.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ManeKelsaLightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = CreamWhite,
    secondary = RustOrange,
    onSecondary = Charcoal,
    background = SoftSand,
    onBackground = Charcoal,
    surface = CreamWhite,
    onSurface = Charcoal
)

private val ManeKelsaDarkColors = darkColorScheme(
    primary = RustOrange,
    onPrimary = Charcoal,
    secondary = DeepGreen,
    onSecondary = CreamWhite,
    background = Charcoal,
    onBackground = CreamWhite,
    surface = DarkOlive,
    onSurface = CreamWhite
)

@Composable
fun ManeKelsaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ManeKelsaLightColors,
        typography = AppTypography,
        content = content
    )
}
