package com.first72

import android.content.Context
import android.content.res.Configuration
import com.first72.data.LanguagePreference
import java.util.Locale

/**
 * Sync locale bootstrap for [android.app.Activity.attachBaseContext] without AppCompat
 * (no new dependencies). Mirrors the user's language choice for instant apply + cold start.
 *
 * DataStore remains the user-facing preference store; this SharedPreferences mirror exists
 * only so the first frame can load the correct resources before async DataStore emits.
 */
object LocaleManager {
    private const val PREFS = "first72_locale"
    private const val KEY_LANGUAGE = "language_code"

    fun wrap(context: Context): Context {
        val code = getLanguageCode(context)
        return localizedContext(context, code)
    }

    fun localizedContext(context: Context, code: String = getLanguageCode(context)): Context {
        val locale = localeForCode(code)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }

    fun getLanguageCode(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = prefs.getString(KEY_LANGUAGE, null)
        if (stored != null) {
            return LanguagePreference.fromCode(stored).code
        }
        val initial = resolveFromDeviceLocale()
        prefs.edit().putString(KEY_LANGUAGE, initial.code).apply()
        return initial.code
    }

    fun getLanguage(context: Context): LanguagePreference =
        LanguagePreference.fromCode(getLanguageCode(context))

    /** Persist sync mirror used by [wrap]. Call together with DataStore [UserPreferencesStore.setLanguage]. */
    fun setLanguage(context: Context, language: LanguagePreference) {
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply()
    }

    /** First install: device language if supported, else English. */
    fun resolveFromDeviceLocale(): LanguagePreference {
        val device = Locale.getDefault().language
        return LanguagePreference.fromCode(device)
    }

    fun localeForCode(code: String): Locale = Locale.forLanguageTag(
        LanguagePreference.fromCode(code).code,
    )

    fun isRtl(context: Context): Boolean =
        getLanguage(context) == LanguagePreference.Arabic
}
