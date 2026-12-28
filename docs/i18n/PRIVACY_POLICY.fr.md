# Politique de Confidentialité — LugTone

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**ID du Package :** `com.northfield.lugtone`

## 1. Traitement acoustique local (Zéro stockage d'enregistrements audio)
LugTone accède au microphone de votre appareil (`android.permission.RECORD_AUDIO`) exclusivement en temps réel lorsque vous lancez l'écoute dans l'atelier radial. Les échantillons audio sont traités strictement dans la mémoire volatile de l'appareil à l'aide de notre moteur DSP FFT à porte transitoire et Goertzel pour calculer les fréquences fondamentale `(0,1)` et de bord de tirant `(1,1)`. **LugTone n'enregistre, ne stocke et ne télécharge jamais d'audio brut du microphone.**

## 2. Stockage hors-ligne
Tous les profils de kits de batterie, cibles de Hz de frappe et résonante, mesures de tirants et journaux de dérive de tension sont stockés localement sur votre appareil à l'aide d'Android Room et DataStore. Vous pouvez exporter ou supprimer vos données locales à tout moment.

## 3. Connexion Google optionnelle et synchronisation Cloud (Pro)
Se connecter avec Google via Android Credential Manager et Firebase Authentication (isolé par locataire sous `fleet-04-maani`) est **100% optionnel** et jamais requis pour accorder vos tambours hors-ligne. Si vous choisissez de vous connecter et d'activer la synchronisation Cloud (Cloud Kit Vault Sync), votre ID utilisateur, vos métadonnées d'affichage et vos enregistrements sont stockés dans votre chemin Cloud Firestore privé (`/users/{uid}/...`).

## 4. Conseiller acoustique IA optionnel (Pro)
Lorsque vous invoquez le Conseiller Acoustique IA Pro avec une photo sélectionnée depuis Android Photo Picker et le résumé des Hz de votre fût, cette image et le résumé d'accordage sont envoyés en toute sécurité via HTTPS vers Firebase AI Logic (`gemini-2.5-flash`) uniquement pour générer des cibles d'accordage et des diagnostics de bourdonnement. Les photos ne sont jamais consultées en arrière-plan.

## 5. Google Play Billing
Les abonnements intégrés et achats définitifs (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) sont traités exclusivement par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke de détails de cartes de paiement.

## 6. Contact et demandes de suppression
Pour demander la suppression de votre compte cloud ou des données synchronisées, envoyez un e-mail à `maanindersinghsidhu@gmail.com` avec l'objet `LugTone Data Deletion`.
