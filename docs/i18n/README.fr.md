# LugTone — Accordeur de Batterie & Égaliseur d'Harmoniques

**LugTone** (`com.northfield.lugtone`) est un atelier de réglage acoustique de peaux de tambour de précision construit avec Kotlin, Jetpack Compose et Material 3.

## Points Clés
- **Atelier radial de cartographie des tirants :** Radar polygonal interactif de 4/6/8/10/12 tirants affichant les Hz en temps réel par vis de tension, anneau cible et flèches de serrage en étoile animées.
- **DSP Bessel à porte transitoire :** FFT interpolée + raffinement Goertzel pour séparer la fondamentale centrale de membrane circulaire `(0,1)` du ton de bord `(1,1)` dans une bande de fréquence verrouillée — évitant les sauts de fréquence près des vis.
- **Impulsion haptique de précision & Raccourcis :** Impulsion tactile lorsqu'un tirant se verrouille à `±0.5 Hz` de la cible, plus des raccourcis pour Caisse claire, Tom et Grosse caisse et un widget d'écran d'accueil Jetpack Glance.
- **Matrice de kits et intervalles musicaux :** Ratios Hz frappe/résonante, deltas en demi-tons et espacement des intervalles sur tout le kit, avec export CSV et fiche PDF personnalisée.
- **Fonctionnalités Pro optionnelles :** Play Billing v8 (`3,99 $/mois`, `24,99 $/an`, `49,99 $` à vie), Firebase AI Logic (`gemini-2.5-flash`) et synchronisation cloud optionnelle (Cloud Firestore Kit Vault).

## Compilation & Vérification
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Confidentialité & Licence
- Zéro publicité, zéro connexion obligatoire, zéro stockage audio micro. Voir [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md).
- Distribué sous [Licence Apache 2.0](LICENSE).
