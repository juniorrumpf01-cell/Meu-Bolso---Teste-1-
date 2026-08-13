package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Strict Light Theme Only for Meu Bolso (as requested: "UTILIZAR SOMENTE TEMA CLARO. NÃO criar modo escuro.")
private val MeuBolsoColorScheme = lightColorScheme(
    primary = AccentPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = SurfaceVariantWhite,
    onPrimaryContainer = NeutralDark,
    secondary = NeutralMedium,
    onSecondary = SurfaceWhite,
    secondaryContainer = NeutralBorder,
    onSecondaryContainer = NeutralDark,
    tertiary = AccentGreen,
    onTertiary = SurfaceWhite,
    tertiaryContainer = AccentGreenLight,
    onTertiaryContainer = AccentGreen,
    background = NeutralBackground,
    onBackground = NeutralDark,
    surface = SurfaceWhite,
    onSurface = NeutralDark,
    surfaceVariant = SurfaceVariantWhite,
    onSurfaceVariant = NeutralMedium,
    outline = NeutralBorder,
    outlineVariant = NeutralBorder,
    error = AccentRed,
    onError = SurfaceWhite,
    errorContainer = AccentRedLight,
    onErrorContainer = AccentRed
)

@Composable
fun MeuBolsoTheme(
    darkTheme: Boolean = false, // Always light theme
    dynamicColor: Boolean = false, // Keep intentional curated palette
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MeuBolsoColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) = MeuBolsoTheme(darkTheme, dynamicColor, content)

