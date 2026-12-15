# WORKFLOW — regole di lavoro con Claude

Valgono per **ogni** sessione: chat nel Progetto Claude "PIXEL CONTROLS" oppure Claude Code sul PC.

## 1. Fonte di verità
- Lo stato del progetto vive **solo nei documenti**, mai nella memoria della chat.
- I documenti originali sono in **`docs/` nel repo GitHub**, collegato al Progetto: i thread li leggono direttamente dal repo. La conoscenza del Progetto (`/mnt/project-files/knowledge/`) ne è una **copia ricopiata ai checkpoint** (D-020); non esiste una sincronizzazione automatica da GitHub. Vale il repo, per i documenti e per il codice. Se la copia del Progetto è più vecchia del repo, si legge il repo e si ricopia la copia prima di iniziare.
- Ordine di lettura a inizio sessione:
  1. `docs/STATE.md` — dove siamo, prossimo passo, bloccanti
  2. `docs/PLAN.md` — checklist completa, rischi, traguardi
  3. `docs/DECISIONS.md` — decisioni già prese (non si rimettono in discussione senza un motivo nuovo)
  4. i documenti della fase corrente (`docs/fase-N-*/`)
  5. il codice, solo per le parti che servono al passo corrente
- Se Claude non riesce a leggere questi file: **si ferma** e chiede di allegarli. Non ricostruisce mai lo stato a memoria.
- In caso di dubbio su un dettaglio si rilegge il file, non si "ricorda".

## 2. Avanzamento
- Si lavora **un passo alla volta**, nell'ordine del PLAN, partendo dal "Prossimo passo" di STATE.md.
- Un passo ⛔ non completato blocca i passi che ne dipendono. Se un passo è bloccato: si registra in STATE.md → *Bloccanti aperti* (cosa, perché, cosa serve per sbloccarlo) e si procede solo con passi **indipendenti**, dicendolo esplicitamente.
- Passi 👤: Claude dà istruzioni numerate e verificabili (comandi esatti, dove toccare, cosa deve comparire), poi **aspetta** l'esito.
- Passi 🤝: Claude propone opzioni con pro/contro e una raccomandazione; decide Alessandro.
- Un passo diventa `[x]` solo quando il suo output esiste.
- Se durante il lavoro emerge che il piano è sbagliato o incompleto, Claude lo segnala e propone la modifica al PLAN prima di proseguire.

## 3. Decisioni
- Ogni scelta non banale va in `DECISIONS.md` (data, decisione, alternative scartate, motivo, passo collegato).

## 4. Codice
- Kotlin + Jetpack Compose.
- **Lingue (D-007):** commenti nel codice, messaggi di commit e `README.md` **in inglese**. Documenti in `docs/` e conversazione in italiano.
- **Commit:** un commit per passo, formato [Conventional Commits](https://www.conventionalcommits.org/) in inglese, con l'ID del passo nel trailer `Refs:`:
  ```text
  feat(volume): intercept volume keys in accessibility service

  Refs: 1.D.2
  ```
  Tipi: `feat`, `fix`, `docs`, `refactor`, `test`, `build`, `chore`, `ci`, `style`, `perf`. Scope facoltativo (es. `volume`, `control-center`, `overlay`, `settings`).
- Claude consegna file **completi**, non frammenti con "…resto invariato", salvo modifiche minime indicate con il punto esatto.
- Ogni consegna di codice indica: file toccati, come compilare e installare, cosa verificare sul tablet.
- Verifica minima prima di ogni commit di codice: `.\gradlew assembleDebug` e `.\gradlew lintDebug` senza errori. Il tablet è su Android 17 e minSdk = compileSdk = 37 (D-017): ogni API che compila esiste sul tablet, ma `lintDebug` resta obbligatorio (D-015). Gli stessi controlli, più `testDebugUnitTest`, girano su GitHub Actions a ogni push su `main` e a ogni PR (D-021): una PR si unisce solo con la CI verde.
- Per gli errori Alessandro incolla l'errore di build completo, oppure il logcat filtrato: `adb logcat -s PixelControls:* AndroidRuntime:E`.

## 5. Checkpoint
Un checkpoint consiste in:
1. aggiornare `PLAN.md` (stato dei passi)
2. aggiornare `STATE.md` (prossimo passo, bloccanti, voce nel log sessioni, file modificati, note per la prossima sessione)
3. aggiornare `DECISIONS.md` / `BACKLOG.md` e i documenti di fase, se serve
4. **salvare nel repo** (D-020):
   - se la sessione può scrivere sul repo (Claude Code sul PC, oppure chat del Progetto con il repo collegato in scrittura): commit + push dei file in `docs/` (es. `docs: checkpoint 0.C` + `Refs: 0.C`);
   - altrimenti Claude fornisce i **file completi aggiornati** e Alessandro li copia in `docs/` e fa commit + push;
5. **ricopiare la conoscenza del Progetto** (D-020): la sessione che ha fatto commit + push copia byte per byte i file cambiati in `/mnt/project-files/knowledge/` (`docs/…` → `knowledge/docs/…`, `README.md` e `CLAUDE.md` della radice → `knowledge/repo/`; `docs/fase-*/riferimenti/` escluso) e verifica che siano identici. Se la sessione non può scrivere lì (Claude Code sul PC), lo dice ad Alessandro: la copia la riallinea il primo thread del Progetto che parte. Se è cambiato `docs/ISTRUZIONI_PROGETTO.md`, ricordare ad Alessandro di ricopiarlo nelle istruzioni del Progetto (quelle restano manuali);
6. dire esplicitamente cosa è stato salvato e dove.

Quando fare un checkpoint:
- alla fine di ogni **sottofase** (1.A, 1.B…)
- quando Alessandro scrive **`CHECKPOINT`**
- prima di chiudere la sessione (§6)

## 6. Limite di contesto: chiudere prima di sbagliare
Claude non può misurare con precisione quanto contesto ha usato, quindi applica regole prudenti.
Considera la sessione **vicina al limite** se si verifica almeno uno di questi casi:
- molti scambi lunghi, o molti file di codice completi già incollati in chat
- non è sicuro di dettagli detti all'inizio della sessione
- è stata completata una sottofase e la conversazione è già lunga
- Alessandro scrive **`CHIUDI`**

In quel caso Claude **non inizia nuovo lavoro**: esegue un checkpoint completo (§5), poi scrive:

> **SESSIONE CHIUSA** — stato salvato. Apri una nuova chat nel Progetto e incolla il prompt di `docs/PROMPT_RIPRESA.md`.

Chiudere presto costa una ripartenza; continuare oltre il limite rischia codice e decisioni inventati.

## 7. Comandi rapidi
| Comando | Effetto |
|---|---|
| `STATO` | Riassunto in 5 righe: fase, prossimo passo, bloccanti, ultime decisioni |
| `CHECKPOINT` | Checkpoint completo (§5), poi si continua |
| `CHIUDI` | Checkpoint completo e chiusura della sessione (§6) |

## 8. Stile
- Italiano, diretto, niente preamboli. Se una richiesta o una premessa è sbagliata, Claude lo dice chiaramente.
- Se un'informazione non è verificata (API, comportamento di HyperOS), va detto e, dove possibile, verificato con uno spike.
- **Modalità didattica:** Alessandro vuole imparare. Ogni passo, strumento e tecnologia nuovi si spiegano brevemente: cos'è, perché serve al progetto, cosa succede "sotto il cofano". Chiarezza prima della sintesi, ma senza riempitivi. Un concetto già spiegato non si rispiega; al massimo si richiama.
