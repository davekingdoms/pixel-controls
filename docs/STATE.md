# STATE — stato corrente del progetto

> Aggiornato a ogni checkpoint. Leggere **per primo** a inizio sessione.

## Situazione
- **Fase corrente:** **FASE 0 chiusa il 2026-11-15** (tag `fase-0-ok`, pubblicato su GitHub). **FASE 1:** sottofasi 1.A e **1.B chiuse** (1.B.5 approvato il 2026-12-13, D-019); sottofase **1.C Design** in corso (1.C.1 fatto il 2026-12-14, 1.C.2 il 2026-12-15).
- Alessandro ha di nuovo il PC: tutti i passi sono possibili.
- **Prossimo passo:** `1.C.3` 🤖 movimento del pannello (comparsa, trascinamento del cursore, espansione, auto-chiusura: tempi e curve) in `fase-1-volume/DESIGN.md`. Mockup di 1.C.2 in `fase-1-volume/mockup/index.html` (anche come Artifact, link in DESIGN.md). Da approvare in 1.C.4: pulsanti con testo (D-014), Google Sans Flex, tema chiaro, ombra, più le proposte di 1.C.2 (ordine fisso del selettore suoneria, icona barrata a volume zero, icona dentro il riempimento a volume alto, pulsanti 36 dp).
- **Spike 1.B.2 (esteso in 1.B.5):** codice nel branch `spike/1.B.2` su GitHub (archivio, mai da unire a `main`; ultimo commit `1dc0205`). Sul tablet è ancora installata l'app di spike con il suo servizio attivo (popup Compose, strategia `CONTENT` lasciata dall'ultimo ciclo, chiusura dopo 1,5 s): va bene così, verrà sostituita dalla prima build di 1.D. Se nel frattempo dà fastidio, si disattiva da Impostazioni → Accessibilità.
- **Ultimo aggiornamento:** 2026-12-15 (1.C.2: mockup in `fase-1-volume/mockup/`)

## Bloccanti aperti
_Nessuno._

<!-- formato:
- **[ID passo]** cosa blocca — perché — cosa serve per sbloccare — aperto il AAAA-MM-GG
-->

## Domande aperte per Alessandro
- **Issue su GitHub?** (aperta il 2026-11-13, non bloccante)
  - **A.** Una issue per ogni passo del PLAN + GitHub Project. Sconsigliata: doppia manutenzione, contro D-005.
  - **B. (raccomandata da Claude)** Issue solo per bug e idee, al posto di `BACKLOG.md`, più le Milestone M0/M1/M2; il PLAN resta l'unica checklist. Da attivare all'inizio di 1.E; i commit di correzione usano `Fixes #n` oltre a `Refs:`.
  - **C.** Nulla: tutto resta nei file.
  - Nota tecnica: Claude può creare issue e milestone sul repo collegato (non ancora provato); la board di GitHub Projects va creata da Alessandro.
- ~~Estendere D-010 (anticipare 1.B/1.C senza PC)?~~ Superata il 2026-11-15: il PC è tornato e si segue l'ordine normale del PLAN.

## Ambiente (da compilare durante la Fase 0)
| Voce | Valore |
|---|---|
| PC / sistema operativo | Windows x64 (`alleregni-asus`); presenti `AndroidStudioProjects`, `.android`, `.gradle` → Android Studio probabilmente già installato |
| Android Studio | Rabbit 2 \| 2026.2.2 Patch 1 (build AI-262.10968.63.2622.16840690, 2026-11-05), JBR 25.0.4 |
| SDK | `C:\Users\aless\AppData\Local\Android\Sdk` (API 36 e 36.1 disponibili; Build-Tools, Platform-Tools, Command-line Tools installati) |
| Variabili d'ambiente | `ANDROID_HOME` = SDK; `JAVA_HOME` = `C:\Program Files\Android\Android Studio\jbr` (OpenJDK 25.0.4); `platform-tools` nel Path |
| adb | 1.0.41, platform-tools 37.0.0-14910828 |
| Git | 2.56.0.windows.4; `user.name` = davekingdoms; `user.email` = indirizzo noreply di GitHub (verificato il 2026-11-15) |
| Claude Code | 2.1.325, installazione nativa in `C:\Users\aless\.local\bin\claude.exe` (cartella aggiunta a mano al Path utente); `claude doctor` ok; aggiornamenti automatici attivi |
| Clone del repo | `C:\Users\aless\AndroidStudioProjects\pixel-controls` |
| Tablet | Xiaomi Pad 8 Pro (piano), **HyperOS 4, Android 17** (aggiornamento rilevato il 2026-12-06); **senza motore di vibrazione**; Alessandro possiede la Focus Keyboard (non disponibile il 2026-12-06) |
| Build Android | `CP2A.260605.016`; `ro.build.version.sdk_full` = **37.0**; patch di sicurezza 2026-10-01 (rilevato il 2026-12-06; prima: `BP2A.250605.031.A3`, API 36.0) |
| Versione HyperOS esatta | `ro.mi.os.version.incremental` = `OS4.0.9.0.XPYEUXM` (non beta, rilevato il 2026-12-06); prima `OS3.0.305.0.WPYEUXM` |
| Altri servizi di Accessibilità attivi | `eu.toneiv.ubktouch` (non ha interferito nello spike; primo sospettato se i tasti non arrivano) |
| Tablet: sviluppo | Opzioni sviluppatore, Debug USB, Debug wireless, Installa tramite USB e Debug USB (impostazioni di sicurezza) attivi; Shizuku installato e avviato via debug wireless (2026-11-12); PC abbinato via adb wireless (2026-11-15). Se il tablet non compare in `adb devices`: rileggere IP e porta in Debug wireless e `adb connect IP:PORTA` (non serve un nuovo abbinamento) |
| Progetto Claude | PIXEL CONTROLS |
| URL repo | https://github.com/davekingdoms/pixel-controls (privato, creato il 2026-11-12, branch `main`) |
| Package name | io.github.davekingdoms.pixelcontrols |
| minSdk / targetSdk / compileSdk | **37 / 37 / 37** (D-017, dal 2026-12-06) |
| Progetto Android | Template *Empty Activity* (Compose), Kotlin DSL, version catalog `gradle/libs.versions.toml`, modulo unico `app`, Java 11; `androidx.core` 1.19.1 |
| Dove si scrive il codice | Claude Code sul PC, pianificazione nel Progetto (D-009) |

## Note per la prossima sessione
- Contesto già discusso, da non ripetere: l'app copre volume e centro di controllo di HyperOS tramite AccessibilityService + overlay, senza root. I pannelli HyperOS (SystemUI) restano sotto e possono ricomparire se il servizio viene chiuso. I toggle Wi-Fi/Bluetooth/modalità aereo richiedono Shizuku.
- Già installati sul tablet: Lawnchair + icone; app Xiaomi superflue rimosse. Nessuna ROM custom disponibile per *piano*.
- I documenti del Progetto `repo/README.md` e `repo/CLAUDE.md` corrispondono a `README.md` e `CLAUDE.md` nella **radice** del repo: se cambiano, aggiornarli in entrambi i posti al checkpoint.
- Screenshot di riferimento (Pixel Android 17 e HyperOS) nel repo in `docs/fase-1-volume/riferimenti/`: il Progetto contiene solo la loro descrizione in BRAINSTORM.md (lo strumento di Claude scrive solo testo; Alessandro può caricarli a mano nel Contesto del Progetto).
- Il repo contiene il progetto Android generato dal template (commit `f9cabb8` + `464a466`), più `docs/`, `README.md`, `CLAUDE.md`. `MainActivity` mostra ancora "Hello Android!": diventerà l'app di configurazione (M9).
- **Possibile divergenza Git sul PC:** il 2026-11-15 Alessandro aveva modificato in locale il commit `f9cabb8` mentre Claude pubblicava la correzione `464a466` con lo stesso contenuto. Se `git pull` segnala rami divergenti: `git fetch`, verificare che `git diff origin/main --stat` sia vuoto, poi `git reset --hard origin/main`. Mai `git push --force`.
- **Misure di latenza:** i tasti iniettati con `adb shell input keyevent` **non** passano dal filtro di Accessibilità: per misurare servono i tasti fisici (lo fa Alessandro, Claude legge il logcat). Lo spike ha una modalità a ciclo comandata via broadcast (`io.github.davekingdoms.pixelcontrols.SPIKE_CONFIG`, extra `strategy`, `timeout`, `cycle`).
- **D-020 corretta il 2026-12-14:** la sincronizzazione da GitHub non esiste. Il repo è collegato al Progetto e i thread leggono `docs/` da lì; a ogni checkpoint chi fa commit + push ricopia i file cambiati in `knowledge/` (WORKFLOW §5). **Da fare (Alessandro):** ricopiare `docs/ISTRUZIONI_PROGETTO.md` nelle istruzioni del Progetto (cambiate il 2026-12-14).
- **Da verificare in 1.D.1** (DESIGN.md): che HyperOS 4 generi le palette `system_accent*` dallo sfondo (altrimenti palette statica di fallback) e la densità del tablet (`adb shell wm size`, `adb shell wm density`, da annotare in Ambiente).
- Verifica di ogni commit di codice: `assembleDebug` + `lintDebug` senza errori (WORKFLOW §4, D-015, D-017). Dal 2026-12-15 li ripete la CI su GitHub Actions a ogni PR, con `testDebugUnitTest` (1.D.0, D-021): si unisce solo con la CI verde.
- In Claude Code sul PC Claude legge da solo il logcat del tablet via adb: ad Alessandro servono solo le azioni fisiche e cosa vede a schermo.
- Lingue e commit: Conventional Commits in inglese con trailer `Refs:`; README e commenti al codice in inglese; docs e conversazione in italiano (D-007).
- **Modalità didattica** (WORKFLOW §8): spiegare ogni passo e tecnologia nuovi. Già spiegati il 2026-11-12, da non ripetere: livelli di privilegio Android (app / shell / system / root), Shizuku, adb (client/server/adbd), Debug USB e wireless, blocchi Xiaomi "Installa tramite USB" e "Debug USB (impostazioni di sicurezza)", lettura della stringa di versione HyperOS. Il 2026-11-12 (sessione 1.A): QPR, Material 3 Expressive, Dynamic Color, stream audio di Android, MoSCoW, Definition of Done. Il 2026-11-13: Activity `MAIN`/`LAUNCHER` e icona nel launcher, intent, `FLAG_ACTIVITY_NEW_TASK` e limiti all'avvio di Activity dal background. Il 2026-11-15: Claude Code, PATH, abbinamento vs connessione adb, Gradle wrapper, version catalog, minSdk/compileSdk/targetSdk, controllo AAR metadata, lint `NewApi`, `robocopy`, `git reset --hard`. Il 2026-11-15/12-06 (1.B.1): `StateFlow`, flusso di dati unidirezionale e fonte di verità unica, dependency injection manuale vs Hilt, DataStore, API nascoste (`@hide`/`@UnsupportedAppUsage`). Il 2026-12-06 (1.B.2): spike e branch usa e getta, filtro dei tasti di Accessibilità (`onKeyEvent`, consumare DOWN e UP), ripetizioni del tasto generate dall'`InputDispatcher` dopo il filtro, opzioni di consegna dei broadcast (`MOST_RECENT`, consegna ritardata), finestre `TYPE_ACCESSIBILITY_OVERLAY` senza permesso "mostra sopra altre app". Il 2026-12-13 (1.B.5): proprietari del ViewTree (`LifecycleOwner`, `SavedStateRegistryOwner`, `ViewModelStoreOwner`) e perché un Service non li ha, `ViewCompositionStrategy`, ritardo delle combinazioni di tasti prima del filtro di Accessibilità, misura con `OnDrawListener` (e perché si perde dopo uno stacco della vista), `eventTime` dei `KeyEvent`.

## Log sessioni
| Data | Passi completati | Note |
|---|---|---|
| 2026-11-11 | 0.A.1, 0.A.2, 0.B.1, 0.B.2 | Nome *Pixel Controls* (D-004). Gestione: documenti nel Progetto Claude, codice su GitHub (D-005). Il connettore GitHub non può creare repo: lo crea Alessandro (D-006). Piano riscritto con registro rischi e traguardi; documenti caricati nel Progetto |
| 2026-11-12 | 0.A.3, 0.A.4, 0.B.3, 0.B.4, 0.C.1–0.C.3, 0.D.1–0.D.3, 0.E.1, 0.E.2, 0.E.4, 0.E.5 | Repo creato; primo commit con `docs/`, `README.md` (inglese), `CLAUDE.md`. Conventional Commits in inglese, README e commenti in inglese (D-007); istruzioni del Progetto ricopiate. Solo Pad 8 Pro, minSdk 36 (D-008). Codice con Claude Code sul PC Windows, pianificazione nel Progetto (D-009). PLAN 0.D aggiornato (JAVA_HOME/ANDROID_HOME, Git for Windows, 0.D.4 ora bloccante). Poi: 0.D.1, 0.D.2, 0.D.3 (toolchain verificata, compileSdk 36 e non 36.1), 0.E.1, 0.E.2, 0.E.4, 0.E.5 (tablet pronto, Shizuku attivo). Modalità didattica aggiunta a WORKFLOW. 1.A anticipata (D-010). Sessione chiusa per lunghezza prima di iniziare 1.A |
| 2026-11-12 (sera) | 1.A.1–1.A.4 | Riferimento visivo: Pixel di Alessandro con Android 17, opaco, senza blur (D-011); screenshot Pixel e HyperOS nel repo. MoSCoW approvati (tablet senza vibrazione: niente aptica né modalità vibrazione). Casi limite approvati; sveglia non gestita (D-012). Spike 1.B.2 esteso con punto (e). Definition of Done della Fase 1 approvata. Proposta aperta: anticipare i passi solo-documenti di 1.B/1.C |
| 2026-11-13 | — (integrazioni a 1.A) | Correzioni al PLAN per allinearlo a 1.A: 1.C.1 (Dynamic Color, niente blur), 1.D.4–1.D.7 (niente vibrazione né aptica, stream di M6, impostazioni solo S4). Spike 1.B.2 esteso con (f) uscita audio e (g) avvio impostazioni, non bloccanti. App di configurazione in stile Impostazioni Pixel: M9, passo 1.C.3b (D-013). Pannello completo con due pulsanti, impostazioni di sistema e Pixel Controls (D-014). Decisione A/B/C su D-010 rimandata da Alessandro |
| 2026-11-13 (sera) – 2026-11-15 | 0.D.4, 0.E.3, 0.F.1–0.F.4 | PC tornato; anticipo di 1.B/1.C superato. Claude Code installato (PATH sistemato a mano). adb wireless abbinato; tablet su API 36.0. Progetto Android creato dal template e copiato nel clone. Build fallita con compileSdk 36 (`androidx.core` 1.19.1 richiede 37) → compileSdk 37, targetSdk e minSdk 36, lint obbligatorio (D-015). targetSdk 37 rimasto nel primo commit, corretto in `464a466`. Hello world sul tablet. **Fase 0 chiusa, tag `fase-0-ok`**. Aperta: issue su GitHub (A/B/C) |
| 2026-11-15 – 2026-12-06 | 1.B.1 | Tag `fase-0-ok` trovato già pubblicato da Alessandro. Architettura in ENGINEERING.md: un modulo e un processo, DI manuale, `AudioRepository` con `StateFlow` come fonte di verità unica, servizio sottile, `AudioPort` per i test (D-016). M3 senza API pubblica: `VOLUME_CHANGED_ACTION` con ripiego. Spike 1.B.2 esteso: (d) avviso volume alto con cuffie, (e) ripetizioni del tasto, (h) broadcast volume e min/max degli stream |
| 2026-12-06 – 2026-12-07 (Claude Code sul PC) | 1.B.2, 1.B.3, 1.B.4 | Tablet trovato aggiornato a HyperOS 4 / Android 17 → SDK 37/37/37 (D-017), R-7 ora attuale. Spike nel branch `spike/1.B.2`: (a)–(d), (f), (g), (h) OK; caso 1 e rotazione OK; ripetizioni del tasto tenuto premuto assenti → timer nostro; Focus Keyboard e avviso cuffie rinviati a 1.E.3. Media 0–160 (tasti a passi di 10). Broadcast del volume con ~0,5 s di ritardo. Tasto → disegno 168–198 ms con finestra creata ogni volta → nuovo rischio R-8. 1.B.3: servizio solo con filtro dei tasti, niente lettura dello schermo, `isAccessibilityTool = false`; permessi: Accessibilità e accesso a Non disturbare; niente Internet; niente Direct Boot. 1.B.4: l'arresto forzato disattiva il servizio (verificato via adb), la chiusura normale no; niente permessi batteria e notifiche; D6 precisata, nuovo C3 (D-018) |
| 2026-12-13 (Claude Code sul PC) | 1.B.5 | Spike esteso con popup Compose e 4 strategie, misurate con i tasti fisici (`1dc0205` su `spike/1.B.2`). Scoperta: ~151 ms fissi del sistema tra tasto e `onKeyEvent`, quindi D5 "≤ 150 ms dal tasto" irraggiungibile. Scelta `ADD_REMOVE` con pre-riscaldamento, D5 riformulata (`service→draw` ≤ 50 ms), R-8 abbassato (D-019). Dopo `adb install -r` il servizio si ricollega da solo. Allineati a HyperOS 4 / Android 17 README, CLAUDE.md, ISTRUZIONI_PROGETTO, PLAN e WORKFLOW. **Sottofase 1.B chiusa** |
| 2026-12-14 (thread del Progetto) | — | Verificato che la conoscenza del Progetto non si sincronizza da GitHub. Corretta D-020 e WORKFLOW §5 (ricopia di `knowledge/` a ogni checkpoint da chi fa commit + push); allineati ISTRUZIONI_PROGETTO, PROMPT_RIPRESA, PLAN, CLAUDE.md. 1.C.1 non iniziato |
| 2026-12-14 (thread del Progetto) | 1.C.1 | Specifiche visive in `DESIGN.md`: misure dagli screenshot, scala 1 dp ≈ 2,24 px ricavata dai valori AOSP di SystemUI (contenitore 60 dp, slider 254 × 40 dp, maniglia 52 × 4 dp) e confermata dalle misure. Colori: ruoli M3 + contenitore = primario T20/T95 (`system_accent1_800`/`_50`); fallback statico Tonal Spot da `#9DCFD8`. Proposte per 1.C.4: pulsanti con testo (D-014), Google Sans Flex, tema chiaro, ombra livello 2 |
| 2026-12-15 (thread del Progetto) | 1.C.2 | Mockup HTML in scala (1 px = 1 dp, palette di fallback, schermo assunto 1280 × 854 dp) in `fase-1-volume/mockup/index.html`, pubblicato anche come Artifact privato. Nuove proposte per 1.C.4: ordine fisso del selettore suoneria, icona barrata a zero, icona dentro il riempimento a volume alto, pulsanti 36 dp. Osservato: contrasto binario/contenitore molto basso in tema chiaro |
| 2026-12-15 (thread del Progetto) | 1.D.0 | CI su GitHub Actions (`.github/workflows/ci.yml`, D-021): `assembleDebug`, `lintDebug`, `testDebugUnitTest` su JDK 25 a ogni push su `main` e a ogni PR; prima esecuzione verde (PR #2). `gradlew` reso eseguibile nel repo |
