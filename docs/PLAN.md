# PLAN — Pixel Controls

Pannello del volume e centro di controllo in stile Google Pixel (Android 17, D-011) per **Xiaomi Pad 8 Pro** (codename *piano*, HyperOS 4, Android 17 dal 2026-12, D-017), senza root.

> **Piano di lavoro e checklist: è la fonte di verità sull'avanzamento.**
> Stato corrente (prossimo passo, bloccanti, log delle sessioni) → `docs/STATE.md`
> Regole di lavoro con Claude → `docs/WORKFLOW.md`

---

## Dove vive cosa

| Cosa | Dove | Ruolo |
|---|---|---|
| Codice + documenti di progetto (`docs/*.md`) | GitHub `davekingdoms/pixel-controls` (privato), collegato al Progetto | **Originale** per codice e documenti (D-020). I thread del Progetto leggono `docs/` dal repo |
| Copia dei documenti | Progetto Claude "PIXEL CONTROLS" → conoscenza (`knowledge/`) | Copia ricopiata a ogni checkpoint da chi fa commit + push (WORKFLOW §5) |
| Istruzioni permanenti per Claude | Impostazioni del Progetto → Istruzioni (testo in `docs/ISTRUZIONI_PROGETTO.md`) | Caricate in ogni chat del Progetto |
| Regole per Claude Code sul PC | `CLAUDE.md` nella radice del repo | Equivalente delle istruzioni del Progetto |

**In caso di conflitto:** vale il repo, per i documenti e per il codice (D-020).

---

## Legenda

| Simbolo | Significato |
|---|---|
| `[ ]` | da fare |
| `[~]` | in corso |
| `[x]` | fatto |
| `[!]` | bloccato (motivo in STATE.md → Bloccanti aperti) |
| `[-]` | saltato / non più necessario (motivo in DECISIONS.md) |
| ⛔ | **BLOCCANTE**: i passi che ne dipendono non partono finché non è `[x]` |
| 👤 | lo fa Alessandro (Claude dà istruzioni precise e aspetta l'esito) |
| 🤖 | lo fa Claude |
| 🤝 | insieme (Claude propone opzioni con una raccomandazione, Alessandro decide) |

Un passo è `[x]` solo quando il suo **output** esiste (file nel Progetto/repo, oppure esito annotato in STATE.md).

---

## Traguardi

| Traguardo | Contenuto | Tag Git |
|---|---|---|
| M0 | Toolchain funzionante, repo pronto, "Hello world" sul tablet | `fase-0-ok` |
| M1 | Pannello del volume in stile Pixel, usabile tutti i giorni | `v0.1-volume` |
| M2 | Centro di controllo con toggle funzionanti | `v0.2-control-center` |

---

## Registro dei rischi

| ID | Rischio | Impatto | Dove si verifica / mitiga |
|---|---|---|---|
| R-1 | HyperOS chiude il servizio in background → ricompaiono volume e tendina originali. Visto il 2026-12-26 con "Cancella tutto": con l'Avvio automatico attivo il servizio torna da solo in ~20 s, senza no | Alto | 1.B.4, 1.E.4, 2.E.3 |
| R-2 | Su HyperOS i tasti volume non arrivano al servizio di Accessibilità, o il popup di sistema compare comunque | **Bloccante per la Fase 1** | Spike 1.B.2 |
| R-3 | Android 16 blocca l'attivazione di Accessibilità per app non installate da uno store ("impostazioni con restrizioni") | Medio | Spike 1.B.2 (installazione via adb; in alternativa sblocco manuale dalle info app) |
| R-4 | La striscia di attivazione non intercetta lo swipe prima della tendina HyperOS | **Bloccante per la Fase 2** | Spike 2.B.1 |
| R-5 | Shizuku senza root va riavviato dopo ogni riavvio del tablet → toggle non funzionanti finché non lo si riattiva | Medio | Spike 2.B.2 (verificare l'avvio automatico via debug wireless), fallback in 2.D.5 |
| R-6 | Un aggiornamento di HyperOS cambia il comportamento di gesti/tasti | Medio | Test di regressione dopo ogni aggiornamento (checklist in TEST.md) |
| R-7 | Android 17: con la "Protezione avanzata" attiva, le app che non sono strumenti di accessibilità perdono l'API di Accessibilità | Medio: il tablet è su Android 17 dal 2026-12 (la modalità è disattivata di default) | Non attivare la Protezione avanzata; avviso nell'app di configurazione (1.B.4) |
| R-8 | Il popup compare in ritardo. Misurato in 1.B.5: ~151 ms fissi del sistema prima di `onKeyEvent` (accettati, D-019); il nostro tratto 20–30 ms, tranne la prima comparsa dopo l'avvio (+~130 ms) | Basso | `ADD_REMOVE` con pre-riscaldamento (D-019), misura `service→draw` ≤ 50 ms in 1.D.3 |

---

## FASE 0 — Setup strumenti e progetto (chiusa il 2026-11-15, tag `fase-0-ok`)

Obiettivo: Progetto Claude configurato, repo pronto, toolchain funzionante, "Hello world" installato sul tablet via adb wireless.

### 0.A Decisioni di base → `DECISIONS.md`
- [x] **0.A.1** 🤝 Nome *Pixel Controls*, package `io.github.davekingdoms.pixelcontrols`, repo privato `davekingdoms/pixel-controls`, nessuna licenza per ora (D-004)
- [x] **0.A.2** 🤝 Gestione del progetto: documenti nel Progetto Claude "PIXEL CONTROLS", codice su GitHub (D-005)
- [x] **0.A.3** 🤝 Versioni: minSdk/targetSdk 36, solo Pad 8 Pro (D-008); compileSdk 37 (D-015); dal 2026-12-06 minSdk/targetSdk 37 (D-017)
- [x] **0.A.4** ⛔ 🤝 Dove si scrive il codice: modalità mista, codice con Claude Code sul PC, pianificazione nel Progetto (D-009)

### 0.B Progetto Claude
- [x] **0.B.1** 👤 Creare il Progetto "PIXEL CONTROLS"
- [x] **0.B.2** 🤖 Caricare i documenti nella conoscenza del Progetto (`docs/*.md`, `repo/README.md`, `repo/CLAUDE.md`)
- [x] **0.B.3** ⛔ 👤 Incollare il testo di `docs/ISTRUZIONI_PROGETTO.md` in Impostazioni del Progetto → Istruzioni (ricopiato dopo D-007, verificato il 2026-11-12)
- [x] **0.B.4** 👤 Verifica: aprire una nuova chat nel Progetto, incollare il prompt di `docs/PROMPT_RIPRESA.md` e controllare che Claude riassuma correttamente lo stato (sessione del 2026-11-12: documenti letti e stato riassunto, nessuna correzione)

### 0.C Repository GitHub (chiusa il 2026-11-12)
> Nota: dalle sessioni Claude il connettore GitHub può lavorare solo su repository **già esistenti e collegati**; non può crearne di nuovi (D-006). Il repo lo crea Alessandro.
- [x] **0.C.1** ⛔ 👤 Creare su github.com il repo **vuoto** `pixel-controls`: Private, senza README, .gitignore né licenza
- [x] **0.C.2** ⛔ 👤 Se l'app GitHub di Claude è limitata a repository selezionati, aggiungere `pixel-controls` all'elenco (GitHub → Settings → Applications → app di Claude → Repository access)
- [x] **0.C.3** ⛔ 🤖 Collegare il repo alla sessione con permesso di scrittura e fare il primo commit: `docs/`, `README.md`, `CLAUDE.md` (dai documenti del Progetto)

### 0.D Strumenti sul PC (chiusa il 2026-11-15)
- [x] **0.D.1** ⛔ 👤 Installare o aggiornare **Android Studio** (ultima stabile). Da SDK Manager: *Android 16 (API 36)* SDK Platform, *Build-Tools*, *Platform-Tools*, *Command-line Tools*
- [x] **0.D.2** ⛔ 👤 Variabili d'ambiente: `platform-tools` nel PATH, `ANDROID_HOME` = cartella dell'SDK, `JAVA_HOME` = JDK incluso in Android Studio (`jbr`), necessari per le build di Claude Code (D-009). Verificare `adb version` → annotare in STATE.md
- [x] **0.D.3** ⛔ 👤 Installare **Git for Windows** (richiesto anche da Claude Code), configurare `user.name`/`user.email`, autenticazione GitHub (HTTPS con Git Credential Manager); clonare il repo
- [x] **0.D.4** ⛔ 👤 Installare Claude Code sul PC (D-009) e verificarne l'avvio nel clone del repo (2.1.325; `claude.exe` in `%USERPROFILE%\.local\bin`, aggiunto a mano al Path utente; `claude doctor` senza problemi)
- [ ] **0.D.5** 👤 *(opzionale, non bloccante)* VS Code come editor secondario

### 0.E Tablet (Xiaomi Pad 8 Pro, HyperOS 3) (chiusa il 2026-11-15)
- [x] **0.E.1** ⛔ 👤 Attivare Opzioni sviluppatore: Impostazioni → Informazioni sul tablet → tocca 7 volte *Versione HyperOS*
- [x] **0.E.2** ⛔ 👤 In Opzioni sviluppatore: *Debug USB* ON, *Debug wireless* ON; se presenti, *Installa tramite USB* ON e *Debug USB (impostazioni di sicurezza)* ON (possono richiedere l'account Xiaomi)
- [x] **0.E.3** ⛔ 👤 Abbinamento wireless: Debug wireless → *Associa dispositivo con codice* → sul PC `adb pair IP:PORTA`, poi `adb connect IP:PORTA`. Verifica: `adb devices` mostra il tablet come `device`; poi `adb shell getprop | findstr "ro.build.version"` per confermare il livello API (36.0 o 36.1, D-008) → annotare in STATE.md (esito 2026-11-15: `sdk_full` = **36.0**)
- [x] **0.E.4** 👤 *(serve dalla Fase 2, non bloccante ora)* Installare **Shizuku** dal Play Store e avviarlo via Debug wireless
- [x] **0.E.5** 👤 Annotare in STATE.md la versione esatta di HyperOS (Impostazioni → Informazioni sul tablet; formato tipo `OS3.0.x.x.xxxxxx`, diverso dalla build Android già annotata)

### 0.F Progetto Android (chiusa il 2026-11-15)
- [x] **0.F.1** ⛔ 🤝 In Android Studio, con istruzioni passo-passo di Claude: *New Project → Empty Activity* (Compose), Kotlin, Gradle Kotlin DSL, package `io.github.davekingdoms.pixelcontrols`, minSdk 36 (D-008). **Crearlo in una cartella temporanea**, poi copiarne il contenuto nel clone del repo senza toccare `docs/`, `README.md`, `CLAUDE.md`. Il wizard proponeva compileSdk/targetSdk 37: vedi D-015
- [x] **0.F.2** ⛔ 👤 Commit e push del progetto generato (`f9cabb8`, correzione del targetSdk in `464a466`)
- [x] **0.F.3** ⛔ 👤 **Hello world**: *Run* da Android Studio sul tablet via adb wireless → conferma in STATE.md (2026-11-15: "Hello Android!" sul tablet)
- [x] **0.F.4** 🤖 Checkpoint di fine fase, tag `fase-0-ok` (il push del tag da Claude è stato rifiutato: lo pubblica Alessandro dal PC, vedi STATE)

---

## FASE 1 — Pannello del volume

Obiettivo: i tasti volume mostrano il nostro pannello in stile Pixel (Android 16) al posto di quello di HyperOS.
Documenti: `docs/fase-1-volume/` (BRAINSTORM, ENGINEERING, DESIGN, TEST), creati da Claude all'inizio di ogni sottofase.
**Prerequisiti:** Fase 0 chiusa (`fase-0-ok`) per 1.B e successive. La sottofase 1.A (solo documenti) può partire prima (D-010).

### 1.A Brainstorming → `fase-1-volume/BRAINSTORM.md` (chiusa il 2026-11-12)
- [x] **1.A.1** 👤🤝 Riferimenti: screenshot del pannello volume Pixel (Android 16) collassato ed espanso, chiaro e scuro; cosa piace e cosa no del pannello HyperOS (riferimento finale: Pixel di Alessandro con Android 17, opaco, D-011; screenshot in `docs/fase-1-volume/riferimenti/`, tema chiaro ricavato in 1.C.1)
- [x] **1.A.2** 🤝 Requisiti funzionali in MoSCoW (Must / Should / Could / Won't)
- [x] **1.A.3** 🤝 Casi limite: schermo spento, chiamate/VoIP, cuffie Bluetooth, DND, app a schermo intero e giochi, rotazione, Focus Keyboard, secondo spazio, servizio chiuso da HyperOS
- [x] **1.A.4** ⛔ 🤝 *Definition of Done* della Fase 1 (criteri misurabili di accettazione)

### 1.B Ingegnerizzazione → `fase-1-volume/ENGINEERING.md` (chiusa il 2026-12-13)
- [x] **1.B.1** 🤖 Architettura: pacchetti, componenti (AccessibilityService, host overlay, stato audio come `StateFlow`, impostazioni con DataStore), tag di log `PixelControls` (approvata il 2026-12-06, D-016)
- [x] **1.B.2** ⛔ 🤝 **Spike tecnico (R-2, R-3)**: app minima installata via adb che verifica su HyperOS:
  (a) il servizio di Accessibilità si può attivare senza il blocco "impostazioni con restrizioni";
  (b) `onKeyEvent` riceve i tasti volume;
  (c) consumare l'evento impedisce il popup di sistema;
  (d) `AudioManager.adjustStreamVolume(..., flags = 0)` cambia il volume senza UI di sistema; con cuffie collegate compare comunque l'avviso di volume alto?;
  (e) casi limite di 1.A.3: il servizio riceve i tasti a schermo spento? (caso 1); su/giù arrivano già invertiti in base alla rotazione? (caso 8); i tasti volume della Focus Keyboard arrivano a `onKeyEvent`? (caso 11); tenendo premuto il tasto arrivano gli `ACTION_DOWN` ripetuti (`repeatCount > 0`)? (caso 9);
  (f) *(non bloccante, S3)* un'app terza può aprire il selettore dell'uscita audio di HyperOS ("Media riprodotti su")?;
  (g) *(non bloccante, D-014)* dal servizio/overlay si possono avviare un'Activity dell'app e `Settings.ACTION_SOUND_SETTINGS` (con `FLAG_ACTIVITY_NEW_TASK`) senza blocchi sull'avvio dal background, e l'intent porta alla pagina *Suoni* di HyperOS?
  (h) *(M3, aggiunto il 2026-12-06)* il broadcast non pubblico `android.media.VOLUME_CHANGED_ACTION`, registrato a runtime, arriva quando il volume cambia da un'altra app o dal pannello HyperOS?; valori min/max reali di ogni stream (media, chiamata, suoneria, notifiche, sveglia) sul Pad 8 Pro;
  Esito in ENGINEERING.md. **Se fallisce un punto tra (a) e (e), si rivede l'approccio prima di proseguire**; (f) e (g) influenzano solo le funzioni collegate; se fallisce (h), M3 usa il ripiego a polling descritto in ENGINEERING.md (1.B.1)
  **Esito (2026-12-06, su HyperOS 4 / Android 17):** superato. Tutti i punti OK tranne le ripetizioni del tasto tenuto premuto, che non arrivano (alternativa approvata: timer nostro). Rinviati a 1.E.3: Focus Keyboard e avviso di volume alto con le cuffie. SDK portati a 37 (D-017). Codice nel branch `spike/1.B.2`, non unito
- [x] **1.B.3** 🤖 Manifest e permessi: XML del servizio (`canRequestFilterKeyEvents`, `flagRequestFilterKeyEvents`), accesso a Non disturbare (per suoneria/silenzioso), nessun permesso superfluo (approvato il 2026-12-06: due permessi concessi dall'utente, nessun accesso a Internet; batteria e notifiche rinviate a 1.B.4)
- [x] **1.B.4** 🤖 Ciclo di vita e sopravvivenza su HyperOS (R-1): avvio automatico, batteria "Nessuna restrizione", rilevamento del servizio disattivato con avviso all'utente (approvato il 2026-12-07, D-018: il rischio vero è l'arresto forzato, che disattiva il servizio)
- [x] **1.B.5** 🤖 Nota tecnica: Compose in una finestra overlay ospitata da un Service (`LifecycleOwner` e `SavedStateRegistryOwner` del ViewTree da impostare a mano) (approvata il 2026-12-13, D-019: misure di 4 strategie sul tablet, scelta `ADD_REMOVE` con pre-riscaldamento, D5 riformulata)

### 1.C Design → `fase-1-volume/DESIGN.md` (chiusa il 2026-12-24)
- [x] **1.C.1** 🤖 Specifiche visive: dimensioni in dp, raggi, colori (**Dynamic Color** come fonte primaria, M8; palette statica ricavata dal teal degli screenshot solo come fallback), tipografia, elevazione (**niente blur**, D-011); disposizione dei pulsanti in fondo al pannello completo (D-014)
- [x] **1.C.2** 🤖 Mockup: collassato, espanso, chiaro/scuro, verticale/orizzontale (`fase-1-volume/mockup/index.html`, 2026-12-15)
- [x] **1.C.3** 🤖 Movimento: comparsa, trascinamento del cursore, espansione, auto-chiusura (tempi e curve) (valori dal codice di Android 17, D-022; prototipo `fase-1-volume/mockup/movimento.html`, 2026-12-15)
- [x] **1.C.3b** 🤖 App di configurazione (M9, D-013) in stile Impostazioni Pixel: onboarding dei permessi, stato del servizio, impostazioni (mockup chiaro/scuro) (`fase-1-volume/DESIGN.md` §1.C.3b, mockup `fase-1-volume/mockup/configurazione.html`, 2026-12-16)
- [x] **1.C.4** ⛔ 👤 Approvazione del design di pannello e app di configurazione (modifiche registrate in DECISIONS.md); si può fare sul tablet, non serve il PC (approvato il 2026-12-24 con tutte le proposte, D-023, D-024)

### 1.D Sviluppo (un commit per passo, Conventional Commits in inglese con trailer `Refs: 1.D.x`, D-007)
- [x] **1.D.0** 🤖 CI su GitHub Actions (`.github/workflows/ci.yml`): `assembleDebug`, `lintDebug` e `testDebugUnitTest` a ogni push su `main` e a ogni PR; report e APK di debug come artefatti (D-021). Prima esecuzione verde il 2026-12-15 (PR #2, circa 5 min)
- [x] **1.D.1** 🤖 Struttura dei pacchetti, tema Compose, design token, logger (codice scritto il 2026-12-25, PR #7; prova sul tablet superata il 2026-12-26: `fase-1-volume/TEST.md` §A)
- [~] **1.D.2** ⛔ 🤖 AccessibilityService: intercettazione tasti volume + `AudioManager` (stream corretto: media, oppure chiamata se in chiamata) (PR #7, unita il 2026-12-27; prove sul tablet superate tranne B4, tasti in chiamata, **rimandata per scelta di Alessandro** il 2026-12-27: non blocca 1.D.3)
- [x] **1.D.3** ⛔ 🤖 Host overlay per Compose (finestra `TYPE_ACCESSIBILITY_OVERLAY`), secondo ENGINEERING.md §1.B.5; verifiche: pre-riscaldamento, cambio di tema, `service→draw` ≤ 50 ms (PR #8, unita il 2026-12-27; Alessandro accetta le prove parziali C4, C5 e C6, da ricontrollare con 1.D.4: D-026)
- [x] **1.D.4** 🤖 Popup: slider dello stream attivo, pulsante modalità suoneria con espansione (solo suono/silenzioso, M4), icona "tune"/waveform (M7) (PR #9, unita il 2026-12-28: chiuso da Alessandro con le prove mancanti rimandate a 1.D.5, D-027; prove sul tablet del 2026-12-27: D1–D9, D14 e D15 superate (D15 il 2026-12-28), D11 parziale, D10, D12 e D13 rimandate; B-003 trovato e risolto: `fase-1-volume/TEST.md` §D)
- [x] **1.D.5** 🤖 Pannello completo (M6): media, notifiche/suoneria, sveglia, più chiamata quando serve; pulsanti "impostazioni audio di sistema" e "Pixel Controls" + "Fine" (D-014) (PR #10, unita il 2026-12-28: chiuso da Alessandro con le prove mancanti rimandate, D-029; prove sul tablet del 2026-12-28: E3, E6, E8, E9, E12, E13 e E14 superate, E1, E2, E7 e E10 parziali, E11 rimandata; B-004 e B-005 trovati (E4, E5) e risolti: `fase-1-volume/TEST.md` §E)
- [~] **1.D.6** 🤖 Auto-chiusura (M5) e animazioni (niente feedback aptico: il tablet non vibra) (codice scritto il 2026-12-28, PR #11; prove sul tablet del 2026-12-29: F1, F3, F4, F5, F7 e F11 superate, F6, F8 e F10 parziali, F2 da fare; tema chiaro e F9 (senza animazioni) esclusi per scelta di Alessandro; B-006 e B-007 aperti: `fase-1-volume/TEST.md` §F)
- [~] **1.D.6b** 🤖 Seconda pillola del popup con i media durante le chiamate (S1, caso limite 3): mancava dal piano, trovata da Alessandro nella prova F11 (B-007; codice scritto il 2026-12-29, PR #11, prova F12 da fare)
- [ ] **1.D.7** 🤖 App di configurazione (M9, D-013, design 1.C.3b): icona nel launcher, onboarding dei permessi con link diretti alle pagine HyperOS, stato del servizio con diagnostica, impostazioni base (durata, posizione verticale, S4); se resta tempo C3 (riattivazione con un tocco, D-018)
- [ ] **1.D.8** 👤 Dopo ogni passo: `gradlew assembleDebug`, `gradlew lintDebug` senza errori (in particolare `NewApi`, D-015), installazione sul tablet; esito in STATE.md

### 1.E Test e feedback → `fase-1-volume/TEST.md`
- [ ] **1.E.1** 🤖 Checklist di test manuale (un caso per riga, esito OK/KO), compresa la sezione di regressione per gli aggiornamenti HyperOS (R-6)
- [ ] **1.E.2** 👤 Test funzionali
- [ ] **1.E.3** 👤 Test dei casi limite (da 1.A.3), più i due punti rinviati dallo spike 1.B.2: tasti volume della Focus Keyboard (caso 11) e avviso di volume alto con le cuffie
- [ ] **1.E.4** 👤 Test di sopravvivenza (R-1): 24 h di uso, riavvio, chiusura forzata; prove elencate in ENGINEERING.md §1.B.4 (Avvio automatico, "Cancella tutto" nelle recenti)
- [ ] **1.E.5** 👤🤝 Feedback → `BACKLOG.md` (bug e miglioramenti con priorità)
- [ ] **1.E.6** 🤖 Correzione dei bug P1/P2
- [ ] **1.E.7** ⛔ 🤝 Verifica della Definition of Done, tag `v0.1-volume`, checkpoint di fine fase

---

## FASE 2 — Centro di controllo

Obiettivo: lo swipe dall'alto apre il nostro centro di controllo in stile Pixel, con toggle realmente funzionanti.
Documenti: `docs/fase-2-control-center/` (BRAINSTORM, ENGINEERING, DESIGN, TEST).
**Prerequisiti:** Fase 1 chiusa (`v0.1-volume`), passo 0.E.4 (Shizuku) fatto.

### 2.A Brainstorming → `BRAINSTORM.md`
- [ ] **2.A.1** 👤🤝 Riferimenti: Quick Settings di Pixel e Pixel Tablet (Android 16), layout su tablet
- [ ] **2.A.2** 🤝 Elenco dei toggle con priorità e metodo di attivazione (API pubblica / WRITE_SETTINGS / Shizuku / solo apertura delle impostazioni)
- [ ] **2.A.3** 🤝 Ambito: notifiche e lettore multimediale nella Fase 2 o in una Fase 3? → `DECISIONS.md`
- [ ] **2.A.4** 🤝 Gesto di apertura: zona, larghezza, convivenza con la tendina HyperOS (sinistra notifiche / destra centro di controllo)
- [ ] **2.A.5** ⛔ 🤝 Definition of Done della Fase 2

### 2.B Ingegnerizzazione → `ENGINEERING.md`
- [ ] **2.B.1** ⛔ 🤝 **Spike gesto (R-4)**: la striscia overlay in alto intercetta lo swipe prima della tendina HyperOS? In quali punti fallisce?
- [ ] **2.B.2** ⛔ 🤝 **Spike Shizuku (R-5)**: integrazione dell'API (UserService); esecuzione di `svc wifi`, `svc bluetooth`, modalità aereo, `cmd uimode night`; comportamento dopo un riavvio del tablet
- [ ] **2.B.3** 🤖 Architettura dei toggle: interfaccia comune (stato osservabile, azione al tocco, azione alla pressione lunga, disponibilità)
- [ ] **2.B.4** 🤖 Permessi: WRITE_SETTINGS (luminosità, rotazione, timeout), accesso a Non disturbare, eventuale NotificationListener
- [ ] **2.B.5** 🤖 Riuso dell'AccessibilityService della Fase 1 (un solo servizio, D-003)

### 2.C Design → `DESIGN.md`
- [ ] **2.C.1** 🤖 Specifiche visive: griglia dei toggle (grandi/piccoli), slider della luminosità, header, sfondo sfocato, layout tablet
- [ ] **2.C.2** 🤖 Mockup: chiuso → aperto a metà → aperto, chiaro/scuro, verticale/orizzontale
- [ ] **2.C.3** 🤖 Movimento: pannello che segue il dito, soglie di apertura e chiusura, velocità del fling
- [ ] **2.C.4** ⛔ 👤 Approvazione del design

### 2.D Sviluppo
- [ ] **2.D.1** ⛔ 🤖 Striscia di attivazione + fisica del gesto
- [ ] **2.D.2** 🤖 Contenitore del pannello e animazioni
- [ ] **2.D.3** 🤖 Slider della luminosità
- [ ] **2.D.4** 🤖 Framework dei toggle + toggle con API pubbliche (Non disturbare, rotazione, ecc.)
- [ ] **2.D.5** 🤖 Toggle via Shizuku (Wi-Fi, Bluetooth, modalità aereo, tema scuro), con fallback all'apertura delle impostazioni se Shizuku non è attivo
- [ ] **2.D.6** 🤖 Editor dei toggle (ordine, visibilità)
- [ ] **2.D.7** 🤖 Impostazioni nell'app di configurazione
- [ ] **2.D.8** 👤 Dopo ogni passo: build, `gradlew lintDebug` senza errori (D-015), installazione; esito in STATE.md

### 2.E Test e feedback → `TEST.md`
- [ ] **2.E.1** 🤖 Checklist di test manuale
- [ ] **2.E.2** 👤 Test funzionali e casi limite (Shizuku spento dopo il riavvio, rotazione, app a schermo intero, tastiera)
- [ ] **2.E.3** 👤 Test di sopravvivenza (24 h, riavvio)
- [ ] **2.E.4** 👤🤝 Feedback → `BACKLOG.md`
- [ ] **2.E.5** 🤖 Correzione dei bug P1/P2
- [ ] **2.E.6** ⛔ 🤝 Verifica della Definition of Done, tag `v0.2-control-center`, checkpoint di fine fase
