<details open>
<summary><b>EN English</b></summary>

<p align="center">
  <img src="readme-images/icon.png" width="128" height="128" alt="Volume Power App icon">
</p>

<h1 align="center">Volume Power App</h1>

<p align="center">
  <b>Is your phone's power button broken?</b> It happens more often than you might think: after years of use, a drop, or simple wear, the Power key can stop responding. A repair at a service center often costs as much as a used phone, and in the meantime you're left with a device that's still perfectly usable but with no convenient way to lock the screen or wake it up.
</p>

**Volume Power App** offers a software solution: it remaps the **Volume up** or **Volume down** key (you choose in the app) so it does the Power button's job:
- Screen on → locks the phone;
- Screen off → wakes the phone.

It's not an exact replacement for the hardware button (accessibility permissions, a persistent notification, and some volume trade-offs are required — see [Limitations](#important-limitations-android)), but for anyone with a broken Power button it's often enough to get by until a repair or phone replacement.

In technical terms: an Android app with a simple screen (on/off button, key choice, light/dark theme, English/Italian) that starts a background service; while the feature is on, the chosen key no longer changes the volume but handles screen lock and wake.

## Screenshots

<div align="center">

| | |
|---|---|
| [<img src="readme-images/main-off.png" width="320" alt="Main screen (off)">](readme-images/main-off.png) | [<img src="readme-images/active.png" width="320" alt="Feature active">](readme-images/active.png) |
| Main screen: feature off | Feature active with Volume + selected |
| [<img src="readme-images/settings.png" width="320" alt="Settings">](readme-images/settings.png) | [<img src="readme-images/notification.png" width="320" alt="Notification">](readme-images/notification.png) |
| Settings: theme and language | Persistent notification with Turn off |

</div>

## What the app does (summary)

1. Open **Volume Power App**: the screen shows a large **on/off** button, the key choice (**Volume +** or **Volume −**) and, if missing, a notice with a button to grant the accessibility permission.
2. With the feature **on**, a **foreground service** starts (persistent notification, with a **Turn off** button).
3. After the initial setup, the chosen key no longer changes the volume but:
   - **screen on** → locks the device (like "stand-by" / screen off with lock);
   - **screen off** → tries to turn the screen on (wake lock).
4. One tap on the on/off button (or **Turn off** in the notification) disables the feature: both volume keys go back to normal.

The other volume key is not modified and keeps adjusting the volume normally. The ⚙ icon lets you choose the **theme** (light/dark) and **language** (English/Italian).

> **Note:** If multimedia audio is playing in the background (e.g. music from Spotify, YouTube Music, or a podcast), **wake with Volume + does not work**: Android routes volume keys to the active media session instead of this app.

## Architecture

The app consists of four main components and one helper:

```
┌─────────────────┐
│   MainActivity  │  GUI: on/off, key choice, theme/language → start/stop FGS, accessibility notice
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────┐
│ VolumePowerForegroundService    │  Ongoing notification + MediaSession + VolumeProvider + silent AudioTrack
└──┬──────────────────────────────┘
   │   ▲ routes Volume +/− when screen is OFF (via MediaSession)
   │   │
   │   └─► ScreenWaker.wakeScreen(ctx) ◄──┐
   │                                       │
   ▼                                       │
┌──────────────────────────────────┐       │
│ VolumePowerAccessibilityService  │───────┘  onKeyEvent(): intercepts Volume + when screen is ON
└──────────────────────────────────┘
   │
   ▼
┌──────────────┐
│ WakeActivity │  Transparent activity with setTurnScreenOn(true) / setShowWhenLocked(true)
└──────────────┘
```

### Why two paths for Volume + (accessibility + MediaSession)

Android delivers key events in two different ways depending on screen state:

- **Screen on/unlocked:** the AccessibilityService receives `onKeyEvent()` and runs `GLOBAL_ACTION_LOCK_SCREEN`. Works everywhere.
- **Screen off (lock screen):** on MIUI/EMUI/OneUI the system **does not** call the accessibility service's `onKeyEvent()`: the key is handled at a lower level (PhoneWindowManager) and routed directly to the audio subsystem. To intercept it, the app registers an active `MediaSessionCompat` + `VolumeProviderCompat` REMOTE. The system delegates volume control to our `onAdjustVolume()`. To be "the current music session" and win routing, on `ACTION_SCREEN_OFF` an `AudioTrack` with zero PCM samples is started (real silence, volume 0, `MODE_STATIC` in an infinite loop = negligible CPU cost).

### MainActivity

- Main screen: single on/off button, key choice (Volume + / Volume −), notice linking to **Settings → Accessibility** if the service isn't enabled.
- On Android 13+ requests **Notifications** permission (required for the foreground service).
- Starts or stops `VolumePowerForegroundService` according to the on/off state.
- Choices (state, key, theme, language) are stored in `PreferencesRepository` (SharedPreferences) and read by the services on every key press: changes apply immediately, no restart needed.
- Theme and language are app-owned (`AppConfigContext`, `ThemeManager`), independent of system settings, as in the other apps in this repository.

### VolumePowerForegroundService

- Type: `foregroundServiceType="mediaPlayback|specialUse"` (Android 14+), with subtype declared in the manifest.
- Shows a **non-dismissible** notification while the service is active (tap → accessibility settings).
- `START_STICKY`: if the system kills the process, Android may restart the service.
- Registers an active `MediaSessionCompat` with `PLAYING` state and `setPlaybackToRemote(VolumeProviderCompat)`: when the system needs to adjust volume it calls our `onAdjustVolume(direction)`.
  - `ADJUST_RAISE` → `ScreenWaker.wakeScreen()` (volume + never raises the volume).
  - `ADJUST_LOWER` → delegates to `AudioManager.adjustStreamVolume(STREAM_MUSIC, ADJUST_LOWER, FLAG_SHOW_UI)` (volume − works normally).
- On `ACTION_SCREEN_OFF`: acquires a `PARTIAL_WAKE_LOCK`, reactivates the session, and starts a silent `AudioTrack` in `MODE_STATIC` infinite loop. On `ACTION_SCREEN_ON` releases everything.

### VolumePowerAccessibilityService

This is the core of the remapping. Android **does not allow** normal apps to read or intercept hardware volume keys without an **AccessibilityService** with a key filter:

- `flagRequestFilterKeyEvents` + `canRequestFilterKeyEvents="true"` in `res/xml/accessibility_service_config.xml`.
- In `onKeyEvent()`:
  - if the key is **Volume up**, returns `true` (event **consumed** → volume doesn't change);
  - on `ACTION_DOWN`, after a **debounce** of 400 ms:
    - `PowerManager.isInteractive == true` → `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`;
    - otherwise → `WakeLock` with `ACQUIRE_CAUSES_WAKEUP` to turn the screen on.

#### Debounce (400 ms)

The debounce prevents rapid Volume up presses from triggering multiple actions in a row (lock + wake, or double lock) due to key bounce or duplicate events.

- **Where it's declared:** constant `DEBOUNCE_MS = 400L` in the `companion object` of `VolumePowerAccessibilityService.kt`.
- **Where it's used:** in `handleVolumeUpPress()`: if less than 400 ms have passed since the last valid action, the press is ignored (`return`); otherwise `lastToggleAtMs` is updated and lock or wake is performed.

```kotlin
// VolumePowerAccessibilityService.kt
private const val DEBOUNCE_MS = 400L

if (now - lastToggleAtMs < DEBOUNCE_MS) return
lastToggleAtMs = now
```

To change sensitivity, modify `DEBOUNCE_MS` (higher values = less responsive but more stable).

## Permissions

| Permission | Reason |
|------------|--------|
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Background service visible to the user; the `mediaPlayback` type is required by Android 14 when the service plays audio (even silent) |
| `POST_NOTIFICATIONS` | Service notification (Android 13+) |
| `WAKE_LOCK` | Turn screen on when it's off |
| `TURN_SCREEN_ON` | Permission to turn the screen on from Android 14 |
| `MODIFY_AUDIO_SETTINGS` | Required to lower the system stream volume from `VolumeProvider.onAdjustVolume(ADJUST_LOWER)` |

Root and signed system permissions are not required.

## Important limitations (Android)

This is not a perfect copy of the **Power** button at the hardware/firmware level:

1. **Accessibility service required**  
   The user must manually enable "Volume Power App – volume key" in Accessibility. Without this step, remapping won't work.

2. **Screen lock ≠ full shutdown**  
   `GLOBAL_ACTION_LOCK_SCREEN` locks the device (PIN/biometrics if configured), like a lock screen. It doesn't power off the CPU like a real power-off!

3. **Wake with screen off — not while media is playing**  
   On many ROMs (MIUI, EMUI, OneUI) key events with the screen off don't reach the AccessibilityService. The app works around this with a `MediaSessionCompat` + `VolumeProviderCompat` REMOTE + silent `AudioTrack` that ensures the system routes `onAdjustVolume()` to our app even from the lock screen. **However, if another app is actively playing multimedia audio** (Spotify, YouTube Music, a podcast, a video in the background, etc.), Android gives that app priority for volume keys: **Volume + will not wake the screen** and will only affect the other app's playback.

4. **Volume up no longer raises volume**  
   While the accessibility service is active, **Volume +** doesn't change the volume. To raise it, use the on-screen volume menu, headphones, or temporarily disable the service.

5. **Battery and optimizations**  
   Some manufacturers (Xiaomi, Huawei, Samsung, etc.) kill background services. You may need to exclude the app from battery optimizations (see `GUIDA-UTENTE.md`).

## Getting the source code

Repository: [https://github.com/depaolaluigi123/Volume-Power-App](https://github.com/depaolaluigi123/Volume-Power-App)

```bash
git clone https://github.com/depaolaluigi123/Volume-Power-App.git
cd Volume-Power-App
```

For build and installation instructions, see [`README-USER-GUIDE.md`](README-USER-GUIDE.md).

## Requirements

- Android **8.0 (API 28)** or higher (`GLOBAL_ACTION_LOCK_SCREEN`).
- Recommended: Android 12+ for predictable foreground service behavior.

## Project structure

```
VolumePowerApp/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/volumepower/app/
│   │   ├── MainActivity.kt                    ← GUI: on/off, key choice, accessibility notice
│   │   ├── SettingsBottomSheet.kt             ← light/dark theme, EN/IT language
│   │   ├── settings/                          ← PreferencesRepository, AppConfigContext, ThemeManager
│   │   ├── VolumePowerForegroundService.kt   ← MediaSession + VolumeProvider + silent AudioTrack
│   │   ├── VolumePowerAccessibilityService.kt ← onKeyEvent when screen is on
│   │   ├── WakeActivity.kt                    ← transparent activity that turns the panel on
│   │   ├── ScreenWaker.kt                     ← shared helper (WakeLock + WakeActivity)
│   │   ├── AccessibilityUtils.kt
│   │   └── MiuiUtils.kt
│   ├── res/layout/                            ← activity_main.xml, bottom_sheet_settings.xml
│   ├── res/values{,-en,-it}/strings.xml       ← English/Italian strings
│   └── res/xml/accessibility_service_config.xml
├── README.md          ← this file (how it works)
└── GUIDA-UTENTE.md    ← installation and testing
```

## Disabling the app

- **Temporarily:** tap the on/off button in the app, or **Turn off** in the notification. The service stops and the volume keys work normally again.
- **Permanently:** Settings → **Accessibility** → disable "Volume Power App", then (optionally) uninstall the app.


---

## License

Copyright (C) 2026 Luigi De Paola

Volume Power App is free software: you can redistribute it and/or modify it under the
terms of the GNU General Public License v3.0 (GPL-3.0).

</details>

<details>
<summary><b>IT Italiano</b></summary>

<p align="center">
  <img src="readme-images/icon.png" width="128" height="128" alt="Icona Volume Power App">
</p>

<h1 align="center">Volume Power App</h1>

<p align="center">
  <b>Il pulsante di accensione del tuo telefono si è rotto?</b> Succede più spesso di quanto si pensi: dopo anni di utilizzo, una caduta o semplice usura, il tasto Power può smettere di rispondere. La riparazione in assistenza costa spesso quanto un telefono usato, nel frattempo resti con un dispositivo ancora perfettamente utilizzabile ma senza un modo comodo per bloccare lo schermo o risvegliarlo.
</p>

**Volume Power App** propone una soluzione software: rimappa il tasto **Volume su** oppure **Volume giù** (lo scegli tu dall’app) in modo che faccia il lavoro del Power:
- Schermo acceso --> blocca il telefono; 
- Schermo spento --> risveglia il telefono. 
Non è un sostituto identico al tasto hardware (servono permessi di accessibilità, una notifica persistente e qualche compromesso sul volume, vedi [Limitazioni](#limitazioni-importanti-android)), ma per chi ha il Power fuori uso è spesso sufficiente per andare avanti fino alla riparazione o al cambio telefono.

In sintesi tecnica: applicazione Android con una schermata semplice (pulsante on/off, scelta del tasto, tema chiaro/scuro, italiano/inglese) che avvia un servizio in background; finché la funzione è attiva, il tasto scelto non cambia più il volume ma gestisce blocco e sveglia dello schermo.

## Schermate

<div align="center">

| | |
|---|---|
| [<img src="readme-images/main-off.png" width="320" alt="Schermata principale (spento)">](readme-images/main-off.png) | [<img src="readme-images/active.png" width="320" alt="Funzione attiva">](readme-images/active.png) |
| Schermata principale: funzione spenta | Funzione attiva con Volume + selezionato |
| [<img src="readme-images/settings.png" width="320" alt="Impostazioni">](readme-images/settings.png) | [<img src="readme-images/notification.png" width="320" alt="Notifica">](readme-images/notification.png) |
| Impostazioni: tema e lingua | Notifica persistente con Disattiva |

</div>

## Cosa fa l’app (in sintesi)

1. Apri **Volume Power App**: la schermata mostra un grande pulsante **on/off**, la scelta del tasto (**Volume +** o **Volume −**) e, se manca, un avviso con il pulsante per concedere il permesso di accessibilità.
2. Con la funzione **attiva** parte un **servizio in primo piano** (notifica persistente, con il pulsante **Disattiva**).
3. Dopo la prima configurazione, il tasto scelto non cambia più il volume ma:
   - **schermo acceso** → blocca il dispositivo (come “stand-by” / schermo spento con blocco);
   - **schermo spento** → prova ad accendere lo schermo (wake lock).
4. Un tocco sul pulsante on/off (o su **Disattiva** nella notifica) spegne la funzione: entrambi i tasti volume tornano normali.

L’altro tasto volume non viene modificato e continua a regolare il volume normalmente. Dall’icona ⚙ si scelgono **tema** (chiaro/scuro) e **lingua** (italiano/inglese).

> **Nota:** se è in riproduzione un audio multimediale in background (es. musica da Spotify, YouTube Music o un podcast), **il risveglio con Volume + non funziona**: Android instrada i tasti volume alla sessione multimediale attiva invece che a questa app.

## Architettura

L’app è composta da quattro componenti principali e un helper:

```
┌─────────────────┐
│   MainActivity  │  GUI: on/off, scelta tasto, tema/lingua → avvia/ferma FGS, avviso accessibilità
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────┐
│ VolumePowerForegroundService    │  Notifica ongoing + MediaSession + VolumeProvider + AudioTrack silenzioso
└──┬──────────────────────────────┘
   │   ▲ instrada Volume +/− a schermo SPENTO (via MediaSession)
   │   │
   │   └─► ScreenWaker.wakeScreen(ctx) ◄──┐
   │                                       │
   ▼                                       │
┌──────────────────────────────────┐       │
│ VolumePowerAccessibilityService  │───────┘  onKeyEvent(): intercetta Volume + a schermo ACCESO
└──────────────────────────────────┘
   │
   ▼
┌──────────────┐
│ WakeActivity │  Activity trasparente con setTurnScreenOn(true) / setShowWhenLocked(true)
└──────────────┘
```

### Perché due percorsi per Volume + (accessibility + MediaSession)

Android consegna gli eventi tasto in due modi diversi a seconda dello stato dello schermo:

- **Schermo acceso/sbloccato:** l’AccessibilityService riceve `onKeyEvent()` ed esegue `GLOBAL_ACTION_LOCK_SCREEN`. Funziona ovunque.
- **Schermo spento (lock screen):** su MIUI/EMUI/OneUI il sistema **non** chiama `onKeyEvent()` dell’accessibility service: il tasto viene gestito a livello inferiore (PhoneWindowManager) e instradato direttamente al sottosistema audio. Per intercettarlo l’app registra una `MediaSessionCompat` attiva + `VolumeProviderCompat` REMOTE. Il sistema delega il controllo del volume al nostro `onAdjustVolume()`. Per essere "la session musicale corrente" e vincere il routing, all’`ACTION_SCREEN_OFF` viene avviato un `AudioTrack` con campioni PCM zero (silenzio reale, volume 0, modalità `MODE_STATIC` in loop infinito = costo CPU trascurabile).

### MainActivity

- Schermata principale: pulsante unico on/off, scelta del tasto (Volume + / Volume −), avviso con collegamento a **Impostazioni → Accessibilità** se il servizio non è attivo.
- Su Android 13+ chiede il permesso **Notifiche** (necessario per il servizio in primo piano).
- Avvia o ferma `VolumePowerForegroundService` in base allo stato on/off.
- Le scelte (stato, tasto, tema, lingua) sono salvate in `PreferencesRepository` (SharedPreferences) e lette dai servizi a ogni pressione: un cambio vale subito, senza riavvii.
- Tema e lingua sono gestiti dall’app (`AppConfigContext`, `ThemeManager`), indipendenti dalle impostazioni di sistema, come nelle altre app del repository.

### VolumePowerForegroundService

- Tipo: `foregroundServiceType="mediaPlayback|specialUse"` (Android 14+), con sottotipo dichiarato nel manifest.
- Mostra una notifica **non rimovibile** finché il servizio è attivo (tap → impostazioni accessibilità).
- `START_STICKY`: se il sistema uccide il processo, Android può riavviare il servizio.
- Registra una `MediaSessionCompat` attiva con stato `PLAYING` e `setPlaybackToRemote(VolumeProviderCompat)`: quando il sistema deve regolare il volume chiama il nostro `onAdjustVolume(direction)`.
  - `ADJUST_RAISE` → `ScreenWaker.wakeScreen()` (volume + non alza mai il volume).
  - `ADJUST_LOWER` → delega ad `AudioManager.adjustStreamVolume(STREAM_MUSIC, ADJUST_LOWER, FLAG_SHOW_UI)` (volume − funziona normalmente).
- All’`ACTION_SCREEN_OFF`: acquisisce un `PARTIAL_WAKE_LOCK`, riattiva la session e avvia un `AudioTrack` silenzioso in `MODE_STATIC` loop infinito. Allo `ACTION_SCREEN_ON` rilascia tutto.

### VolumePowerAccessibilityService

È il cuore della rimappatura. Android **non permette** alle app normali di leggere o bloccare i tasti hardware del volume senza un **AccessibilityService** con filtro tasti:

- `flagRequestFilterKeyEvents` + `canRequestFilterKeyEvents="true"` in `res/xml/accessibility_service_config.xml`.
- In `onKeyEvent()`:
  - se il tasto è **Volume su**, restituisce `true` (evento **consumato** → il volume non cambia);
  - su `ACTION_DOWN`, dopo un **debounce** di 400 ms:
    - `PowerManager.isInteractive == true` → `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`;
    - altrimenti → `WakeLock` con `ACQUIRE_CAUSES_WAKEUP` per accendere lo schermo.

#### Debounce (400 ms)

Il debounce evita che pressioni ravvicinate del tasto Volume su eseguano più azioni di fila (blocco + sveglia, o doppio blocco) per rimbalzo del tasto o eventi duplicati.

- **Dove è dichiarato:** costante `DEBOUNCE_MS = 400L` nel `companion object` di `VolumePowerAccessibilityService.kt`.
- **Dove è usato:** in `handleVolumeUpPress()`: se dall’ultima azione valida sono passati meno di 400 ms, la pressione viene ignorata (`return`); altrimenti si aggiorna `lastToggleAtMs` e si esegue blocco o sveglia.

```kotlin
// VolumePowerAccessibilityService.kt
private const val DEBOUNCE_MS = 400L

if (now - lastToggleAtMs < DEBOUNCE_MS) return
lastToggleAtMs = now
```

Per cambiare la sensibilità, modifica `DEBOUNCE_MS` (valori più alti = meno reattivo ma più stabile).

## Permessi

| Permesso | Motivo |
|----------|--------|
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Servizio in background visibile all’utente; il tipo `mediaPlayback` è richiesto da Android 14 quando il servizio riproduce audio (anche silenzioso) |
| `POST_NOTIFICATIONS` | Notifica del servizio (Android 13+) |
| `WAKE_LOCK` | Accensione schermo quando è spento |
| `TURN_SCREEN_ON` | Permesso per accendere lo schermo da Android 14 |
| `MODIFY_AUDIO_SETTINGS` | Necessario per abbassare il volume system stream da `VolumeProvider.onAdjustVolume(ADJUST_LOWER)` |

Non sono richiesti root né permessi di sistema firmati.

## Limitazioni importanti (Android)

Questa non è una copia perfetta del tasto **Power** a livello hardware/firmware:

1. **Servizio di accessibilità obbligatorio**  
   L’utente deve abilitare manualmente «Volume Power App – tasto volume» in Accessibilità. Senza questo passaggio la rimappatura non funziona.

2. **Blocco schermo ≠ spegnimento completo**  
   `GLOBAL_ACTION_LOCK_SCREEN` blocca il dispositivo (PIN/biometria se configurati), come un lock screen. Non spegne la CPU come un vero power-off!

3. **Sveglia con schermo spento — non con audio multimediale attivo**  
   Su molte ROM (MIUI, EMUI, OneUI) gli eventi tasto a schermo spento non arrivano all’AccessibilityService. L’app aggira il problema con una `MediaSessionCompat` + `VolumeProviderCompat` REMOTE + `AudioTrack` silenzioso che assicura che il sistema instradi `onAdjustVolume()` alla nostra app anche dal lock screen. **Tuttavia, se un’altra app sta riproducendo audio multimediale** (Spotify, YouTube Music, un podcast, un video in background, ecc.), Android dà priorità a quella app per i tasti volume: **Volume + non risveglia lo schermo** e agisce solo sulla riproduzione dell’altra app.

4. **Volume su non alza più il volume**  
   Finché il servizio di accessibilità è attivo, **Volume +** non modifica il volume. Per alzarlo serve il menu volume a schermo, le cuffie, o disattivare temporaneamente il servizio.

5. **Batteria e ottimizzazioni**  
   Alcuni produttori (Xiaomi, Huawei, Samsung, ecc.) uccidono i servizi in background. Può essere necessario escludere l’app dalle ottimizzazioni batteria (vedi `GUIDA.md`).

## Scaricare il codice sorgente

Repository: [https://github.com/depaolaluigi123/Volume-Power-App](https://github.com/depaolaluigi123/Volume-Power-App)

```bash
git clone https://github.com/depaolaluigi123/Volume-Power-App.git
cd Volume-Power-App
```

Per compilare e installare l’app, vedi [`README-USER-GUIDE.md`](README-USER-GUIDE.md).

## Requisiti

- Android **8.0 (API 28)** o superiore (`GLOBAL_ACTION_LOCK_SCREEN`).
- Consigliato: Android 12+ per comportamento prevedibile dei servizi in primo piano.

## Struttura progetto

```
VolumePowerApp/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/volumepower/app/
│   │   ├── MainActivity.kt                    ← GUI: on/off, scelta tasto, avviso accessibilità
│   │   ├── SettingsBottomSheet.kt             ← tema chiaro/scuro, lingua IT/EN
│   │   ├── settings/                          ← PreferencesRepository, AppConfigContext, ThemeManager
│   │   ├── VolumePowerForegroundService.kt   ← MediaSession + VolumeProvider + AudioTrack silenzioso
│   │   ├── VolumePowerAccessibilityService.kt ← onKeyEvent a schermo acceso
│   │   ├── WakeActivity.kt                    ← activity trasparente che accende il pannello
│   │   ├── ScreenWaker.kt                     ← helper condiviso (WakeLock + WakeActivity)
│   │   ├── AccessibilityUtils.kt
│   │   └── MiuiUtils.kt
│   ├── res/layout/                            ← activity_main.xml, bottom_sheet_settings.xml
│   ├── res/values{,-en,-it}/strings.xml       ← stringhe inglese/italiano
│   └── res/xml/accessibility_service_config.xml
├── README.md          ← questo file (funzionamento)
└── GUIDA.md           ← installazione e test
```

## Disattivare l’app

- **Temporaneamente:** tocca il pulsante on/off nell’app, oppure **Disattiva** nella notifica. Il servizio si ferma e i tasti volume tornano normali.
- **Definitivamente:** Impostazioni → **Accessibilità** → disattiva «Volume Power App», poi (opzionale) disinstalla l’app.


---

## Licenza

Copyright (C) 2026 Luigi De Paola

Volume Power App è software libero: puoi redistribuirlo e/o modificarlo secondo i
termini della GNU General Public License v3.0 (GPL-3.0).

</details>
