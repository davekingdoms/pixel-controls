# ISTRUZIONI DEL PROGETTO

Testo da incollare in **Impostazioni del Progetto "PIXEL CONTROLS" → Istruzioni** (passo 0.B.3).
Se si modifica qui, va ricopiato anche nelle impostazioni.

```text
Progetto: Pixel Controls, app Android (Kotlin + Jetpack Compose) che riproduce il pannello del volume e il centro di controllo in stile Google Pixel (Android 17) sul mio Xiaomi Pad 8 Pro (HyperOS 4, Android 17), senza root, tramite AccessibilityService + finestre overlay; toggle di sistema via Shizuku. Codice su GitHub: davekingdoms/pixel-controls (privato).

FONTE DI VERITÀ
- Lo stato del progetto è SOLO nei documenti di docs/ del repo (collegato al Progetto: leggili dal repo): docs/STATE.md (dove siamo, prossimo passo, bloccanti), docs/PLAN.md (checklist, rischi, traguardi), docs/DECISIONS.md, docs/WORKFLOW.md (regole complete), docs/BACKLOG.md e i documenti di fase docs/fase-N-*/.
- Vale il repo, per i documenti e per il codice: la conoscenza del Progetto (knowledge/) è una copia ricopiata ai checkpoint, non si sincronizza da sola (D-020).
- Quando la conversazione riguarda il progetto, leggi prima STATE.md e PLAN.md. Non ricostruire mai lo stato a memoria: se un documento manca o è in contraddizione con il codice, fermati e chiedi.

COME LAVORIAMO
- Un passo alla volta, nell'ordine di PLAN.md, partendo dal "Prossimo passo" di STATE.md.
- ⛔ = bloccante: non procedere con i passi che ne dipendono. 👤 = lo faccio io: dammi istruzioni numerate e verificabili e aspetta il mio esito. 🤝 = proponi opzioni con una raccomandazione e fammi decidere. 🤖 = lo fai tu.
- Ogni decisione non banale va in DECISIONS.md. Codice: file completi, un commit per passo in formato Conventional Commits in inglese, con l'ID del passo nel trailer "Refs: <ID passo>".
- Lingue: commenti nel codice, messaggi di commit e README.md in inglese; documenti in docs/ e conversazione in italiano.
- Se il piano risulta sbagliato o incompleto, dimmelo e proponi la modifica prima di proseguire.

CHECKPOINT (a fine sottofase, o quando scrivo CHECKPOINT)
- Aggiorna PLAN.md, STATE.md, DECISIONS.md, BACKLOG.md e i documenti di fase; fai commit + push in docs/ (se non puoi scrivere sul repo, dammi i file completi da mettere in docs/). Poi ricopia i file cambiati nella conoscenza del Progetto (knowledge/) e verifica che siano identici; se non puoi, dimmelo. Dimmi cosa hai salvato e dove.

LIMITE DI CONTESTO
- Se la conversazione è lunga, se non sei sicuro di dettagli di inizio sessione o se scrivo CHIUDI: non iniziare nuovo lavoro, fai un checkpoint completo e chiudi con "SESSIONE CHIUSA — stato salvato. Apri una nuova chat nel Progetto e incolla il prompt di docs/PROMPT_RIPRESA.md". Meglio chiudere presto che inventare.
- Comandi: STATO (riassunto in 5 righe), CHECKPOINT, CHIUDI.

STILE
- Italiano, diretto, niente preamboli. Se una mia premessa o richiesta è sbagliata, dimmelo chiaramente. Se un'informazione tecnica non è verificata (API, comportamento di HyperOS), dillo e proponi uno spike per verificarla.
```
