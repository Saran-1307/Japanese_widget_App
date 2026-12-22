package com.nagumo.japanesevocabulary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun JapaneseVocabularyWidgetTheme(
    appTheme: AppThemeOption = AppThemeOption.MIDNIGHT_PURPLE,
    content: @Composable () -> Unit
) {
    val palette = appTheme.colors()
    val scheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.background,
            secondary = palette.secondaryAccent,
            tertiary = palette.success,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.card,
            onSurface = palette.text,
            surfaceVariant = palette.track,
            onSurfaceVariant = palette.muted
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.text,
            secondary = palette.secondaryAccent,
            tertiary = palette.success,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.card,
            onSurface = palette.text,
            surfaceVariant = palette.track,
            onSurfaceVariant = palette.muted
        )
    }
    MaterialTheme(colorScheme = scheme, typography = Typography, content = content)
}
