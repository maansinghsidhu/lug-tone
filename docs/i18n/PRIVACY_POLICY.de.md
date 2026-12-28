# Datenschutzrichtlinie — LugTone

**Gültigkeitsdatum:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse:** 89 Queens Head Road, Birmingham, UK  
**Paket-ID:** `com.northfield.lugtone`

## 1. Lokaler akustischer Betrieb (Keine Audioaufzeichnungsspeicherung)
LugTone greift ausschließlich in Echtzeit auf Ihr Gerätemikrofon (`android.permission.RECORD_AUDIO`) zu, wenn Sie mit dem Zuhören auf dem radialen Fell-Workbench beginnen. Audiosamples werden strikt im flüchtigen Gerätespeicher mit unserer transienten-gefilterten FFT- und Goertzel-DSP-Engine verarbeitet, um Grundton `(0,1)` und Schraubenrand `(1,1)` Frequenzen zu berechnen. **LugTone zeichnet rohes Mikrofon-Audio niemals auf, speichert oder lädt es hoch.**

## 2. Offline-Speicherung
Alle Drum-Kit-Profile, Schlag- und Resonanz-Hz-Ziele, Schraubenmessungen und Fellverschleiß-Spannungsdriftprotokolle werden lokal auf Ihrem Gerät über Android Room und DataStore gespeichert. Sie können Ihre lokalen Daten jederzeit exportieren oder löschen.

## 3. Optionale Google-Anmeldung & Cloud-Kit-Tresor-Synchronisation (Pro)
Die Anmeldung mit Google über den Android Credential Manager und Firebase Authentication (mandantenisoliert unter `fleet-04-maani`) ist **zu 100 % optional** und niemals erforderlich, um Drums offline zu stimmen. Wenn Sie sich anmelden und die Cloud-Kit-Tresor-Synchronisation aktivieren, werden Ihre Benutzer-ID, Anzeigemetadaten und Ihre gespeicherten Kit-/Kessel-/Drift-Datensätze in Ihrem privaten, mandantenbezogenen Cloud Firestore-Pfad (`/users/{uid}/...`) gespeichert.

## 4. Optionaler KI-Fell- & Snare-Berater (Pro)
Wenn Sie den Pro KI-Akustikberater mit einem aus dem Android-Foto-Aussteller ausgewählten Foto und Ihren gemessenen Kessel-Hz-JSON aufrufen, werden dieses Bild und die strukturierte Kesselstimmungszusammenfassung sicher über HTTPS an Firebase AI Logic (`gemini-2.5-flash`) gesendet, ausschließlich um Stimmziele und Rasseldiaagnosen zu generieren. Auf Fotos wird im Hintergrund niemals zugegriffen.

## 5. Google Play Billing
In-App-Abonnements und Lebenszeit-Freischaltungen (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD sammelt oder speichert keine Zahlungskartendetails.

## 6. Kontakt & Löschungsanfragen
Um die Löschung von Cloud-Konten oder synchronisierten Daten zu beantragen, senden Sie eine E-Mail an `maanindersinghsidhu@gmail.com` mit dem Betreff `LugTone Data Deletion`.