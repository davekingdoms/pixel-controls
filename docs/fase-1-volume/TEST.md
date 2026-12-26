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
| B4 | Chiamata VoIP attiva (es. WhatsApp), premere i tasti | *active: CALL* e cambia CALL, non MEDIA | **da ripetere**: l'unica chiamata del 2026-12-26 (Telegram, 14:20:14–14:21:00) è avvenuta con il servizio scollegato (chiuso da HyperOS alle 14:20:10) |
| B5 | Cambiare il volume dallo slider del Centro di controllo di HyperOS | Il valore nell'app si aggiorna da solo entro ~1 s | OK (2026-12-26) |
| B6 | Accensione + volume giù | Lo screenshot di HyperOS funziona ancora | OK (2026-12-26) |
| B7 | Logcat durante B1 | `key->service` ~151 ms, `handled` pochi ms, nessun errore | OK (2026-12-26): 9 pressioni, `key->service` 150–151 ms, `handled` 5–11 ms, nessun errore. Il logcat del tablet si ricicla in pochi minuti: registrarlo su file durante le prove |
