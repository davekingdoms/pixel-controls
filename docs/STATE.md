# STATE — stato corrente del progetto

> Aggiornato a ogni checkpoint. Leggere **per primo** a inizio sessione.

## Situazione
- **Fase corrente:** FASE 0 — Setup strumenti e progetto
- **Prossimi passi:**
  1. `0.B.3` 👤 — **ricopiare** in Impostazioni del Progetto → Istruzioni il testo aggiornato di `docs/ISTRUZIONI_PROGETTO.md` (cambiata la regola dei commit, D-007)
  2. `0.B.4` 👤 — conferma di Alessandro che il riassunto di ripresa del 2026-11-12 era corretto (poi 0.B è chiusa)
  3. `0.A.3` 🤝 — minSdk (proposta: 34)
  4. `0.A.4` ⛔ 🤝 — dove si scrive il codice (va deciso prima di 1.D; condiziona 0.D.4)
- **Poi:** 0.D → 0.E (indipendenti tra loro, entrambi 👤) → 0.F
- **Ultimo aggiornamento:** 2026-11-12

## Bloccanti aperti
_Nessuno._

<!-- formato:
- **[ID passo]** cosa blocca — perché — cosa serve per sbloccare — aperto il AAAA-MM-GG
-->

## Domande aperte per Alessandro
- minSdk (0.A.3): va bene 34?
- Dove si scrive il codice (0.A.4): chat nel Progetto, Claude Code sul PC o misto?

## Ambiente (da compilare durante la Fase 0)
| Voce | Valore |
|---|---|
| PC / sistema operativo | |
| Android Studio | |
| adb | |
| Tablet | Xiaomi Pad 8 Pro (piano), HyperOS 3, Android 16 |
| Versione HyperOS esatta | |
| Progetto Claude | PIXEL CONTROLS |
| URL repo | https://github.com/davekingdoms/pixel-controls (privato, creato il 2026-11-12, branch `main`) |
| Package name | io.github.davekingdoms.pixelcontrols |
| minSdk / targetSdk | ? / 36 |

## Note per la prossima sessione
- Contesto già discusso, da non ripetere: l'app copre volume e centro di controllo di HyperOS tramite AccessibilityService + overlay, senza root. I pannelli HyperOS (SystemUI) restano sotto e possono ricomparire se il servizio viene chiuso. I toggle Wi-Fi/Bluetooth/modalità aereo richiedono Shizuku.
- Già installati sul tablet: Lawnchair + icone; app Xiaomi superflue rimosse. Nessuna ROM custom disponibile per *piano*.
- I documenti del Progetto `repo/README.md` e `repo/CLAUDE.md` corrispondono a `README.md` e `CLAUDE.md` nella **radice** del repo: se cambiano, aggiornarli in entrambi i posti al checkpoint.
- Il repo contiene solo documenti: il progetto Android verrà aggiunto al passo 0.F.1 (senza toccare `docs/`, `README.md`, `CLAUDE.md`).

## Log sessioni
| Data | Passi completati | Note |
|---|---|---|
| 2026-11-11 | 0.A.1, 0.A.2, 0.B.1, 0.B.2 | Nome *Pixel Controls* (D-004). Gestione: documenti nel Progetto Claude, codice su GitHub (D-005). Il connettore GitHub non può creare repo: lo crea Alessandro (D-006). Piano riscritto con registro rischi e traguardi; documenti caricati nel Progetto |
| 2026-11-12 | 0.C.1, 0.C.2, 0.C.3 | Istruzioni del Progetto verificate (coincidevano con ISTRUZIONI_PROGETTO.md). Repo creato da Alessandro; primo commit con `docs/`, `README.md`, `CLAUDE.md`. Nuova regola: Conventional Commits in inglese, README e commenti al codice in inglese (D-007); README riscritto in inglese, istruzioni del Progetto da ricopiare. 0.B.4 in attesa di conferma esplicita |
