package com.volumepower.app.settings

import com.volumepower.app.R

/**
 * Associa la preferenza tema dell'utente a uno stile dell'app.
 * I colori arrivano da colors_light.xml / colors_dark.xml tramite lo stile, non dalla dark mode di sistema.
 */
object ThemeManager {

    fun styleRes(mode: ThemeMode): Int = when (mode) {
        ThemeMode.LIGHT -> R.style.Theme_VolumePowerApp_Light
        ThemeMode.DARK -> R.style.Theme_VolumePowerApp_Dark
    }
}
