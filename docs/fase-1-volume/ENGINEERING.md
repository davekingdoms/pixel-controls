# ENGINEERING — Fase 1: pannello del volume

> Sottofase 1.B. Creato il 2026-11-15. Stato: **1.B.1 approvato** il 2026-12-06 (D-016, estensione dello spike 1.B.2 approvata). Prossimo: 1.B.2 spike.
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

Scelta: 1 + 2, con 3 come ripiego attivato solo se lo spike boccia la 1.

**`AudioPort`** è un'interfaccia che espone le poche chiamate di `AudioManager` che usiamo. In produzione `AndroidAudioPort` la implementa con `AudioManager`; nei test si usa un finto che simula volumi e massimi. Così `VolumeKeyHandler` e `StreamResolver` si testano senza il tablet.

### Flusso di un tasto volume
1. `onKeyEvent(event)` sul thread principale. Se il tasto non è `KEYCODE_VOLUME_UP`/`DOWN` → `false` (passa al sistema).
2. Schermo spento (`PowerManager.isInteractive == false`) → `false`: il tasto lo gestisce HyperOS (caso 1).
3. `ACTION_DOWN` → `StreamResolver` sceglie lo stream → `AudioRepository.adjust(stream, RAISE/LOWER)` → `adjustStreamVolume(stream, direzione, flags = 0)`. Con `flags = 0` il sistema non mostra la sua UI → rilettura del valore → `OverlayController.show()` o, se il popup è già aperto, `userActivity()`, che fa ripartire il timer.
4. `ACTION_UP` → consumato anche lui (`true`), senza azioni. **Regola:** o si consumano sia DOWN sia UP, o nessuno dei due. Altrimenti il sistema riceve un UP senza DOWN.
5. Tasto tenuto premuto (caso 9): gli `ACTION_DOWN` ripetuti (`repeatCount > 0`) ripetono il passo 3. **Non verificato** che il filtro di Accessibilità riceva le ripetizioni → spike 1.B.2 (e).

**Vincolo di tempo:** `onKeyEvent` deve rispondere subito. Il sistema tiene fermo l'evento finché il servizio non risponde, e oltre un timeout lo inoltra comunque. Nel thread principale quindi niente I/O: solo chiamate `AudioManager`, che sono IPC brevi, e aggiornamenti di stato. Il tempo dal tasto al primo disegno viene misurato con un log (`key→draw`) per la DoD D5 (≤ 150 ms).

### Overlay (riassunto, dettagli in 1.B.5)
- Le finestre sono `TYPE_ACCESSIBILITY_OVERLAY`, create con il `WindowManager` del servizio. Non serve il permesso `SYSTEM_ALERT_WINDOW` ("mostra sopra altre app").
- **Popup:** finestra `WRAP_CONTENT` sul bordo destro, `FLAG_NOT_FOCUSABLE` (non ruba il focus a giochi e app a schermo intero: caso 7), `FLAG_NOT_TOUCH_MODAL` + `FLAG_WATCH_OUTSIDE_TOUCH` (un tocco fuori arriva all'app sotto e a noi arriva solo `ACTION_OUTSIDE` per chiudere: caso 10).
- **Pannello completo:** seconda finestra a tutto schermo con lo sfondo scurito; il tocco sullo sfondo chiude il pannello e non passa all'app sotto, come sul Pixel.
- **Velocità di comparsa (D5):** la `ComposeView` del popup si crea una sola volta, in `onServiceConnected`, e poi si mostra e nasconde, invece di ricrearla a ogni tasto. La strategia esatta (finestra sempre agganciata e resa non toccabile, oppure aggiunta e rimossa) si decide in 1.B.5 e si misura in 1.D.3.

### `OverlayController`: stati e auto-chiusura
```text
Hidden ──tasto──▶ Popup ──tocco pulsante suoneria──▶ RingerExpanded
   ▲               │  ▲                                  │
   │ timeout/fuori │  └──────── scelta modalità ─────────┘
   │               └──tocco "tune"──▶ FullPanel ──"Fine"/sfondo──▶ Hidden
   └────────────────────────────────────────────────────┘
```
- Timer di auto-chiusura (M5): una coroutine che si cancella e si riavvia a ogni interazione (tasto, trascinamento, tocco). Durata da `Settings.autoDismissMs` (S4).
- Il pannello completo non si chiude da solo (da confermare nel design 1.C.3).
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
| `auto_dismiss_ms` | Int | 3000 | Da confermare in 1.C.3 |
| `popup_vertical_bias` | Float | da 1.C.1 | Posizione verticale del popup sul bordo destro |

### Log
- `object Logger` con tag unico `PixelControls`; filtro: `adb logcat -s PixelControls:* AndroidRuntime:E` (WORKFLOW §4).
- Nella build debug si logga tutto; nella release solo `w`/`e`.
- Log obbligatori: tasto ricevuto (codice, azione, `repeatCount`, consumato sì/no), stream scelto, volume prima/dopo, transizioni dell'`OverlayController`, `key→draw` in ms.

### Dipendenze da aggiungere (in 1.D.1)
| Libreria | Perché |
|---|---|
| `androidx.datastore:datastore-preferences` | Impostazioni |
| `androidx.lifecycle:lifecycle-runtime` (già presente come `-ktx`, **2.6.1**) | `LifecycleRegistry` per la `ComposeView` nella finestra overlay (1.B.5) |
| `androidx.savedstate:savedstate` | `SavedStateRegistryOwner` per la stessa `ComposeView` |

Il template fissa `lifecycle-runtime-ktx` 2.6.1 e `activity-compose` 1.8.0, versioni vecchie rispetto al BOM Compose 2026.02.01. In 1.D.1 si allineano alle ultime stabili (versioni esatte da verificare in quel momento). Nessuna libreria di dependency injection (D-016).

### Test automatici
- Unit test (JVM) per `StreamResolver`, `VolumeKeyHandler` (DOWN/UP/ripetizioni, schermo spento) e la macchina a stati di `OverlayController` (con tempo virtuale delle coroutine), usando un `AudioPort` finto.
- La UI e l'integrazione con HyperOS si verificano a mano (`TEST.md`, 1.E).

### Non verificato / da chiarire
| Punto | Dove si verifica |
|---|---|
| Ricezione di `VOLUME_CHANGED_ACTION` su HyperOS 3 | Spike 1.B.2 (h) |
| Valori min/max reali degli stream sul Pad 8 Pro (HyperOS potrebbe usare più scatti dei 15 standard per i media) | Spike 1.B.2 (h) |
| Ripetizioni del tasto tenuto premuto nel filtro di Accessibilità | Spike 1.B.2 (e) |
| `adjustStreamVolume` con `flags = 0` e cuffie collegate: compare comunque l'avviso di volume alto (EU/limite di esposizione)? | Spike 1.B.2 (d) |
| `AudioPlaybackCallback` segnala davvero la riproduzione di altre app su HyperOS (M7) | 1.D.4 (non bloccante: in alternativa `isMusicActive()`) |
