# DESIGN — Fase 1: pannello del volume

> Sottofase 1.C. Creato il 2026-12-14 (passo 1.C.1). Stato: **sottofase 1.C chiusa il 2026-12-24**: design approvato in 1.C.4 con **tutte le proposte** di Claude (D-023 pannello, D-024 app di configurazione). Dove questo documento dice "proposta" o "da approvare in 1.C.4", vale come approvato; i punti "non verificato" restano da verificare nei passi indicati. Tutto è soggetto all'approvazione di 1.C.4.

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
| Ordine dei pulsanti del selettore suoneria | Proposta in 1.C.2 (ordine fisso). In 1.C.3 il codice di Android 17 mostra ordine fisso da aperto e la modalità attiva nella posizione del pulsante chiuso (lettura del codice, non provato su un Pixel); scelta in 1.C.4 |
| Icona dello stream a volume zero | Proposta in 1.C.2 (variante barrata). **Confermata dal codice di Android 17** in 1.C.3 (icone `*_mute` a livello 0); resta da approvare in 1.C.4 |
| Icona dello stream dentro il riempimento | Proposta in 1.C.2. **Confermata dal codice di Android 17** in 1.C.3 (l'icona passa nel riempimento quando il binario vuoto non la contiene) |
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

---

## 1.C.3 Movimento

### Metodo e fonti
- **Fonte primaria: il codice di SystemUI di Android 17**, letto nel mirror pubblico di LineageOS (`LineageOS/android_frameworks_base`, ramo `lineage-24.2`, commit `008444ab`, unione del ramo Google `26Q4-release` del 2026-11-02). Il popup volume di Android 17 vive in `packages/SystemUI/src/com/android/systemui/volume/dialog/`, il pannello completo in `volume/panel/` e `volume/ui/navigation/`. Il codice AOSP è sotto licenza Apache 2.0: i valori si possono riprendere.
- Non ci sono video del Pixel di Alessandro: tempi e curve **non** sono misurati a schermo. Si assume che il Pixel usi il codice AOSP senza modifiche (stessa ipotesi di 1.C.1, che sugli screenshot ha retto).
- Confronto con la versione precedente (mirror AOSP di marzo 2025, Android 16 in sviluppo): la comparsa era una dissolvenza di 300 ms con curva logaritmica; Android 17 l'ha sostituita con una **molla**. Valgono i valori di Android 17.
- Le molle sono definite come in Android: rigidità (`stiffness`) e smorzamento (`dampingRatio`, 1 = nessun rimbalzo). In Compose si scrivono `spring(dampingRatio, stiffness)`. Diverse coincidono con i token di `MotionScheme` di Material 3 (verificati nel codice di androidx).
- **Prototipo interattivo:** `mockup/movimento.html` (in scala, palette di fallback, tema scuro e chiaro). Ha un rallentatore 5× per giudicare le curve e mostra il tempo rimasto prima della chiusura automatica. Copia pubblicata come Artifact privato di Alessandro: https://claude.ai/artifact/B7Dvw7HR3v8zxY5TYWMRqX (si apre anche dal tablet).

### Valori
| Movimento | Valore | Fonte |
|---|---|---|
| **Comparsa del popup** | Molla **stiffness 700, damping 0,9** su una frazione 0 → 1. Il popup entra da destra traslando di tutta la sua larghezza (contenitore + margine dal bordo: 68 dp); è **opaco dal primo fotogramma** (nessuna dissolvenza). Avanzamento: 7% a 16 ms, 40% a 50 ms, 79% a 100 ms, 99% a 200 ms; rimbalzo 0,2% (invisibile). Uguale in verticale e in orizzontale | `VolumeDialogViewBinder` (`SPRING_STIFFNESS`, `applyAnimationProgress`); = `MotionScheme.standard()` *defaultSpatial* |
| **Chiusura del popup** | Stessa molla verso 0: esce a destra, resta opaco finché non è fuori. La finestra si toglie a fine animazione (`removeView`, ENGINEERING §1.B.5) | idem |
| Tasto premuto durante la chiusura | La molla cambia destinazione e il popup torna indietro senza scatti (stessa molla, velocità conservata); la finestra non viene tolta | idem (`conflate` + stessa `SpringAnimation`) |
| **Chiusura automatica (M5)** | **3000 ms** dall'ultima interazione; il timer riparte a ogni tasto, a ogni cambio di valore trascinando e a ogni tocco sul selettore. Il valore passa da `AccessibilityManager.getRecommendedTimeoutMillis(3000, FLAG_CONTENT_CONTROLS)`, che lo allunga se l'utente ha impostato un tempo di reazione più lungo nelle impostazioni di Accessibilità | `VolumeDialogVisibilityInteractor` (`defaultTimeout = 3.seconds`) |
| Tocco fuori dal popup | Chiusura immediata con la molla di chiusura | `VolumeDialog.onTouchEvent` (`ACTION_OUTSIDE`) |
| **Valore del cursore da tasto o da fuori** | Molla **stiffness 1500, damping 1** (`Spring.StiffnessMedium`, nessun rimbalzo), da dove si trova, conservando la velocità se arriva un altro passo | `volume/ui/compose/slider/Slider.kt` |
| **Trascinamento** | Il cursore segue il dito **senza animazione**; un tocco sul binario porta subito il valore lì. Dopo il rilascio, gli aggiornamenti che arrivano da fuori vengono ignorati per **1000 ms** (evita che il broadcast in ritardo, ~0,5 s, faccia tornare indietro il cursore: spike 1.B.2 (h)); in più un filtro di 100 ms a fine trascinamento | `VolumeDialogSliderViewModel` (`VOLUME_UPDATE_GRACE_PERIOD`), `Slider.kt` (`debounceDuration`) |
| **Maniglia premuta** | Spessore 4 → **2 dp** finché il dito è giù, senza animazione | `SliderDefaults.Thumb` di Material 3, usato da Android 17 |
| **Elastico ai bordi** | Se il cursore è già al minimo o al massimo e il dito continua, tutto il popup segue il dito a **1/3** della distanza, con curva `cubic-bezier(0.15, 0, 0.2, 1)`, fino a **56 dp**. Al rilascio torna a posto con molla **800 / 0,6** (rimbalzo ~10%). Solo il popup principale; una pillola aggiuntiva (S1) si sposta da sola | `VolumeDialogOverscrollViewModel`, `…OverscrollViewBinder`; `volume_dialog_slider_max_deviation` = 56 dp |
| **Icona dello stream nel riempimento** | Quando il binario vuoto non contiene più l'icona, l'icona sul binario sparisce in **50 ms** e quella nel riempimento (colore `onPrimary`, subito oltre lo spazio della maniglia) appare in **100 ms dopo 33 ms**; al contrario lo stesso | `SliderIcon.kt`, `VolumeDialogSliderTrack.kt` |
| Icona a volume zero | Cambio istantaneo alla variante barrata | `VolumeDialogSliderIconProvider` |
| **Selettore suoneria: apertura** | Il contenitore cresce verso l'alto in **400 ms** con curva `cubic-bezier(0.05, 0.7, 0.1, 1)` (M3 *emphasized decelerate*); lo slider resta fermo | `volume_dialog_ringer_drawer_motion_scene.xml`, `anim/volume_dialog_ringer_open.xml` |
| **Selettore suoneria: scelta e chiusura** | Il pulsante scelto diventa cerchio (raggio 12 → 20 dp) con molla **800 / 0,6** e cambia colore con molla **3800 / 1**; quello lasciato fa il contrario. Il selettore si richiude in **400 ms** con `cubic-bezier(0.2, 0, 0, 1)` (M3 *emphasized*). I tocchi entro 400 ms dal precedente vengono ignorati | `VolumeDialogRingerViewBinder`, `anim/volume_dialog_ringer_close.xml`, `VolumeDialogRingerDrawerViewModel` (`DRAWER_STATE_ANIMATION_DURATION`); 800/0,6 = *fastSpatial* e 3800/1 = *fastEffects* di `MotionScheme.expressive()` |
| **Popup → pannello completo** ("tune") | Il popup si chiude con la sua molla e, insieme, il pannello entra | `VolumeDialogSettingsButtonInteractor` |
| **Pannello completo: apertura** | **150 ms**: sale da una distanza pari al **20% dell'altezza dello schermo** e passa da trasparente a opaco, curva `cubic-bezier(0.4, 0, 1, 1)` (*fast out linear in*). Lo scrim compare nello stesso tempo | Tema `Theme.SystemUI.BottomSheet` → `Animation.Design.BottomSheetDialog` di Material Components (`bottom_sheet_slide_duration` = 150) |
| **Pannello completo: chiusura** | **150 ms** al contrario, curva `cubic-bezier(0.4, 0, 0.2, 1)` (*fast out slow in*); si chiude con "Fine", tocco sullo scrim, tasto Indietro | idem |
| Pannello completo: chiusura automatica e trascinamento | **Nessuna**: resta aperto finché l'utente non lo chiude, e non si trascina verso il basso (risolve la domanda aperta di ENGINEERING §`OverlayController`) | `VolumeNavigator` (`isDraggable = false`), nessun timer nel pannello |
| Waveform (M7) | Animazione Lottie di 5 barre: entrata **300 ms**, ciclo **2017 ms** ripetuto finché c'è audio, uscita **517 ms**; ogni passaggio aspetta la fine del ciclo in corso | `VolumeDialogSettingsButtonViewModel`, `res/raw/audio_bars_{in,playing,out}.json` |
| Pillole aggiuntive (S1) | Compaiono e spariscono **senza animazione** | `VolumeDialogSlidersViewBinder` |
| Rotazione, cambio di tema | Nessuna animazione: il popup si ridispone subito | — |

### Proposte (da approvare in 1.C.4)
- **Pausa della chiusura automatica col dito giù** (P). In Android 17 il timer riparte solo quando il valore cambia: se tieni il dito fermo sul cursore per 3 s, il popup si chiude sotto il dito. Proposta: timer fermo finché il dito è sul popup, poi 3 s dal rilascio. Nel prototipo si confrontano le due varianti ("Come Pixel" / "Pausa col dito").
- **Waveform: riuso dei file Lottie di AOSP** (P). I tre file JSON sono Apache 2.0 e pesano ~30 KB; servono la libreria `lottie-compose` (Apache 2.0, qualche centinaio di KB nell'APK) e la nota di licenza. Fedeltà identica al Pixel. Alternativa: 5 barre disegnate in Compose con gli stessi tempi, nessuna dipendenza ma resa solo simile (il prototipo usa questa imitazione).
- **Durata della chiusura automatica in S4:** 3 s (predefinita, come il Pixel), 5 s, 10 s. Il valore scelto passa comunque da `getRecommendedTimeoutMillis` (vedi Valori).
- **"Rimuovi animazioni" di Android** (Opzioni sviluppatore / Accessibilità): Compose scala tempi e molle con la scala delle animazioni del sistema; con scala 0 il popup compare e sparisce di colpo. Da rispettare; **non verificato** che valga anche per una `ComposeView` in una finestra overlay di un Service → verifica in 1.D.6.

### In Compose (per 1.D.4–1.D.6)
- Popup: un `Animatable(0f)` per la frazione di comparsa, animato con `spring(0.9f, 700f)`; `graphicsLayer { translationX = (1 - f) * larghezza }`. La finestra si toglie quando la frazione arriva a 0 (sostituisce `AnimatedVisibility` citato in ENGINEERING §1.B.5: con un `Animatable` la stessa molla serve per entrata, uscita e inversione). Il **primo disegno** (D5) resta il primo fotogramma dell'animazione.
- Elastico: `graphicsLayer { translationY }` di tutto il contenitore; durante il gesto `snapTo`, al rilascio `animateTo(0f, spring(0.6f, 800f))`.
- Curve a tempo: `tween(durata, easing = CubicBezierEasing(…))` con i valori della tabella.
- Molle: preferire i token quando coincidono (`MotionScheme.standard().defaultSpatialSpec()` = 700/0,9; `expressive()` *fastSpatial* = 800/0,6, *fastEffects* = 3800/1); scriverle a mano negli altri casi (1500/1).
- Ripetizione del tasto tenuto premuto: invariata (timer nostro, 400 ms poi ogni 100 ms, ENGINEERING §1.B.1); ogni passo riparte la molla del valore senza azzerare la velocità.

### Effetto sulla percezione della velocità (D5)
Con la molla di Android 17, al primo fotogramma (16 ms) il popup è entrato solo del 7% (~5 dp): è *disegnato* subito ma si *vede* davvero dopo 30–50 ms. È lo stesso comportamento del Pixel, quindi si accetta. La D5 continua a misurare il primo disegno (`service→draw`). Se in 1.E il popup sembra lento, l'alternativa è una traslazione più corta (es. 24 dp) con la stessa molla, da decidere allora.

### Non verificato (1.C.3)
| Cosa | Quando si verifica |
|---|---|
| Il Pixel di Alessandro usa i valori AOSP senza modifiche | 1.C.4: confronto a occhio tra il prototipo e il Pixel |
| "Rimuovi animazioni" rispettato dalla `ComposeView` nella finestra overlay | 1.D.6 |
| Peso reale di `lottie-compose` nell'APK (se si sceglie il riuso) | 1.D.4 |
| Fluidità delle molle sul Pad 8 Pro (frequenza dello schermo, eventuali scatti) | 1.D.6 (logcat dei fotogrammi persi o profilo GPU) |

### Fonti (1.C.3)
- Codice di SystemUI di Android 17: [LineageOS/android_frameworks_base, ramo lineage-24.2](https://github.com/LineageOS/android_frameworks_base/tree/lineage-24.2/packages/SystemUI/src/com/android/systemui/volume/dialog) (file citati nella tabella).
- Android 16 in sviluppo, per il confronto: [aosp-mirror/platform_frameworks_base](https://github.com/aosp-mirror/platform_frameworks_base) (marzo 2025).
- Token di movimento di Material 3: `StandardMotionTokens.kt` e `ExpressiveMotionTokens.kt` in [androidx/androidx](https://github.com/androidx/androidx/tree/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens); maniglia premuta: `Slider.kt` (`ThumbContent`) nello stesso repository.
- Animazione del bottom sheet: `design_bottom_sheet_slide_in.xml` / `_out.xml` e `integers.xml` in [material-components-android](https://github.com/material-components/material-components-android/tree/master/lib/java/com/google/android/material/bottomsheet/res).

---

## 1.C.3b App di configurazione (M9, D-013)

### Metodo e fonti
- **Riferimento visivo:** `riferimenti/pixel-impostazioni-suoni.jpg` (Impostazioni del Pixel di Alessandro, Android 17, tema scuro), misurato con la stessa scala di 1.C.1 (1 dp ≈ 2,24 px).
- **Conferma dal codice:** SettingsLib di Android 17 (mirror LineageOS `lineage-24.2`, `packages/SettingsLib/SettingsTheme/res/*-v36/` e `CollapsingToolbarBaseActivity/res/values-v36/`), la libreria che dà l'aspetto all'app Impostazioni. Sfondo, colore delle schede, angoli, tipografia e barra del titolo combaciano con le misure.
- **Mockup:** `mockup/configurazione.html`, copia pubblicata come Artifact privato di Alessandro: https://claude.ai/artifact/XSfWiDGmtGAQn9p928wuCE (1 px = 1 dp, palette statica di fallback, stesso schermo assunto di 1.C.2: 1280 × 854 dp). Tavole: pagina principale configurata (scuro/chiaro, orizzontale), primo avvio e servizio disattivato con C3 (scuro/chiaro, verticale), dialoghi, Diagnostica, icona.
- Legenda delle fonti come in 1.C.1: **AOSP+S** valore del codice confermato dallo screenshot; **AOSP** solo codice; **M3** standard Material 3; **P** proposta di Claude.

### Struttura
Due schermate e due dialoghi, nessuna navigazione profonda.

| Schermata | Contenuto |
|---|---|
| **Pagina principale** (si apre dall'icona e dal collegamento "Impostazioni" nella pagina del servizio in Accessibilità, `settingsActivity`, ENGINEERING §1.B.3) | Barra del titolo "Pixel Controls" → **scheda di stato** → gruppo **Configurazione** (4 voci di D-018) → gruppo **Pannello del volume** (S4) → gruppo **Informazioni** (Diagnostica, Versione) |
| **Diagnostica** | Gruppo **Servizio** (stato, ultimo collegamento, ultimo scollegamento, numero di collegamenti: ENGINEERING §1.B.4) → gruppo **Verifiche** (colori dinamici, riattivazione con un tocco C3) → nota sulla Protezione avanzata (R-7) |
| Dialogo **"Attivare Pixel Controls?"** | Prima di aprire le impostazioni di Accessibilità: cosa fare nella pagina di HyperOS e cosa l'app non fa |
| Dialogo **Chiusura automatica** | Scelta tra 3 s (predefinito), 5 s, 10 s (proposta di 1.C.3) |

**Niente procedura guidata separata al primo avvio (P).** Il gruppo Configurazione *è* l'onboarding: al primo avvio mostra le 4 voci da fare, dopo resta come promemoria e si riduce a una riga ("Configurazione completata · 4 di 4", tocco per riaprirla). Una procedura a schermate successive andrebbe comunque rifatta come elenco per D6 (servizio disattivato più tardi): una sola schermata copre entrambi i casi.

### Scheda di stato
In cima, sotto il titolo; angoli 28 dp, padding 20 dp, icona in un cerchio di 48 dp, titolo 22 sp, testo 14 sp, pulsante pieno 40 dp a destra (P, forma da `SettingsLibEntityHeader`/M3).

| Stato (ENGINEERING §1.B.4) | Colori | Testo | Pulsante |
|---|---|---|---|
| *Attivo* | `primaryContainer` / `onPrimaryContainer`, cerchio `primary` con spunta | "Pixel Controls è attivo" · "I tasti volume aprono il pannello in stile Pixel" | **Prova**: mostra il popup con le impostazioni attuali (P; utile per regolare la posizione verticale). Possibile perché app e servizio sono nello stesso processo (D-016) |
| *Abilitato ma non collegato* | `secondaryContainer` / `onSecondaryContainer`, indicatore di attesa | "Avvio del servizio…" | nessuno |
| *Non avviato* (oltre 40 s senza collegamento, B-002) | come *Disattivato* | "Il servizio non si è avviato" · "Attiva l'Avvio automatico qui sotto, poi spegni e riaccendi Pixel Controls in Accessibilità" | **Apri**: pagina di Accessibilità |
| *Disattivato* | `errorContainer` / `onErrorContainer`, cerchio `error` con "!" | "Pannello del volume disattivato" · "I tasti volume aprono il pannello di HyperOS. Attiva Pixel Controls nelle impostazioni di Accessibilità" | **Attiva**: dialogo di spiegazione, poi pagina di Accessibilità |
| *Disattivato* con C3 disponibile | come sopra | "…per esempio da un arresto forzato. Puoi riattivarlo con un tocco" | **Riattiva**: scrive `enabled_accessibility_services` (C3, D-018), mai in automatico |

Pulsante e non interruttore: un interruttore "Usa Pixel Controls" (come gli interruttori principali delle Impostazioni) farebbe pensare che l'app possa accendere e spegnere il servizio da sola, ma senza C3 non può.

### Gruppo Configurazione (onboarding, D-018)
Intestazione "Configurazione" con il conteggio a destra ("2 di 4"). Ogni voce: icona a sinistra, titolo, descrizione, azione a destra.

| # | Voce | Descrizione (da fare / fatta) | A destra | Collegamento (ENGINEERING §1.B.4) |
|---|---|---|---|---|
| 1 | Accessibilità | "Necessaria per ricevere i tasti volume" / "Attiva: Pixel Controls riceve i tasti volume" | "Attiva" (pulsante tonale 32 dp) / spunta `primary` | `ACTION_ACCESSIBILITY_SETTINGS`, prima il dialogo di spiegazione (la pagina diretta è riservata al sistema, D-033) |
| 2 | Accesso a Non disturbare | "Serve per passare alla modalità silenziosa" / "Concesso: la modalità silenziosa funziona" | "Concedi" / spunta | `ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS` |
| 3 | Batteria: Nessuna restrizione | "Info app → Risparmio batteria → Nessuna restrizione. Spunta quando hai fatto" | "Apri" + casella di spunta | `ACTION_APPLICATION_DETAILS_SETTINGS` |
| 4 | Avvio automatico | "Attiva Pixel Controls nell'elenco di HyperOS. Spunta quando hai fatto" | "Apri" + casella di spunta | `AutoStartManagementActivity`, ripiego info app |

- Le voci 1 e 2 si aggiornano da sole al ritorno nell'app (`onResume`); le 3 e 4 non sono rilevabili e la spunta la salva l'utente (DataStore).
- Icone: `accessibility_new`, `do_not_disturb_on`, `battery_full`, `restart_alt`.
- La pagina principale si rilegge a ogni ritorno in primo piano: è così che si rileva il servizio disattivato **all'apertura** (D6).

### Gruppo Pannello del volume (S4)
| Voce | Controllo | Chiave (ENGINEERING §1.B.1) |
|---|---|---|
| Chiusura automatica · "Dopo 3 secondi" | Dialogo a scelta singola: 3 s (predefinito), 5 s, 10 s; la scelta chiude il dialogo, resta solo "Annulla" (come le Impostazioni) | `auto_dismiss_ms` |
| Posizione verticale | Cursore orizzontale nella voce, grammatica degli slider delle Impostazioni (binario 16 dp, maniglia 4 × 44 dp, spazio 6 dp), etichette "In alto · Al centro · In basso" | `popup_vertical_bias` |

Il cursore è continuo; il valore si salva al rilascio. Con "Prova" si vede il risultato.

### Diagnostica
| Voce | Esempio | Note |
|---|---|---|
| Stato | "Attivo e collegato" / "Abilitato ma non collegato" / "Disattivato" | |
| Ultimo collegamento, ultimo scollegamento | "Oggi, 08:12" | Data relativa (Oggi/Ieri) poi data breve |
| Collegamenti dall'installazione | "14" | Serve a 1.E.4: un numero che cresce di notte indica che HyperOS ha chiuso e Android ha ricollegato |
| Colori dinamici | "Dal sistema: seguono lo sfondo" / "Palette statica: il sistema non fornisce colori dallo sfondo" | Esito della verifica di 1.D.1, ripetuta dall'app |
| Riattivazione con un tocco | "Disponibile: permesso WRITE_SECURE_SETTINGS concesso" / "Non disponibile. Per attivarla, dal PC: `adb shell pm grant …`" | Icona per copiare il comando (C3) |
| Nota in fondo | "Con la Protezione avanzata di Android attiva, il sistema toglie l'Accessibilità alle app che non sono strumenti di accessibilità, compresa Pixel Controls. Lasciala disattivata." | R-7. Stile *footer* delle Impostazioni (icona `info`, testo 14 sp `onSurfaceVariant`) |

Sottopagina con pulsante Indietro a cerchio (40 dp, `surfaceContainerHighest`, a 24 dp dal bordo della colonna) e titolo 24 sp (S).

### Dialogo "Attivare Pixel Controls?"
Testo proposto: «Nella pagina che si apre tocca **Pixel Controls** e attiva l'interruttore. HyperOS può chiedere una conferma: accettala. / Pixel Controls usa l'Accessibilità solo per ricevere i tasti volume: non legge lo schermo e non ha accesso a Internet.» Pulsanti "Annulla" (testo) e "Apri impostazioni" (pieno). Non è un obbligo di Google Play (l'app non è sullo store): serve perché la pagina di HyperOS mostra avvisi generici sui servizi di Accessibilità.

Se l'interruttore in HyperOS fosse grigio ("impostazioni con restrizioni", R-3: succede con gli APK installati da file, non via adb come nello spike), il dialogo aggiungerà la riga «Se l'interruttore è grigio: Info app → ⋮ → Consenti impostazioni con restrizioni». **Non verificato** su HyperOS 4 → 1.D.7, solo se serve.

### Misure e colori
| Elemento | Valore | Fonte |
|---|---|---|
| Sfondo della pagina | `surfaceContainer` | AOSP+S (`colorBackground` in `themes_expressive.xml`; `#131B1D` misurato = `#131B1C` della palette) |
| Schede delle voci | `surfaceBright`; premuta `surfaceContainerHigh` | AOSP+S (`settingslib_round_background*`; `#252D2F` misurato ≈ `#242E30`) |
| Angoli dei gruppi | esterni **20 dp**, interni **4 dp** | AOSP+S (`settingslib_preference_corner_radius` = 20 dp) |
| Spazio tra le voci | **2 dp** | S (5 px) |
| Margine laterale delle schede | 16 dp; colonna larga al massimo **720 dp**, centrata | S per il telefono; 720 dp P per il tablet |
| Padding delle voci | 16 dp; altezza minima 72 dp con due righe | AOSP+S (`space_small1`; voce misurata 73 dp) |
| Titolo della voce | `titleMedium` 16 sp / 24 sp, peso 500, `onSurface` | AOSP (`PreferenceTitle`) |
| Descrizione | `bodyMedium` 14 sp / 20 sp, `onSurfaceVariant` | AOSP (`PreferenceSummary`) |
| Intestazione di gruppo | 14 sp peso 500, `primary`, 24 dp sopra e 8 dp sotto | AOSP (`preference_category_title` = `materialColorPrimary`), spaziatura P |
| Barra del titolo (pagina principale) | grande **36 sp**, ridotta **22 sp**; margine sinistro 24 dp, inferiore 32 dp | AOSP (`SettingsLibCollapsingToolbarTitle.Expanded/Collapsed`) |
| Barra del titolo (sottopagine) | Indietro 40 dp a cerchio `surfaceContainerHighest`, titolo 24 sp | S (88 px; colore `#1E282A` = `surfaceContainerHighest`) |
| Dialoghi | angoli 28 dp, `surfaceContainerHigh`, padding 24 dp, titolo 24 sp, scrim 32% | M3 |
| Pulsanti | pieni 40 dp, tonali 32 dp nelle voci | M3 |
| Icone | Material Symbols Rounded 24 dp, `onSurfaceVariant` | come 1.C.1 |

Ruoli in più rispetto a 1.C.1, palette statica di fallback (Tonal Spot 2025, `#9DCFD8`):

| Ruolo | Scuro | Chiaro |
|---|---|---|
| `surfaceContainer` (sfondo) | `#131B1C` | `#E8EFF1` |
| `surfaceBright` (schede) | `#242E30` | `#F6FAFB` |
| `surfaceContainerHigh` (dialoghi, voce premuta) | `#192122` | `#E1EAEB` |
| `primaryContainer` / `onPrimaryContainer` | `#265961` / `#B9ECF5` | `#A9EEFA` / `#015B65` |
| `secondaryContainer` / `onSecondaryContainer` | `#273F43` / `#AAC4C9` | `#CDE7EC` / `#3E565A` |
| `error` / `onError` | `#FA746F` / `#490006` | `#A83836` / `#FFF7F6` |
| `errorContainer` / `onErrorContainer` | `#871F21` / `#FF9993` | `#FA746F` / `#6E0A12` |

In Compose (1.D.7): `LargeTopAppBar` (o `LargeFlexibleTopAppBar` di M3 Expressive) con `exitUntilCollapsedScrollBehavior`; voci come `ListItem` dentro `Surface` con forma calcolata dalla posizione nel gruppo (prima, in mezzo, ultima, sola); nessuna libreria `androidx.preference` (è per le View, non per Compose). Colori dallo stesso `ColorScheme` del pannello (1.D.1): l'app e il pannello seguono insieme Dynamic Color e il tema.

### Testi e lingua
- **Proposta (P):** stringhe di base in **inglese** (`res/values/`) più traduzione **italiana** (`res/values-it/`). Il tablet è in italiano e vede l'italiano; l'inglese è coerente con D-007 (codice e README in inglese) e con le convenzioni Android. Alternativa: solo italiano, metà del lavoro sui testi.
- Descrizione del servizio in Accessibilità (`accessibility_service_description`, ENGINEERING §1.B.3):
  - EN: "Shows the Pixel-style volume panel when you press the volume keys. Pixel Controls only filters the volume keys: it doesn't read the screen and has no internet access."
  - IT: «Mostra il pannello del volume in stile Pixel quando premi i tasti volume. Pixel Controls filtra solo i tasti volume: non legge lo schermo e non ha accesso a Internet.»

### Icona dell'app (M9)
Proposta (P): icona adattiva con la **pillola del popup** (contenitore, binario, riempimento e maniglia) su fondo `primary` chiaro (T40), più il livello **monocromatico** per le icone a tema (Android 13+, Lawnchair le usa). Nel mockup §5. In 1.D.7 si disegna come VectorDrawable (`ic_launcher_foreground`, `ic_launcher_monochrome`), al posto dell'icona del template.

### Proposte da approvare in 1.C.4
1. Una pagina principale con la configurazione dentro, niente procedura guidata separata.
2. Scheda di stato con pulsante (Attiva / Riattiva / Prova) invece di un interruttore.
3. Gruppo Configurazione che si riduce a una riga quando è completo.
4. Pulsante "Prova" nella scheda di stato.
5. Colonna larga al massimo 720 dp anche in orizzontale (le Impostazioni del Pixel Tablet usano due riquadri affiancati, inutili con due sole schermate).
6. Dialogo di spiegazione prima dell'Accessibilità.
7. Stringhe in inglese + italiano.
8. Icona dell'app.

### Non verificato (1.C.3b)
| Cosa | Quando si verifica |
|---|---|
| Tema chiaro delle Impostazioni del Pixel (nessuno screenshot): stessi ruoli del codice, colori dalla palette | 1.C.4, confronto con il Pixel di Alessandro in tema chiaro |
| `ACTION_ACCESSIBILITY_DETAILS_SETTINGS` apre la pagina del nostro servizio su HyperOS | 1.D.7 (già in ENGINEERING §1.B.3) |
| Avvisi di HyperOS 4 all'attivazione del servizio (testo, eventuale attesa) | 1.D.7, prima installazione |
| "Impostazioni con restrizioni" per un APK installato da file | 1.D.7, solo se si installa così |
| `errorContainer` chiaro della palette 2025 (`#FA746F`) troppo acceso per una scheda grande | 1.C.4, a occhio |

### Fonti (1.C.3b)
- `riferimenti/pixel-impostazioni-suoni.jpg` (misure con script Python, 2026-12-16).
- SettingsLib di Android 17: [LineageOS/android_frameworks_base, ramo lineage-24.2, packages/SettingsLib](https://github.com/LineageOS/android_frameworks_base/tree/lineage-24.2/packages/SettingsLib): `SettingsTheme/res/values-v36/dimens.xml`, `styles_expressive.xml`, `themes_expressive.xml`, `colors.xml`; `drawable-v36/settingslib_round_background*.xml`; `color-v36/settingslib_preference_bg_color.xml`; `CollapsingToolbarBaseActivity/res/values-v36/`.
- Palette: `@material/material-color-utilities` 0.4.0, `SchemeTonalSpot` 2025, sorgente `#9DCFD8` (ruoli `surfaceContainer`, `surfaceBright`, `primaryContainer`, `errorContainer` aggiunti a quelli di 1.C.1).
