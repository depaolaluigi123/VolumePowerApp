<details open>
<summary><b>EN English</b></summary>

# Guide: installing and testing Volume Power App

## Installation

1. On your phone, open the [Releases](https://github.com/depaolaluigi123/VolumePowerApp/releases) page and pick the **latest release**.
2. Download the `Volume-Power-App-vX.Y.apk` file directly on the phone (or download it on a PC and transfer it to the phone).
3. Open the downloaded file.
4. If Android asks, allow installing apps from **unknown sources** for your browser or file manager.
5. Tap **Install**, then **Open**.

---

## First-run setup (required)

The app **does not work** by simply opening the icon: you must enable the accessibility service.

### Step 1 – Launch the app

1. Tap **Volume Power App** in the app drawer.
2. The main screen opens: the on/off button is already **Active** and the default key is **Volume +** (you can pick **Volume −** in the “Key to use as power button” box).
3. A **persistent notification** appears: “Volume Power App active”.

### Step 2 – Notification permission (Android 13+)

If prompted, allow **notifications** for the app.

### Step 3 – Enable accessibility

1. In the app, tap **Open Accessibility settings** in the “Permission required” box (or go manually: **Settings → Accessibility**).
2. Find **Volume Power App**.
3. Turn it on, confirm Android’s security warning and go back to the app: the notice disappears.

Without this step, with the screen on the chosen key **will keep adjusting the volume**.

### Step 4 – Battery optimization (recommended)

On many phones, the service is killed in the background.

1. **Settings → Apps → Volume Power App → Battery**.
2. Choose **Unrestricted** / **No restrictions** / **Don't optimize** (wording varies by manufacturer).

On Xiaomi/MIUI, Huawei, Oppo, and Samsung, also check:

- auto-start allowed;
- lock the app in recent apps (padlock icon in the multitasking view).

---

## Troubleshooting

| Problem | What to do |
|---------|------------|
| Volume + still raises the volume | Accessibility not enabled → repeat Step 3 |
| No notification | Notification permission denied; restart the app |
| Works then stops | Battery optimization / manufacturer app killer |
| “Force stop” | Reopen the app; re-enable accessibility if it was turned off |
| Lock does not work | Requires Android 8+; some custom ROMs restrict `LOCK_SCREEN` |

</details>

<details>
<summary><b>IT Italiano</b></summary>

# Guida: installazione e test di Volume Power App

## Installazione

1. Sul telefono apri la pagina [Releases](https://github.com/depaolaluigi123/VolumePowerApp/releases) e scegli l’**ultima release**.
2. Scarica il file `Volume-Power-App-vX.Y.apk` direttamente sul telefono (oppure scaricalo da PC e trasferiscilo sul telefono).
3. Apri il file scaricato.
4. Se Android lo chiede, consenti l’installazione di app da **origini sconosciute** per il browser o il gestore file.
5. Tocca **Installa**, poi **Apri**.

---

## Configurazione al primo avvio (obbligatoria)

L’app **non funziona** solo aprendo l’icona: serve abilitare il servizio di accessibilità.

### Passo 1 – Avvia l’app

1. Tocca **Volume Power App** nel drawer.
2. Si apre la schermata principale: il pulsante on/off è già **Attivo** e il tasto predefinito è **Volume +** (puoi scegliere **Volume −** nel riquadro «Tasto da usare come accensione»).
3. Compare una **notifica persistente** «Volume Power App attivo».

### Passo 2 – Permesso notifiche (Android 13+)

Se richiesto, consenti le **notifiche** per l’app.

### Passo 3 – Abilita accessibilità

1. Nella schermata dell’app tocca **Apri impostazioni Accessibilità** nel riquadro «Permesso necessario» (oppure vai manualmente: **Impostazioni → Accessibilità**).
2. Cerca **Volume Power App**.
3. Attivalo, conferma l’avviso di sicurezza di Android e torna nell’app: il riquadro di avviso sparisce.

Senza questo passaggio, a schermo acceso il tasto scelto **continuerà a regolare il volume**.

### Passo 4 – Ottimizzazione batteria (consigliato)

Su molti telefoni il servizio viene chiuso in background.

1. **Impostazioni → App → Volume Power App → Batteria**.
2. Scegli **Non limitata** / **Senza restrizioni** / **Non ottimizzare** (testo varia per marca).

Su Xiaomi/MIUI, Huawei, Oppo, Samsung controlla anche:

- avvio automatico consentito;
- blocco app in memoria recenti (icona lucchetto nel multitasking).

---

## Risoluzione problemi

| Problema | Cosa fare |
|----------|-----------|
| Volume + alza ancora il volume | Accessibilità non attiva → ripeti Passo 3 |
| Nessuna notifica | Permesso notifiche negato; riavvia l’app |
| Funziona poi smette | Ottimizzazione batteria / kill app del produttore |
| «Arresta forzatamente» | Riapri l’app; riattiva accessibilità se spenta |
| Blocco non funziona | Serve Android 8+; alcune ROM personalizzate limitano `LOCK_SCREEN` |

</details>
