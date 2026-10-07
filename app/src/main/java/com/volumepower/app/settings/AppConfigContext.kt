package com.volumepower.app.settings

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

/**
 * Costruisce un Context dell'app a partire dalle sole preferenze utente.
 * Non usa la night mode di sistema/AppCompat ne' le API di lingua per-app.
 *
 * - Lingua → Configuration.locale → carica le stringhe da values-en/ o values-it/
 * - Tema → applicato a parte con setTheme(Theme.VolumePowerApp.Light/Dark)
 */
object AppConfigContext {

    fun wrap(base: Context, preferences: PreferencesRepository): Context {
        val locale = Locale.forLanguageTag(preferences.language.localeTag)
        Locale.setDefault(locale)

        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(locale))
        // uiMode neutro: il tema non segue la night mode di sistema/AppCompat.
        config.uiMode =
            (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                Configuration.UI_MODE_NIGHT_UNDEFINED

        return base.createConfigurationContext(config)
    }
}
