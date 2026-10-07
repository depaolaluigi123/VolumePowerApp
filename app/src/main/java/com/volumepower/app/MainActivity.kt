package com.volumepower.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.AttrRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.volumepower.app.databinding.ActivityMainBinding
import com.volumepower.app.settings.AppConfigContext
import com.volumepower.app.settings.PreferencesRepository
import com.volumepower.app.settings.ThemeManager
import com.volumepower.app.settings.ThemeMode
import com.volumepower.app.settings.TriggerKey

/**
 * Schermata principale:
 * - pulsante unico per attivare/disattivare la funzione;
 * - scelta del tasto (Volume + / Volume −) che fa da Power;
 * - avviso se manca il permesso di accessibilita';
 * - impostazioni (tema, lingua) in un bottom sheet.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var preferences: PreferencesRepository

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppConfigContext.wrap(newBase, PreferencesRepository(newBase)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        preferences = PreferencesRepository(this)
        setTheme(ThemeManager.styleRes(preferences.themeMode))
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        applyWindowChrome()
        bindUi()
        maybeRequestNotificationPermission()

        // Riallinea il servizio allo stato salvato (es. dopo un riavvio del telefono).
        if (preferences.featureEnabled) VolumePowerForegroundService.start(this)
    }

    override fun onResume() {
        super.onResume()
        // Il permesso di accessibilita' puo' cambiare mentre l'utente e' nelle impostazioni.
        render()
    }

    private fun bindUi() {
        binding.powerButton.setOnClickListener { view ->
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            setFeatureEnabled(!preferences.featureEnabled)
        }

        binding.triggerToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val key = when (checkedId) {
                R.id.triggerVolumeDownButton -> TriggerKey.VOLUME_DOWN
                else -> TriggerKey.VOLUME_UP
            }
            if (key == preferences.triggerKey) return@addOnButtonCheckedListener
            preferences.triggerKey = key
            // Aggiorna il testo della notifica; i servizi leggono il tasto a ogni pressione.
            if (preferences.featureEnabled) VolumePowerForegroundService.start(this)
            render()
        }

        binding.accessibilityButton.setOnClickListener { openAccessibilitySettings() }

        binding.settingsButton.setOnClickListener {
            SettingsBottomSheet(
                activity = this,
                preferences = preferences,
                onThemeOrLanguageChanged = {
                    if (preferences.featureEnabled) VolumePowerForegroundService.start(this)
                    recreate()
                }
            ).show()
        }
    }

    private fun setFeatureEnabled(enabled: Boolean) {
        preferences.featureEnabled = enabled
        if (enabled) {
            VolumePowerForegroundService.start(this)
        } else {
            VolumePowerForegroundService.stop(this)
        }
        render()
    }

    private fun render() {
        val enabled = preferences.featureEnabled
        val key = preferences.triggerKey
        val keyLabel = getString(key.labelRes)
        val otherKeyLabel = getString(key.other.labelRes)

        binding.powerButton.setBackgroundResource(
            if (enabled) R.drawable.bg_power_on else R.drawable.bg_power_off
        )
        binding.powerButton.imageTintList = ColorStateList.valueOf(
            themeColor(if (enabled) R.attr.onPowerColor else R.attr.textSecondary)
        )
        binding.powerButton.contentDescription = getString(
            if (enabled) R.string.power_button_turn_off else R.string.power_button_turn_on
        )
        binding.powerStateText.text = getString(
            if (enabled) R.string.power_state_on else R.string.power_state_off
        )
        binding.powerStateText.setTextColor(
            themeColor(if (enabled) R.attr.accentColor else R.attr.textPrimary)
        )
        binding.statusText.text =
            if (enabled) getString(R.string.status_on_format, keyLabel) else getString(R.string.status_off)

        val checkedId = when (key) {
            TriggerKey.VOLUME_UP -> R.id.triggerVolumeUpButton
            TriggerKey.VOLUME_DOWN -> R.id.triggerVolumeDownButton
        }
        if (binding.triggerToggle.checkedButtonId != checkedId) binding.triggerToggle.check(checkedId)
        binding.triggerHint.text = getString(R.string.trigger_hint_format, otherKeyLabel)

        val needsAccessibility = enabled && !AccessibilityUtils.isServiceEnabled(this)
        binding.accessibilityPanel.visibility = if (needsAccessibility) View.VISIBLE else View.GONE
    }

    private fun openAccessibilitySettings() {
        Toast.makeText(this, R.string.accessibility_toast, Toast.LENGTH_LONG).show()
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun applyWindowChrome() {
        val lightBars = preferences.themeMode == ThemeMode.LIGHT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = lightBars
            isAppearanceLightNavigationBars = lightBars
        }
        window.statusBarColor = ContextCompat.getColor(
            this,
            if (lightBars) R.color.light_status_bar else R.color.dark_status_bar
        )
        window.navigationBarColor = ContextCompat.getColor(
            this,
            if (lightBars) R.color.light_nav_bar else R.color.dark_nav_bar
        )
    }

    private fun themeColor(@AttrRes attr: Int): Int {
        val value = TypedValue()
        theme.resolveAttribute(attr, value, true)
        return value.data
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
