# DECISIONS — registro delle decisioni

> Una voce per decisione. Le decisioni registrate qui non si rimettono in discussione senza un motivo nuovo.

<!-- formato:
## D-NNN — Titolo (AAAA-MM-GG)
- **Decisione:**
- **Alternative scartate:**
- **Motivo:**
- **Passo collegato:**
-->

## D-001 — Approccio senza root, a overlay (2026-11-11)
- **Decisione:** l'app non sostituisce SystemUI: intercetta tasti e gesti con un AccessibilityService e disegna i propri pannelli in finestre overlay.
- **Alternative scartate:** root + LSPosed (bootloader Xiaomi difficile da sbloccare, rischio di instabilità di SystemUI); ROM custom/GSI (nessuna ROM per *piano*; con una GSI problemi hardware probabili).
- **Motivo:** è l'unica strada praticabile senza modificare il sistema.
- **Conseguenza:** i pannelli di HyperOS restano nel sistema e possono ricomparire se il servizio viene chiuso.
- **Passo collegato:** —

## D-002 — Toolchain (2026-11-11)
- **Decisione:** Android Studio come IDE di build; Kotlin + Jetpack Compose; Gradle Kotlin DSL; installazione sul tablet via adb wireless. VS Code solo come editor opzionale.
- **Alternative scartate:** VS Code come IDE principale (manca il supporto completo a SDK, sincronizzazione Gradle e anteprime Compose).
- **Motivo:** è la toolchain ufficiale e la meglio documentata.
- **Passo collegato:** 0.D

## D-003 — Un solo servizio di Accessibilità per tutte le fasi (2026-11-11)
- **Decisione:** volume e centro di controllo condividono lo stesso AccessibilityService.
- **Motivo:** meno permessi da concedere, un solo processo da proteggere dalla chiusura di HyperOS.
- **Passo collegato:** 1.B.1, 2.B.5

## D-004 — Nome, package e repository (2026-11-11)
- **Decisione:** nome *Pixel Controls*; package `io.github.davekingdoms.pixelcontrols`; repo GitHub privato `davekingdoms/pixel-controls`; nessuna licenza finché il repo è privato.
- **Alternative scartate:** *Pure* (non contiene "Pixel"); *Pixel Style* (troppo generico, sembra un'app di temi).
- **Motivo:** descrive con precisione cosa fa l'app (volume + centro di controllo).
- **Nota:** "Pixel" è un marchio Google. Nessun problema per uso personale con installazione via adb; in caso di pubblicazione sul Play Store il nome andrebbe cambiato.
- **Passo collegato:** 0.A.1

## D-005 — Gestione del progetto: Progetto Claude + GitHub (2026-11-11)
- **Decisione:** i documenti di progetto vivono nella conoscenza del Progetto Claude "PIXEL CONTROLS" (originale) e sono copiati in `docs/` nel repo a ogni checkpoint. Il codice vive nel repo GitHub.
- **Alternative scartate:** solo repo (ogni nuova chat dovrebbe collegarlo per leggere lo stato); solo Progetto (il codice ha bisogno di versionamento).
- **Motivo:** ogni chat del Progetto vede i documenti in automatico; il codice resta versionato.
- **Regola di conflitto:** per i documenti vale il Progetto, per il codice vale il repo. *(Superata da D-020 il 2026-12-13: vale il repo per entrambi.)*
- **Passo collegato:** 0.A.2, 0.B

## D-006 — Il repository lo crea Alessandro (2026-11-11)
- **Decisione:** Alessandro crea il repo vuoto su GitHub; Claude lo collega alla sessione e ci scrive.
- **Motivo:** nelle sessioni Claude il connettore GitHub opera solo su repository già esistenti e collegati; la creazione di un repo è rifiutata. In altre sessioni con permessi diversi potrebbe funzionare, ma non ci si conta.
- **Passo collegato:** 0.C.1–0.C.3

## D-007 — Lingue e convenzione dei commit (2026-11-12)
- **Decisione:** messaggi di commit in formato **Conventional Commits in inglese**; commenti nel codice e `README.md` in inglese. L'ID del passo va nel trailer `Refs: <ID passo>`. Documenti in `docs/` e conversazione restano in italiano.
- **Alternative scartate:** formato `[ID passo] descrizione` in italiano (regola precedente); ID del passo come scope (`feat(1.D.2): …`), che sottrae lo scope al modulo toccato.
- **Motivo:** richiesta di Alessandro; formato standard e leggibile, la tracciabilità verso il PLAN resta nel trailer.
- **Passo collegato:** tutti i commit, a partire da 0.C.3

## D-008 — Solo per il Pad 8 Pro: minSdk 36 (2026-11-12)
- **Decisione:** l'app è costruita esclusivamente per lo Xiaomi Pad 8 Pro (Android 16, build `BP2A.250605.031.A3`). `minSdk = 36`, `targetSdk = 36`, `compileSdk = 36`.
- **Alternative scartate:** minSdk 34 (permetteva test su dispositivi più vecchi, al costo di controlli `Build.VERSION` nel codice).
- **Motivo:** un solo dispositivo di destinazione; codice più semplice, API di Android 16 usabili senza controlli.
- **Conseguenza:** per i test su emulatore serve un'immagine API 36.
- **Nota (API 36.1):** l'SDK 36.1 (Android 16 QPR2) è installato, ma la build del tablet (`BP2A.250605…`, giugno 2025) dovrebbe corrispondere ad Android 16 base, cioè API 36.0 (da verificare al passo 0.E.3 con `getprop`). Si compila contro **36**: con 36.1 il codice potrebbe usare API assenti sul tablet. Si rivaluta solo se il tablet riceve un aggiornamento a 36.1 o successivo.
- **Passo collegato:** 0.A.3, 0.F.1
- **Aggiornamento (2026-11-15):** `compileSdk` passa a **37**, vedi D-015. minSdk e targetSdk restano 36.
- **Aggiornamento (2026-12-06):** il tablet è passato ad Android 17; minSdk e targetSdk passano a **37**, vedi D-017.

## D-009 — Dove si scrive il codice: modalità mista (2026-11-12)
- **Decisione:** il codice si scrive con **Claude Code sul PC di Alessandro** (Windows, `alleregni-asus`) dentro il clone del repo, con build, installazione via adb e logcat eseguiti direttamente. Pianificazione, design e checkpoint restano nelle chat del Progetto Claude.
- **Alternative scartate:** (a) solo chat nel Progetto (ogni prova passa da build e copia-incolla manuali); (b) solo Claude Code (pianificazione fuori dal Progetto).
- **Motivo:** gli spike (1.B.2, 2.B.1) e lo sviluppo richiedono molti cicli build → installa → log sul tablet.
- **Conseguenze:** serve 0.D.4 (Claude Code sul PC); per le build da riga di comando servono `JAVA_HOME` (JDK di Android Studio) e `ANDROID_HOME`; nelle sessioni Claude Code i documenti vanno riportati nel Progetto al checkpoint (regola già in `CLAUDE.md`).
- **Passo collegato:** 0.A.4, 0.D.2, 0.D.4

## D-010 — Brainstorming della Fase 1 in parallelo alla fine della Fase 0 (2026-11-12)
- **Decisione:** la sottofase **1.A** (solo documenti) può partire prima della chiusura della Fase 0. Dalla 1.B in poi resta il prerequisito `fase-0-ok`, perché lo spike 1.B.2 richiede build e adb.
- **Alternative scartate:** attendere la fine della Fase 0, cioè che Alessandro torni al PC.
- **Motivo:** Alessandro per un periodo ha solo il tablet; 1.A non richiede PC e anzi si fa meglio sul tablet (riferimenti, prove del pannello HyperOS).
- **Passo collegato:** 1.A, 0.D.4, 0.E.3, 0.F

## D-011 — Riferimento visivo del pannello volume: Pixel con Android 17, opaco (2026-11-12)
- **Decisione:** il pannello del volume riproduce quello del Pixel di Alessandro (Android 17) così come appare negli screenshot in `docs/fase-1-volume/riferimenti/`: contenitore opaco con colori tonali da Dynamic Color, **nessun blur**. Lo spike 1.B.2 non verifica il blur.
- **Alternative scartate:** Android 16 QPR1–QPR2 dalle foto delle recensioni (riferimento indiretto, quasi identico); Android 17 con contenitore traslucido sfocato (non visibile sul Pixel di Alessandro, richiederebbe uno spike sul blur dietro `TYPE_ACCESSIBILITY_OVERLAY` su HyperOS); Android 15 / 16 base con slider a pillola spessi (design superato).
- **Motivo:** Alessandro preferisce l'aspetto del suo Pixel; un riferimento di prima mano evita ambiguità tra le versioni; niente rischio tecnico legato al blur.
- **Passo collegato:** 1.A.1, 1.B.2, 1.C.1

## D-012 — Sveglia che suona: tasti volume non lasciati passare (2026-11-12)
- **Decisione:** anche mentre suona una sveglia, i tasti volume vanno al nostro pannello (caso limite 4 di 1.A.3 non gestito).
- **Alternative scartate:** rilevare la sveglia attiva e lasciare passare i tasti all'app Orologio, così da poter posticipare o spegnere la sveglia con i tasti volume.
- **Motivo:** ad Alessandro la funzione non interessa; evita un rilevamento non verificato su HyperOS.
- **Conseguenza:** con il servizio attivo la sveglia si posticipa o si spegne solo dallo schermo.
- **Passo collegato:** 1.A.3, 1.D.2

## D-013 — App di configurazione in stile Impostazioni Pixel (2026-11-13)
- **Decisione:** l'app ha un'icona nel launcher che apre un'app di configurazione con onboarding dei permessi (Accessibilità, Non disturbare, batteria "Nessuna restrizione") con link diretti alle pagine HyperOS, stato del servizio e impostazioni. Il design imita l'app Impostazioni del Pixel (Material 3 Expressive: titolo grande che si riduce scorrendo, voci raggruppate in schede arrotondate, interruttori M3, Dynamic Color). Un'unica app di configurazione per tutte le fasi. Nuovo requisito Must **M9**, nuovo passo di design **1.C.3b**.
- **Alternative scartate:** nessuna schermata (impossibile: senza un'Activity `MAIN`/`LAUNCHER` l'app non ha icona e i permessi non si possono guidare); schermata Material generica non in stile Pixel.
- **Motivo:** l'onboarding dei permessi e l'avviso di servizio disattivato (D6) richiedono una schermata; lo stile Pixel mantiene la coerenza con il pannello.
- **Passo collegato:** 1.A.2 (M9), 1.C.3b, 1.C.4, 1.D.7, 2.D.7

## D-014 — Pannello completo: due pulsanti di impostazioni (2026-11-13)
- **Decisione:** in fondo al pannello completo ci sono un pulsante che apre le **impostazioni audio di sistema** (`Settings.ACTION_SOUND_SETTINGS`), uno che apre **Pixel Controls** e il pulsante "Fine". Disposizione definitiva in 1.C.1 (ipotesi: due pulsanti a icona a sinistra, "Fine" pieno a destra). Sullo schermo di blocco entrambi richiedono prima lo sblocco (caso limite 2).
- **Alternative scartate:** un solo pulsante "Impostazioni" come sul Pixel, che apra solo le impostazioni di sistema oppure solo la nostra app.
- **Motivo:** proposta di Alessandro; dà accesso diretto a entrambe le schermate.
- **Non verificato:** che l'intent porti alla pagina *Suoni* di HyperOS (altrimenti si ripiega sulla home delle Impostazioni) e che il servizio di Accessibilità possa avviare Activity senza i blocchi sull'avvio dal background → spike 1.B.2 (g).
- **Passo collegato:** 1.A.2 (M6), 1.B.2 (g), 1.C.1, 1.D.5

## D-015 — compileSdk 37, targetSdk e minSdk 36 (2026-11-15)
- **Decisione:** `compileSdk = 37` (`release(37)`), `targetSdk = 36`, `minSdk = 36`. Ogni passo di sviluppo si verifica anche con `gradlew lintDebug` senza errori (D-008 aggiornata).
- **Contesto:** il wizard di Android Studio proponeva compileSdk/targetSdk 37. Alessandro aveva scelto di restare a 36/36 come da D-008, ma la build è fallita in `checkDebugAarMetadata`: `androidx.core` 1.19.1, incluso dal template, richiede compileSdk 37 o superiore.
- **Alternative scartate:** compileSdk 36 abbassando le librerie (probabile catena di downgrade, perché anche altre librerie AndroidX dipendono da `core`); targetSdk 37 (all'arrivo di Android 17 sul tablet l'app riceverebbe i cambi di comportamento senza essere stata testata).
- **Motivo:** compileSdk decide solo quali API il compilatore conosce, non il comportamento sul dispositivo; targetSdk 36 resta allineato al tablet (`sdk_full` = 36.0, verificato in 0.E.3). Il rischio di usare API di Android 17 assenti sul tablet è coperto dal controllo lint `NewApi`, che è un errore, purché lint venga eseguito.
- **Passo collegato:** 0.A.3, 0.F.1, 1.D.8, 2.D.8

## D-016 — Impostazione dell'architettura (2026-12-06)
- **Decisione:** un solo modulo Gradle (`app`) e un solo processo; dipendenze costruite a mano in un `AppContainer` creato dall'`Application`, senza librerie di dependency injection; stato audio con un'unica fonte di verità (`AudioRepository` → `StateFlow<AudioState>`) e flusso di dati unidirezionale; servizio di Accessibilità sottile, con la logica in classi Kotlin pure testabili tramite l'interfaccia `AudioPort`. Unica API non pubblica ammessa: il broadcast `android.media.VOLUME_CHANGED_ACTION` per M3, con ripiego (rilettura all'apertura del popup + polling solo a popup visibile). Dettagli in `fase-1-volume/ENGINEERING.md` (1.B.1).
- **Alternative scartate:** progetto multi-modulo (utile a team grandi, qui solo costo di configurazione); Hilt o Koin (codice generato e build più lente per una decina di oggetti); solo polling per i cambi di volume esterni (più semplice ma meno reattivo e attivo anche quando non serve).
- **Motivo:** app piccola, un solo dispositivo, un solo sviluppatore; la logica testabile senza tablet riduce i cicli build → installa → prova.
- **Conseguenza:** lo spike 1.B.2 è esteso con (h) e con aggiunte a (d) ed (e) (approvato il 2026-12-06).
- **Passo collegato:** 1.B.1, 1.B.2, 1.D.1–1.D.3

## D-017 — Tablet su Android 17: minSdk, targetSdk e compileSdk 37 (2026-12-06)
- **Contesto:** durante lo spike 1.B.2 il tablet è risultato aggiornato a **HyperOS 4 / Android 17** (`OS4.0.9.0.XPYEUXM`, build `CP2A.260605.016`, `sdk_full` = 37.0). D-008 prevedeva di rivalutare gli SDK in caso di aggiornamento.
- **Decisione:** `minSdk = 37`, `targetSdk = 37`, `compileSdk = 37`.
- **Alternative scartate:** restare a 36/36 (l'app girerebbe in compatibilità con Android 16 su un sistema 17, e i cambi di comportamento di Android 17 arriverebbero tutti insieme più avanti); targetSdk 37 con minSdk 36 (supporto ad Android 16 che non serve: non c'è più nessun dispositivo con Android 16).
- **Motivo:** l'app esiste solo per il Pad 8 Pro (D-008), che ora è su Android 17. Con targetSdk 37 i cambi di comportamento si incontrano subito, durante lo sviluppo. Con minSdk uguale a compileSdk ogni API che compila esiste sul tablet, quindi il controllo lint `NewApi` di D-015 non è più l'unica protezione; `lintDebug` resta comunque obbligatorio.
- **Conseguenze:** l'app non si installa su dispositivi con Android 16 o precedenti. Il rischio R-7 (Protezione avanzata di Android 17) diventa attuale.
- **Passo collegato:** 0.A.3, 1.B.2, 1.D.1

## D-018 — Sopravvivenza su HyperOS: niente permessi batteria e notifiche, D6 precisata, C3 (2026-12-07)
- **Contesto:** verifica sul tablet (1.B.4): con il servizio collegato il processo ha priorità alta (`oom adj` 100) e una chiusura normale viene ignorata; un **arresto forzato** invece toglie il servizio dall'elenco di quelli attivi, finché l'utente non lo riattiva.
- **Decisione:**
  - nessun `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (il servizio non usa rete, job o allarmi) e nessun `POST_NOTIFICATIONS` in Fase 1 (dopo un arresto forzato nessun codice dell'app può partire);
  - onboarding con 4 voci: Accessibilità e accesso a Non disturbare (rilevati dall'app), batteria "Nessuna restrizione" e Avvio automatico di HyperOS (non rilevabili: istruzione con collegamento e spunta);
  - stato del servizio e diagnostica (collegamenti e scollegamenti) nell'app di configurazione;
  - DoD **D6** precisata: l'app rileva il servizio disattivato **all'apertura** e guida alla riattivazione;
  - nuovo requisito **C3**: riattivazione con un tocco se è stato concesso `WRITE_SECURE_SETTINGS` via adb (solo su tocco, mai in automatico; conserva gli altri servizi attivi).
- **Alternative scartate:** notifica di avviso (non partirebbe nel caso che conta); lavoro periodico di controllo (cancellato anch'esso dall'arresto forzato); riattivazione automatica senza tocco (cambio silenzioso di un'impostazione di sicurezza).
- **Motivo:** chiedere solo ciò che funziona davvero; il limite sull'avviso è di Android, non aggirabile senza root.
- **Passo collegato:** 1.B.3, 1.B.4, 1.D.7, 1.E.4

## D-019 — Popup Compose: finestra aggiunta e rimossa con pre-riscaldamento; D5 riformulata (2026-12-13)
- **Contesto:** misure sul tablet (1.B.5, branch `spike/1.B.2`, commit `1dc0205`) di quattro strategie di comparsa del popup Compose. Tra il tasto e `onKeyEvent` passano sempre **151–155 ms**: un'attesa del sistema (probabilmente quella usata per le combinazioni di tasti, non verificato), uguale per volume su e giù e non riducibile dall'app. Dalla chiamata `show()` al primo disegno: `ADD_REMOVE` 12–17 ms (prima volta 144), `VISIBILITY` 10–22, `CONTENT` 20–33, `REBUILD` 33–39 (prima volta 114).
- **Decisione:**
  - una sola `ComposeView` per il popup, con `OverlayLifecycleOwner` (`LifecycleOwner` + `SavedStateRegistryOwner`) e `ViewCompositionStrategy.DisposeOnLifecycleDestroyed`; la finestra si aggiunge alla comparsa e si rimuove alla chiusura (**`ADD_REMOVE`**);
  - **pre-riscaldamento** in `onServiceConnected` (aggancio invisibile e non toccabile fino al primo disegno), da verificare in 1.D.3; ripiego: finestra sempre agganciata (`VISIBILITY`);
  - **D5 riformulata:** `onKeyEvent` → primo disegno (`service→draw`) ≤ 50 ms, anche alla prima comparsa; il tempo totale tasto → disegno si registra come riferimento (atteso 165–185 ms). R-8 abbassato a Basso.
- **Alternative scartate:** `VISIBILITY` (stessa velocità, ma una finestra nostra resta agganciata per ore anche a popup chiuso); `CONTENT` (più lenta, stessi difetti); `REBUILD` (più lenta, prima comparsa molto lenta); mantenere D5 a 150 ms dal tasto (irraggiungibile: il sistema ne consuma da solo 151); disattivare le combinazioni di tasti di HyperOS (riguarderebbe solo volume giù, toglierebbe lo screenshot con i tasti e non è detto che basti).
- **Motivo:** a popup chiuso nessuna finestra nostra sullo schermo, con la stessa velocità della strategia più rapida; la soglia di D5 deve misurare la parte che dipende dall'app.
- **Passo collegato:** 1.A.4 (D5), 1.B.5, 1.D.3, 1.D.6

## D-020 — Documenti: originale nel repo, conoscenza del Progetto ricopiata ai checkpoint (2026-12-13, corretta il 2026-12-14)
- **Contesto:** a ogni checkpoint Alessandro doveva sostituire a mano i file nella conoscenza del Progetto: nessuna sessione aveva uno strumento per scriverci. Il 2026-12-13 si era deciso di collegare la conoscenza a GitHub e premere **Sincronizza**; il 2026-12-14 si è verificato che **la sincronizzazione automatica da GitHub non esiste** nel Progetto. Nel frattempo il Progetto è passato al nuovo formato (thread con accesso al repo e alla cartella condivisa del Progetto).
- **Decisione:** l'originale dei documenti è `docs/` nel repo, per i documenti e per il codice (modifica la regola di conflitto di D-005). Il repo è collegato al Progetto (Impostazioni del Progetto → risorse): i thread leggono `docs/` **direttamente dal repo**. La conoscenza del Progetto (`/mnt/project-files/knowledge/`: `docs/` senza `riferimenti/`, più `repo/README.md` e `repo/CLAUDE.md`) resta una **copia**: a ogni checkpoint la sessione che fa commit + push la ricopia byte per byte dai file del repo. Se la sessione non può scriverci (Claude Code sul PC), lo dice ad Alessandro e la ricopia il primo thread del Progetto che parte (§5 di WORKFLOW). Le istruzioni del Progetto restano manuali (si ricopiano da `docs/ISTRUZIONI_PROGETTO.md` solo quando cambiano).
- **Alternative scartate:** sincronizzazione da GitHub con il pulsante **Sincronizza** (non esiste); sostituzione manuale da parte di Alessandro (lavoro ripetitivo e rischio di copie disallineate); eliminare la copia in `knowledge/` (è quella che il Progetto mostra senza aprire il repo).
- **Motivo:** un'unica copia da modificare, versionata con Git; la copia nel Progetto la aggiorna Claude, non Alessandro.
- **Passo collegato:** 0.B, checkpoint

## D-021 — CI su GitHub Actions: build, lint e unit test (2026-12-15)
- **Decisione:** un workflow `.github/workflows/ci.yml` esegue `assembleDebug`, `lintDebug` e `testDebugUnitTest` su `ubuntu-latest` con JDK 25 (Temurin, come `gradle-daemon-jvm.properties`) a ogni push su `main`, a ogni PR e a mano (`workflow_dispatch`). Carica i report di lint e test e l'APK di debug come artefatti (14 giorni). La piattaforma compileSdk 37 la scarica AGP se manca sul runner. Nuovo passo **1.D.0**, prima di 1.D.1. `gradlew` è stato reso eseguibile nel repo (era stato committato da Windows senza il permesso).
- **Alternative scartate:** test strumentati su emulatore API 37 (immagine non verificata sui runner, job lento che consuma i minuti del repo privato; il banco vero resta il tablet); nessuna CI (le verifiche restano solo manuali sul PC).
- **Motivo:** la logica è in classi Kotlin pure testabili senza dispositivo (D-016); la CI ripete in automatico la verifica minima di WORKFLOW §4 e controlla anche le PR aperte dai thread del Progetto, che non possono compilare in locale.
- **Passo collegato:** 1.D.0, 1.D.8

## D-022 — Movimento del pannello: valori dal codice di SystemUI di Android 17 (2026-12-15)
- **Contesto:** il passo 1.C.3 richiede tempi e curve. Non esistono video del Pixel di Alessandro e gli screenshot non dicono nulla del movimento.
- **Decisione:** tempi, curve e molle del popup e del pannello completo si riprendono dal codice di SystemUI di Android 17 (mirror LineageOS `lineage-24.2`, ramo Google `26Q4-release`, licenza Apache 2.0), elencati in `fase-1-volume/DESIGN.md` §1.C.3. Si scostano solo le proposte segnate lì (pausa della chiusura automatica col dito giù, durate in S4), da approvare in 1.C.4.
- **Alternative scartate:** misurare da una registrazione dello schermo del Pixel (possibile, ma più lenta e meno precisa del codice; resta utile per il confronto a occhio in 1.C.4); usare solo i token generici di Material 3 (il pannello volume ha valori suoi, es. 150 ms del pannello completo, elastico ai bordi).
- **Motivo:** è la fonte più precisa disponibile e coerente con D-011 (riferimento: Pixel con Android 17). Android 17 ha cambiato la comparsa rispetto ad Android 16 (molla al posto della dissolvenza di 300 ms), quindi conta la versione.
- **Passo collegato:** 1.C.3

## D-023 — Design del pannello del volume approvato (2026-12-24)
- **Decisione:** Alessandro approva in 1.C.4 le specifiche, i mockup e il movimento del pannello (`fase-1-volume/DESIGN.md` §1.C.1–§1.C.3) con tutte le proposte di Claude:
  - pulsanti in fondo al pannello completo **con testo** ("Impostazioni", "Pixel Controls", "Fine"), alti **36 dp** con area di tocco di 48 dp (precisa D-014);
  - carattere **Google Sans Flex** incluso nell'app; **tema chiaro** ricavato per simmetria dei toni; **ombra di livello 2** su popup e foglio;
  - selettore della suoneria con **ordine fisso** (silenzioso sopra, suono sotto); **icona barrata** a volume zero; **icona dello stream nel riempimento** quando il binario vuoto non la contiene;
  - **chiusura automatica in pausa** finché il dito è sul popup, poi 3 s dal rilascio; **waveform con i file Lottie di AOSP** (`lottie-compose`, nota di licenza Apache 2.0); durate **3/5/10 s** in S4.
- **Alternative scartate:** pulsanti a icona o alti 40 dp; carattere di sistema (MiSans); niente ombra; modalità attiva sempre in basso nel selettore; timer che scade col dito fermo (come il Pixel); waveform imitata in Compose.
- **Motivo:** fedeltà al Pixel di Alessandro (D-011) dove c'è un riferimento; proposte di Claude giudicate sui mockup dove non c'è.
- **Passo collegato:** 1.C.4, 1.D.1, 1.D.4–1.D.6

## D-024 — Design dell'app di configurazione approvato (2026-12-24)
- **Decisione:** Alessandro approva in 1.C.4 il design dell'app di configurazione (`fase-1-volume/DESIGN.md` §1.C.3b, `mockup/configurazione.html`) con le 8 proposte: pagina principale unica con la configurazione dentro (nessuna procedura guidata separata); scheda di stato con pulsante Attiva / Riattiva / Prova invece di un interruttore; gruppo Configurazione che si riduce a una riga quando è completo; pulsante **Prova** che mostra il popup; colonna larga al massimo **720 dp**; dialogo di spiegazione prima delle impostazioni di Accessibilità; stringhe di base in **inglese** con traduzione **italiana**; icona adattiva con la pillola del popup, più il livello monocromatico.
- **Alternative scartate:** procedura guidata a schermate al primo avvio; interruttore principale "Usa Pixel Controls"; doppio riquadro in orizzontale come le Impostazioni del Pixel Tablet; stringhe solo in italiano.
- **Motivo:** una sola schermata copre il primo avvio e il servizio disattivato più tardi (D6); l'app non può accendere il servizio da sola senza C3; con due schermate il doppio riquadro non serve.
- **Passo collegato:** 1.C.4, 1.D.7

## D-025 — Google Sans Flex ridotto nell'APK (2026-12-25)
- **Decisione:** il file incluso (`res/font/google_sans_flex.ttf`) contiene solo l'alfabeto latino con la punteggiatura e il solo asse del peso (400–700); gli altri assi sono fissati (`opsz` 18, `wdth` 100, `slnt` 0, `ROND` 0). Pesa **155 KB** invece di 3,8 MB. Creato con `fonttools` dal file di Google Fonts; la licenza OFL è in `assets/licenses/`.
- **Alternative scartate:** file completo (3,8 MB per una manciata di etichette); font scaricabile da Google Play Services (serve la rete, e il popup potrebbe comparire con il carattere sbagliato).
- **Motivo:** l'app è in inglese e italiano e usa solo i pesi 400 e 500. La licenza OFL permette le versioni modificate e il font non dichiara nomi riservati.
- **Passo collegato:** 1.C.4, 1.D.1

## D-026 — 1.D.3 chiuso con prove parziali (2026-12-27)
- **Decisione:** Alessandro chiude 1.D.3 con le prove C4 (un riavvio del servizio su 3), C5 (9 comparse su 10 entro 50 ms) e C6 (tema provato, sfondo no) incomplete. Conferma di non aver visto lampi e che i colori sono giusti. Tempi e cambio di sfondo si ricontrollano sul popup vero (1.D.4).
- **Alternative scartate:** completare subito le prove sul popup provvisorio, che andavano comunque rifatte su quello vero.
- **Motivo:** nessun difetto osservato; l'unica comparsa oltre soglia (58 ms) è la prima dopo l'installazione.
- **Passo collegato:** 1.D.3, 1.D.4. B4 (tasti in chiamata, 1.D.2) resta da fare e non è coperta da questa decisione.

## D-027 — 1.D.4 chiuso con prove rimandate (2026-12-28)
- **Decisione:** Alessandro chiude 1.D.4 e fa unire la PR #9 con le prove D10 (selettore aperto alla chiusura), D12 (cambio di sfondo), D13 (tasti in chiamata, è B4) e i riavvii di D11 non fatti. Si fanno con le prove di 1.D.5 (`fase-1-volume/TEST.md` §E).
- **Alternative scartate:** tenere aperto 1.D.4 fino a prove complete.
- **Motivo:** nessuna di queste prove blocca il pannello completo, e servono comunque il PC e il tablet per 1.D.5.
- **Passo collegato:** 1.D.4, 1.D.5. D13 resta da fare: non è superata.

## D-028 — Riga unica per notifiche e suoneria (2026-12-28)
- **Decisione (di Claude; comportamento verificato con la prova E4 il 2026-12-28):** nel pannello completo la riga "Notifiche" regola il volume delle notifiche e porta la suoneria alla stessa percentuale. Se la suoneria è in silenzioso, alzarla riporta la modalità su **suono**.
- **Alternative scartate:** due righe separate (M6 ne chiede una); slider bloccato in silenzioso, che sembrerebbe rotto senza una spiegazione.
- **Motivo:** in silenzioso Android tiene muti entrambi gli stream, quindi il cursore tornerebbe a zero appena rilasciato.
- **Passo collegato:** 1.D.5

## D-029 — 1.D.5 chiuso con prove rimandate (2026-12-28)
- **Decisione:** Alessandro chiude 1.D.5 e fa unire la PR #10. Restano da fare: chiamata (E11 = D13 = B4), tema chiaro (E1, E7), le tre chiusure del pannello una per una (E2), cuffie (E5), cambio di sfondo (D12), 3 riavvii del servizio (D11).
- **Alternative scartate:** tenere aperto 1.D.5 fino a prove complete.
- **Motivo:** i difetti trovati (B-003, B-004, B-005) sono risolti e le prove mancanti non bloccano le animazioni. La chiamata va provata prima di chiudere la Fase 1.
- **Passo collegato:** 1.D.5, 1.E

## D-030 — Tema chiaro e "Rimuovi animazioni" non si provano (2026-12-29)
- **Decisione:** Alessandro non vuole altre prove né domande sul tema chiaro, né prove con "Rimuovi animazioni". Il codice resta in entrambi i casi; la DoD D8 si verifica solo in tema scuro.
- **Conseguenza:** eventuali difetti in questi due casi restano sconosciuti finché qualcuno non li incontra. Nelle prove si segnano come *escluse*, non come superate.
- **Passo collegato:** 1.D.6, 1.E

## D-031 — I media compaiono nel popup in ogni chiamata (2026-12-29)
- **Decisione:** durante una chiamata il popup mostra sempre la seconda pillola con i media (S1), anche se nessuna app sta riproducendo audio.
- **Alternative scartate:** solo con audio in riproduzione (la pillola apparirebbe e sparirebbe durante la chiamata).
- **Motivo:** è quello che fa Android 17 (`VolumeDialogSlidersInteractor` mostra sempre `STREAM_MUSIC`) e che chiede il caso limite 3, già approvato.
- **Passo collegato:** 1.D.6b

## D-032 — 1.D.6 e 1.D.6b chiusi, con tre prove confermate a vista (2026-12-29)
- **Decisione:** Alessandro dichiara riuscite F2 (tasto premuto durante l'uscita), F8 (rotazione) e F12 (pillola dei media in chiamata) e fa unire la PR #11. Sono confermate a vista: non c'è un log che le provi. Restano da fare: chiusura automatica con la scelta suono/silenzioso aperta (F6), 3 riavvii del servizio (D11), cuffie (E5).
- **Alternative scartate:** ripetere le tre prove con il log, dal PC.
- **Motivo:** sono prove di aspetto, e nessuna blocca l'app di configurazione.
- **Passo collegato:** 1.D.6, 1.D.6b, 1.D.7

## D-033 — Scelte tecniche dell'app di configurazione (2026-12-29)
- **Decisione (di Claude, da verificare sul tablet):**
  1. "Attiva" apre l'**elenco** dei servizi di Accessibilità, non la nostra pagina: quella diretta è riservata alle app di sistema.
  2. Lo stato "attivo nelle impostazioni" si legge da `enabled_accessibility_services`: l'API pubblica elenca solo i servizi già collegati.
  3. La **finestra del popup è alta quanto lo schermo** e il popup si sposta al suo interno; i tocchi fuori dalle pillole passano all'app, come già succedeva nello spazio intorno al popup.
  4. "In alto" è il punto più alto in cui sta anche la scelta suono/silenzioso aperta; il cursore si aggancia al centro.
  5. C3 (riattivazione con un tocco) è incluso: serve il permesso dato da adb e agisce solo dopo un tocco.
- **Alternative scartate:** finestra piccola spostata con `y` (la posizione dipenderebbe dallo spazio di riserva per la scelta della suoneria).
- **Differenza dal design:** la riga "Colori dinamici" mostra il colore attuale del sistema, non un esito automatico: l'app non può sapere da sola se segue lo sfondo. Sul tablet è già verificato (1.D.1).
- **Passo collegato:** 1.D.7

## D-034 — Chiave di debug unica nel repo (2026-12-29)
- **Decisione (di Claude, su richiesta di Alessandro di scaricare l'APK dalla CI):** le build di debug sono firmate con `app/debug.keystore`, salvata nel repo. La CI pubblica `app-debug.apk` a ogni PR.
- **Alternative scartate:** chiave generata a ogni esecuzione della CI (Android rifiuta l'aggiornamento e chiede ogni volta di disinstallare); chiave nei secret di GitHub (il PC principale firmerebbe comunque con un'altra).
- **Conseguenze:** una sola disinstallazione, al primo passaggio. Chi ha accesso al repo può firmare un aggiornamento dell'app: accettabile finché il repo è privato. Questa chiave non deve mai firmare una versione release.
- **Passo collegato:** 1.D.8
