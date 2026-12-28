# LugTone — Penala Pitch Lug Drum & Equalizer Overtone

**LugTone** (`com.northfield.lugtone`) adalah meja kerja penyetelan drumhead akustik presisi yang dibuat dengan Kotlin, Jetpack Compose, dan Material 3.

## Sorotan
- **Meja Kerja Peta Lug Drumhead Sirkular Radial:** Radar poligon interaktif 4/6/8/10/12-lug yang memetakan Hz langsung per baut ketegangan, cincin target, dan panah torsi pola bintang animasi.
- **DSP Mode Bessel Bergerbang Transien:** FFT terinterpolasi parabolik + penyempurnaan Goertzel memisahkan fundamental pusat `(0,1)` membran sirkular dari pitch tepi lug `(1,1)` di dalam pita frekuensi yang dikunci pengguna—mencegah lompatan frekuensi di dekat baut ketegangan.
- **Denyut Pengunci Haptik Presisi & Pintasan Aplikasi:** Denyut taktil saat lug terkunci dalam `±0,5 Hz` dari target, ditambah pintasan peluncuran cepat untuk Snare, Tom, dan Kick serta widget layar beranda Jetpack Glance.
- **Matriks Kit & Spasi Interval Musik:** Rasio Hz batter-ke-resonan, delta semitone, dan spasi interval seluruh kit di Snare, Kick, dan Tom, dengan ekspor kartu penyetelan CSV dan PDF bermerek.
- **Kemampuan Pro Opsional:** Play Billing v8 (`$3,99/bln`, `$24,99/thn`, `$49,99` permanen), Firebase AI Logic (`gemini-2.5-flash`) penasihat drumhead & dengung multimodal, dan sinkronisasi Cloud Firestore Kit Vault terisolasi penyewa opsional.

## Bangun & Verifikasi
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Privasi & Lisensi
- Nol iklan, nol login paksa, nol penyimpanan audio mikrofon. Lihat [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
- Dilisensikan di bawah [Apache License 2.0](LICENSE).