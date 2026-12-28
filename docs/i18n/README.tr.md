# LugTone — Davul Kulakçık Perde Akortcusu ve Üst Ton Ekolayzeri

**LugTone** (`com.northfield.lugtone`), Kotlin, Jetpack Compose ve Material 3 ile oluşturulmuş hassas akustik davul derisi akort çalışma tezgahıdır.

## Öne Çıkanlar
- **Radyal Dairesel Davul Derisi Kulakçık Haritası Çalışma Tezgahı:** Gergi pimi başına canlı Hz\'leri, hedef halkayı ve animasyonlu yıldız desen tork oklarını çizen interaktif 4/6/8/10/12 kulakçıklı çokgen radar.
- **Geçişli Kapılı Bessel Modu DSP:** Parabolik enterpolasyonlu FFT + Goertzel iyileştirmesi, kullanıcı kilitli bir frekans bandı içinde dairesel membran `(0,1)` merkez temelini kulakçık kenarı `(1,1)` perdesinden ayırarak gergi pimleri yakınında frekans atlamasını önler.
- **Hassas Dokunsal Kilit Darbesi ve Uygulama Kısayolları:** Bir kulakçık hedefin `±0.5 Hz` içinde kilitlendiğinde dokunsal darbe, ayrıca Snare, Tom ve Kick için hızlı başlatma kısayolları ve bir Jetpack Glance ana ekran widget\'ı.
- **Kit Matrisi ve Müzikal Aralık Aralıkları:** CSV ve markalı PDF akort kartı dışa aktarımı ile Snare, Kick ve Tom\'larda Batter-rezonans Hz oranları, yarım ton deltaları ve kit genelinde aralık aralığı.
- **İsteğe Bağlı Pro Özellikler:** Play Billing v8 (`3,99 $/ay`, `24,99 $/yıl`, `49,99 $` ömür boyu), Firebase AI Logic (`gemini-2.5-flash`) çok modlu davul derisi ve vızıltı danışmanı ve isteğe bağlı kiracı izoleli Cloud Firestore Kit Kasası senkronizasyonu.

## Oluştur ve Doğrula
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew bundleRelease
```

## Gizlilik ve Lisans
- Sıfır reklam, sıfır zorunlu oturum açma, sıfır mikrofon ses depolama. Bkz. [PRIVACY_POLICY.md](PRIVACY_POLICY.md).
- [Apache License 2.0](LICENSE) altında lisanslanmıştır.