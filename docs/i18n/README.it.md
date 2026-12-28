# LugTone — Accordatore tiranti per batteria & equalizzatore di armonici

**LugTone** (`com.northfield.lugtone`) è un banco di lavoro acustico di precisione per l'accordatura delle pelli di batteria, realizzato con Kotlin, Jetpack Compose e Material 3.

## Punti salienti
- **Banco di lavoro radiale con mappa circolare dei tiranti:** Radar poligonale interattivo a 4/6/8/10/12 tiranti che traccia gli Hz live per ciascun tirante, anello target e frecce di serraggio a stella animate.
- **DSP in modo Bessel con gate dei transienti:** FFT interpolata parabolica + perfezionamento Goertzel per separare il fondamentale centrale della membrana circolare `(0,1)` dal bordo del tirante `(1,1)` all'interno di una banda di frequenza bloccata dall'utente, prevenendo salti di frequenza vicino ai tiranti.
- **Impulso aptico di blocco di precisione & scorciatoie app:** Impulso tattile quando un tirante si blocca entro `±0,5 Hz` dal target, oltre a scorciatoie di avvio rapido per rullante, tom e cassa e widget Glance per la schermata iniziale.
- **Matrice kit & spaziatura intervalli musicali:** Rapporti Hz battente/risonante, delta in semitoni e spaziatura degli intervalli per kit su rullante, cassa e tom, con esportazione in CSV e scheda PDF brandizzata.
- **Funzionalità Pro opzionali:** Play Billing v8 (`3,99 $/mese`, `24,99 $/anno`, `49,99 $` a vita), Firebase AI Logic (`gemini-2.5-flash`) consulente multimodale per pelli e fruscii, e sincronizzazione cloud Firestore Kit Vault opzionale e isolata per tenant.

## Compilazione e verifica
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Privacy e licenza
- Zero pubblicità, nessun login obbligatorio, nessuna memorizzazione dell'audio del microfono. Vedi [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md).
- Concesso in licenza sotto [Apache License 2.0](LICENSE).