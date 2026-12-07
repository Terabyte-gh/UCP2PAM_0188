package com.example.ucp2pam_0188.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

object TernakShapes {
    val Card = RoundedCornerShape(16.dp)
    val Button = RoundedCornerShape(12.dp)
    val Input = RoundedCornerShape(10.dp)
    val Stamp = RoundedCornerShape(6.dp)
}

private val LightColorScheme = lightColorScheme(
    primary = PasturePrimary,
    onPrimary = OnPasturePrimary,
    primaryContainer = PastureContainer,
    onPrimaryContainer = OnPastureContainer,
    secondary = LoamSecondary,
    onSecondary = OnLoamSecondary,
    secondaryContainer = LoamContainer,
    onSecondaryContainer = OnLoamContainer,
    tertiary = TerracottaAccent,
    onTertiary = OnTerracottaAccent,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = LinenBg,
    onBackground = LoamInk,
    surface = CreamSurface,
    onSurface = LoamInk,
    surfaceVariant = ChaffSurfaceVariant,
    onSurfaceVariant = BarkMuted,
    outline = FieldOutline,
    outlineVariant = HairlineBorder,
    error = BrickError,
    onError = OnBrickError,
    errorContainer = BrickErrorContainer,
    onErrorContainer = OnBrickErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = SageLightPrimary,
    onPrimary = OnSageDark,
    primaryContainer = SageDarkContainer,
    onPrimaryContainer = OnSageLightContainer,
    secondary = SandSecondary,
    onSecondary = OnSandDark,
    secondaryContainer = SandDarkContainer,
    onSecondaryContainer = OnSandLightContainer,
    tertiary = ClayLightAccent,
    onTertiary = OnClayDark,
    tertiaryContainer = ClayDarkContainer,
    onTertiaryContainer = OnClayLightContainer,
    background = NightSoilBg,
    onBackground = ParchmentInk,
    surface = NightCardSurface,
    onSurface = ParchmentInk,
    surfaceVariant = NightVariant,
    onSurfaceVariant = StoneMuted,
    outline = NightOutline,
    outlineVariant = NightHairline,
    error = ErrorLight,
    onError = OnErrorDark,
    errorContainer = ErrorDarkContainer,
    onErrorContainer = OnErrorLightContainer
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Dynamic color dinonaktifkan agar palet hangat bumi tetap konsisten di Android 12+
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TernakTypography,
        content = content
    )
}
