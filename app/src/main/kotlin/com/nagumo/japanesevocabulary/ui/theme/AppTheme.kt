package com.nagumo.japanesevocabulary.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appThemeDataStore by preferencesDataStore(name = "app_theme_preferences")
private val THEME_KEY = stringPreferencesKey("selected_theme")

enum class AppThemeOption(val title: String, val subtitle: String) {
    MIDNIGHT_PURPLE("Midnight Purple", "Deep purple • violet • lavender"),
    OCEAN_BLUE("Ocean Blue", "Navy • cyan • sky blue"),
    SAKURA("Sakura", "Soft pink • cherry blossom"),
    EMERALD("Emerald", "Forest green • mint • cream"),
    MINIMAL_LIGHT("Minimal Light", "White • grey • subtle blue"),
    AMOLED_DARK("AMOLED Dark", "Pure black • vivid accents");

    companion object {
        fun fromName(value: String?): AppThemeOption =
            entries.firstOrNull { it.name == value } ?: MIDNIGHT_PURPLE
    }
}

data class AppPaletteColors(
    val background: Color,
    val card: Color,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val success: Color,
    val warning: Color,
    val secondaryAccent: Color,
    val track: Color,
    val isDark: Boolean
)

fun AppThemeOption.colors(): AppPaletteColors = when (this) {
    AppThemeOption.MIDNIGHT_PURPLE -> AppPaletteColors(
        Color(0xFF171126), Color(0xFF29203F), Color(0xFFC5A4FF),
        Color(0xFFF7F1FF), Color(0xFFB9ADC9), Color(0xFF9AE6C0),
        Color(0xFFFFC078), Color(0xFF9D8BFF), Color(0xFF44365F), true
    )
    AppThemeOption.OCEAN_BLUE -> AppPaletteColors(
        Color(0xFF101A35), Color(0xFF1C2948), Color(0xFF64D8F5),
        Color(0xFFF5F8FF), Color(0xFFABBBD1), Color(0xFF8FE0B8),
        Color(0xFFFFC078), Color(0xFF91C9FF), Color(0xFF344466), true
    )
    AppThemeOption.SAKURA -> AppPaletteColors(
        Color(0xFFFFF3F7), Color(0xFFFFFFFF), Color(0xFFE66F9A),
        Color(0xFF382431), Color(0xFF876D7A), Color(0xFF438B69),
        Color(0xFFB87532), Color(0xFFB58AD9), Color(0xFFF1DCE5), false
    )
    AppThemeOption.EMERALD -> AppPaletteColors(
        Color(0xFF10251F), Color(0xFF1D382F), Color(0xFF83D9AE),
        Color(0xFFF1FFF7), Color(0xFFAAC8B8), Color(0xFF9BE6A7),
        Color(0xFFFFC078), Color(0xFFB9D98C), Color(0xFF345447), true
    )
    AppThemeOption.MINIMAL_LIGHT -> AppPaletteColors(
        Color(0xFFF4F6FA), Color(0xFFFFFFFF), Color(0xFF3977B8),
        Color(0xFF172334), Color(0xFF68788B), Color(0xFF36845D),
        Color(0xFFB87932), Color(0xFF6D9DD1), Color(0xFFDCE3EC), false
    )
    AppThemeOption.AMOLED_DARK -> AppPaletteColors(
        Color(0xFF000000), Color(0xFF111111), Color(0xFFFF4FA3),
        Color(0xFFFFFFFF), Color(0xFFAAAAAA), Color(0xFF5BE0A0),
        Color(0xFFFFB454), Color(0xFF62B9FF), Color(0xFF292929), true
    )
}

object AppPalette {
    var current by mutableStateOf(AppThemeOption.MIDNIGHT_PURPLE.colors())
        private set

    fun apply(option: AppThemeOption) {
        current = option.colors()
    }
}

val Context.appThemeFlow: Flow<AppThemeOption>
    get() = appThemeDataStore.data.map { preferences ->
        AppThemeOption.fromName(preferences[THEME_KEY])
    }

suspend fun Context.saveAppTheme(option: AppThemeOption) {
    appThemeDataStore.edit { it[THEME_KEY] = option.name }
}
