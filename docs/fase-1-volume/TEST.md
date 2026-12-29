# TEST — Fase 1: pannello del volume

> Creato il 2026-12-25. Per ora contiene solo le prove dei passi di sviluppo (1.D.8). La checklist completa dei requisiti e dei casi limite si scrive in 1.E.1.
> Esito: OK / KO / — (non provato).

## Preparazione (PC principale, tablet collegato)
Dalla cartella `C:\Users\aless\AndroidStudioProjects\pixel-controls`:
1. `git fetch origin`, poi `git switch claude/project-thread-e5a5jt` (se la PR #7 è già unita: `git switch main` e `git pull`)
2. `adb devices`: il tablet compare come `device` (altrimenti `adb connect IP:PORTA` da Debug wireless)
3. `.\gradlew installDebug`. Sostituisce l'app di spike. Se dà `INSTALL_FAILED_UPDATE_INCOMPATIBLE`: `adb uninstall io.github.davekingdoms.pixelcontrols` e ripetere
4. Sul tablet: apri **Pixel Controls**. La scheda in alto deve dire **Pixel Controls è attivo**; se dice *disattivato*, tocca **Attiva** (fino a 1.D.6 c'era una schermata provvisoria in inglese)
5. Log: `adb logcat -s PixelControls:* AndroidRuntime:E`

**Atteso nella versione di 1.D.2:** premendo i tasti volume non compare **nessun pannello**, né il nostro (arriva con 1.D.3 e 1.D.4) né quello di HyperOS. Il volume si legge nella schermata dell'app.

## Preparazione senza il PC principale (dal 2026-12-29)
Serve un PC con `adb` collegato al tablet; niente Android Studio né clone.
1. Su GitHub, nella PR: **Checks** → **CI** → **Summary** → in fondo, **Artifacts** → `app-debug.apk` (serve l'accesso a GitHub; dura 14 giorni).
2. **Solo la prima volta**, perché cambia la firma (D-034): `adb uninstall io.github.davekingdoms.pixelcontrols`. Si perdono impostazioni e permessi: si ridanno dall'app (è anche la prova di G5 e G6).
3. `adb install -r app-debug.apk`. Installare con adb e non dal file sul tablet: un APK aperto dal tablet può finire tra le "impostazioni con restrizioni" (R-3).
4. Log su file, da avviare prima delle prove: `adb logcat -s PixelControls:* AndroidRuntime:E > log.txt`; si ferma con Ctrl+C.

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
| B4 | Chiamata VoIP attiva (es. WhatsApp), premere i tasti | *active: CALL* e cambia CALL, non MEDIA | **rimandata** da Alessandro il 2026-12-27 (seconda volta). L'unica chiamata nel registro audio, del 2026-12-26, è avvenuta con il servizio scollegato |
| B5 | Cambiare il volume dallo slider del Centro di controllo di HyperOS | Il valore nell'app si aggiorna da solo entro ~1 s | OK (2026-12-26) |
| B6 | Accensione + volume giù | Lo screenshot di HyperOS funziona ancora | OK (2026-12-26) |
| B7 | Logcat durante B1 | `key->service` ~151 ms, `handled` pochi ms, nessun errore | OK (2026-12-26): 9 pressioni, `key->service` 150–151 ms, `handled` 5–11 ms, nessun errore. Il logcat del tablet si ricicla in pochi minuti: registrarlo su file durante le prove |

## C. Finestra overlay (1.D.3)
Installare la build del branch di 1.D.3 (stessa preparazione). Registrare il logcat **su file** prima di iniziare. Il popup è provvisorio: pillola con numero e barra, senza animazioni e senza comandi; quello vero arriva in 1.D.4.

| # | Prova | Atteso | Esito |
|---|---|---|---|
| C1 | Premere volume su e giù | La pillola compare sul bordo destro, centrata; numero e barra seguono il volume; il pannello di HyperOS non compare | OK (2026-12-27) |
| C2 | Smettere di premere | La pillola sparisce dopo 3 s dall'ultimo colpo | OK (2026-12-27): 3,0 s dall'ultimo colpo nel log |
| C3 | Con la pillola aperta, toccare un pulsante o un link dell'app sotto | La pillola si chiude e il tocco arriva comunque all'app | OK (2026-12-27): nel log chiusura anticipata, 0,4 s dopo l'ultimo colpo; il tocco che arriva all'app è riferito da Alessandro |
| C4 | Spegnere e riaccendere il servizio in Accessibilità, attendere 3 s, premere un tasto. Ripetere 3 volte | Nessun lampo della pillola all'attivazione. Log: `popup: prewarmed`, poi la **prima** `service->draw` ≤ 50 ms | **parziale** (2026-12-27): un ciclo su 3 nel log, prima `service->draw` **46 ms**. Altri primi disegni: 58 ms dopo l'installazione, 37 ms dopo "Cancella tutto" (servizio tornato in 31 s). Nessun lampo, confermato da Alessandro. Accettata così (D-026) |
| C5 | 10 pressioni, ognuna dopo che la pillola è sparita | `service->draw` ≤ 50 ms in tutte | **9 su 10** (2026-12-27): 58, 33, 39, 49, 45, 28, 37, 39, 46, 39 ms. Oltre i 50 ms solo la prima dopo l'installazione. Accettata così (D-026) |
| C6 | A pillola nascosta cambiare tema chiaro/scuro, poi premere un tasto; ripetere cambiando lo sfondo | La pillola usa subito i colori nuovi | **parziale** (2026-12-27): da scuro a chiaro a pillola nascosta, poi comparsa regolare (39 ms), colori giusti, confermato da Alessandro. Sfondo non cambiato: la palette applicata è ancora quella del 2026-12-26. Sfondo da provare in D12 (D-026) |
| C7 | Ruotare il tablet con la pillola aperta e poi nascosta | Resta sul bordo destro, centrata, tutta visibile | OK (2026-12-27): rotazione con la pillola aperta; finestra sul bordo destro e centrata in verticale (`[1927,1063][2136,2136]`) e in orizzontale (`[2991,531][3200,1604]`) |
| C8 | Video a schermo intero (es. YouTube), premere i tasti | La pillola compare sopra, il video non si interrompe e le barre di sistema non riappaiono | OK (2026-12-27), riferito da Alessandro (dal log non si vede) |
| C9 | Schermo di blocco acceso, premere i tasti | La pillola compare | OK (2026-12-27): comparsa con la schermata di blocco attiva, 28 ms |

Nota sui 58 ms (2026-12-27): la gestione del tasto da sola è durata 38 ms invece dei soliti 11–20, quindi il ritardo in più nasce soprattutto prima della finestra. Il pre-riscaldamento sembra funzionare: senza, la prima comparsa costava ~130 ms in più (R-8). Ipotesi da verificare: primo uso del codice appena installato, non ancora compilato.

Se C4 fallisce (prima `service->draw` molto più alta delle altre), il pre-riscaldamento non funziona e si passa al ripiego `VISIBILITY` (ENGINEERING §1.B.5).

## D. Popup vero (1.D.4)
Installare la build del branch di 1.D.4 (stessa preparazione) e registrare il logcat **su file** prima di iniziare. Il popup compare e sparisce ancora senza animazione, e il pulsante in basso non apre nulla: arrivano con 1.D.6 e 1.D.5.

Le prove non fatte si annotano come *saltate*, non come superate.

| # | Prova | Atteso | Esito |
|---|---|---|---|
| D1 | Premere volume su e giù, in verticale e in orizzontale | Popup come nel mockup: suoneria, slider, pulsante in basso. La maniglia scorre morbida verso il nuovo valore; il popup entra per intero nello schermo | OK (2026-12-27): finestra intera e centrata in verticale (`[1927,926][2136,2274]`) e in orizzontale (`[2991,394][3200,1742]`) |
| D2 | Toccare un punto dello slider, poi trascinare fino in cima e in fondo | La maniglia segue il dito e si assottiglia; il volume cambia davvero; al rilascio non torna indietro | OK (2026-12-27): il volume segue il dito passo per passo tra 0 e 160, il valore letto coincide sempre con quello chiesto |
| D3 | Portare il volume a zero, poi al massimo | A zero nota barrata; vicino al massimo l'icona passa dentro il riempimento | OK (2026-12-27): 0 e 160 raggiunti; icone riferite da Alessandro |
| D4 | Senza accesso a Non disturbare: toccare il pulsante della suoneria, poi l'altra modalità | Al primo tocco il popup cresce verso l'alto e lo slider resta fermo; al secondo si apre la pagina di sistema dell'accesso. Concederlo a Pixel Controls | OK (2026-12-27): senza accesso si apre la pagina di sistema e il popup si chiude; accesso poi concesso. Slider fermo riferito da Alessandro |
| D5 | Con Non disturbare **spento** e l'accesso concesso, scegliere silenzioso, poi suono | L'icona cambia e la suoneria è muta; Non disturbare **resta spento** (guardare il Centro di controllo). Log: `ringer mode ... dnd filter 1 -> 1`. Il codice di AOSP lo accenderebbe: se succede anche qui, si cambia strada prima di chiudere il passo | OK (2026-12-27): suono → silenzioso → suono, `dnd filter 1 -> 1` in tutti i cambi e `zen_mode` sempre 0. HyperOS **non** accende Non disturbare |
| D6 | Con Non disturbare **acceso** a mano, scegliere silenzioso, poi suono | Annotare se Non disturbare si spegne da solo (AOSP lo fa) | OK (2026-12-27): con Non disturbare acceso a mano, suono e poi silenzioso dal popup lo lasciano acceso (`dnd filter 2 -> 2`, `zen_mode` 1). Anche in HyperOS le due cose sono indipendenti, conferma Alessandro. Trovate due differenze nella modalità suoneria: B-003 |
| D7 | Cambiare suono/silenzioso dal Centro di controllo di HyperOS con il popup aperto o subito prima | Il pulsante mostra la modalità giusta | OK (2026-12-27): silenzioso e poi suono dal Centro di controllo; in entrambi i casi l'app aveva la modalità giusta alla comparsa del popup. Icona giusta, confermata da Alessandro. Con Non disturbare acceso: vedi B-003 |
| D8 | Avviare musica, premere un tasto; mettere in pausa con il popup aperto; ripetere con YouTube | Barre animate al posto di "tune" finché c'è audio, poi torna "tune" | OK (2026-12-27): avvio dell'audio rilevato, pausa rilevata a popup aperto; barre animate confermate da Alessandro. Prova con YouTube non confermata |
| D9 | Con il popup aperto, toccare l'app appena sopra e appena sotto la pillola; poi ripetere con il selettore della suoneria aperto | Il tocco arriva all'app e il popup si chiude | OK (2026-12-27): il tocco fuori chiude il popup, anche con il selettore aperto (log delle 23:05); tocco che arriva all'app riferito da Alessandro |
| D10 | Lasciare chiudere il popup con il selettore aperto, poi premere un tasto | Il popup ricompare con il selettore chiuso | OK nel log (2026-12-28): popup chiuso da solo dopo 3 s con il selettore aperto (23:19:12), alla pressione dopo ricompare con il selettore chiuso |
| D11 | 10 pressioni, ognuna dopo che il popup è sparito; poi 3 riavvii del servizio (come C4) | `service->draw` ≤ 50 ms, nessun lampo | **parziale** (2026-12-27): 18 comparse, `service->draw` 11–39 ms, compresa la prima dopo l'installazione (39 ms); altre 6 più tardi, 24–41 ms. Riavvii del servizio: **rimandati** |
| D12 | Cambiare lo sfondo con uno di colore molto diverso a popup nascosto, poi premere un tasto (completa C6) | Colori nuovi subito | OK (2026-12-29): sfondo cambiato, palette nuova nel log (`accent1_200` da #9CCFD6 a #EDBE8B) prima della comparsa successiva del popup; Alessandro: "funziona tutto" |
| D13 | B4: chiamata VoIP attiva con il servizio collegato, premere i tasti e trascinare | Icona del telefono; cambia CALL e non MEDIA | OK (2026-12-29): vedi F11 |
| D14 | B-003 (1): suoneria su suono, accendere Non disturbare, premere un tasto. Poi, sempre con Non disturbare acceso, passare a silenzioso dal Centro di controllo e premere un tasto | Il pulsante mostra **suono**, poi **silenzioso**. Log: `reported=SILENT stored=SOUND dnd filter=2` | OK nel log (2026-12-27): suono con Non disturbare acceso (`reported=SILENT stored=SOUND dnd filter=2`), poi silenzioso dopo il cambio dal Centro di controllo |
| D15 | B-003 (2): suoneria su suono e Non disturbare acceso, scegliere silenzioso dal popup, poi spegnere Non disturbare | L'icona cambia subito; la suoneria **resta silenziosa** anche dopo. Ripetere 2 volte | OK (2026-12-28, 2 giri, build `4fc4597`, confermata da Alessandro, che nota il breve ritorno a suono): `stored=SILENT` circa 0,5 s dopo la scelta con Non disturbare ancora acceso (`dnd filter` sempre 2); allo spegnimento di Non disturbare la suoneria resta silenziosa, dopo circa 0,5 s su suono (vedi B-003). Con la build precedente (2026-12-27) il silenzioso non aveva effetto finché Non disturbare era acceso |

## E. Pannello completo (1.D.5)
Installare la build del branch di 1.D.5 e registrare il logcat **su file** prima di iniziare. Popup e pannello compaiono ancora senza animazione (1.D.6). Le prove non fatte si annotano come *saltate* o *rimandate*, mai come superate.

| # | Prova | Atteso | Esito |
|---|---|---|---|
| E1 | Premere un tasto volume, poi il pulsante in basso nel popup; in verticale e in orizzontale, tema scuro e chiaro | Il popup sparisce e compare il pannello come nel mockup: foglio in basso, sfondo scurito fino ai bordi, tre righe (media, notifiche, sveglia), uscita a destra, tre pulsanti | **parziale** (2026-12-28): pannello aperto 11 volte in verticale e, in un caso, passato in orizzontale, sempre con tema scuro; nessun difetto di aspetto segnalato da Alessandro. Tema chiaro: **escluso per scelta di Alessandro** (2026-12-29) |
| E2 | Aspettare 10 s con il pannello aperto; poi chiuderlo con **Fine**, con un tocco fuori e con **Indietro** (gesto), riaprendolo ogni volta | Non si chiude da solo; si chiude nei tre modi. Il tocco fuori non arriva all'app sotto | **parziale** (2026-12-28): resta aperto 28 s senza tocchi (23:09); altre 3 chiusure riuscite, ma dal log non si distingue tra Fine, tocco fuori e Indietro. I tre modi, uno per uno: **rimandati** |
| E3 | Trascinare e toccare lo slider dei media con la musica, premere i tasti volume a pannello aperto | Il volume segue il dito e i tasti; il popup **non** compare sopra il pannello | OK nel log (2026-12-28): media regolati dallo slider con Spotify attivo; due pressioni dei tasti a pannello aperto cambiano il volume e il popup non compare |
| E4 | Trascinare Notifiche e Sveglia fino a zero e ritorno; poi mettere silenzioso dal popup, riaprire il pannello e alzare Notifiche | A zero icona barrata (la sveglia può avere un minimo sopra zero). Con le notifiche si muove anche la suoneria (`set NOTIFICATION` nel log con i due valori). Alzando da silenzioso la modalità torna **suono**. Annotare che cosa fa HyperOS a zero | **KO in parte** (2026-12-28): notifiche e suoneria si muovono insieme (`{NOTIFICATION=0, RING=0}`); a zero Android riporta silenzioso (`reported=SILENT stored=SOUND`), rialzando torna suono, anche partendo da silenzioso. La sveglia ha minimo **1** (max 15) e lì l'icona non è barrata, segnalato da Alessandro: B-005 |
| E5 | Toccare "Media riprodotti su"; se disponibili, collegare cuffie Bluetooth o con cavo e guardare la riga | Il pannello si chiude e si apre il selettore di HyperOS. Con le cuffie cambiano icona e nome (nome non verificato: può restare "Dispositivo Bluetooth") e i volumi | **KO** (2026-12-28): il pannello si chiude ma non si apre nulla, 4 tocchi su 4 (`The system has no output switcher`): B-004. Cuffie: **rimandate** |
| E6 | Toccare **Impostazioni**, poi (riaprendo il pannello) **Pixel Controls** | Si aprono la pagina Suoni di HyperOS e la nostra app, con il pannello chiuso | OK nel log (2026-12-28): si aprono la pagina Suoni (`MiuiSoundSettingsActivity`) e la nostra app, con il pannello chiuso |
| E7 | Ruotare il tablet e cambiare tema a pannello aperto | Il pannello si ridispone e cambia colori, senza chiudersi | **parziale** (2026-12-28): due rotazioni a pannello aperto senza chiudersi. Cambio di tema: **escluso per scelta di Alessandro** (2026-12-29) |
| E8 | Dalla schermata di blocco: tasto volume, pannello, poi **Impostazioni** | Il pannello funziona; la pagina si vede solo dopo lo sblocco (caso 2) | OK nel log (2026-12-28): pannello aperto con il blocco schermo attivo; pagina Suoni avviata al tocco, blocco schermo tolto 2,6 s dopo |
| E9 | Ripetere D15 (silenzioso scelto con Non disturbare acceso, poi spegnere Non disturbare), 3 volte; aspettare 5 s e premere un tasto | Il ritorno a suono è più breve di 0,5 s o assente, e la suoneria **resta silenziosa** | OK (2026-12-28, build `a300ab7`, **1 giro su 3** nel log, confermata da Alessandro): il ritorno a suono dura circa 20 ms (prima circa 520); la suoneria è ancora silenziosa 20 s dopo |
| E10 | Prove rimandate da 1.D.4: D10, D12, i 3 riavvii del servizio di D11 | Come in §D | **parziale** (2026-12-28): D10 superata; D12 e i 3 riavvii del servizio **rimandati** |
| E11 | D13 (= B4): chiamata VoIP attiva; premere i tasti, trascinare, aprire il pannello completo | Popup con l'icona del telefono, cambia CALL e non MEDIA; il pannello ha la riga **Chiamata**, che sparisce a chiamata finita | OK (2026-12-29): vedi F11 |
| E12 | Aprire il pannello 5 volte e leggere `full panel: service->draw` | ≤ 50 ms, nessun lampo; riga `full panel: prewarmed` all'avvio del servizio | OK (2026-12-28): 11 aperture, `full panel: service->draw` 20–35 ms; `full panel: prewarmed` presente all'avvio. Nota sul popup: 19 comparse, 12–51 ms, una sola sopra 50 (51 ms) |
| E13 | B-004: con **un'altra app** in primo piano (non Pixel Controls), toccare "Media riprodotti su"; ripetere dalla schermata Home | Il pannello si chiude e si apre il selettore di HyperOS; chiudendolo si torna dov'eri. Log: `output switcher shown=true` | OK (2026-12-28, build `a300ab7`, confermata da Alessandro): 2 aperture su 2 con un'altra app in primo piano, `output switcher shown=true` e finestra di sistema (`SystemUIDialog`) comparsa; la prima volta, chiudendola, si torna all'app di prima. Dalla Home: non risulta nel log |
| E14 | B-005: trascinare Sveglia tutta a sinistra e rilasciare | Lo slider si ferma poco prima della fine, con un po' di riempimento, e non scatta indietro; volume 1 nel log | OK (2026-12-28, build `a300ab7`, confermata da Alessandro): `set ALARM 1 -> {ALARM=1}`, il volume resta 1 dopo il rilascio |

## F. Animazioni e chiusura automatica (1.D.6)
Installare la build del branch di 1.D.6 e registrare il logcat **su file** prima di iniziare. Prima di cominciare annotare volume della sveglia e modalità della suoneria, e **rimetterli com'erano** alla fine. Valori attesi: `DESIGN.md` §1.C.3.

| # | Prova | Atteso | Esito |
|---|---|---|---|
| F1 | Premere un tasto volume e aspettare la chiusura, 10 volte, in verticale e in orizzontale | Il popup entra da destra ed esce a destra, senza scatti, lampi o dissolvenze. `popup: service->draw` ≤ 50 ms | OK (2026-12-29, Alessandro: "funziona tutto"): 21 comparse, in verticale e in orizzontale; `popup: service->draw` 24–55 ms, una sola sopra 50 (55 ms, la prima dopo lo sblocco): B-006 |
| F2 | Premere un tasto proprio mentre il popup sta uscendo | Torna indietro da dov'è, senza sparire e ricomparire | OK a vista (2026-12-29, dichiarato da Alessandro; nessun log). Prima, a velocità normale: 8 tentativi senza riuscire a premere durante l'uscita (circa 0,2 s) |
| F3 | Con il popup aperto toccare un pulsante dell'app sotto, poi toccare subito il punto da cui il popup sta uscendo | Il popup si chiude; i tocchi arrivano all'app, anche mentre esce | OK (2026-12-29, Alessandro: "funziona tutto"): chiusure anticipate con il tocco fuori nel log; l'arrivo dei tocchi all'app non si vede dal log |
| F4 | Trascinare lo slider oltre il massimo e oltre il minimo, poi rilasciare | Il popup segue il dito più lentamente, fino a un limite, senza tremare; al rilascio torna a posto con un piccolo rimbalzo. Il volume resta al limite | OK (2026-12-29, Alessandro: "funziona tutto"): slider portato a 0 e a 160, il volume resta al limite; elastico e rimbalzo giudicati a vista |
| F5 | Tenere il dito fermo sullo slider per 6 s, poi rilasciare | Il popup resta aperto sotto il dito e si chiude 3 s dopo il rilascio | OK (2026-12-29, Alessandro: "funziona tutto"): popup aperto per circa 8 s con il dito sullo slider (con piccoli movimenti, non del tutto fermo), chiuso 3,0 s dopo l'ultimo |
| F6 | Aprire la scelta suono/silenzioso e aspettare la chiusura; poi premere un tasto | Il popup esce con la scelta ancora aperta, e ricompare con la scelta chiusa | **parziale** (2026-12-29): popup chiuso con la scelta aperta dopo 0,5 s, quindi non per scadenza dei 3 s, e ricomparso con la scelta chiusa. Attesa della chiusura automatica: **rimandata** (senza animazioni era superata: D10) |
| F7 | Aprire il pannello dal popup; chiuderlo con **Fine**, con un tocco fuori e con **Indietro**, dicendo per ciascuno com'è andata (completa E2) | Il pannello sale e compare mentre il popup esce; la chiusura è il contrario. Il tocco fuori non arriva all'app | OK (2026-12-29, Alessandro: "funziona tutto"): 3 aperture e 3 chiusure nel log, senza distinzione tra i tre modi. `full panel: service->draw` 62 ms alla prima apertura, poi 21–25: B-006 |
| F8 | Con popup e poi pannello aperti, ruotare il tablet e passare al **tema chiaro** (completa E1, E7) | Si ridispongono subito, senza rientrare con l'animazione; colori leggibili | Rotazione con popup e pannello aperti: OK a vista (2026-12-29, dichiarato da Alessandro; nessun log). Altre prove del tema chiaro: **escluse per scelta di Alessandro** (D-030) |
| F9 | Attivare "Rimuovi animazioni" (Accessibilità), provare popup e pannello, poi disattivarlo | Compaiono e spariscono di colpo, e si riaprono sempre | **esclusa per scelta di Alessandro** (D-030), non provata |
| F10 | Prove rimandate: D12 (cambio di sfondo), 3 riavvii del servizio (D11), cuffie (E5) | Come in §D ed §E | **parziale** (2026-12-29): D12 superata. Riavvii del servizio (D11) e cuffie (E5): **rimandati** |
| F11 | E11 = D13 = B4: chiamata VoIP attiva, tasti, trascinamento, pannello completo | Come in E11. **Da fare prima di chiudere la Fase 1** | OK (2026-12-29): due chiamate con Google Meet, `active=CALL`; tasti e trascinamento nel popup cambiano CALL e non MEDIA; nel pannello, durante la chiamata, mossi media, chiamata e notifiche; a fine chiamata si torna a MEDIA. La riga **Chiamata** sparisce a fine chiamata, confermato da Alessandro (nel log il pannello risulta riaperto dopo la prima chiamata, alle 07:13, non dopo la seconda). Nel popup c'è solo lo slider della chiamata, segnalato da Alessandro: B-007 |
| F12 | B-007 (1.D.6b): durante una chiamata premere un tasto, trascinare la pillola dei media a sinistra e poi lo slider della chiamata; toccare l'app **sopra** la pillola dei media; chiudere la chiamata | Due colonne affiancate con gli slider alla stessa altezza; ognuno cambia il proprio volume; il tocco sopra la pillola arriva all'app e chiude il popup; a fine chiamata resta solo il popup normale | OK a vista (2026-12-29, dichiarato da Alessandro; nessun log) |

## G. App di configurazione (1.D.7)
Installare la build del branch di 1.D.7 e registrare il logcat **su file**. Solo tema scuro (D-030). Alla fine rimettere la chiusura automatica a 3 s e la posizione al centro, se non si preferisce altro.

| # | Prova | Atteso | Esito |
|---|---|---|---|
| G1 | Guardare l'icona nel launcher, aprire l'app, scorrere la pagina, ruotare | Icona con la pillola; scheda "Pixel Controls è attivo"; il titolo grande si riduce scorrendo; colonna centrata, niente testi tagliati | — |
| G2 | Posizione verticale in alto, al centro e in basso, ogni volta **Prova**; in alto aprire anche la scelta suono/silenzioso; ripetere una posizione in orizzontale | Il popup compare all'altezza scelta, tutto dentro lo schermo; vicino al centro il cursore ci si aggancia | — |
| G3 | Con il popup aperto, in un'altra app, toccare lungo il bordo destro **sopra e sotto** il popup | Il tocco arriva all'app e il popup si chiude (la finestra ora è alta quanto lo schermo) | — |
| G4 | Chiusura automatica a 5 s, premere un tasto volume | La riga dice "Dopo 5 secondi"; il popup si chiude 5 s dopo l'ultima pressione | — |
| G5 | I tre collegamenti: Accesso a Non disturbare (se già concesso non c'è il pulsante: non revocarlo), Batteria **Apri**, Avvio automatico **Apri**; poi spuntare gli ultimi due | Si aprono le pagine giuste di HyperOS. Con tutto fatto il gruppo diventa una riga sola, che si riapre con un tocco | — |
| G6 | Spegnere Pixel Controls in Accessibilità, tornare nell'app, **Attiva** → **Apri impostazioni** → riaccendere → tornare | Scheda rossa, poi dialogo di spiegazione, elenco dei servizi, avvisi di HyperOS (annotarli); al ritorno la scheda è di nuovo "attivo" | — |
| G7 | C3, dal PC: `adb shell pm grant io.github.davekingdoms.pixelcontrols android.permission.WRITE_SECURE_SETTINGS`, poi `adb shell am force-stop io.github.davekingdoms.pixelcontrols`; aprire l'app e toccare **Riattiva** | Il servizio torna attivo senza passare dalle Impostazioni. Gli altri servizi di Accessibilità restano accesi (`adb shell settings get secure enabled_accessibility_services` prima e dopo) | — |
| G8 | Aprire **Diagnostica**, tornare con la freccia e con Indietro | Ultimo collegamento "Oggi, …"; il numero di collegamenti è cresciuto dopo G6 e G7; popup ancora funzionante (completa D11) | — |

**Rimandate, non bloccanti:** chiusura automatica con la scelta suono/silenzioso aperta (F6), uscita audio con le cuffie (E5). **Non provata apposta:** la scheda "Il servizio non si è avviato" (B-002), perché richiede di spegnere l'Avvio automatico; si prova in 1.E.4.
