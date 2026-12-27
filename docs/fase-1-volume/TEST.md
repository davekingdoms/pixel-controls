# TEST — Fase 1: pannello del volume

> Creato il 2026-12-25. Per ora contiene solo le prove dei passi di sviluppo (1.D.8). La checklist completa dei requisiti e dei casi limite si scrive in 1.E.1.
> Esito: OK / KO / — (non provato).

## Preparazione (PC principale, tablet collegato)
Dalla cartella `C:\Users\aless\AndroidStudioProjects\pixel-controls`:
1. `git fetch origin`, poi `git switch claude/project-thread-e5a5jt` (se la PR #7 è già unita: `git switch main` e `git pull`)
2. `adb devices`: il tablet compare come `device` (altrimenti `adb connect IP:PORTA` da Debug wireless)
3. `.\gradlew installDebug`. Sostituisce l'app di spike. Se dà `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: `adb uninstall io.github.davekingdoms.pixelcontrols` e ripetere
4. Sul tablet: apri **Pixel Controls** → **Accessibility settings** → attiva il servizio Pixel Controls. Tornando nell'app deve comparire **Connected**
5. Log: `adb logcat -s PixelControls:* AndroidRuntime:E`

**Atteso in questa versione:** premendo i tasti volume non compare **nessun pannello**, né il nostro (arriva con 1.D.3 e 1.D.4) né quello di HyperOS. Il volume si legge nella schermata dell'app.

## A. Fondamenta (1.D.1)
| # | Prova | Atteso | Esito |
|---|---|---|---|
| A1 | Aprire l'app in tema scuro e chiaro | Testi leggibili in Google Sans Flex, tre campioni di colore coerenti con il tema | OK (2026-12-26) |
| A2 | `adb shell wm size` e `adb shell wm density`; ruotare il tablet e leggere la sezione *Window* | Valori annotati in STATE.md (Ambiente). Il popup da 374 dp entra in entrambi gli orientamenti | OK (2026-12-26): 2136 × 3200 px, 440 dpi, 776 × 1163 dp in verticale |
| A3 | Annotare le tre righe `accent…`/`neutral…`, cambiare sfondo con uno di colore molto diverso, riaprire l'app | I valori cambiano. Se restano uguali, HyperOS non genera la palette e si decide per quella statica (DESIGN §1.C.1) | OK (2026-12-26): la palette cambia con lo sfondo (`accent1_200` da `#9BD0CF` a `#9CCFD7`, tinte vicine); HyperOS dichiara `color_source` = `home_wallpaper` |

## B. Tasti volume (1.D.2)
| # | Prova | Atteso | Esito |
|---|---|---|---|
| B1 | Volume su e volume giù, un colpo alla volta | MEDIA cambia di 10 per colpo; il pannello HyperOS non compare | OK (2026-12-26) |
| B2 | Tenere premuto volume giù, poi volume su | Dopo ~0,4 s il volume scorre in continuo e si ferma al rilascio; ritmo gradevole (tarabile) | OK (2026-12-26), ritmo confermato (400 ms, poi ogni 100 ms) |
| B3 | Schermo spento con musica in riproduzione, premere i tasti | Il volume cambia come prima, gestito da HyperOS | OK (2026-12-26): i passi risultano eseguiti dal sistema |
| B4 | Chiamata VoIP attiva (es. WhatsApp), premere i tasti | *active: CALL* e cambia CALL, non MEDIA | **rimandata** da Alessandro il 2026-12-27: si fa insieme alle prove C. L'unica chiamata del 2026-12-26 è avvenuta con il servizio scollegato |
| B5 | Cambiare il volume dallo slider del Centro di controllo di HyperOS | Il valore nell'app si aggiorna da solo entro ~1 s | OK (2026-12-26) |
| B6 | Accensione + volume giù | Lo screenshot di HyperOS funziona ancora | OK (2026-12-26) |
| B7 | Logcat durante B1 | `key->service` ~151 ms, `handled` pochi ms, nessun errore | OK (2026-12-26): 9 pressioni, `key->service` 150–151 ms, `handled` 5–11 ms, nessun errore. Il logcat del tablet si ricicla in pochi minuti: registrarlo su file durante le prove |

## C. Finestra overlay (1.D.3)
Installare la build del branch di 1.D.3 (stessa preparazione). Registrare il logcat **su file** prima di iniziare. Il popup è provvisorio: pillola con numero e barra, senza animazioni e senza comandi; quello vero arriva in 1.D.4.

| # | Prova | Atteso | Esito |
|---|---|---|---|
| C1 | Premere volume su e giù | La pillola compare sul bordo destro, centrata; numero e barra seguono il volume; il pannello di HyperOS non compare | |
| C2 | Smettere di premere | La pillola sparisce dopo 3 s dall'ultimo colpo | |
| C3 | Con la pillola aperta, toccare un pulsante o un link dell'app sotto | La pillola si chiude e il tocco arriva comunque all'app | |
| C4 | Spegnere e riaccendere il servizio in Accessibilità, attendere 3 s, premere un tasto. Ripetere 3 volte | Nessun lampo della pillola all'attivazione. Log: `popup: prewarmed`, poi la **prima** `service->draw` ≤ 50 ms | |
| C5 | 10 pressioni, ognuna dopo che la pillola è sparita | `service->draw` ≤ 50 ms in tutte | |
| C6 | A pillola nascosta cambiare tema chiaro/scuro, poi premere un tasto; ripetere cambiando lo sfondo | La pillola usa subito i colori nuovi | |
| C7 | Ruotare il tablet con la pillola aperta e poi nascosta | Resta sul bordo destro, centrata, tutta visibile | |
| C8 | Video a schermo intero (es. YouTube), premere i tasti | La pillola compare sopra, il video non si interrompe e le barre di sistema non riappaiono | |
| C9 | Schermo di blocco acceso, premere i tasti | La pillola compare | |

Se C4 fallisce (prima `service->draw` molto più alta delle altre), il pre-riscaldamento non funziona e si passa al ripiego `VISIBILITY` (ENGINEERING §1.B.5).
