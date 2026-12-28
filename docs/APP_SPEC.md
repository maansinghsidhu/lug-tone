# LugTone (`lug-tone`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #77 of 150 (Wave 3 · Position #17/30)
- **Package ID:** `com.northfield.lugtone`
- **Google Play Title (`<= 30` chars):** `LugTone: Drum Lug Pitch Tuner`
- **Cluster & Pillar:** `B4` — Audio DSP, Acoustic Physics, Timegrapher, Bioacoustics & Signal Labs (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `lug-tone-505ep`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `lug-tone`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lug-tone`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Lug-to-lug drumhead overtone equalizer & studio kit tuning memory bank
- **Competitor Gap Verified:** Drumtune PRO, Drum Tuner EZ, and Harmonic Tuner draw complaints for deactivating outer-lug tuning after 7-day trials, frequency-hopping between shell fundamental and lug overtone near tension rods, and lacking guided star-pattern lug balancing.
- **Primary ASO Keyword:** `drum tuner lug pitch`
- **Secondary ASO Keywords:** `drumhead overtone equalizer`, `snare tom tuning app`, `drum kit pitch log`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Radial Circular Drumhead Lug-Map Workbench**
- **Design Archetype:** Anodized Chrome & Maple Shell Hardware
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F5F3EE` · Dark Surface: `#131417`
  - Primary Accent: `#D4511E` · Secondary Accent: `#3B7A57`
- **Typography Pairing:** Syne + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive 4-to-12-lug radial drumhead polygon radar showing live Hz per tension rod, target ring, and animated star-pattern torque arrows
- **Native Android Superpower:** Precision Haptic Lock Pulse when Lug Reaches +/-0.5 Hz of Target + Quick-Launch App Shortcuts per Shell (Snare / Tom / Kick)
- **Permissions Policy:** `android.permission.RECORD_AUDIO`

## 3. Core Pure-Kotlin Domain Engine
Transient-gated Goertzel + parabolic-interpolated FFT isolating circular-membrane Bessel modes (0,1 center fundamental vs. 1,1 lug-edge pitch) inside a user-locked band, computing batter-to-resonant Hz ratio and kit-wide musical interval spacing.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline full lug-to-lug pitch equalizer (4/6/8/10/12 lugs) and center fundamental meter with zero trial lockouts or ads
- Animated star-pattern lug tightening guide with frequency-band lock to stop fundamental/overtone jumping
- Single full drum kit tuning bank (Snare, Kick, 3 Toms) with batter & resonant Hz target memory
- Basic plain-text & CSV kit tuning sheet share for studio techs

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`lugtone_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`lugtone_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`lugtone_pro_lifetime`): `$49.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) genre target-Hz generator and acoustic overtone/buzz troubleshooting
- Multi-device kit vault & drum-tech sync via Firebase Auth (Google Sign-In) and Named Cloud Firestore DB
- Branded studio/backline PDF drum-kit tuning card and stage-plot CSV export
- Unlimited kit & venue profiles, head-wear tension drift logs, and pro batter/reso interval comparison matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal drumhead & snare-ring advisor via Firebase AI Logic (gemini-2.5-flash): analyze kit/head photos from Photo Picker + measured shell Hz JSON to suggest exact batter/reso target Hz by genre (bebop, modern rock, dry studio) and stop sympathetic buzz.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`drum_kits`, `shell_tunings`, `head_change_logs`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-radial-lug-pitch-clear.yaml`
- `.maestro/02-star-pattern-lug-sequence.yaml`
- `.maestro/03-kit-interval-preset-save.yaml`
