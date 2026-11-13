# STATE — stato corrente del progetto

> Aggiornato a ogni checkpoint. Leggere **per primo** a inizio sessione.

## Situazione
- **Fase corrente:** FASE 0 — Setup (0.A, 0.B, 0.C chiuse; 0.D e 0.E quasi complete) **+ FASE 1: sottofase 1.A chiusa il 2026-11-12, integrata il 2026-11-13** (M9, D-013, D-014). Dalla 1.B in poi serve `fase-0-ok`, salvo estensione di D-010 (vedi *Domande aperte*).
- **Alessandro al momento NON ha il PC:** si lavora solo su passi senza PC finché non dice di averlo di nuovo.
- **Prossimo passo (senza PC):** 🤝 Alessandro sceglie A, B o C in *Domande aperte* (l'ha rimandato il 2026-11-13). Con A → `1.B.1`; con B → `1.C.1` (design per primo); con C → nessun passo possibile fino al ritorno del PC.
- **Quando torna il PC:** `0.D.4` 👤 Claude Code (istruzioni nel PLAN e già date il 2026-11-12: `irm https://claude.ai/install.ps1 | iex`, poi `claude` nel clone) → `0.E.3` 👤 abbinamento adb wireless + verifica livello API con `getprop` → `0.F` (progetto Android con guida passo-passo in Android Studio)
- **Ultimo aggiornamento:** 2026-11-13

## Bloccanti aperti
_Nessuno._

<!-- formato:
- **[ID passo]** cosa blocca — perché — cosa serve per sbloccare — aperto il AAAA-MM-GG
-->

## Domande aperte per Alessandro
- **Estendere D-010?** Anticipare senza PC i passi di sola documentazione di 1.B (ENGINEERING.md) e 1.C (DESIGN.md e mockup). Fermi in ogni caso: `1.B.2` ⛔ (spike) e lo sviluppo. `1.C.4` (approvazione) si può fare sul tablet. Rischio: se lo spike fallisce su (b) o (c), parte di ENGINEERING va riscritta (e la Fase 1 stessa va ripensata).
  - **A.** Anticipare `1.B.1`, `1.B.3`–`1.B.5`, `1.C.1`–`1.C.3b`, nell'ordine del PLAN.
  - **B. (raccomandata da Claude)** Come A ma in ordine di rischio: prima `1.C.1`–`1.C.3b` (il design non dipende dallo spike), poi `1.B.1`, `1.B.5`, `1.B.4`, infine `1.B.3` marcato "provvisorio" (dipende dallo spike (a)). Ogni documento anticipato porta la nota "provvisorio fino all'esito dello spike 1.B.2".
  - **C.** Respingere: fermi fino al ritorno del PC.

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
| Tablet | Xiaomi Pad 8 Pro (piano), HyperOS 3, Android 16; **senza motore di vibrazione**; Alessandro possiede la Focus Keyboard |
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
- Screenshot di riferimento (Pixel Android 17 e HyperOS) nel repo in `docs/fase-1-volume/riferimenti/`: il Progetto contiene solo la loro descrizione in BRAINSTORM.md (lo strumento di Claude scrive solo testo; Alessandro può caricarli a mano nel Contesto del Progetto).
- Il repo contiene solo documenti: il progetto Android verrà aggiunto al passo 0.F.1 (senza toccare `docs/`, `README.md`, `CLAUDE.md`).
- Lingue e commit: Conventional Commits in inglese con trailer `Refs:`; README e commenti al codice in inglese; docs e conversazione in italiano (D-007).
- Alessandro vuole istruzioni passo-passo anche per la creazione del progetto in Android Studio (0.F.1).
- **Modalità didattica** (WORKFLOW §8): spiegare ogni passo e tecnologia nuovi. Già spiegati il 2026-11-12, da non ripetere: livelli di privilegio Android (app / shell / system / root), Shizuku, adb (client/server/adbd), Debug USB e wireless, blocchi Xiaomi "Installa tramite USB" e "Debug USB (impostazioni di sicurezza)", lettura della stringa di versione HyperOS. Il 2026-11-12 (sessione 1.A): QPR, Material 3 Expressive, Dynamic Color, stream audio di Android, MoSCoW, Definition of Done. Il 2026-11-13: Activity `MAIN`/`LAUNCHER` e icona nel launcher, intent, `FLAG_ACTIVITY_NEW_TASK` e limiti all'avvio di Activity dal background.
- Email Git: consigliato passare all'indirizzo noreply di GitHub (istruzioni date il 2026-11-12); non ancora confermato.

## Log sessioni
| Data | Passi completati | Note |
|---|---|---|
| 2026-11-11 | 0.A.1, 0.A.2, 0.B.1, 0.B.2 | Nome *Pixel Controls* (D-004). Gestione: documenti nel Progetto Claude, codice su GitHub (D-005). Il connettore GitHub non può creare repo: lo crea Alessandro (D-006). Piano riscritto con registro rischi e traguardi; documenti caricati nel Progetto |
| 2026-11-12 | 0.A.3, 0.A.4, 0.B.3, 0.B.4, 0.C.1–0.C.3, 0.D.1–0.D.3, 0.E.1, 0.E.2, 0.E.4, 0.E.5 | Repo creato; primo commit con `docs/`, `README.md` (inglese), `CLAUDE.md`. Conventional Commits in inglese, README e commenti in inglese (D-007); istruzioni del Progetto ricopiate. Solo Pad 8 Pro, minSdk 36 (D-008). Codice con Claude Code sul PC Windows, pianificazione nel Progetto (D-009). PLAN 0.D aggiornato (JAVA_HOME/ANDROID_HOME, Git for Windows, 0.D.4 ora bloccante). Poi: 0.D.1, 0.D.2, 0.D.3 (toolchain verificata, compileSdk 36 e non 36.1), 0.E.1, 0.E.2, 0.E.4, 0.E.5 (tablet pronto, Shizuku attivo). Modalità didattica aggiunta a WORKFLOW. 1.A anticipata (D-010). Sessione chiusa per lunghezza prima di iniziare 1.A |
| 2026-11-12 (sera) | 1.A.1–1.A.4 | Riferimento visivo: Pixel di Alessandro con Android 17, opaco, senza blur (D-011); screenshot Pixel e HyperOS nel repo. MoSCoW approvati (tablet senza vibrazione: niente aptica né modalità vibrazione). Casi limite approvati; sveglia non gestita (D-012). Spike 1.B.2 esteso con punto (e). Definition of Done della Fase 1 approvata. Proposta aperta: anticipare i passi solo-documenti di 1.B/1.C |
| 2026-11-13 | — (integrazioni a 1.A) | Correzioni al PLAN per allinearlo a 1.A: 1.C.1 (Dynamic Color, niente blur), 1.D.4–1.D.7 (niente vibrazione né aptica, stream di M6, impostazioni solo S4). Spike 1.B.2 esteso con (f) uscita audio e (g) avvio impostazioni, non bloccanti. App di configurazione in stile Impostazioni Pixel: M9, passo 1.C.3b (D-013). Pannello completo con due pulsanti, impostazioni di sistema e Pixel Controls (D-014). Decisione A/B/C su D-010 rimandata da Alessandro |
