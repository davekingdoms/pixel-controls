# STATE — stato corrente del progetto

> Aggiornato a ogni checkpoint. Leggere **per primo** a inizio sessione.

## Situazione
- **Fase corrente:** FASE 0 — Setup strumenti e progetto (0.A, 0.B, 0.C chiuse)
- **Prossimo passo (al PC):** `0.D.4` 👤 Claude Code (istruzioni già date il 2026-11-12) e `0.E.3` 👤 abbinamento adb wireless + verifica del livello API con `getprop`
- **Proposta aperta 🤝:** anticipare il brainstorming 1.A (solo documenti) in parallelo alla fine della Fase 0; in attesa di risposta
- **Poi:** 0.F (progetto Android con guida passo-passo)
- **Ultimo aggiornamento:** 2026-11-12

## Bloccanti aperti
_Nessuno._

<!-- formato:
- **[ID passo]** cosa blocca — perché — cosa serve per sbloccare — aperto il AAAA-MM-GG
-->

## Domande aperte per Alessandro
_Nessuna._

## Ambiente (da compilare durante la Fase 0)
| Voce | Valore |
|---|---|
| PC / sistema operativo | Windows x64 (`alleregni-asus`); presenti `AndroidStudioProjects`, `.android`, `.gradle` → Android Studio probabilmente già installato |
| Android Studio | Rabbit 2 \| 2026.2.2 Patch 1 (build AI-262.10968.63.2622.16840690, 2026-11-05), JBR 25.0.4 |
| SDK | `C:\Users\aless\AppData\Local\Android\Sdk` (API 36 e 36.1 disponibili; Build-Tools, Platform-Tools, Command-line Tools installati) |
| Variabili d'ambiente | `ANDROID_HOME` = SDK; `JAVA_HOME` = `C:\Program Files\Android\Android Studio\jbr` (OpenJDK 25.0.4); `platform-tools` nel Path |
| adb | 1.0.41, platform-tools 37.0.0-14910828 |
| Git | 2.56.0.windows.4; `user.name` = davekingdoms; email: passaggio all'indirizzo noreply di GitHub consigliato |
| Clone del repo | `C:\Users\aless\AndroidStudioProjects\pixel-controls` |
| Tablet | Xiaomi Pad 8 Pro (piano), HyperOS 3, Android 16 |
| Build Android | `BP2A.250605.031.A3` |
| Versione HyperOS esatta | `3.0.305.0WPYEUXM.C09` (come riportata da Alessandro, 2026-11-12) |
| Tablet: sviluppo | Opzioni sviluppatore, Debug USB, Debug wireless, Installa tramite USB e Debug USB (impostazioni di sicurezza) attivi; Shizuku installato e avviato via debug wireless (2026-11-12) |
| Progetto Claude | PIXEL CONTROLS |
| URL repo | https://github.com/davekingdoms/pixel-controls (privato, creato il 2026-11-12, branch `main`) |
| Package name | io.github.davekingdoms.pixelcontrols |
| minSdk / targetSdk / compileSdk | 36 / 36 / 36 (D-008) |
| Dove si scrive il codice | Claude Code sul PC, pianificazione nel Progetto (D-009) |

## Note per la prossima sessione
- Contesto già discusso, da non ripetere: l'app copre volume e centro di controllo di HyperOS tramite AccessibilityService + overlay, senza root. I pannelli HyperOS (SystemUI) restano sotto e possono ricomparire se il servizio viene chiuso. I toggle Wi-Fi/Bluetooth/modalità aereo richiedono Shizuku.
- Già installati sul tablet: Lawnchair + icone; app Xiaomi superflue rimosse. Nessuna ROM custom disponibile per *piano*.
- I documenti del Progetto `repo/README.md` e `repo/CLAUDE.md` corrispondono a `README.md` e `CLAUDE.md` nella **radice** del repo: se cambiano, aggiornarli in entrambi i posti al checkpoint.
- Il repo contiene solo documenti: il progetto Android verrà aggiunto al passo 0.F.1 (senza toccare `docs/`, `README.md`, `CLAUDE.md`).
- Lingue e commit: Conventional Commits in inglese con trailer `Refs:`; README e commenti al codice in inglese; docs e conversazione in italiano (D-007).
- Alessandro vuole istruzioni passo-passo anche per la creazione del progetto in Android Studio (0.F.1).

## Log sessioni
| Data | Passi completati | Note |
|---|---|---|
| 2026-11-11 | 0.A.1, 0.A.2, 0.B.1, 0.B.2 | Nome *Pixel Controls* (D-004). Gestione: documenti nel Progetto Claude, codice su GitHub (D-005). Il connettore GitHub non può creare repo: lo crea Alessandro (D-006). Piano riscritto con registro rischi e traguardi; documenti caricati nel Progetto |
| 2026-11-12 | 0.A.3, 0.A.4, 0.B.3, 0.B.4, 0.C.1, 0.C.2, 0.C.3 | Repo creato; primo commit con `docs/`, `README.md` (inglese), `CLAUDE.md`. Conventional Commits in inglese, README e commenti in inglese (D-007); istruzioni del Progetto ricopiate. Solo Pad 8 Pro, minSdk 36 (D-008). Codice con Claude Code sul PC Windows, pianificazione nel Progetto (D-009). PLAN 0.D aggiornato (JAVA_HOME/ANDROID_HOME, Git for Windows, 0.D.4 ora bloccante) |
