package com.volumepower.app.settings

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Resources
import android.media.AudioManager
import android.view.KeyEvent
import androidx.annotation.StringRes
import com.volumepower.app.R

/**
 * Scelte persistenti dell'utente (SharedPreferences).
 *
 * Letto sia dalla UI sia dai servizi (accessibilita' e foreground) ad ogni
 * pressione del tasto, cosi' un cambio fatto in app vale subito senza riavvii.
 */
class PreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Feature attiva: il tasto scelto fa da Power. Default true (comportamento storico dell'app). */
    var featureEnabled: Boolean
        get() = prefs.getBoolean(KEY_FEATURE_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_FEATURE_ENABLED, value).commit()
        }

    /** Tasto volume che fa da Power. Default Volume + (comportamento storico dell'app). */
    var triggerKey: TriggerKey
        get() = TriggerKey.fromStorage(prefs.getString(KEY_TRIGGER_KEY, TriggerKey.VOLUME_UP.storageValue))
        set(value) {
            prefs.edit().putString(KEY_TRIGGER_KEY, value.storageValue).commit()
        }

    var themeMode: ThemeMode
        get() = ThemeMode.fromStorage(prefs.getString(KEY_THEME, ThemeMode.DARK.storageValue))
        set(value) = prefs.edit().putString(KEY_THEME, value.storageValue).apply()

    var language: AppLanguage
        get() = AppLanguage.fromStorage(prefs.getString(KEY_LANGUAGE, null))
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value.storageValue).apply()

    companion object {
        private const val PREFS_NAME = "volume_power_prefs"
        private const val KEY_FEATURE_ENABLED = "feature_enabled"
        private const val KEY_TRIGGER_KEY = "trigger_key"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_LANGUAGE = "language"
    }
}

/**
 * Tasto volume associato alla funzione Power.
 * [keyCode] per AccessibilityService.onKeyEvent, [adjustDirection] per VolumeProvider.onAdjustVolume.
 */
enum class TriggerKey(
    val storageValue: String,
    val keyCode: Int,
    val adjustDirection: Int,
    @StringRes val labelRes: Int
) {
    VOLUME_UP("volume_up", KeyEvent.KEYCODE_VOLUME_UP, AudioManager.ADJUST_RAISE, R.string.trigger_volume_up),
    VOLUME_DOWN("volume_down", KeyEvent.KEYCODE_VOLUME_DOWN, AudioManager.ADJUST_LOWER, R.string.trigger_volume_down);

    /** L'altro tasto volume, che continua a regolare il volume normalmente. */
    val other: TriggerKey
        get() = if (this == VOLUME_UP) VOLUME_DOWN else VOLUME_UP

    companion object {
        fun fromStorage(value: String?): TriggerKey =
            entries.firstOrNull { it.storageValue == value } ?: VOLUME_UP
    }
}

enum class ThemeMode(val storageValue: String) {
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: DARK
    }
}

enum class AppLanguage(val storageValue: String, val localeTag: String) {
    ENGLISH("en", "en"),
    ITALIAN("it", "it");

    companion object {
        fun fromStorage(value: String?): AppLanguage =
            entries.firstOrNull { it.storageValue == value } ?: systemDefault()

        /** Primo avvio: italiano se il telefono e' in italiano, altrimenti inglese. */
        private fun systemDefault(): AppLanguage {
            val systemLanguage = Resources.getSystem().configuration.locales[0].language
            return if (systemLanguage == ITALIAN.localeTag) ITALIAN else ENGLISH
        }
    }
}
