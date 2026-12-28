# Informativa sulla privacy — LugTone

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK  
**ID pacchetto:** `com.northfield.lugtone`

## 1. Elaborazione acustica local-first (Nessuna memorizzazione di registrazioni audio)
LugTone accede al microfono del tuo dispositivo (`android.permission.RECORD_AUDIO`) esclusivamente in tempo reale quando avvii l'ascolto sul banco di lavoro radiale della pelle. I campioni audio vengono elaborati rigorosamente nella memoria volatile del dispositivo utilizzando il nostro motore DSP FFT e Goertzel con gate dei transienti per calcolare le frequenze fondamentali `(0,1)` e del bordo del tirante `(1,1)`. **LugTone non registra, archivia o carica mai l'audio grezzo del microfono.**

## 2. Archiviazione offline
Tutti i profili dei kit di batteria, gli obiettivi Hz battente e risonante, le misurazioni dei tiranti e i registri della deriva di tensione dell'usura delle pelli sono memorizzati localmente sul tuo dispositivo tramite Android Room e DataStore. Puoi esportare o eliminare i tuoi dati locali in qualsiasi momento.

## 3. Accesso Google opzionale e sincronizzazione Cloud Kit Vault (Pro)
L'accesso con Google tramite Android Credential Manager e Firebase Authentication (isolato per tenant sotto `fleet-04-maani`) è **al 100% opzionale** e non è mai richiesto per accordare la batteria offline. Se scegli di accedere e abilitare la sincronizzazione Cloud Kit Vault, il tuo ID utente, i metadati del profilo e i record salvati di kit/fusto/deriva vengono memorizzati nel tuo percorso Cloud Firestore privato e associato al tenant (`/users/{uid}/...`).

## 4. Consulente IA opzionale per pelli e rullante (Pro)
Quando richiami il consulente acustico IA Pro con una foto selezionata dal selettore foto di Android e il JSON degli Hz misurati del fusto, quell'immagine e il riepilogo strutturato dell'accordatura del fusto vengono inviati in modo sicuro tramite HTTPS a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per generare obiettivi di accordatura e diagnosi del fruscio. Le foto non vengono mai accessibili in background.

## 5. Google Play Billing
Gli abbonamenti in-app e gli sblocchi a vita (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) sono elaborati esclusivamente da Google Play Billing. Northfield Software LTD non raccoglie né memorizza i dettagli delle carte di pagamento.

## 6. Contatti e richieste di cancellazione
Per richiedere la cancellazione dell'account cloud o dei dati sincronizzati, invia un'email a `maanindersinghsidhu@gmail.com` con oggetto `LugTone Data Deletion`.