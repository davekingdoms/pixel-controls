# ENGINEERING — Fase 1: pannello del volume

> Sottofase 1.B. Creato il 2026-11-15. Stato: **1.B.1 approvato** il 2026-12-06 (D-016); **1.B.2 spike superato** il 2026-12-06 (esito in fondo al documento, D-017). **1.B.3 approvato** il 2026-12-06 (manifest e permessi); **1.B.4 approvato** il 2026-12-07 (D-018). **1.B.5 approvato** il 2026-12-13 (D-019). **Sottofase 1.B chiusa.**
> Requisiti di riferimento: `BRAINSTORM.md` (M1–M9, S1–S4, casi limite 1–13, DoD D1–D10).

---

## 1.B.1 Architettura

### Principi
1. **Un modulo Gradle (`app`) e un solo processo.** Il servizio di Accessibilità e l'app di configurazione girano nello stesso processo e condividono gli stessi oggetti (impostazioni, stato audio).
2. **Una sola fonte di verità per lo stato audio.** È un `StateFlow<AudioState>` esposto da `AudioRepository`. La UI lo legge e non modifica mai il volume da sola: chiama i metodi del repository, che parla con `AudioManager` e poi rilegge il valore reale. Questo è il flusso di dati *unidirezionale*: lo stato scende verso la UI, le azioni salgono verso il repository.
3. **Il servizio è sottile.** `PixelControlsAccessibilityService` riceve gli eventi e li inoltra. La logica (quale stream regolare, quando chiudere il popup) sta in classi Kotlin pure, testabili con unit test senza il tablet.
4. **Dipendenze costruite a mano** in un contenitore (`AppContainer`) creato dall'`Application`, senza Hilt o Koin (D-016).
5. **Solo API pubbliche, salvo eccezioni dichiarate.** L'unica eccezione prevista finora è il broadcast `VOLUME_CHANGED_ACTION`, che non fa parte dell'SDK pubblico. Ha un ripiego (vedi "Stato audio").

### Componenti

```text
                 tasti volume (tablet, Focus Keyboard)
                              │ onKeyEvent
                              ▼
┌──────────────────────────────────────────────────────────┐
│ PixelControlsAccessibilityService            (service/)  │
│  - onServiceConnected: crea OverlayController            │
│  - onKeyEvent → VolumeKeyHandler                         │
│  - onDestroy/onUnbind: rilascia finestre e coroutine     │
└───────────┬───────────────────────────────┬──────────────┘
            │                               │
            ▼                               ▼
┌────────────────────────┐      ┌───────────────────────────────┐
│ VolumeKeyHandler       │      │ OverlayController  (overlay/) │
│ (volume/)              │─────▶│  stato: Hidden / Popup /      │
│  - schermo spento? →   │ show │  RingerExpanded / FullPanel   │
│    lascia passare      │      │  - timer di auto-chiusura (M5)│
│  - StreamResolver →    │      │  - OverlayWindowHost ×2       │
│    stream attivo       │      │    (popup, pannello completo) │
│  - AudioRepository.    │      └──────────────┬────────────────┘
│    adjust(stream, dir) │                     │ ComposeView
└───────────┬────────────┘                     ▼
            │                  ┌───────────────────────────────┐
            ▼                  │ UI Compose        (ui/volume/)│
┌────────────────────────┐     │  VolumePopup, VolumeSlider,   │
│ AudioRepository        │◀────│  RingerModeSelector,          │
│ (volume/)              │azioni│ FullVolumePanel              │
│  StateFlow<AudioState> │────▶│  legge AudioState e Settings  │
│  - AudioPort           │stato└───────────────────────────────┘
│    (wrapper di         │
│    AudioManager)       │     ┌───────────────────────────────┐
│  - receiver/callback   │     │ SettingsRepository (settings/)│
│    per i cambi esterni │     │  DataStore Preferences        │
└────────────────────────┘     │  StateFlow<Settings>          │
                               └───────────────────────────────┘
┌──────────────────────────────────────────────────────────┐
│ App di configurazione (M9)                   (config/)   │
│  MainActivity → Onboarding / Stato servizio / Impostazioni│
│  legge PermissionChecker e SettingsRepository             │
└──────────────────────────────────────────────────────────┘
```

### Pacchetti
Base: `io.github.davekingdoms.pixelcontrols`

| Pacchetto | Contenuto | Note |
|---|---|---|
| (radice) | `PixelControlsApp` (`Application`), `AppContainer` | Il contenitore crea una sola volta repository e DataStore |
| `service` | `PixelControlsAccessibilityService` | Unico servizio per Fase 1 e Fase 2 (D-003) |
| `volume` | `AudioPort`, `AndroidAudioPort`, `AudioRepository`, `AudioState`, `StreamResolver`, `VolumeKeyHandler`, `RingerModeController` | Logica senza UI |
| `overlay` | `OverlayController`, `OverlayWindowHost`, `OverlayLifecycleOwner` | Finestre `TYPE_ACCESSIBILITY_OVERLAY`; dettagli in 1.B.5 |
| `ui.volume` | Composable di popup, slider, selettore suoneria, pannello completo | Design in 1.C |
| `ui.config` | Schermate dell'app di configurazione | Design in 1.C.3b |
| `ui.theme` | Tema, Dynamic Color, design token | Esiste già dal template, da estendere in 1.D.1 |
| `settings` | `SettingsRepository`, `Settings` | DataStore Preferences |
| `system` | `PermissionChecker` (Accessibilità attiva, accesso a Non disturbare, batteria senza restrizioni), `SystemIntents` (intent verso le pagine di HyperOS) | Usato da app di configurazione e servizio |
| `log` | `Logger` | Tag unico `PixelControls` |

`MainActivity` resta nella radice, perché è il punto d'ingresso dichiarato nel manifest, e delega a `ui.config`.

### Stato audio (`AudioRepository`)
`AudioState` è una `data class` immutabile:

| Campo | Fonte | Serve a |
|---|---|---|
| `streams: Map<Stream, StreamState>` (volume, min, max, muto) per media, chiamata, suoneria, notifiche, sveglia | `getStreamVolume`, `getStreamMinVolume`, `getStreamMaxVolume`, `isStreamMute` | slider (M3, M6) |
| `activeStream` | `StreamResolver`: `STREAM_VOICE_CALL` se `AudioManager.mode` è `MODE_IN_CALL` o `MODE_IN_COMMUNICATION`, altrimenti `STREAM_MUSIC` | M2, caso 3, S1 |
| `ringerMode` (suono / silenzioso) | `ringerMode` + broadcast pubblico `RINGER_MODE_CHANGED_ACTION` | M4 |
| `isPlaying` | `AudioPlaybackCallback` (API pubblica, API 26) | waveform (M7) |
| `dndActive` | `NotificationManager.currentInterruptionFilter` + `ACTION_INTERRUPTION_FILTER_CHANGED` | caso 6 |

**Come si accorge dei cambi di volume fatti da altri (M3).** Android non ha un'API pubblica per farlo. Ci sono tre strade:
1. **Broadcast `android.media.VOLUME_CHANGED_ACTION`**, registrato a runtime con il nome scritto come stringa. Nel sorgente AOSP è marcato `@hide`/`@UnsupportedAppUsage`, quindi è usato da molte app ma non è garantito. **Non verificato su HyperOS** → spike 1.B.2 (h).
2. **Rilettura quando il popup compare**: ogni `show()` rilegge tutti i valori. Così lo stato è giusto almeno all'apertura.
3. **Polling solo a popup visibile** (ogni ~250 ms): copre i cambi esterni mentre il popup è aperto, se la strada 1 fallisce. Non costa batteria, perché il popup resta aperto pochi secondi.

Scelta: 1 + 2, con 3 come ripiego attivato solo se lo spike boccia la 1. **Spike (h): la strada 1 funziona** su HyperOS 4, ma il broadcast arriva con circa 0,5 s di ritardo e raggruppato (vedi esito). Se in 1.D.4 il ritardo a popup aperto risulta fastidioso, si aggiunge anche la 3.

**`AudioPort`** è un'interfaccia che espone le poche chiamate di `AudioManager` che usiamo. In produzione `AndroidAudioPort` la implementa con `AudioManager`; nei test si usa un finto che simula volumi e massimi. Così `VolumeKeyHandler` e `StreamResolver` si testano senza il tablet.

### Flusso di un tasto volume
1. `onKeyEvent(event)` sul thread principale. Se il tasto non è `KEYCODE_VOLUME_UP`/`DOWN` → `false` (passa al sistema).
2. Schermo spento (`PowerManager.isInteractive == false`) → `false`: il tasto lo gestisce HyperOS (caso 1).
3. `ACTION_DOWN` → `StreamResolver` sceglie lo stream → `AudioRepository.adjust(stream, RAISE/LOWER)` → `adjustStreamVolume(stream, direzione, flags = 0)`. Con `flags = 0` il sistema non mostra la sua UI → rilettura del valore → `OverlayController.show()` o, se il popup è già aperto, `userActivity()`, che fa ripartire il timer.
4. `ACTION_UP` → consumato anche lui (`true`), senza azioni. **Regola:** o si consumano sia DOWN sia UP, o nessuno dei due. Altrimenti il sistema riceve un UP senza DOWN.
5. Tasto tenuto premuto (caso 9): **lo spike ha mostrato che le ripetizioni non arrivano** (un solo `DOWN` con `repeatCount = 0`, poi l'`UP` al rilascio). La ripetizione la genera `VolumeKeyHandler`: al `DOWN` parte un timer (coroutine) che dopo ~400 ms ripete il passo 3 ogni ~100 ms; l'`UP` lo cancella. Valori esatti da tarare in 1.D.2. Per sicurezza il timer si ferma anche se l'`UP` non arriva entro un tempo massimo (es. 10 s) o se il servizio si scollega.

**Vincolo di tempo:** `onKeyEvent` deve rispondere subito. Il sistema tiene fermo l'evento finché il servizio non risponde, e oltre un timeout lo inoltra comunque. Nel thread principale quindi niente I/O: solo chiamate `AudioManager`, che sono IPC brevi, e aggiornamenti di stato. Il tempo dal tasto al primo disegno viene misurato con un log (`key→draw`) per la DoD D5 (≤ 150 ms).

### Overlay (riassunto, dettagli in 1.B.5)
- Le finestre sono `TYPE_ACCESSIBILITY_OVERLAY`, create con il `WindowManager` del servizio. Non serve il permesso `SYSTEM_ALERT_WINDOW` ("mostra sopra altre app").
- **Popup:** finestra `WRAP_CONTENT` sul bordo destro, `FLAG_NOT_FOCUSABLE` (non ruba il focus a giochi e app a schermo intero: caso 7), `FLAG_NOT_TOUCH_MODAL` + `FLAG_WATCH_OUTSIDE_TOUCH` (un tocco fuori arriva all'app sotto e a noi arriva solo `ACTION_OUTSIDE` per chiudere: caso 10).
- **Pannello completo:** seconda finestra a tutto schermo con lo sfondo scurito; il tocco sullo sfondo chiude il pannello e non passa all'app sotto, come sul Pixel.
- **Velocità di comparsa (D5):** la `ComposeView` del popup si crea una sola volta, in `onServiceConnected`; la finestra si aggiunge e si rimuove a ogni comparsa, con la composizione conservata e un pre-riscaldamento all'avvio (1.B.5).

### `OverlayController`: stati e auto-chiusura
```text
Hidden ──tasto──▶ Popup ──tocco pulsante suoneria──▶ RingerExpanded
   ▲               │  ▲                                  │
   │ timeout/fuori │  └──────── scelta modalità ─────────┘
   │               └──tocco "tune"──▶ FullPanel ──"Fine"/sfondo──▶ Hidden
   └────────────────────────────────────────────────────┘
```
- Timer di auto-chiusura (M5): una coroutine che si cancella e si riavvia a ogni interazione (tasto, trascinamento, tocco). Durata da `Settings.autoDismissMs` (S4).
- Il pannello completo non si chiude da solo (confermato in 1.C.3: Android 17 non ha un timer nel pannello). La durata del popup passa da `AccessibilityManager.getRecommendedTimeoutMillis(autoDismissMs, FLAG_CONTENT_CONTROLS)` (DESIGN.md 1.C.3).
- Rotazione (caso 8): il controller ricalcola la posizione della finestra quando il servizio riceve `onConfigurationChanged`.

### Concorrenza e ciclo di vita
- Uno `CoroutineScope` legato al servizio (`SupervisorJob + Dispatchers.Main.immediate`), creato in `onServiceConnected` e cancellato in `onUnbind`/`onDestroy`. Le finestre vengono rimosse nello stesso punto.
- `AudioRepository` registra receiver e callback quando parte il servizio e li deregistra quando si ferma. Il receiver del volume usa `RECEIVER_EXPORTED`, perché il broadcast arriva dal sistema.
- L'app di configurazione legge lo stesso `SettingsRepository` (un'istanza di DataStore per file e per processo, altrimenti DataStore lancia un'eccezione).
- Sopravvivenza a HyperOS e avviso di servizio disattivato: 1.B.4.

### Impostazioni (`SettingsRepository`)
DataStore Preferences, chiavi iniziali (S4):

| Chiave | Tipo | Default | Note |
|---|---|---|---|
| `auto_dismiss_ms` | Int | 3000 | Confermato in 1.C.3 (valore di Android 17); scelte proposte in S4: 3, 5, 10 s |
| `popup_vertical_bias` | Float | 0,5 (DESIGN.md 1.C.1) | Posizione verticale del popup sul bordo destro |

### Log
- `object Logger` con tag unico `PixelControls`; filtro: `adb logcat -s PixelControls:* AndroidRuntime:E` (WORKFLOW §4).
- Nella build debug si logga tutto; nella release solo `w`/`e`.
- Log obbligatori: tasto ricevuto (codice, azione, `repeatCount`, consumato sì/no), stream scelto, volume prima/dopo, transizioni dell'`OverlayController`, `key→service` e `service→draw` in ms (1.B.5).

### Dipendenze da aggiungere (in 1.D.1)
| Libreria | Perché |
|---|---|
| `androidx.datastore:datastore-preferences` | Impostazioni |
| `androidx.lifecycle:lifecycle-runtime` (già presente come `-ktx`, **2.6.1**) | `LifecycleRegistry` per la `ComposeView` nella finestra overlay (1.B.5) |
| `androidx.savedstate:savedstate` | `SavedStateRegistryOwner` per la stessa `ComposeView` |
| `com.airbnb.android:lottie-compose` (in 1.D.4) | Waveform con i file Lottie di AOSP (D-023); nota di licenza Apache 2.0 nell'app |

Allineate in 1.D.1 (2026-12-25) alle ultime stabili **compatibili con compileSdk 37.0**: BOM Compose 2026.09.00 (Compose 1.13, da novembre 2026, richiede compileSdk 37.1: si resta un passo indietro per non toccare D-017), `lifecycle` 2.11.1, `activity-compose` 1.13.1, `core-ktx` 1.20.0, `datastore` 1.3.0, `kotlinx-coroutines` 1.11.0 (anche `-test` per gli unit test). `savedstate` 1.5.0 aggiunto in 1.D.3. Nessuna libreria di dependency injection (D-016).

### Test automatici
- Unit test (JVM) per `StreamResolver`, `VolumeKeyHandler` (DOWN/UP/ripetizioni, schermo spento) e la macchina a stati di `OverlayController` (con tempo virtuale delle coroutine), usando un `AudioPort` finto.
- La UI e l'integrazione con HyperOS si verificano a mano (`TEST.md`, 1.E).

### Non verificato / da chiarire
| Punto | Dove si verifica |
|---|---|
| ~~Ricezione di `VOLUME_CHANGED_ACTION`~~ | Verificato nello spike (h): arriva, ritardo ~0,5 s |
| ~~Valori min/max reali degli stream~~ | Verificato nello spike (h): vedi tabella dell'esito |
| ~~Ripetizioni del tasto tenuto premuto~~ | Verificato nello spike (e): non arrivano → timer nostro |
| `adjustStreamVolume` con `flags = 0` e cuffie collegate: compare comunque l'avviso di volume alto (EU/limite di esposizione)? | Rinviato a 1.E.3 (non provato nello spike) |
| Tasti volume della Focus Keyboard (caso 11) | Rinviato a 1.E.3 (tastiera non disponibile durante lo spike) |
| ~~Tempo tasto → primo disegno ≤ 150 ms (D5)~~ | Misurato in 1.B.5: il sistema impiega da solo ~151 ms prima di `onKeyEvent`; D5 riformulata (D-019) |
| `AudioPlaybackCallback` segnala davvero la riproduzione di altre app su HyperOS (M7) | 1.D.4 (non bloccante: in alternativa `isMusicActive()`) |

---

## 1.B.2 Spike tecnico — esito (2026-12-06)

**Superato.** Codice usa e getta nel branch `spike/1.B.2` (commit `03a8c39`, `848ab83`), mai unito a `main`: `SpikeAccessibilityService` con log su `PixelControls` e un pannello overlay minimo fatto di View classiche.

**Ambiente reale:** il tablet nel frattempo è passato a **HyperOS 4 / Android 17** (`OS4.0.9.0.XPYEUXM`, build `CP2A.260605.016`, API 37.0). L'app di spike era compilata con targetSdk 36, quindi girava in compatibilità; i risultati valgono per il sistema attuale. Conseguenza sugli SDK: D-017.

| Punto | Esito | Osservazioni |
|---|---|---|
| (a) Attivazione del servizio | ✅ | App installata via adb (`installerPackageName = null`): nessun blocco "impostazioni con restrizioni". Attivato a mano da Impostazioni → Accessibilità |
| (b) `onKeyEvent` riceve i tasti volume | ✅ | Due dispositivi di input diversi: vol+ da `gpio-keys`, vol− da `pmic_resin` |
| (c) Consumare l'evento sopprime il popup HyperOS | ✅ | Consumati sia `DOWN` sia `UP` |
| (d) `adjustStreamVolume(..., flags = 0)` senza UI di sistema | ✅ | 5–15 ms dal timestamp del tasto alla rilettura del volume. Avviso di volume alto con le cuffie: **non provato** (1.E.3) |
| (e) Schermo spento (caso 1) | ✅ | A schermo spento il servizio non riceve nessun evento; il tasto lo gestisce HyperOS, che è il comportamento voluto |
| (e) Rotazione (caso 8) | ✅ | Con rotazione 0° e 90° i codici non vengono invertiti e il verso è corretto per Alessandro: nessuna correzione necessaria |
| (e) Tasto tenuto premuto (caso 9) | ❌ → alternativa | Arriva un solo `DOWN` (`repeatCount = 0`) e l'`UP` al rilascio, anche dopo 5–6 s. Motivo: le ripetizioni le genera l'`InputDispatcher`, che sta *dopo* il filtro di Accessibilità; un evento consumato dal filtro non arriva mai al dispatcher. **Alternativa approvata:** ripetizione con un timer nostro (flusso del tasto, passo 5) |
| (e) Focus Keyboard (caso 11) | ⏸ | Tastiera non disponibile; rinviato a 1.E.3 |
| (f) Selettore dell'uscita audio (S3) | ✅ | `MediaRouter2.getInstance(context).showSystemOutputSwitcher()` (API pubblica, Android 14+) restituisce `true` e mostra il selettore di HyperOS |
| (g) Avvio di Activity dal servizio (D-014) | ✅ | Nessun blocco sull'avvio dal background, anche con YouTube a schermo intero in primo piano. `Settings.ACTION_SOUND_SETTINGS` si risolve in `com.android.settings/.MiuiSoundSettingsActivity`, la pagina *Suoni* di HyperOS |
| (h) `VOLUME_CHANGED_ACTION` | ✅ con ritardo | Arriva per i cambi dai tasti e dallo slider del Centro di controllo di HyperOS. Il sistema lo invia con `deliveryGroupPolicy = MOST_RECENT` e consegna ritardata per le app non in primo piano: si osservano circa **500 ms** di ritardo e raffiche raggruppate nell'ultimo valore. Arriva anche per gli stream alias (8, 9, `ACCESSIBILITY`): filtrare su `EXTRA_VOLUME_STREAM_TYPE`. Il volume impostato con `adb shell cmd media_session volume` non ha prodotto broadcast (comando poco affidabile qui, non indicativo) |

**Intervalli degli stream** (`getStreamMinVolume` / `getStreamMaxVolume`):

| Stream | Min | Max | Note |
|---|---|---|---|
| Media (`STREAM_MUSIC`) | 0 | 160 | I tasti con `ADJUST_RAISE/LOWER` si muovono di **10** (16 scatti); lo slider di HyperOS imposta valori a passi di **1**. Il nostro slider può usare tutti i 160 valori |
| Chiamata (`STREAM_VOICE_CALL`) | 1 | 11 | |
| Suoneria (`STREAM_RING`) | 0 | 16 | |
| Notifiche (`STREAM_NOTIFICATION`) | 0 | 16 | |
| Sveglia (`STREAM_ALARM`) | 1 | 15 | |

**Tempo tasto → primo disegno (anteprima di D5):** **168–198 ms**, sopra la soglia di 150 ms. Lo spike però crea la vista e aggiunge la finestra a ogni comparsa, cioè il caso peggiore che l'architettura evita (vista creata una volta, poi solo mostrata/nascosta). La strategia si sceglie in 1.B.5 e si misura in 1.D.3; registrato come rischio R-8. **Aggiornamento 1.B.5:** di questi, ~151 ms passano prima che l'evento arrivi al servizio.

**Altre osservazioni**
- Sul tablet è attivo anche un altro servizio di Accessibilità, `eu.toneiv.ubktouch`. Durante lo spike non ha interferito; se in futuro i tasti non arrivano, è il primo sospettato.
- Con Android 17 diventa attuale R-7 (Protezione avanzata): va lasciata disattivata.

---

## 1.B.3 Manifest e permessi

### Principio
Si chiede solo ciò che serve a un Must, e ogni permesso ha una riga che dice perché. Due permessi li concede Alessandro a mano nelle Impostazioni (Accessibilità e accesso a Non disturbare); gli altri o non servono o si decidono in 1.B.4.

### Configurazione del servizio (`res/xml/accessibility_service.xml`)
```xml
<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android"
    android:accessibilityFlags="flagRequestFilterKeyEvents"
    android:canRequestFilterKeyEvents="true"
    android:canRetrieveWindowContent="false"
    android:isAccessibilityTool="false"
    android:description="@string/accessibility_service_description"
    android:settingsActivity="io.github.davekingdoms.pixelcontrols.MainActivity" />
```

| Attributo | Valore | Perché |
|---|---|---|
| `canRequestFilterKeyEvents` + `flagRequestFilterKeyEvents` | sì | Ricevere i tasti volume in `onKeyEvent` (M1). Verificato nello spike (b) |
| `accessibilityEventTypes` | assente (nessun evento) | In Fase 1 non serve sapere cosa succede nelle finestre. Meno eventi = meno lavoro e meno batteria. La Fase 2 aggiungerà solo ciò che le serve (D-003) |
| `canRetrieveWindowContent` | `false` | Non leggiamo il contenuto delle altre app. Nella finestra di conferma di Android sparisce la voce "Visualizzare e controllare lo schermo" e resta solo quella sui tasti |
| `isAccessibilityTool` | `false` | Dichiarazione onesta: l'app non è uno strumento per persone con disabilità. Conseguenza: con la Protezione avanzata di Android 17 l'app perderebbe l'Accessibilità (R-7). Dichiarare `true` per aggirarla sarebbe falso, quindi non si fa |
| `description` | stringa | Testo mostrato nella pagina del servizio in Impostazioni → Accessibilità. Testo e lingua in 1.C.3b |
| `settingsActivity` | `MainActivity` | Nella pagina del servizio compare il collegamento "Impostazioni" che apre la nostra app di configurazione (M9) |

Assenti di proposito: `flagRetrieveInteractiveWindows`, `flagRequestTouchExplorationMode`, gesti e `canPerformGestures` (non servono al volume; la Fase 2 li valuterà in 2.B.1).

### Dichiarazioni nel manifest
```xml
<manifest ...>
    <!-- Ringer mode "silent" (M4): needs Do Not Disturb access granted by the user. -->
    <uses-permission android:name="android.permission.ACCESS_NOTIFICATION_POLICY" />

    <application
        android:name=".PixelControlsApp"
        ... >

        <activity android:name=".MainActivity" android:exported="true" ...>
            <!-- MAIN / LAUNCHER: launcher icon (M9, D-013) -->
        </activity>

        <service
            android:name=".service.PixelControlsAccessibilityService"
            android:exported="false"
            android:label="@string/app_name"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">
            <intent-filter>
                <action android:name="android.accessibilityservice.AccessibilityService" />
            </intent-filter>
            <meta-data
                android:name="android.accessibilityservice"
                android:resource="@xml/accessibility_service" />
        </service>
    </application>
</manifest>
```
- `android:permission="BIND_ACCESSIBILITY_SERVICE"`: solo il sistema può collegarsi al servizio.
- `android:exported="false"`: nessun'altra app può avviarlo. Il sistema riesce comunque a collegarsi perché gira come utente `system` (verificato nello spike, che usava la stessa impostazione).
- `android:name=".PixelControlsApp"`: l'`Application` che crea l'`AppContainer` (D-016).
- Nessun receiver nel manifest: `VOLUME_CHANGED_ACTION`, `RINGER_MODE_CHANGED_ACTION` e `ACTION_INTERRUPTION_FILTER_CHANGED` si registrano a runtime quando parte il servizio (1.B.1).

### Permessi

**Richiesti**

| Permesso | Tipo | Come si ottiene | Serve a |
|---|---|---|---|
| Servizio di Accessibilità (`BIND_ACCESSIBILITY_SERVICE` sul servizio) | Concesso dall'utente | Impostazioni → Accessibilità → Pixel Controls; guidato dall'onboarding (M9) | Tutto: tasti (M1) e finestre overlay |
| `ACCESS_NOTIFICATION_POLICY` | Dichiarato nel manifest + concesso dall'utente | Pagina "Accesso a Non disturbare" (`Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS`); guidato dall'onboarding | Passare a **silenzioso** (M4). Da Android 7 cambiare la modalità suoneria verso il silenzioso senza questo accesso lancia una `SecurityException`. Senza il permesso il resto funziona: il selettore della suoneria rimanda all'onboarding (caso 6) |

**Non richiesti, con motivo**

| Permesso | Perché non serve |
|---|---|
| `SYSTEM_ALERT_WINDOW` ("mostra sopra altre app") | Le finestre sono `TYPE_ACCESSIBILITY_OVERLAY`, concesse dal servizio stesso (verificato nello spike) |
| `MODIFY_AUDIO_SETTINGS` | `adjustStreamVolume`/`setStreamVolume` non lo richiedono (verificato nello spike (d)); servirebbe per modalità audio e vivavoce, che non tocchiamo |
| `RECEIVE_BOOT_COMPLETED` | Dopo un riavvio il sistema ricollega da solo i servizi di Accessibilità attivi. Da confermare in 1.E.4 (D6) |
| `FOREGROUND_SERVICE` | Un servizio di Accessibilità collegato è già trattato come processo importante; nessun servizio in primo piano |
| `INTERNET` | L'app non usa la rete. Nessun dato esce dal tablet |
| `BLUETOOTH_CONNECT` | Il selettore dell'uscita audio è quello di sistema (spike (f)). Il nome del dispositivo attuale per il pannello completo dovrebbe arrivare da `AudioDeviceInfo` senza permessi: **non verificato** → 1.D.5 |
| `QUERY_ALL_PACKAGES` | Gli intent verso le Impostazioni si risolvono senza (spike (g)). Eventuali pagine di HyperOS in altri pacchetti si dichiarano con `<queries>` mirati (1.B.4) |

**Da decidere in 1.B.4 (sopravvivenza, R-1)**
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: permette di mostrare il dialogo di sistema per escludere l'app dall'ottimizzazione della batteria di Android. Su HyperOS l'impostazione che conta di solito è un'altra ("Risparmio batteria → Nessuna restrizione", gestita da Sicurezza): va capito se servono entrambe.
- `POST_NOTIFICATIONS`: solo se l'avviso "servizio disattivato" (D6) diventa una notifica e non solo un messaggio nell'app di configurazione.

### Avvio diretto (Direct Boot)
Il servizio **non** è `directBootAware`. Dopo un riavvio, finché il tablet non viene sbloccato la prima volta, i tasti volume mostrano il pannello di HyperOS. È accettabile: renderlo compatibile obbligherebbe a tenere le impostazioni in una memoria separata, solo per i pochi secondi prima dello sblocco. Da annotare in TEST.md per non scambiarlo per un bug.

### Non verificato
| Punto | Dove si verifica |
|---|---|
| `setRingerMode(RINGER_MODE_SILENT)` con accesso a Non disturbare concesso funziona su HyperOS 4 senza effetti collaterali (es. attiva anche ND) . **In AOSP Android 17 non è così**: quando lo chiede un'app, il silenzioso accende anche Non disturbare e il ritorno a suono lo spegne (`ZenModeHelper.onSetRingerModeExternal`); il pannello di sistema usa una strada interna, vietata alle app. HyperOS può differire **Esito (2026-12-27, prova D5):** su HyperOS 4 il silenzioso funziona e Non disturbare resta spento. Con Non disturbare già acceso (D6) resta acceso, ma `getRingerMode()` restituisce silenzioso anche se la suoneria di HyperOS è su suono, e il silenzioso scelto da noi si perde quando Non disturbare si spegne (B-003). **Risolto (2026-12-28, D15):** si legge `Settings.Global.MODE_RINGER`, il silenzioso passa prima da suono e si riapplica allo spegnimento di Non disturbare | 1.D.4, TEST.md D5 e D6 |
| ~~`Settings.ACTION_ACCESSIBILITY_DETAILS_SETTINGS` apre direttamente la pagina del nostro servizio~~ **Non utilizzabile (2026-12-29, codice AOSP di Android 17):** è una `@SystemApi` e chiede `OPEN_ACCESSIBILITY_DETAILS_SETTINGS`, permesso `signature|installer`. Si apre l'elenco dei servizi (`ACTION_ACCESSIBILITY_SETTINGS`) dopo il dialogo di spiegazione (D-033) | chiuso |
| Dopo un riavvio il servizio torna attivo da solo | 1.E.4 |

---

## 1.B.4 Ciclo di vita e sopravvivenza su HyperOS (R-1)

### Verifiche fatte sul tablet (2026-12-06, HyperOS 4, app di spike)
| Prova | Risultato |
|---|---|
| Priorità del processo con il servizio collegato | `oom adj` = **100** (livello delle app visibili), `procState` 6. Android lo chiude per memoria solo in casi estremi |
| `adb shell am kill` (chiusura "gentile" di un processo in background) | **Ignorata**: il processo resta vivo, perché non è considerato in background |
| `adb shell am force-stop` (arresto forzato, come "Forza arresto" nelle info app) | Processo chiuso **e servizio tolto dall'elenco dei servizi attivi** (`enabled_accessibility_services`). È il comportamento di AOSP: un'app forzata all'arresto perde l'Accessibilità finché l'utente non la riattiva |
| Riattivazione dopo l'arresto forzato | Il sistema avvia il processo e chiama `onServiceConnected` in ~1 s, senza aprire l'app |
| Pagina "Avvio automatico" di HyperOS | Esiste: `com.miui.securitycenter/com.miui.permcenter.autostart.AutoStartManagementActivity` |
| Pagina batteria per app di MIUI (`com.miui.powerkeeper/.ui.HiddenAppsConfigActivity`) | **Non esiste** su HyperOS 4 |
| Pagina info app di HyperOS | Esiste: `com.miui.securitycenter/com.miui.appmanager.ApplicationsDetailsActivity` |
| App nella lista bianca di Doze | No (non serve, vedi sotto) |

**Conclusione:** il rischio vero non è la chiusura del processo, da cui Android ci ricollega da solo, ma tutto ciò che fa un **arresto forzato**: "Forza arresto", e forse la pulizia di HyperOS ("Cancella tutto" nelle recenti, pulizia della memoria a schermo spento). Se HyperOS forza l'arresto, il servizio resta **spento** finché non lo si riattiva. Se la pulizia di HyperOS colpisca davvero l'app non è verificato → 1.E.4.

### Ciclo di vita del servizio
| Callback | Cosa fa |
|---|---|
| `onServiceConnected` | Crea lo scope delle coroutine; avvia `AudioRepository` (receiver e callback); crea la `ComposeView` del popup (1.B.5); imposta `serviceConnected = true` nell'`AppContainer`; registra nel DataStore ora e contatore dei collegamenti (diagnostica) |
| `onKeyEvent` | Vedi "Flusso di un tasto volume" |
| `onConfigurationChanged` | Riposiziona le finestre aperte (caso 8) e aggiorna il tema chiaro/scuro (M8) |
| `onInterrupt` | Nulla (non diamo feedback parlato o aptico) |
| `onUnbind` / `onDestroy` | Ferma il timer di ripetizione dei tasti; rimuove le finestre; deregistra receiver e callback; cancella lo scope; `serviceConnected = false`; registra l'ora dello scollegamento |

Non si chiama mai `disableSelf()`: spegnere il servizio resta una scelta dell'utente.

### Riavvio del tablet
Dopo il riavvio e il **primo sblocco** il sistema ricollega da solo i servizi di Accessibilità attivi: nessun `RECEIVE_BOOT_COMPLETED` (1.B.3). Prima del primo sblocco compare il pannello di HyperOS (niente Direct Boot, 1.B.3). Non è verificato se su HyperOS serva anche l'**Avvio automatico** perché il servizio torni dopo il riavvio → 1.E.4: riavvio con Avvio automatico spento e poi acceso.

### Prevenzione: impostazioni consigliate (onboarding, M9)
| # | Impostazione | Rilevabile dall'app? | Collegamento | Perché |
|---|---|---|---|---|
| 1 | Servizio di Accessibilità attivo | **Sì**: `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES` contiene il nostro componente (corretto in 1.D.7: `getEnabledAccessibilityServiceList` elenca solo i servizi **collegati**, quindi non distingue "abilitato ma non collegato" da "disattivato") | `ACTION_ACCESSIBILITY_SETTINGS` (D-033) | Indispensabile |
| 2 | Accesso a Non disturbare | **Sì**: `NotificationManager.isNotificationPolicyAccessGranted` | `ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS` | Silenzioso (M4) |
| 3 | Risparmio batteria: **Nessuna restrizione** | No (nessuna API pubblica) | Info app (`ACTION_APPLICATION_DETAILS_SETTINGS`): HyperOS apre la sua pagina con la voce "Risparmio batteria" | Riduce il rischio che la pulizia di HyperOS colpisca l'app |
| 4 | **Avvio automatico** attivo | No | `AutoStartManagementActivity` (vedi sopra), ripiego info app | **Necessario** perché il servizio torni dopo "Cancella tutto" (verificato il 2026-12-26, sotto); per il riavvio è da verificare |

I punti 3 e 4 non si possono controllare, quindi l'app li mostra come istruzioni, con il collegamento e una spunta "fatto" che salva l'utente.

**Permessi rinviati da 1.B.3, ora decisi**
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: **non si chiede.** L'esclusione da Doze serve ad app che usano rete, job o allarmi in background; il nostro servizio non usa nulla di questo e il processo ha già priorità alta. Su HyperOS conta l'impostazione del punto 3, che è un'altra cosa.
- `POST_NOTIFICATIONS`: **non si chiede** in Fase 1. Una notifica "servizio disattivato" dovrebbe partire da codice nostro, ma dopo un arresto forzato Android non esegue più nulla dell'app (niente receiver, job o allarmi) finché l'utente non la apre: la notifica non partirebbe proprio nel caso che conta.

### Rilevamento e avviso (DoD D6)
- **Stato del servizio** nell'app di configurazione: *Attivo* (abilitato e collegato), *Abilitato ma non collegato* (transitorio, per esempio subito dopo un aggiornamento), *Disattivato*. Lo calcola `PermissionChecker` combinando l'elenco dei servizi abilitati con il `serviceConnected` dell'`AppContainer` (stesso processo).
- Se è *Disattivato*: banner in cima alla schermata con il pulsante per riattivarlo.
- **Diagnostica** (utile per 1.E.4): ultimo collegamento, ultimo scollegamento e numero di collegamenti dall'installazione, mostrati nella sezione di stato.
- **Limite:** l'avviso compare **quando si apre l'app**. Dopo un arresto forzato l'unico segnale spontaneo è il ritorno del pannello di HyperOS. È un limite di Android, non dell'implementazione.

### Riattivazione con un tocco (`WRITE_SECURE_SETTINGS`, C3, approvata il 2026-12-07)
`WRITE_SECURE_SETTINGS` è un permesso che un'app normale non può chiedere, ma che si può concedere **una volta** da adb (`adb shell pm grant io.github.davekingdoms.pixelcontrols android.permission.WRITE_SECURE_SETTINGS`) o, in futuro, tramite Shizuku. Resta concesso anche dopo gli aggiornamenti dell'app, non dopo una disinstallazione. Con questo permesso l'app può riscrivere `enabled_accessibility_services` e riattivare il servizio da sola: è la stessa operazione fatta via adb nella verifica qui sopra.
- **Uso proposto:** quando l'app di configurazione si apre e trova il servizio *Disattivato*, il banner offre "Riattiva" e lo riattiva subito, senza passare dalle Impostazioni. Mai in automatico, sempre con un tocco. Se il permesso non c'è, si torna al collegamento normale.
- **Contro:** è un permesso potente (permette di cambiare qualsiasi impostazione "sicura"). L'app lo userebbe solo per aggiungere il proprio componente all'elenco, conservando gli altri servizi già attivi (es. `eu.toneiv.ubktouch`).
- **Priorità:** Could (nuovo requisito C3), da fare in 1.D.7 solo se resta tempo.

### Effetto sulla DoD D6
D6 diceva "se HyperOS lo chiude, l'app lo rileva e avvisa". Precisata il 2026-12-07 (D-018): "l'app lo rileva **all'apertura** e guida alla riattivazione", perché un avviso spontaneo dopo un arresto forzato è impossibile senza root.

### `<queries>` nel manifest
Per verificare e aprire la pagina dell'Avvio automatico, il pacchetto di HyperOS va dichiarato come visibile all'app (visibilità dei pacchetti, Android 11+):
```xml
<queries>
    <package android:name="com.miui.securitycenter" />
</queries>
```

### "Cancella tutto" e Avvio automatico (verificato il 2026-12-26)
"Cancella tutto" nelle recenti non fa un arresto forzato: chiude il processo (`OneKeyClean`) e lascia il servizio nell'elenco di quelli attivi. Che poi riparta dipende dall'Avvio automatico (`MIUIOP(10008)` in `appops`):

| Avvio automatico | Dopo "Cancella tutto" |
|---|---|
| Spento | Il servizio **non riparte**, nemmeno aprendo l'app: attivo nelle Impostazioni, ma scollegato (`Crashed services` in `dumpsys accessibility`). Per ricollegarlo va spento e riacceso in Accessibilità |
| Acceso | Il servizio riparte da solo dopo 21 s (UbikiTouch, nella stessa situazione: circa 30 s). Nel frattempo compare il pannello di HyperOS |

Conseguenza per 1.D.7: lo stato *Abilitato ma non collegato* può essere permanente, non solo l'attesa dell'avvio (B-002).

### Da verificare in 1.E.4
| Prova | Attesa |
|---|---|
| Riavvio con Avvio automatico spento, poi acceso | Capire se l'Avvio automatico serve |
| "Cancella tutto" con l'app bloccata nelle recenti (con il solo Avvio automatico: già verificato, sopra) | Capire se il blocco evita anche i ~20 s senza servizio |
| 24 h di uso con schermo spento a lungo (pulizia notturna di HyperOS) | Servizio ancora attivo al mattino; contatore dei collegamenti nella diagnostica |
| "Forza arresto" dalle info app | Servizio disattivato → banner nell'app → riattivazione |

---

## 1.B.5 Compose nella finestra overlay

### Il problema
In un'Activity, `setContent { }` funziona e basta, perché l'Activity mette nell'albero delle View tre "proprietari" che Compose cerca risalendo dalla `ComposeView`:
- **`LifecycleOwner`**: dice a Compose quando l'interfaccia è attiva. Senza questo, la composizione non parte e si ottiene l'eccezione *ViewTreeLifecycleOwner not found*;
- **`SavedStateRegistryOwner`**: serve a `rememberSaveable`. Anche questo è obbligatorio, perché `ComposeView` lo cerca all'aggancio;
- `ViewModelStoreOwner`: serve solo a `viewModel()`. Nel popup non lo usiamo, perché lo stato arriva da `AudioRepository` (D-016).

Un `AccessibilityService` non è un'Activity e non fornisce nessuno dei tre: bisogna crearli a mano.

### `OverlayLifecycleOwner` (pacchetto `overlay`)
Un'unica classe che implementa `SavedStateRegistryOwner` (che a sua volta estende `LifecycleOwner`), condivisa dalle due finestre:
- contiene un `LifecycleRegistry` e un `SavedStateRegistryController`. Nello stato `INITIALIZED` chiama `performAttach()` e `performRestore(null)`: non c'è uno stato da ripristinare, perché il servizio non viene mai ricreato come un'Activity;
- in `onServiceConnected` passa a **`RESUMED`** e ci resta finché il servizio è collegato: il popup nascosto non tiene lavoro in corso, quindi non serve scendere a `STARTED`/`CREATED` quando si nasconde;
- in `onUnbind`/`onDestroy` passa a **`DESTROYED`**, dopo aver rimosso le finestre;
- su ogni `ComposeView`, prima del primo `addView`: `setViewTreeLifecycleOwner(owner)` e `setViewTreeSavedStateRegistryOwner(owner)`.

**Strategia di composizione.** Di default una `ComposeView` distrugge la composizione quando viene staccata dalla finestra. Noi invece stacchiamo il popup a ogni chiusura (vedi la scelta qui sotto), quindi impostiamo `ViewCompositionStrategy.DisposeOnLifecycleDestroyed(owner.lifecycle)`: la composizione sopravvive al `removeView` e si distrugge solo con il servizio.

**Precisazione (1.D.4, 2026-12-27).** La strategia da sola non basta. Compose aggiorna l'interfaccia con un *recomposer*, che di default appartiene alla finestra e viene cancellato quando la finestra si toglie: nel codice attuale di androidx la comparsa successiva ricompone tutto da capo, perdendo lo stato. `OverlayLifecycleOwner` ne crea quindi uno suo, che vive quanto il servizio. Conseguenza: a popup nascosto gli effetti continuano a girare, quindi le animazioni infinite (waveform) vanno fermate a mano. Effetto sui tempi da misurare in TEST.md D11.

**Area toccabile.** La finestra è più grande della pillola (ombra, crescita del selettore). `OverlayWindowHost.setTouchableBounds` limita i tocchi alla pillola con `AttachedSurfaceControl.setTouchableRegion`; attorno, il tocco va all'app sotto.

**Tema.** `MaterialTheme` con `dynamicLightColorScheme`/`dynamicDarkColorScheme(context)` (M8), con il contesto del servizio. Che il cambio chiaro/scuro arrivi al popup con le risorse del servizio aggiornate da `onConfigurationChanged` **non è verificato** → 1.D.3.

### Misure sul tablet (2026-12-13, HyperOS 4, branch `spike/1.B.2`, commit `1dc0205`)
Lo spike è stato esteso con un popup Compose (scheda Material 3 con slider, Dynamic Color) e quattro strategie di comparsa, che il servizio cicla da solo ogni 8 pressioni. Le misure vengono da tasti fisici, perché i tasti iniettati con `adb shell input keyevent` **non passano** dal filtro di Accessibilità. Tempi in ms, da `SystemClock.uptimeMillis()` e `KeyEvent.eventTime`; primo disegno = primo `OnDrawListener` dopo `show()`.

| Strategia | Cosa fa | show → disegno | tasto → disegno |
|---|---|---|---|
| `VIEWS` | Pannello a View classiche di 1.B.2, finestra aggiunta a ogni comparsa | — | 169–209 |
| `REBUILD` | `ComposeView` nuova e `addView` a ogni comparsa | 33–39 (prima volta **114**) | 191–213 (prima **272**) |
| `ADD_REMOVE` | Una sola `ComposeView`, composizione conservata; `addView`/`removeView` | **12–17** (prima volta **144**) | 170–180 (prima **301**) |
| `VISIBILITY` | Finestra sempre agganciata; vista `VISIBLE`/`GONE` + `FLAG_NOT_TOUCHABLE` | **10–22** | 168–182 |
| `CONTENT` | Finestra sempre agganciata e visibile; Compose emette il contenuto o niente | 20–33 | 178–197 |

Altri tempi, uguali per tutte le strategie:
- **tasto → `onKeyEvent`: 151–155 ms, sempre**, sia volume su sia volume giù (88 pressioni);
- `adjustStreamVolume` + rilettura: 2–26 ms, tipicamente 5–10;
- `addView`: 4–10 ms; creazione della `ComposeView`: ≤ 1 ms (il lavoro vero avviene alla prima composizione, dopo l'aggancio).

### Da dove vengono i 151 ms
Il ritardo è troppo costante per essere lavoro: è un'**attesa** del sistema, prima che l'evento arrivi al nostro servizio. L'ipotesi più probabile è che il sistema, prima di passare l'evento ai servizi di Accessibilità, applichi lo stesso ritardo che usa per riconoscere le **combinazioni di tasti**. In AOSP è `COMBINE_KEY_DELAY_MILLIS` = 150 ms, applicato da `KeyboardInterceptor` tramite `interceptKeyBeforeDispatching`. Su questo tablet il `dumpsys window policy` mostra le combinazioni accensione + volume giù (screenshot) e i tasti volume con le regole "SingleKey" di HyperOS. Il meccanismo esatto **non è verificato**, ma la conseguenza sì: è un costo fisso che il nostro codice non può ridurre. Probabilmente vale anche per il pannello di HyperOS, ma non lo sappiamo: quel pannello viene avvisato da un'altra strada (`AudioService`) che forse non subisce l'attesa.

Non si prova a toglierlo cambiando le combinazioni di HyperOS: riguarderebbe solo volume giù (volume su ha lo stesso ritardo), significherebbe perdere lo screenshot con i tasti e non è detto che basti.

### Scelta: `ADD_REMOVE` con pre-riscaldamento
- **Popup:** una sola `ComposeView`, creata in `onServiceConnected`; `addView` alla comparsa e `removeView` alla chiusura, con la composizione conservata.
- **Pre-riscaldamento:** in `onServiceConnected` il popup viene agganciato una volta in modo invisibile (`LayoutParams.alpha = 0f`, `FLAG_NOT_TOUCHABLE`). Al primo disegno viene staccato. Così il costo della prima composizione (~130 ms in più) si paga all'avvio del servizio e non alla prima pressione. **Non verificato** → 1.D.3.
- **Perché non `VISIBILITY`**, che è altrettanto veloce: la finestra resterebbe agganciata sempre, anche nascosta, per ore. È un oggetto in più nel `WindowManager` di cui tenere conto in rotazione, cambio di tema, schermo di blocco e modalità a schermo intero. Ogni chiusura richiederebbe comunque un `updateViewLayout` per i flag. Con `ADD_REMOVE`, a popup chiuso non esiste nessuna nostra finestra: non può intercettare tocchi né interferire con altre app. `VISIBILITY` resta il **ripiego** se il pre-riscaldamento non funziona.
- **Perché non `CONTENT`:** è più lenta (la finestra deve ridimensionarsi a ogni comparsa) e ha gli stessi difetti di `VISIBILITY`.
- **Animazioni** (1.C.2; precisato in 1.C.3): l'entrata parte dopo `addView`. All'uscita l'`OverlayController` aspetta la fine dell'animazione prima di chiamare `removeView`. In 1.C.3 (DESIGN.md) il meccanismo diventa un `Animatable` con la molla di Android 17 al posto di `AnimatedVisibility`: la stessa molla serve per entrata, uscita e inversione se arriva un tasto durante la chiusura. La D5 misura il **primo disegno**, cioè il primo fotogramma dell'animazione.
- **Pannello completo:** seconda `ComposeView` con lo stesso proprietario e la stessa strategia, ma senza pre-riscaldamento, perché si apre con un tocco e non con un tasto. Se in 1.D.5 l'apertura risulta lenta, si aggiunge.
- **Misura permanente:** in 1.D.3 il log `key→draw` diventa due righe: `key→service` (attesa del sistema) e `service→draw` (il nostro tratto). Il `OnDrawListener` va **registrato di nuovo prima di ogni `addView`**: dopo uno stacco e un riaggancio, un listener aggiunto in precedenza resta sull'osservatore della vecchia finestra e non scatta più (errore trovato durante le misure).

### Effetto su D5 e R-8 (approvato il 2026-12-13, D-019)
- **D5** oggi dice "pressione del tasto → primo disegno ≤ 150 ms". Non è raggiungibile con nessuna strategia, perché il sistema da solo ne usa 151. Nuova formulazione: **"il nostro tratto, da `onKeyEvent` al primo disegno, ≤ 50 ms (logcat `service→draw`); tasto → disegno totale registrato come riferimento (atteso 165–185 ms)"**. Oggi il nostro tratto misura circa 20–30 ms (lettura del volume + show → disegno), quindi resta un margine per il popup vero, che è più complesso di quello dello spike.
- **R-8** si ridimensiona: il rischio non è più la strategia di comparsa ma (a) l'attesa del sistema, accettata, e (b) il primo popup dopo l'avvio del servizio, coperto dal pre-riscaldamento e verificato in 1.D.3.

### Altre osservazioni
- Dopo `adb install -r` dell'app di spike il sistema ha ricollegato da solo il servizio in pochi secondi (processo avviato con motivo `bound-service`): un aggiornamento dell'app non disattiva l'Accessibilità, a differenza dell'arresto forzato (1.B.4).

### Da verificare in 1.D.3
| Punto | Attesa |
|---|---|
| Pre-riscaldamento con `alpha = 0f` | Primo popup dopo l'avvio con `service→draw` come i successivi (~15–30 ms) |
| Cambio chiaro/scuro a popup nascosto | Il popup successivo usa il tema nuovo |
| `service→draw` del popup vero (con animazione) | ≤ 50 ms |
