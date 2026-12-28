# Privacy Policy — LugTone

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Package ID:** `com.northfield.lugtone`

## 1. Local-First Acoustic Processing (Zero Audio Recording Storage)
LugTone accesses your device microphone (`android.permission.RECORD_AUDIO`) exclusively in real time when you start listening on the Radial Drumhead Workbench. Audio samples are processed strictly in volatile device memory using our transient-gated FFT and Goertzel DSP engine to compute fundamental `(0,1)` and lug-edge `(1,1)` frequencies. **LugTone never records, stores, or uploads raw microphone audio.**

## 2. Offline Storage
All drum kit profiles, batter and resonant Hz targets, lug measurements, and head-wear tension drift logs are stored locally on your device using Android Room and DataStore. You may export or delete your local data at any time.

## 3. Optional Google Sign-In & Cloud Kit Vault Sync (Pro)
Signing in with Google via Android Credential Manager and Firebase Authentication (tenant-isolated under `fleet-04-maani`) is **100% optional** and never required to tune drums offline. If you choose to sign in and enable Cloud Kit Vault Sync, your user ID, display metadata, and your saved kit/shell/drift records are stored in your private, tenant-scoped Cloud Firestore path (`/users/{uid}/...`).

## 4. Optional AI Drumhead & Snare Advisor (Pro)
When you invoke the Pro AI Acoustic Advisor with a photo selected from Android Photo Picker and your measured shell Hz JSON, that image and structured shell tuning summary are sent securely over HTTPS to Firebase AI Logic (`gemini-2.5-flash`) solely to generate tuning targets and buzz diagnostics. Photos are never accessed in the background.

## 5. Google Play Billing
In-app subscriptions and lifetime unlocks (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) are processed exclusively by Google Play Billing. Northfield Software LTD does not collect or store payment card details.

## 6. Contact & Deletion Requests
To request cloud account or synced data deletion, email `maanindersinghsidhu@gmail.com` with subject `LugTone Data Deletion`.
