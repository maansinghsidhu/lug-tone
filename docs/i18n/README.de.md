# LugTone — Drum-Stimmschrauben-Tuner & Obertöne-Equalizer

**LugTone** (`com.northfield.lugtone`) ist eine präzise akustische Trommelfell-Stimm-Werkbank, entwickelt mit Kotlin, Jetpack Compose und Material 3.

## Höhepunkte
- **Radikales kreisförmiges Trommelfell-Stimmschrauben-Workbench:** Interaktives 4/6/8/10/12-Schrauben-Polygon-Radar, das Live-Hz pro Stimmschraube, Zielring und animierte Stern-Muster-Drehmomentpfeile anzeigt.
- **Transienten-gefilterter Bessel-Modus-DSP:** Parabolisch interpolierte FFT + Goertzel-Verfeinerung trennt den Grundton der Kreis membran `(0,1)` vom Schraubenrand `(1,1)` innerhalb eines benutzersperrten Frequenzbands — verhindert Frequenzsprünge in Schraubennähe.
- **Präziser haptischer Einrastimpuls & App-Verknüpfungen:** Taktiler Puls, wenn eine Schraube innerhalb von `±0,5 Hz` des Ziels einrastet, sowie Schnellstart-Verknüpfungen für Snare, Tom und Kick und ein Jetpack Glance Startbildschirm-Widget.
- **Kit-Matrix & Musikalischer Intervallabstand:** Schlag-zu-Resonanz-Hz-Verhältnisse, Halbton-Deltas und kit-weite Intervallabstände über Snare, Kick und Toms, mit CSV- und markenbezogenem PDF-Stimmkarten-Export.
- **Optionale Pro-Funktionen:** Play Billing v8 (`3,99 $/Mo`, `24,99 $/Jahr`, `49,99 $` Lebenszeit), Firebase AI Logic (`gemini-2.5-flash`) multimodaler Fell- & Rasselberater sowie optionaler mandantenisolierter Cloud Firestore Kit Vault-Sync.

## Bauen & Verifizieren
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Datenschutz & Lizenz
- Keine Werbung, kein erzwungener Login, keine Mikrofon-Audio-Speicherung. Siehe [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md).
- Lizensiert unter der [Apache License 2.0](LICENSE).