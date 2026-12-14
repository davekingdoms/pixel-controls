# PROMPT DI RIPRESA

Da incollare come primo messaggio di ogni **nuova chat dentro il Progetto "PIXEL CONTROLS"**.
Le regole complete sono nelle istruzioni del Progetto e in `docs/WORKFLOW.md`; il prompt serve a far partire subito la ripresa.
(In Claude Code sul PC non serve: le regole arrivano da `CLAUDE.md`. Basta scrivere "riprendi".)

```text
Riprendiamo Pixel Controls.

1. Leggi dal repo (o, se non è collegato, dalla conoscenza del Progetto), in quest'ordine: docs/STATE.md, docs/PLAN.md, docs/DECISIONS.md, docs/WORKFLOW.md e i documenti della fase corrente (docs/fase-N-*/). Se non li trovi o non riesci a leggerli, FERMATI e chiedimeli: non ricostruire lo stato a memoria.
2. Se ti serve il codice, collega il repo GitHub davekingdoms/pixel-controls (con scrittura, se dovrai fare commit).
3. Dammi in massimo 5 righe: fase corrente, prossimo passo, bloccanti aperti.
4. Riparti dal "Prossimo passo" di STATE.md e procedi un passo alla volta secondo WORKFLOW.md: rispetta i bloccanti ⛔, per i passi 👤 dammi istruzioni precise e aspetta il mio esito, per i 🤝 proponi e fammi decidere.
5. Checkpoint a fine di ogni sottofase e quando scrivo CHECKPOINT (aggiorna PLAN, STATE, DECISIONS, BACKLOG; commit + push in docs/ se il repo è collegato in scrittura, altrimenti dammi i file completi; poi ricopia i file cambiati nella conoscenza del Progetto, knowledge/, o dimmi se non puoi).
6. Limite di contesto: se la conversazione è lunga, se non sei sicuro di dettagli di inizio sessione o se scrivo CHIUDI, non iniziare nuovo lavoro: checkpoint completo e poi "SESSIONE CHIUSA — stato salvato. Apri una nuova chat nel Progetto e incolla il prompt di docs/PROMPT_RIPRESA.md".
```
