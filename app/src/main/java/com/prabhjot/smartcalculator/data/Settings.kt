package com.prabhjot.smartcalculator.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppTheme { DARK, LIGHT }
enum class FontSizeOption(val label: String, val scale: Float) {
    SMALL("Small", 0.85f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra Large", 1.3f)
}

data class AppSettings(
    val theme: AppTheme = AppTheme.DARK,
    val fontSize: FontSizeOption = FontSizeOption.LARGE,
    val buttonSound: Boolean = true,
    val vibration: Boolean = true,
    val decimalPlaces: Int = 2
)

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val SOUND = booleanPreferencesKey("button_sound")
        val VIBRATION = booleanPreferencesKey("vibration")
        val DECIMALS = intPreferencesKey("decimal_places")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            theme = runCatching {
                AppTheme.valueOf(prefs[Keys.THEME] ?: AppTheme.DARK.name)
            }.getOrDefault(AppTheme.DARK),
            fontSize = runCatching {
                FontSizeOption.valueOf(prefs[Keys.FONT_SIZE] ?: FontSizeOption.LARGE.name)
            }.getOrDefault(FontSizeOption.LARGE),
            buttonSound = prefs[Keys.SOUND] ?: true,
            vibration = prefs[Keys.VIBRATION] ?: true,
            decimalPlaces = prefs[Keys.DECIMALS] ?: 2
        )
    }

    suspend fun setTheme(theme: AppTheme) =
        context.dataStore.edit { it[Keys.THEME] = theme.name }

    suspend fun setFontSize(size: FontSizeOption) =
        context.dataStore.edit { it[Keys.FONT_SIZE] = size.name }

    suspend fun setButtonSound(on: Boolean) =
        context.dataStore.edit { it[Keys.SOUND] = on }

    suspend fun setVibration(on: Boolean) =
        context.dataStore.edit { it[Keys.VIBRATION] = on }

    suspend fun setDecimalPlaces(places: Int) =
        context.dataStore.edit { it[Keys.DECIMALS] = places }
}
