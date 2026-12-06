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

