package pe.edu.upeu.clinicamobil.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ClinicaPrimaryLight,
    onPrimary = ClinicaOnPrimaryLight,
    primaryContainer = ClinicaPrimaryContainerLight,
    onPrimaryContainer = ClinicaOnPrimaryContainerLight,
    secondary = ClinicaSecondaryLight,
    onSecondary = ClinicaOnSecondaryLight,
    secondaryContainer = ClinicaSecondaryContainerLight,
    onSecondaryContainer = ClinicaOnSecondaryContainerLight,
    tertiary = ClinicaTertiaryLight,
    onTertiary = ClinicaOnTertiaryLight,
    tertiaryContainer = ClinicaTertiaryContainerLight,
    onTertiaryContainer = ClinicaOnTertiaryContainerLight,
    background = ClinicaBackgroundLight,
    onBackground = ClinicaOnBackgroundLight,
    surface = ClinicaSurfaceLight,
    onSurface = ClinicaOnSurfaceLight,
    surfaceVariant = ClinicaSurfaceVariantLight,
    onSurfaceVariant = ClinicaOnSurfaceVariantLight,
    error = ClinicaErrorLight,
    onError = ClinicaOnErrorLight,
    errorContainer = ClinicaErrorContainerLight,
    onErrorContainer = ClinicaOnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = ClinicaPrimaryDark,
    onPrimary = ClinicaOnPrimaryDark,
    primaryContainer = ClinicaPrimaryContainerDark,
    onPrimaryContainer = ClinicaOnPrimaryContainerDark,
    secondary = ClinicaSecondaryDark,
    onSecondary = ClinicaOnSecondaryDark,
    secondaryContainer = ClinicaSecondaryContainerDark,
    onSecondaryContainer = ClinicaOnSecondaryContainerDark,
    tertiary = ClinicaTertiaryDark,
    onTertiary = ClinicaOnTertiaryDark,
    tertiaryContainer = ClinicaTertiaryContainerDark,
    onTertiaryContainer = ClinicaOnTertiaryContainerDark,
    background = ClinicaBackgroundDark,
    onBackground = ClinicaOnBackgroundDark,
    surface = ClinicaSurfaceDark,
    onSurface = ClinicaOnSurfaceDark,
    surfaceVariant = ClinicaSurfaceVariantDark,
    onSurfaceVariant = ClinicaOnSurfaceVariantDark,
    error = ClinicaErrorDark,
    onError = ClinicaOnErrorDark,
    errorContainer = ClinicaErrorContainerDark,
    onErrorContainer = ClinicaOnErrorContainerDark
)

@Composable
fun ClinicaMobilTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ClinicaTypography,
        content = content
    )
}
