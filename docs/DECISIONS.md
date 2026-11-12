# DECISIONS — registro delle decisioni

> Una voce per decisione. Le decisioni registrate qui non si rimettono in discussione senza un motivo nuovo.

<!-- formato:
## D-NNN — Titolo (AAAA-MM-GG)
- **Decisione:**
- **Alternative scartate:**
- **Motivo:**
- **Passo collegato:**
-->

## D-001 — Approccio senza root, a overlay (2026-11-11)
- **Decisione:** l'app non sostituisce SystemUI: intercetta tasti e gesti con un AccessibilityService e disegna i propri pannelli in finestre overlay.
- **Alternative scartate:** root + LSPosed (bootloader Xiaomi difficile da sbloccare, rischio di instabilità di SystemUI); ROM custom/GSI (nessuna ROM per *piano*; con una GSI problemi hardware probabili).
- **Motivo:** è l'unica strada praticabile senza modificare il sistema.
- **Conseguenza:** i pannelli di HyperOS restano nel sistema e possono ricomparire se il servizio viene chiuso.
- **Passo collegato:** —

## D-002 — Toolchain (2026-11-11)
- **Decisione:** Android Studio come IDE di build; Kotlin + Jetpack Compose; Gradle Kotlin DSL; installazione sul tablet via adb wireless. VS Code solo come editor opzionale.
- **Alternative scartate:** VS Code come IDE principale (manca il supporto completo a SDK, sincronizzazione Gradle e anteprime Compose).
- **Motivo:** è la toolchain ufficiale e la meglio documentata.
- **Passo collegato:** 0.D

## D-003 — Un solo servizio di Accessibilità per tutte le fasi (2026-11-11)
- **Decisione:** volume e centro di controllo condividono lo stesso AccessibilityService.
- **Motivo:** meno permessi da concedere, un solo processo da proteggere dalla chiusura di HyperOS.
- **Passo collegato:** 1.B.1, 2.B.5

## D-004 — Nome, package e repository (2026-11-11)
- **Decisione:** nome *Pixel Controls*; package `io.github.davekingdoms.pixelcontrols`; repo GitHub privato `davekingdoms/pixel-controls`; nessuna licenza finché il repo è privato.
- **Alternative scartate:** *Pure* (non contiene "Pixel"); *Pixel Style* (troppo generico, sembra un'app di temi).
- **Motivo:** descrive con precisione cosa fa l'app (volume + centro di controllo).
- **Nota:** "Pixel" è un marchio Google. Nessun problema per uso personale con installazione via adb; in caso di pubblicazione sul Play Store il nome andrebbe cambiato.
- **Passo collegato:** 0.A.1

## D-005 — Gestione del progetto: Progetto Claude + GitHub (2026-11-11)
- **Decisione:** i documenti di progetto vivono nella conoscenza del Progetto Claude "PIXEL CONTROLS" (originale) e sono copiati in `docs/` nel repo a ogni checkpoint. Il codice vive nel repo GitHub.
- **Alternative scartate:** solo repo (ogni nuova chat dovrebbe collegarlo per leggere lo stato); solo Progetto (il codice ha bisogno di versionamento).
- **Motivo:** ogni chat del Progetto vede i documenti in automatico; il codice resta versionato.
- **Regola di conflitto:** per i documenti vale il Progetto, per il codice vale il repo.
- **Passo collegato:** 0.A.2, 0.B

## D-006 — Il repository lo crea Alessandro (2026-11-11)
- **Decisione:** Alessandro crea il repo vuoto su GitHub; Claude lo collega alla sessione e ci scrive.
- **Motivo:** nelle sessioni Claude il connettore GitHub opera solo su repository già esistenti e collegati; la creazione di un repo è rifiutata. In altre sessioni con permessi diversi potrebbe funzionare, ma non ci si conta.
- **Passo collegato:** 0.C.1–0.C.3

## D-007 — Lingue e convenzione dei commit (2026-11-12)
- **Decisione:** messaggi di commit in formato **Conventional Commits in inglese**; commenti nel codice e `README.md` in inglese. L'ID del passo va nel trailer `Refs: <ID passo>`. Documenti in `docs/` e conversazione restano in italiano.
- **Alternative scartate:** formato `[ID passo] descrizione` in italiano (regola precedente); ID del passo come scope (`feat(1.D.2): …`), che sottrae lo scope al modulo toccato.
- **Motivo:** richiesta di Alessandro; formato standard e leggibile, la tracciabilità verso il PLAN resta nel trailer.
- **Passo collegato:** tutti i commit, a partire da 0.C.3
