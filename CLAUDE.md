# Istruzioni per Claude (Claude Code)

Progetto **Pixel Controls**: app Android (Kotlin + Jetpack Compose) che riproduce il pannello del volume e il centro di controllo in stile Google Pixel (Android 17) su Xiaomi Pad 8 Pro (HyperOS 4, Android 17), senza root, tramite AccessibilityService + overlay; toggle di sistema via Shizuku.

## Fonte di verità
- I documenti originali sono in `docs/` in questo repo; la conoscenza del **Progetto Claude "PIXEL CONTROLS"** ne è una copia (`knowledge/`), ricopiata a ogni checkpoint: non si sincronizza da sola (D-020). Vale il repo, per i documenti e per il codice.
- Prima di iniziare, `git pull`: i documenti possono essere stati cambiati da una chat del Progetto.

## A ogni avvio di sessione
1. Leggi `docs/STATE.md`, `docs/PLAN.md`, `docs/DECISIONS.md`, `docs/WORKFLOW.md` e i documenti della fase corrente.
2. Riassumi in massimo 5 righe: fase corrente, prossimo passo, bloccanti aperti.
3. Riparti dal "Prossimo passo" di `docs/STATE.md` e segui **tutte** le regole di `docs/WORKFLOW.md`: un passo alla volta, rispetto dei bloccanti ⛔, checkpoint a fine sottofase o su `CHECKPOINT`, chiusura anticipata su `CHIUDI` o quando il contesto è lungo.
4. Al checkpoint: aggiorna i file in `docs/` e fai commit + push. Da Claude Code sul PC non puoi scrivere nella conoscenza del Progetto: dillo ad Alessandro, la ricopierà il primo thread del Progetto (WORKFLOW §5). Se è cambiato `docs/ISTRUZIONI_PROGETTO.md`, ricordagli di ricopiarlo nelle istruzioni del Progetto.

## Lingue e commit (D-007)
- Commenti nel codice, messaggi di commit e `README.md` **in inglese**; documenti in `docs/` e conversazione in italiano.
- Commit in formato Conventional Commits, uno per passo, con trailer `Refs: <ID passo>` (dettagli in `docs/WORKFLOW.md` §4).

Non ricostruire mai lo stato a memoria: se un file manca o è in contraddizione con il codice, fermati e chiedi.
