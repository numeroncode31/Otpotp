package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OtpAmoledColorScheme = darkColorScheme(
    primary = MintPrimary,
    onPrimary = MintOnPrimary,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintPrimary,
    secondary = CyanSecondary,
    onSecondary = AmoledBlack,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanSecondary,
    tertiary = AmberWarning,
    onTertiary = AmoledBlack,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberWarning,
    error = CoralError,
    onError = AmoledBlack,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError,
    background = AmoledBlack,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorderStrong,
    outlineVariant = SurfaceBorder,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun OtpLiaisonTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = OtpAmoledColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
