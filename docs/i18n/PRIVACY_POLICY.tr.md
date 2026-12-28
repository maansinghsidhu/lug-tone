# Gizlilik Politikası — LugTone

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adres:** 89 Queens Head Road, Birmingham, UK  
**Paket Kimliği:** `com.northfield.lugtone`

## 1. Yerel Odaklı Akustik İşleme (Sıfır Ses Kayıt Depolama)
LugTone, Radyal Davul Derisi Çalışma Tezgahında dinlemeye başladığınızda cihazınızın mikrofonuna (`android.permission.RECORD_AUDIO`) yalnızca gerçek zamanlı olarak erişir. Ses örnekleri, fundamental `(0,1)` ve kulakçık kenarı `(1,1)` frekanslarını hesaplamak için geçişli kapılı FFT ve Goertzel DSP motorumuz kullanılarak katı bir şekilde uçucu cihaz belleğinde işlenir. **LugTone ham mikrofon sesini asla kaydetmez, depolamaz veya yüklemez.**

## 2. Çevrimdışı Depolama
Tüm davul kiti profilleri, batter ve rezonans Hz hedefleri, kulakçık ölçümleri ve deri aşınma gerginlik kayıtları Android Room ve DataStore kullanılarak cihazınızda yerel olarak saklanır. Yerel verilerinizi istediğiniz zaman dışa aktarabilir veya silebilirsiniz.

## 3. İsteğe Bağlı Google ile Giriş ve Bulut Kit Kasası Senkronizasyonu (Pro)
Android Credential Manager ve Firebase Kimlik Doğrulaması (`fleet-04-maani` altında kiracı izoleli) aracılığıyla Google ile oturum açmak **%100 isteğe bağlıdır** ve davulları çevrimdışı akort etmek için asla gerekli değildir. Oturum açmayı ve Bulut Kit Kasası Senkronizasyonunu etkinleştirmeyi seçerseniz, kullanıcı kimliğiniz, görünüm meta verileriniz ve kaydedilen kit/kabuk/kayma kayıtlarınız özel, kiracı kapsamlı Cloud Firestore yolunuzda (`/users/{uid}/...`) saklanır.

## 4. İsteğe Bağli Yapay Zeka Davul Derisi ve Snare Danışmanı (Pro)
Android Fotoğraf Seçicisi\'nden seçilen bir fotoğrafla ve ölçülen kabuk Hz özetinizle Pro Akustik Yapay Zeka Danışmanını çağırdığınızda, bu görüntü ve yapılandırılmış kabuk akort özeti, yalnızca akort hedefleri ve vızıltı teşhisleri oluşturmak üzere HTTPS üzerinden Firebase AI Logic\'e (`gemini-2.5-flash`) güvenli bir şekilde gönderilir. Fotoğraflara arka planda asla erişilmez.

## 5. Google Play Faturalandırma
Uygulama içi abonelikler ve ömür boyu kilit açmalar (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) münhasıran Google Play Faturalandırma tarafından işlenir. Northfield Software LTD ödeme kartı detaylarını toplamaz veya saklamaz.

## 6. İletişim ve Silme Talepleri
Bulut hesabının veya senkronize edilen verilerin silinmesini istemek için `LugTone Data Deletion` konu başlığıyla `maanindersinghsidhu@gmail.com` adresine e-posta gönderin.