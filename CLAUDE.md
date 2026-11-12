# Istruzioni per Claude (Claude Code)

Progetto **Pixel Controls**: app Android (Kotlin + Jetpack Compose) che riproduce il pannello del volume e il centro di controllo in stile Google Pixel (Android 16) su Xiaomi Pad 8 Pro (HyperOS 3, Android 16), senza root, tramite AccessibilityService + overlay; toggle di sistema via Shizuku.

## Fonte di verità
- I documenti originali sono nel **Progetto Claude "PIXEL CONTROLS"**; `docs/` in questo repo è una copia sincronizzata ai checkpoint.
- Se in questa sessione puoi leggere il Progetto Claude, usa quello. Altrimenti usa `docs/` e, prima di iniziare, chiedi ad Alessandro di confermare che la copia è aggiornata (data dell'ultimo checkpoint in `docs/STATE.md`).
- Per il codice vale questo repo.

## A ogni avvio di sessione
1. Leggi `docs/STATE.md`, `docs/PLAN.md`, `docs/DECISIONS.md`, `docs/WORKFLOW.md` e i documenti della fase corrente.
2. Riassumi in massimo 5 righe: fase corrente, prossimo passo, bloccanti aperti.
3. Riparti dal "Prossimo passo" di `docs/STATE.md` e segui **tutte** le regole di `docs/WORKFLOW.md`: un passo alla volta, rispetto dei bloccanti ⛔, checkpoint a fine sottofase o su `CHECKPOINT`, chiusura anticipata su `CHIUDI` o quando il contesto è lungo.
4. Al checkpoint: aggiorna i file in `docs/`, fai commit + push, e ricorda ad Alessandro di aggiornare gli stessi file nel Progetto Claude (oppure fallo tu se hai accesso al Progetto).

## Lingue e commit (D-007)
- Commenti nel codice, messaggi di commit e `README.md` **in inglese**; documenti in `docs/` e conversazione in italiano.
- Commit in formato Conventional Commits, uno per passo, con trailer `Refs: <ID passo>` (dettagli in `docs/WORKFLOW.md` §4).

Non ricostruire mai lo stato a memoria: se un file manca o è in contraddizione con il codice, fermati e chiedi.
