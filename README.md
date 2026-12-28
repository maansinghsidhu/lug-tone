# LugTone — Drum Lug Pitch Tuner & Overtone Equalizer

**LugTone** (`com.northfield.lugtone`) is a precision acoustic drumhead tuning workbench built with Kotlin, Jetpack Compose, and Material 3.

## Highlights
- **Radial Circular Drumhead Lug-Map Workbench:** Interactive 4/6/8/10/12-lug polygon radar plotting live Hz per tension rod, target ring, and animated star-pattern torque arrows.
- **Transient-Gated Bessel Mode DSP:** Parabolic-interpolated FFT + Goertzel refinement separates circular-membrane `(0,1)` center fundamental from `(1,1)` lug-edge pitch inside a user-locked frequency band—preventing frequency jumping near tension rods.
- **Precision Haptic Lock Pulse & App Shortcuts:** Tactile pulse when a lug locks within `±0.5 Hz` of target, plus quick-launch shortcuts for Snare, Tom, and Kick and a Jetpack Glance home screen widget.
- **Kit Matrix & Musical Interval Spacing:** Batter-to-resonant Hz ratios, semitone deltas, and kit-wide interval spacing across Snare, Kick, and Toms, with CSV and branded PDF tuning card export.
- **Optional Pro Capabilities:** Play Billing v8 (`$3.99/mo`, `$24.99/yr`, `$49.99` lifetime), Firebase AI Logic (`gemini-2.5-flash`) multimodal drumhead & buzz advisor, and optional tenant-isolated Cloud Firestore Kit Vault sync.

## Build & Verify
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Privacy & License
- Zero ads, zero forced sign-in, zero microphone audio storage. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
- Licensed under the [Apache License 2.0](LICENSE).
