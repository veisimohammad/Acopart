package com.example.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppThemeMode

private val LightColors = lightColorScheme(
    primary = AcoNavyDeep,
    onPrimary = AcoWhite,
    primaryContainer = AcoBlueTint,
    onPrimaryContainer = AcoNavyDeep,
    secondary = AcoSteelBlue,
    onSecondary = AcoWhite,
    secondaryContainer = AcoBlueSoft,
    onSecondaryContainer = AcoNavyDeep,
    tertiary = AcoOrangeAccent,
    onTertiary = AcoWhite,
    tertiaryContainer = AcoOrangeSoft,
    onTertiaryContainer = AcoOrangeDark,
    background = AcoGrayBg,
    onBackground = AcoTextPrimary,
    surface = AcoWhite,
    onSurface = AcoTextPrimary,
    surfaceVariant = AcoGrayCard,
    onSurfaceVariant = AcoTextSecondary,
    outline = AcoBorderLight,
    error = AcoError,
    onError = AcoWhite,
    errorContainer = AcoErrorSoft,
    onErrorContainer = AcoError
)

private val DarkColors = darkColorScheme(
    primary = AcoSteelBlue,
    onPrimary = AcoWhite,
    primaryContainer = AcoIndustrialBlue,
    onPrimaryContainer = AcoWhite,
    secondary = AcoOrangeAccent,
    onSecondary = AcoWhite,
    secondaryContainer = AcoDarkSurfaceHigh,
    onSecondaryContainer = AcoDarkText,
    tertiary = AcoOrangeAccent,
    onTertiary = AcoWhite,
    tertiaryContainer = AcoOrangeDark,
    onTertiaryContainer = AcoWhite,
    background = AcoDarkBg,
    onBackground = AcoDarkText,
    surface = AcoDarkSurface,
    onSurface = AcoDarkText,
    surfaceVariant = AcoDarkSurfaceHigh,
    onSurfaceVariant = AcoDarkTextSecondary,
    outline = AcoDarkBorder,
    error = AcoError,
    onError = AcoWhite
)

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PERSIAN }

@Composable
fun AcoPartPodinehTheme(
    language: AppLanguage = AppLanguage.PERSIAN,
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = if (useDark) DarkColors else LightColors,
            typography = buildAcoTypography(language),
            shapes = AcoShapes,
            content = content
        )
    }
}
