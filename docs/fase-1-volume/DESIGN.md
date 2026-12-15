# DESIGN — Fase 1: pannello del volume

> Sottofase 1.C. Creato il 2026-12-14 (passo 1.C.1). Stato: **1.C.1 e 1.C.2 fatti**; 1.C.3 (movimento) e 1.C.3b (app di configurazione) da fare. Tutto è soggetto all'approvazione di 1.C.4.

---

## 1.C.1 Specifiche visive

### Metodo e affidabilità
- **Fonte primaria:** gli screenshot del Pixel di Alessandro in `riferimenti/` (D-011: prevalgono su ogni altra fonte).
- **Scala px → dp:** gli screenshot sono ridotti (960 × 2142 px), quindi la densità non si legge dal file. È stata ricavata confrontando le misure con le dimensioni del pannello nel codice di SystemUI (AOSP, flag `volume_redesign`, valori in `res/values/dimens.xml` visti nei commit di un fork pubblico, vedi Fonti): contenitore 60 dp = 134–136 px, pulsante suoneria 40 dp = 90 px, maniglia 52 dp = 117 px, slider 254 dp ≈ 563 px. Risultato: **1 dp ≈ 2,24 px** in tutti gli screenshot del Pixel. Le quattro misure indipendenti concordano entro il 2%.
- **Legenda della colonna "Fonte":** **AOSP+S** = valore AOSP confermato dalla misura sullo screenshot; **S** = misurato sullo screenshot (± 1–2 dp, compressione JPEG); **M3** = valore standard di Material 3 Expressive coerente con la misura; **P** = proposta di Claude, nessun riferimento diretto (da giudicare nei mockup di 1.C.2).
- I valori AOSP sono del 2025 (Android 16 QPR); gli screenshot sono di Android 17 e combaciano: si assume che Android 17 non li abbia cambiati.
- Le misure in dp valgono uguali sul tablet (il dp non dipende dalla densità). La densità del Pad 8 Pro non è registrata: si legge in 1.D.1 con `adb shell wm size` e `adb shell wm density` e si annota in STATE.md (Ambiente).

### Popup (collassato)
Riferimenti: `pixel-popup.jpg`, `pixel-popup-audio.jpg`, `pixel-orizzontale.jpg`.

Struttura dall'alto: pulsante modalità suoneria → slider dello stream attivo → pulsante "tune" (o waveform, M7). Un'unica colonna centrata nel contenitore.

| Elemento | Valore | Fonte |
|---|---|---|
| Contenitore: larghezza | **60 dp** | AOSP+S |
| Contenitore: raggio | **30 dp** (pillola) | AOSP+S |
| Padding verticale interno (sopra il pulsante suoneria, sotto "tune") | 10 dp | AOSP+S |
| Spaziatura tra i componenti | 10 dp | AOSP+S |
| Pulsante suoneria | cerchio 40 dp, icona 24 dp | AOSP+S |
| Pulsante "tune" / waveform | area 40 × 40 dp, icona 24 dp, senza sfondo | AOSP+S |
| Slider: altezza | **254 dp** (si riduce solo se lo schermo non basta, vedi Posizione) | AOSP+S |
| Slider: larghezza del binario | **40 dp** | AOSP+S (`trackHeight`) |
| Binario: raggio delle estremità | 12 dp; raggio interno vicino alla maniglia 2 dp | M3 (slider *medium*), S |
| Maniglia | linea orizzontale **52 × 4 dp**, raggio 2 dp, sporge 6 dp per lato dal binario | AOSP+S (`thumbHeight` 52 dp) |
| Spazio tra maniglia e binario | 6 dp sopra e sotto | S, M3 (`thumbTrackGapSize`) |
| Icona dello stream | 24 dp, dentro il binario, centrata, a 8 dp dall'estremità alta | S |
| Altezza totale | 10 + 40 + 10 + 254 + 10 + 40 + 10 = **374 dp** | AOSP+S (misurati 372) |
| Distanza dal bordo destro dello schermo | **8 dp** | S (AOSP indica 12–14 dp di margine finestra; lo screenshot mostra 8–9 dp) |
| Area di tocco | tutta la larghezza del contenitore (60 dp) per lo slider; 48 dp minimi per i pulsanti | M3 |

**Posizione (tablet)**
- Bordo destro, in verticale e in orizzontale (M1).
- **Centrato in verticale** (`popup_vertical_bias` = **0,5**, impostabile da S4). Sul Pixel il centro è al 52–54% dell'altezza: la differenza non è percepibile e il centro è il valore più neutro per il tablet.
- Lo slider resta di 254 dp. Si accorcia solo se il popup non entra nell'altezza disponibile meno 2 × 24 dp (sul Pixel in orizzontale scende a ~190 dp). Sul tablet non dovrebbe succedere in nessun orientamento: da verificare in 1.D.4 con la densità reale.
- Rientri di sistema (barra di stato, barra di navigazione, ritaglio della fotocamera): il popup sta dentro l'area sicura (`WindowInsets.safeDrawing`).

**Più stream attivi (S1, `pixel-chiamata.jpg`)**
- Lo stream principale (chiamata) resta nel contenitore con suoneria e "tune".
- Ogni stream in più è una **pillola separata a sinistra**: larghezza 60 dp (slider 52 dp + 4 dp per lato), raggio 30 dp, padding verticale 10 dp, **8 dp** di spazio tra le pillole. Il suo slider è allineato in basso a quello principale. (AOSP+S)

### Selettore della modalità suoneria (M4)
Riferimento: `pixel-modalita-suoneria.jpg`.

- Il contenitore si **allunga verso l'alto**; i pulsanti delle modalità sono impilati sopra lo slider, ognuno di 40 dp con 10 dp di spazio. (AOSP+S)
- Modalità attiva: **cerchio** 40 dp (raggio 20 dp), colore primario. Modalità non attiva: **quadrato arrotondato** 40 dp, raggio **12 dp**, colore del binario. (AOSP+S)
- Il tablet ha solo **suono e silenzioso** (M4): il selettore aperto mostra 2 pulsanti, quindi il contenitore cresce di 50 dp (il Pixel, con 3 modalità, cresce di 100 dp).
- Ordine: la modalità attiva occupa la posizione del pulsante chiuso (in basso), l'altra sopra. Sul Pixel l'ordine dall'alto è vibrazione, silenzioso, suono: **non verificato** se l'ordine sia fisso o se la modalità attiva vada sempre in basso. Si decide nel mockup (1.C.2) e nel movimento (1.C.3).
- Osservato: con il selettore aperto il contenitore si sposta di ~4 dp verso il bordo (AOSP ha un margine dedicato di 6 dp, `ringer_drawer_diff_end_margin`). **Non si riproduce**: differenza impercettibile, si rivaluta in 1.C.4 se Alessandro la nota.

### Pannello completo (M6)
Riferimento: `pixel-pannello-completo.jpg` (Pixel in orizzontale, 956 × 428 dp).

| Elemento | Valore | Fonte |
|---|---|---|
| Forma | foglio ancorato in basso, centrato in orizzontale | S |
| Larghezza | **min(larghezza disponibile − 2 × 24 dp, 800 dp)** (sul Pixel: 792 dp) | S, P per il limite |
| Raggio degli angoli superiori | **48 dp**; angoli inferiori 0 (il foglio esce dal bordo) | S (misurati 50–53), M3 *extra-extra-large* |
| Padding orizzontale e superiore | 24 dp | S |
| Padding inferiore | 24 dp + rientro della barra di navigazione | S |
| Colonne | **due colonne uguali** con 24 dp in mezzo: sinistra gli slider, destra "Media riprodotti su" | S (360 + 24 + 360 dp) |
| Riga di uno stream | etichetta, 8 dp, slider orizzontale; passo tra le righe **84 dp** | S |
| Slider orizzontale | stessa grammatica del popup ruotata: binario alto 40 dp, raggio 12/2 dp, maniglia verticale 4 × 52 dp con 6 dp di spazio, icona dello stream 24 dp all'estremità **destra** dentro il binario, a 8 dp dal bordo | S |
| Lista degli stream | media, chiamata (solo durante una chiamata), notifiche/suoneria, sveglia (M6); altezza = contenuto, massimo il 60% dell'altezza dello schermo, oltre scorre | S (sul Pixel la lista scorre), P per il 60% |
| Colonna destra | etichetta "Media riprodotti su", sotto il nome del dispositivo; icona del dispositivo 24 dp allineata a destra; tutta la riga apre il selettore dell'uscita (S3, spike 1.B.2 (f)) | S |
| Spazio tra lista e pulsanti | 16 dp | S (misurati ~11 dp con la lista tagliata dallo scorrimento), P |
| Sfondo dietro il foglio (scrim) | nero al **60%** in tema scuro, **40%** in tema chiaro | S (scuro: luminosità ridotta a ~0,38), P (chiaro) |

**Pulsanti in fondo (D-014) — proposta**
- A sinistra due **pulsanti con contorno**: **"Impostazioni"** (apre le impostazioni audio di sistema, `Settings.ACTION_SOUND_SETTINGS` → pagina *Suoni* di HyperOS, spike (g)) e **"Pixel Controls"** (apre l'app di configurazione), 8 dp tra loro.
- A destra **"Fine"**, pulsante **pieno**.
- Forma: pillola; altezza **36 dp** misurata (M3 standard 40 dp: si sceglie nel mockup), padding orizzontale 16 dp, area di tocco 48 dp; testo `labelLarge`. Contorno 1 dp.
- Perché testo e non icone (l'ipotesi di D-014 erano due pulsanti a icona): il foglio è largo 800 dp, quindi lo spazio c'è; il Pixel usa pulsanti con testo e un'icona da sola non distingue "impostazioni di sistema" da "impostazioni di Pixel Controls". Alternativa: pulsanti a icona (ingranaggio e icona dell'app) con descrizione per l'accessibilità. **Da approvare in 1.C.4.**

### Colori (M8: Dynamic Color, fallback statico)
**Ruoli.** Ogni colore del pannello è un ruolo di Material 3 oppure un tono della palette primaria. Le corrispondenze vengono dagli screenshot, confrontati con lo schema *Tonal Spot* (specifica Material 2025) generato con `material-color-utilities` 0.4.0 dal colore del riempimento (`#9DCFD8`, HCT: tinta 210, croma 26, tono 80).

| Uso | Ruolo | Osservato (scuro) | Corrispondenza |
|---|---|---|---|
| Contenitore del popup, pillole aggiuntive, foglio del pannello completo | **Primario tono 20** (scuro) / **tono 95** (chiaro) | `#063339` (tono 19), foglio `#133439` (tono 20) | primario T20 `#00363D`, differenza di croma dovuta al JPEG |
| Riempimento dello slider, maniglia, pulsante suoneria attivo, pulsante "Fine" | `primary` | `#9DCFD8` | esatta |
| Binario dello slider, pulsanti suoneria non attivi | `surfaceContainerHighest` | `#1E282A` | `#1E2729` (differenza < 1 tono) |
| Icone su binario e contenitore (stream, "tune", waveform, dispositivo) | `primary` | chiaro azzurro | AOSP tinge "tune" con `materialColorPrimary` |
| Icone sul riempimento e sul pulsante attivo, testo di "Fine" | `onPrimary` | teal scuro | — |
| Icone dei pulsanti suoneria non attivi | `onSurface` | quasi bianco | P (visivamente chiare) |
| Etichette degli stream, nome del dispositivo, testo dei pulsanti con contorno | `onSurface` | `#DDECF3` (pixel più chiari) | `#DDE7E9` |
| "Media riprodotti su" | `onSurfaceVariant` | più tenue delle etichette | P |
| Contorno dei pulsanti con contorno | `primary` | azzurro chiaro | S (nel Pixel non è `outline`) |
| Scrim | nero, 60% / 40% | vedi sopra | — |

Il contenitore non corrisponde a nessun ruolo standard di Material 3 (né `primaryContainer` né `surfaceContainer*`): è un tono fisso della palette primaria. Probabilmente nasce da un colore usato da Android 17 sotto il blur, che sul Pixel di Alessandro risulta opaco (**non verificato**). Si legge comunque dalle risorse di sistema.

**In Compose (1.D.1)**
- Ruoli standard: `dynamicDarkColorScheme(context)` / `dynamicLightColorScheme(context)`, scelti in base al tema di sistema.
- Contenitore: `android.R.color.system_accent1_800` (scuro, tono 20) e `system_accent1_50` (chiaro, tono 95), risorse pubbliche da Android 12. Nei token: un colore `volumeContainer` fuori dal `ColorScheme`.
- **Non verificato:** che HyperOS 4 riempia le palette `system_accent1_*` / `system_neutral*` dallo sfondo come fa il Pixel (HyperOS ha un suo sistema di temi). **Verifica in 1.D.1** (5 minuti): registrare nel logcat `system_accent1_200`, `system_accent1_800` e `system_neutral2_900` con due sfondi di colore diverso. Se i valori non cambiano con lo sfondo, la palette dinamica non è affidabile e si usa la **palette statica** qui sotto (da decidere con Alessandro in quel momento, con un'opzione nelle impostazioni S4 se serve).

**Palette statica di fallback** — schema *Tonal Spot*, specifica 2025, sorgente `#9DCFD8` (il teal degli screenshot); con questa sorgente il `primary` scuro coincide con quello del Pixel.

| Ruolo | Scuro | Chiaro |
|---|---|---|
| Contenitore (primario T20 / T95) | `#00363D` | `#D0F8FF` |
| `primary` | `#9DCFD8` | `#1C6873` |
| `onPrimary` | `#0E474F` | `#ECFCFF` |
| `surfaceContainerHighest` | `#1E2729` | `#DAE4E6` |
| `onSurface` | `#DDE7E9` | `#2A3436` |
| `onSurfaceVariant` | `#A2ADAF` | `#576163` |
| `outline` | `#6D7779` | `#727D7E` |

Gli altri ruoli si generano dalla stessa sorgente in 1.D.1 (`material-color-utilities` o il Material Theme Builder) e finiscono nel tema statico completo.

**Tema chiaro (nessuno screenshot).** Ricavato per simmetria dei toni: in scuro il binario (T15) è più scuro del contenitore (T20); in chiaro il contenitore è T95 e il binario `surfaceContainerHighest` (~T89), di nuovo più scuro del contenitore. Il riempimento passa da T80 a T40 (`primary` chiaro). Il contrasto tra binario e contenitore è basso in entrambi i temi come sul Pixel: da giudicare nei mockup (1.C.2).

### Tipografia
- **Carattere proposto: Google Sans Flex**, incluso nell'app. Il Pixel usa Google Sans (Flex da Android 16 QPR1, Material 3 Expressive). Google lo ha pubblicato come open source (licenza SIL OFL) il 2025-11-18, quindi si può distribuire nell'APK. Senza, Compose userebbe il carattere di sistema di HyperOS (MiSans), che si vede subito diverso. **Non verificati:** peso del file variabile nell'APK e che Android 17 sul Pixel usi proprio Flex nel pannello. **Da approvare in 1.C.4**; alternativa: carattere di sistema, nessun file in più.
- Il popup non ha testo. Testi del pannello completo:

| Testo | Stile M3 | Dimensione | Colore | Fonte |
|---|---|---|---|---|
| Etichette degli stream ("Contenuti multimediali", …) | `bodyLarge` | 16 sp / 24 sp, peso 400 | `onSurface` | S (altezza delle maiuscole 12,5 dp ≈ 16–17 sp) |
| "Media riprodotti su" | `bodyMedium` | 14 sp / 20 sp | `onSurfaceVariant` | S (≈ 13 sp) |
| Nome del dispositivo ("Questo tablet") | `bodyLarge` | 16 sp / 24 sp | `onSurface` | S (≈ 17 sp) |
| Pulsanti | `labelLarge` | 14 sp / 20 sp, peso 500 | vedi Colori | S |

- Le misure in sp hanno un margine di ± 1–2 sp (stima dall'altezza delle maiuscole). Le dimensioni seguono la scala dei caratteri di sistema.

### Icone
- **Material Symbols Rounded**, 24 dp, importate come VectorDrawable in 1.D.1 (licenza Apache 2.0). Lo stile arrotondato corrisponde a quello degli screenshot.
- Stream: `music_note` (media), `call` (chiamata), `notifications` (notifiche/suoneria), `alarm` (sveglia).
- Suoneria: `notifications_active` (suono), `notifications_off` (silenzioso).
- In basso nel popup: `tune`; waveform animata quando c'è audio in riproduzione (M7, animazione in 1.C.3).
- Uscita audio: `tablet` (dispositivo stesso), `headphones` / `bluetooth` per le altre uscite.
- **Non verificato:** se il Pixel cambia l'icona dello stream a volume zero (es. nota barrata). Proposta: sì, variante barrata a zero, come faceva Android fino a 15; si giudica nei mockup.

### Elevazione e ombre
- **Niente blur** (D-011). Contenitori opachi, colori tonali.
- Negli screenshot (tema scuro) non si vede ombra. Proposta: **ombra di livello 2 (3 dp)** su popup e foglio, utile in tema chiaro sopra app chiare; in tema scuro è quasi invisibile, come sul Pixel. Da giudicare nei mockup.
- Nota per 1.D.3: un'ombra Compose si disegna dentro la finestra overlay, quindi la finestra deve avere un margine trasparente attorno al contenitore (formato `TRANSLUCENT`), altrimenti l'ombra viene tagliata.

### Riepilogo dei token per 1.D.1
`ui.theme` riceve (nomi indicativi): `PopupWidth 60.dp`, `PopupCorner 30.dp`, `PopupPadding 10.dp`, `ComponentSpacing 10.dp`, `ButtonSize 40.dp`, `SliderLength 254.dp`, `TrackThickness 40.dp`, `TrackOuterCorner 12.dp`, `TrackInnerCorner 2.dp`, `HandleLength 52.dp`, `HandleThickness 4.dp`, `HandleGap 6.dp`, `IconSize 24.dp`, `IconInset 8.dp`, `RingerUnselectedCorner 12.dp`, `ScreenEdgeMargin 8.dp`, `FloatingSliderSpacing 8.dp`, `SheetMaxWidth 800.dp`, `SheetCorner 48.dp`, `SheetPadding 24.dp`, `SheetRowPitch 84.dp`, `ColumnGap 24.dp`, `VolumeContainer` (colore), scrim 0,6 / 0,4.

### Non verificato (riepilogo)
| Cosa | Quando si verifica |
|---|---|
| HyperOS 4 genera le palette `system_accent*` dallo sfondo | 1.D.1, log di 3 colori con 2 sfondi |
| Densità del Pad 8 Pro e altezza disponibile (lo slider da 254 dp entra in entrambi gli orientamenti) | 1.D.1 (`wm density`), 1.D.4 |
| Valori AOSP 2025 invariati in Android 17 | Già confrontati con gli screenshot; nessuna azione |
| Ordine dei pulsanti del selettore suoneria | Proposta in 1.C.2 (ordine fisso); comportamento del Pixel non verificato, scelta in 1.C.4 |
| Icona dello stream a volume zero | Proposta in 1.C.2 (variante barrata); scelta in 1.C.4 |
| Android 17 sul Pixel usa Google Sans Flex; peso del font nell'APK | 1.C.4 (scelta), 1.D.1 (peso) |
| Altezza dei pulsanti (36 dp misurati vs 40 dp M3) | Proposta in 1.C.2 (36 dp); scelta in 1.C.4 |
| Tema chiaro, ombra, scrim in chiaro | Mockup in 1.C.2; scelta in 1.C.4 |

### Fonti
- Screenshot in `riferimenti/` (misure con script Python sui file originali, 2026-12-14).
- Dimensioni di SystemUI (flag `volume_redesign`), dal fork pubblico di `frameworks/base` di /e/OS: [Limit Volume Dialog window width](https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/560c8cd00160d14c7945a3d0c5ec4290608c175f), [Make ConstraintLayout the root of the VolumeDialog](https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/b5a4375e1891a2b97d29247a9d69da283965cb58), [Make substitutable top and bottom section](https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/018d972e37b406bf996b31d66dfc684e772b6841), [Make Volume Dialog fullscreen](https://gitlab.e.foundation/e/os/android_frameworks_base/-/commit/d762d7be3b3e2399e7c86f40d4ec01e5d7b2cee8) (`trackHeight` 40 dp, `thumbHeight` 52 dp).
- Palette: `@material/material-color-utilities` 0.4.0 (npm), `SchemeTonalSpot`, specifica 2025.
- Google Sans Flex open source: [9to5Google, 2025-11-18](https://9to5google.com/2025/11/18/google-sans-flex-font-available/).

---

## 1.C.2 Mockup

- **Dove:** `mockup/index.html` (pagina HTML autonoma, si apre nel browser; carica Google Sans Flex e Material Symbols Rounded da Google Fonts, serve la rete). Copia pubblicata come Artifact privato di Alessandro: https://claude.ai/artifact/5e7vDuQBkJUwzmR6Dp5hXW (si apre anche dal tablet).
- **Come è fatto:** 1 px = 1 dp, misure e colori di 1.C.1, **palette statica di fallback** (con Dynamic Color i toni seguiranno lo sfondo). Schermo del tablet **assunto** a 1280 × 854 dp: densità reale da misurare in 1.D.1. Sfondo e barre di sistema sono segnaposto.
- **Tavole:**
  1. popup collassato: scuro/chiaro × orizzontale/verticale;
  2. dettagli del popup (ritagli 1:1): selettore suoneria aperto (suono; silenzioso con le due varianti di ordine; chiaro), volume zero, volume al massimo, più stream (S1) in scuro e chiaro;
  3. pannello completo: scuro/chiaro × orizzontale/verticale; la tavola verticale scura mostra 4 righe durante una chiamata;
  4. pulsanti in fondo: A testo 36 dp, B testo 40 dp, C icone 36 dp, A in chiaro;
  5. ombra in tema chiaro sopra un'app chiara: con, senza; scuro con ombra.
- **Proposte nuove emerse nei mockup** (da approvare in 1.C.4):
  - **Ordine del selettore suoneria fisso:** silenzioso sopra, suono sotto; la modalità attiva è il cerchio, l'altra il quadrato arrotondato. Alternativa disegnata: modalità attiva sempre in basso.
  - **Icona a volume zero barrata:** `music_off`, `notifications_off`, `phone_disabled`, `alarm_off`.
  - **Icona dello stream quando il riempimento la coprirebbe** (binario vuoto più corto di 40 dp): scende dentro il riempimento, 8 dp sotto il suo bordo, colore `onPrimary`; nello slider orizzontale si sposta a 8 dp dal bordo destro del riempimento. Comportamento del Pixel non verificato.
  - **Pulsanti 36 dp** (come il Pixel, D-011), area di tocco 48 dp.
  - Variante C a icone: l'icona di Pixel Controls (`graphic_eq`) è provvisoria; l'icona dell'app non è ancora disegnata.
- **Osservazioni:** in tema chiaro il contrasto tra binario (`surfaceContainerHighest`) e contenitore (T95) è molto basso, più che in scuro; il contenitore T95 sopra un'app chiara si stacca solo con l'ombra. Da giudicare in 1.C.4.
- **Punti di 1.C.1 ancora aperti per 1.C.4:** pulsanti con testo (D-014), Google Sans Flex (le tavole lo usano già), tema chiaro, ombra.
