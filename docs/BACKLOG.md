# BACKLOG — bug e miglioramenti

> Priorità: **P1** blocca l'uso · **P2** fastidioso · **P3** miglioramento · **P4** idea per il futuro

| ID | Tipo | Priorità | Descrizione | Fase | Stato |
|---|---|---|---|---|---|
| B-003 | Bug | P2 | Suoneria con Non disturbare **acceso** (prova D6, 2026-12-27). (1) Il popup mostra silenzioso anche se la suoneria di HyperOS è su suono: `getRingerMode()` restituisce il valore "esterno", che Android forza a silenzioso. (2) Il silenzioso scelto dal popup si perde: allo spegnimento di Non disturbare la suoneria torna su suono, mentre quello scelto dal Centro di controllo resta (visto una volta nel registro audio). Proposta da verificare: leggere `Settings.Global.MODE_RINGER` per (1), riapplicare la scelta allo spegnimento di Non disturbare per (2). Corretto così nella PR #9 (`DndRingerMode`), **da riprovare sul tablet** (TEST.md D14 e D15) | 1 | da verificare |
| B-002 | Miglioramento | P2 | Scheda di stato: se il servizio è abilitato ma ancora scollegato dopo ~40 s, al posto di "Avvio del servizio…" spiegare come ricollegarlo (Avvio automatico, poi spegnere e riaccendere in Accessibilità). Proposta da confermare in 1.D.7 | 1 | aperto |
| B-001 | Idea | P4 | Pannello notifiche + lettore multimediale (eventuale Fase 3, decisione al passo 2.A.3) | 2/3 | aperto |
