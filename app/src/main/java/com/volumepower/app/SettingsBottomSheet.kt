package com.volumepower.app

import android.view.LayoutInflater
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.volumepower.app.databinding.BottomSheetSettingsBinding
import com.volumepower.app.settings.AppLanguage
import com.volumepower.app.settings.PreferencesRepository
import com.volumepower.app.settings.ThemeMode

/**
 * Bottom sheet impostazioni. Tema e lingua aggiornano solo le SharedPreferences,
 * poi l'Activity viene ricreata cosi' le risorse XML vengono ricaricate.
 */
class SettingsBottomSheet(
    private val activity: MainActivity,
    private val preferences: PreferencesRepository,
    private val onThemeOrLanguageChanged: () -> Unit
) {

    fun show() {
        val dialog = BottomSheetDialog(activity)
        val binding = BottomSheetSettingsBinding.inflate(LayoutInflater.from(activity))
        dialog.setContentView(binding.root)

        when (preferences.themeMode) {
            ThemeMode.LIGHT -> binding.themeToggle.check(R.id.themeLightButton)
            ThemeMode.DARK -> binding.themeToggle.check(R.id.themeDarkButton)
        }
        when (preferences.language) {
            AppLanguage.ENGLISH -> binding.languageToggle.check(R.id.langEnglishButton)
            AppLanguage.ITALIAN -> binding.languageToggle.check(R.id.langItalianButton)
        }

        binding.themeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val mode = when (checkedId) {
                R.id.themeLightButton -> ThemeMode.LIGHT
                else -> ThemeMode.DARK
            }
            if (mode != preferences.themeMode) {
                preferences.themeMode = mode
                dialog.dismiss()
                onThemeOrLanguageChanged()
            }
        }

        binding.languageToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val language = when (checkedId) {
                R.id.langItalianButton -> AppLanguage.ITALIAN
                else -> AppLanguage.ENGLISH
            }
            if (language != preferences.language) {
                preferences.language = language
                dialog.dismiss()
                onThemeOrLanguageChanged()
            }
        }

        dialog.show()
    }
}
