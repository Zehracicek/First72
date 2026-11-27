package com.first72.data

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.first72.LocaleManager
import com.first72.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "first72_user_preferences",
)

enum class ThemePreference(@StringRes val labelRes: Int) {
    Light(R.string.theme_light),
    System(R.string.theme_system_default),
}

enum class LanguagePreference(
    val code: String,
    @StringRes val labelRes: Int,
    @StringRes val aiLanguageNameRes: Int,
) {
    English("en", R.string.language_english, R.string.language_name_en),
    Turkish("tr", R.string.language_turkish, R.string.language_name_tr),
    Spanish("es", R.string.language_spanish, R.string.language_name_es),
    French("fr", R.string.language_french, R.string.language_name_fr),
    German("de", R.string.language_german, R.string.language_name_de),
    Arabic("ar", R.string.language_arabic, R.string.language_name_ar),
    ;

    companion object {
        fun fromCode(code: String): LanguagePreference =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: English

        fun fromStorageName(name: String?): LanguagePreference =
            entries.find { it.name == name } ?: fromCode(name ?: "en")
    }
}

class UserPreferencesStore(private val context: Context) {
    val theme: Flow<ThemePreference> =
        context.userPreferencesDataStore.data.map { prefs ->
            when (prefs[KEY_THEME]) {
                ThemePreference.System.name -> ThemePreference.System
                else -> ThemePreference.Light
            }
        }

    val language: Flow<LanguagePreference> =
        context.userPreferencesDataStore.data.map { prefs ->
            val stored = prefs[KEY_LANGUAGE]
            if (stored == null) {
                // First install: device locale if supported, else English. Mirror sync LocaleManager.
                val initial = LocaleManager.getLanguage(context)
                initial
            } else {
                LanguagePreference.fromStorageName(stored)
            }
        }

    val displayName: Flow<String> =
        context.userPreferencesDataStore.data.map { prefs ->
            prefs[KEY_DISPLAY_NAME]?.takeIf { it.isNotBlank() }
                ?: LocaleManager.wrap(context).getString(R.string.default_display_name)
        }

    val notificationsEnabled: Flow<Boolean> =
        context.userPreferencesDataStore.data.map { prefs ->
            prefs[KEY_NOTIFICATIONS] ?: true
        }

    /** Emergency country for SOS dial — not tied to [language]. */
    val emergencyCountry: Flow<EmergencyCountryPreference> =
        context.userPreferencesDataStore.data.map { prefs ->
            EmergencyCountryPreference.fromStorage(prefs[KEY_EMERGENCY_COUNTRY])
        }

    /** Optional manual emergency number (on-device only). */
    val customEmergencyNumber: Flow<String> =
        context.userPreferencesDataStore.data.map { prefs ->
            prefs[KEY_CUSTOM_EMERGENCY_NUMBER].orEmpty()
        }

    suspend fun setTheme(value: ThemePreference) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[KEY_THEME] = value.name
        }
    }

    suspend fun setLanguage(value: LanguagePreference) {
        LocaleManager.setLanguage(context, value)
        context.userPreferencesDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = value.name
        }
    }

    /** Persist device/default language into DataStore when missing (first run). */
    suspend fun ensureLanguageInitialized() {
        context.userPreferencesDataStore.edit { prefs ->
            if (prefs[KEY_LANGUAGE] == null) {
                val initial = LocaleManager.getLanguage(context)
                prefs[KEY_LANGUAGE] = initial.name
                LocaleManager.setLanguage(context, initial)
            } else {
                val language = LanguagePreference.fromStorageName(prefs[KEY_LANGUAGE])
                LocaleManager.setLanguage(context, language)
            }
        }
    }

    suspend fun setDisplayName(value: String) {
        val fallback = LocaleManager.wrap(context).getString(R.string.default_display_name)
        context.userPreferencesDataStore.edit { prefs ->
            prefs[KEY_DISPLAY_NAME] = value.trim().ifBlank { fallback }
        }
    }

    suspend fun setNotificationsEnabled(value: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[KEY_NOTIFICATIONS] = value
        }
    }

    suspend fun setEmergencyCountry(value: EmergencyCountryPreference) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[KEY_EMERGENCY_COUNTRY] = value.name
        }
    }

    suspend fun setCustomEmergencyNumber(value: String) {
        context.userPreferencesDataStore.edit { prefs ->
            val cleaned = EmergencyNumberResolver.sanitizeDialNumber(value)
            prefs[KEY_CUSTOM_EMERGENCY_NUMBER] =
                if (EmergencyNumberResolver.isDialable(cleaned)) cleaned else ""
        }
    }

    companion object {
        private val KEY_THEME = stringPreferencesKey("theme_preference")
        private val KEY_LANGUAGE = stringPreferencesKey("language_preference")
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        private val KEY_EMERGENCY_COUNTRY = stringPreferencesKey("emergency_country")
        private val KEY_CUSTOM_EMERGENCY_NUMBER = stringPreferencesKey("custom_emergency_number")
    }
}
