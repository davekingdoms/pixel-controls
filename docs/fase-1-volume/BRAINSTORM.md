# BRAINSTORM — Fase 1: pannello del volume

> Sottofase 1.A. Creato il 2026-11-12. Stato: **1.A.1 e 1.A.2 chiusi**, **1.A.3 in corso**.

---

## 1.A.1 Riferimenti

### Decisione: riferimento visivo (D-011)
**Il riferimento è il pannello del volume del Pixel di Alessandro (Android 17) così come appare negli screenshot: contenitore opaco, nessun blur.** Niente verifica del blur nello spike 1.B.2.

Contesto della scelta: "Pixel Android 16" non identifica un design unico, Google ha cambiato tre volte il pannello del volume.

| Versione | Uscita su Pixel | Aspetto del pannello volume |
|---|---|---|
| Android 15 / Android 16 base | ott 2024 / giu 2025 | Slider spessi a pillola con un pallino in fondo; pannello espanso comprimibile; icone tappabili per silenziare il singolo stream |
| Android 16 QPR1–QPR2 (Material 3 Expressive) | set 2025 | Contenitore a pillola opaco; slider più rettangolari e sottili con maniglia M3; waveform animata in basso quando c'è audio in riproduzione |
| Android 17 / 17 QPR1 (attuale sui Pixel) | giu / set 2026 | Struttura M3 Expressive; secondo le fonti contenitore traslucido con blur (non visibile sul Pixel di Alessandro); icona "impostazioni" al posto dei tre puntini; volume dell'Assistente separato |

Il tablet è su Android 16 **base** (build `BP2A…`, D-008): questo vincola solo le API usabili, non l'aspetto, perché il pannello lo disegniamo noi.

### Screenshot (archivio)
I file sono nel repo in `docs/fase-1-volume/riferimenti/`. Il Progetto Claude contiene solo questa descrizione testuale (vedi "Archivio" sotto).

### Riferimento primario: Pixel di Alessandro (2026-11-12)
Telefono Pixel con Android 17 (in Impostazioni c'è "Volume assistente"), verticale, tema scuro, sfondo teal con Dynamic Color. **Gli screenshot prevalgono sulle descrizioni degli articoli.**

| File | Contenuto |
|---|---|
| `pixel-popup.jpg` | Popup, nessun audio in riproduzione |
| `pixel-popup-audio.jpg` | Popup con audio in riproduzione |
| `pixel-modalita-suoneria.jpg` | Popup con selettore della modalità suoneria aperto |
| `pixel-chiamata.jpg` | Popup durante una chiamata (due slider) |
| `pixel-impostazioni-suoni.jpg` | Impostazioni → Suoni e vibrazione |
| `pixel-orizzontale.jpg` | Popup con il telefono in orizzontale |
| `pixel-pannello-completo.jpg` | Pannello completo (dopo il tocco su "tune"), orizzontale |

**Popup (osservato)**
- Contenitore verticale a pillola sul **bordo destro**, a metà/bassa altezza dello schermo; colore teal scuro tonale derivato dallo sfondo; **opaco**.
- In alto: pulsante **modalità suoneria** circolare (colore primario tenue) con l'icona della modalità corrente.
- Tocco sul pulsante → il contenitore si allunga verso l'alto con le tre modalità impilate: vibrazione e silenzioso come **quadrati arrotondati** scuri, la modalità attiva come **cerchio** chiaro.
- Slider: binario scuro con **icona dello stream in alto, dentro il binario**; riempimento chiaro dal basso con angoli inferiori arrotondati; **maniglia = linea orizzontale più larga del binario**, separata dal riempimento da un piccolo spazio.
- In basso: icona **"tune"** (cursori) che apre il pannello completo; quando c'è audio in riproduzione diventa una **waveform**.
- In chiamata: lo stream attivo (chiamata) resta nel contenitore principale con il pulsante suoneria; lo slider media compare come **seconda pillola più corta a sinistra**. → Più stream attivi = più colonne affiancate.

**Impostazioni → Suoni e vibrazione**
- Slider orizzontali con la stessa grammatica: binario, riempimento, maniglia a linea verticale; icona dello stream a destra.
- Stream elencati: contenuti multimediali, chiamate, suoneria, notifiche, sveglia, assistente. In cima: "Riproduci Spotify su: Questo smartphone" (uscita audio).

**Popup in orizzontale (`pixel-orizzontale.jpg`)**
- Stessa pillola sul **bordo destro**, centrata in verticale e alta quasi quanto lo schermo; stessa struttura (suoneria in alto, slider, "tune" in basso).

**Pannello completo (`pixel-pannello-completo.jpg`, orizzontale)**
- **Foglio dal basso** con angoli superiori molto arrotondati, quasi a tutta larghezza; colore tonale teal; lo schermo sotto è scurito.
- **Colonna sinistra:** slider **orizzontali** con etichetta sopra (Contenuti multimediali, Chiamata, Suoneria, … scorrevoli); grammatica uguale alle Impostazioni: riempimento chiaro, maniglia a linea verticale, binario scuro con l'icona dello stream all'estremità destra.
- **Colonna destra:** "Media riprodotti su — Questo smartphone" con l'icona del dispositivo (selettore dell'uscita audio).
- **In basso:** pulsante "Impostazioni" (contorno) a sinistra e "Fine" (pieno) a destra.

**Tema chiaro:** nessuno screenshot. Si ricava in 1.C.1 dallo schema chiaro di Material 3 / Dynamic Color; uno screenshot resta facoltativo.

### Pannello HyperOS sul Pad 8 Pro (2026-11-12, orizzontale, tema scuro)

| File | Contenuto |
|---|---|
| `hyperos-compresso.jpg` | Compresso, volume media a circa un terzo |
| `hyperos-media-zero.jpg` | Compresso, media a zero (icona altoparlante barrata) |
| `hyperos-silenzioso.jpg` | Compresso, modalità silenziosa attivata (avviso a pillola in alto) |
| `hyperos-nd-attivo.jpg` | Compresso, Non disturbare attivato (avviso a pillola in alto) |
| `hyperos-espanso.jpg` | Espanso |
| `hyperos-verticale.jpg` | Compresso, tablet in verticale (stesso bordo destro, più in alto) |

**Hardware:** il Pad 8 Pro **non ha il motore di vibrazione** (confermato da Alessandro il 2026-11-12): HyperOS infatti non offre la modalità "vibrazione".

**Compresso (osservato)**
- Sul **bordo destro**, a metà altezza: slider a pillola grigio con riempimento bianco, icona dello stream **in basso** dentro il binario, **tre puntini in alto** dentro il binario (aprono il pannello espanso).
- Sotto lo slider: due pulsanti circolari, **suoneria/silenzioso** (campanella; rossa e barrata quando silenzioso) e **Non disturbare** (luna; viola quando attivo). Nessun pulsante vibrazione.
- Al cambio di modalità compare un **avviso a pillola in alto** al centro ("Modalità silenziosa attiva", "ND attivo").

**Espanso**
- Scheda grigia scura sul lato destro con **tre slider verticali affiancati**: media, notifiche/suoneria, sveglia.
- Sotto: riga suoneria (pulsante + "Scorri per impostare il timer") e riga Non disturbare (pulsante + "Scorri per impostare il timer").
- Nessuno slider chiamate (tablet senza SIM).

**Giudizio di Alessandro:** nulla di particolare da salvare del pannello HyperOS, al massimo i **timer** di silenzioso/Non disturbare (candidati "Could" in 1.A.2).

### Non verificato (da chiarire prima o durante 1.C)
- Layout su **Pixel Tablet** in orizzontale: posizione del popup, larghezza e disposizione del pannello espanso.
- Misure esatte (dp, raggi, durate e curve delle animazioni): da ricavare dagli screenshot e, se disponibile, dal codice sorgente AOSP di SystemUI in 1.C.1.

### Archivio degli screenshot
- **Repo:** `docs/fase-1-volume/riferimenti/*.jpg` (versionati, commit del 2026-11-12).
- **Progetto Claude:** lo strumento di Claude scrive solo documenti di testo; le immagini vanno caricate a mano da Alessandro nel Contesto del Progetto, se le vuole lì.

### Fonti
- [9to5Google — Android 16 QPR1 volume slider redesign](https://9to5google.com/2025/05/21/android-16-qpr1-volume-slider-redesign/)
- [9to5Google — QPR1 Beta 2 tweaks the sliders](https://9to5google.com/2025/06/11/android-16-qpr1-sliders/)
- [Android Authority — Android 16 volume redesign](https://www.androidauthority.com/android-16-volume-redesign-3516082/)
- [9to5Google — Android 17 QPR1 Beta 3: more blur](https://9to5google.com/?p=702437)
- [9to5Google — Every new feature in Android 17](https://9to5google.com/?p=715849)

---

## 1.A.2 Requisiti funzionali (MoSCoW)
_Approvati da Alessandro il 2026-11-12._

Uno **stream** è uno dei volumi separati di Android: media, chiamata, suoneria, notifiche, sveglia.

### Must
| ID | Requisito |
|---|---|
| M1 | I tasti volume aprono il **nostro popup** al posto di quello HyperOS, in verticale e in orizzontale, sul bordo destro |
| M2 | I tasti regolano lo stream giusto: **media** di default, **chiamata** durante le chiamate VoIP |
| M3 | Lo slider si trascina; se il volume cambia dall'esterno (app, cuffie BT) lo slider si aggiorna da solo |
| M4 | Pulsante **modalità suoneria** con l'espansione in stile Pixel, con due sole modalità: **suono / silenzioso** (il tablet non vibra) |
| M5 | Chiusura automatica dopo qualche secondo; il timer riparte a ogni interazione |
| M6 | Icona "tune" → **pannello completo** in stile Pixel (`pixel-pannello-completo.jpg`): media, notifiche/suoneria, sveglia, più chiamata quando serve |
| M7 | L'icona in basso diventa una **waveform** quando c'è audio in riproduzione |
| M8 | Colori da Dynamic Color; tema chiaro/scuro come quello di sistema |

### Should
| ID | Requisito |
|---|---|
| S1 | Colonne affiancate quando ci sono più stream attivi (`pixel-chiamata.jpg`) |
| S3 | Scorciatoia al **selettore dell'uscita audio** ("Media riprodotti su"); **non verificato** che HyperOS lo esponga a un'app terza → verifica in 1.B |
| S4 | Impostazioni base: durata prima della chiusura, posizione verticale del popup |

### Could
| ID | Requisito |
|---|---|
| C1 | **Timer** per silenzioso e Non disturbare (da HyperOS) |
| C2 | Pulsante **Non disturbare** nel popup (da HyperOS; il Pixel non ce l'ha) |

### Won't (Fase 1)
- Blur (D-011).
- **S2 feedback aptico** sugli scatti dello slider: il tablet non ha il motore di vibrazione.
- Modalità "vibrazione" nel selettore suoneria (stesso motivo).
- Volume dell'Assistente: su Android 16 base non dovrebbe esistere come stream separato (non verificato, escluso comunque).
- Volume per singola app, Live Caption, lettore multimediale nel pannello (quest'ultimo resta in B-001).

## 1.A.3 Casi limite
_Da fare._

## 1.A.4 Definition of Done della Fase 1
_Da fare._
