package com.example.neryva.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Aqua,
    secondary = Seafoam,
    tertiary = Coral,
    background = OceanDeep,
    surface = OceanBlue,
    onPrimary = OceanDeep,
    onSecondary = OceanDeep,
    onTertiary = OceanDeep,
    onBackground = IceWhite,
    onSurface = IceWhite
)

private val LightColorScheme = lightColorScheme(
    primary = OceanBlue,
    secondary = Aqua,
    tertiary = Coral,
    background = IceWhite,
    surface = Seafoam,
    onPrimary = IceWhite,
    onSecondary = OceanDeep,
    onTertiary = OceanDeep,
    onBackground = OceanDeep,
    onSurface = OceanDeep
)

@Composable
fun NeryvaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NeryvaTypography,
        content = content
    )
}
