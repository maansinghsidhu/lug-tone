# Kebijakan Privasi — LugTone

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Alamat:** 89 Queens Head Road, Birmingham, UK  
**ID Paket:** `com.northfield.lugtone`

## 1. Pemrosesan Akustik Lokal-Pertama (Penyimpanan Perekaman Nol Audio)
LugTone mengakses mikrofon perangkat Anda (`android.permission.RECORD_AUDIO`) secara eksklusif secara real time saat Anda mulai mendengarkan di Meja Kerja Drumhead Radial. Sampel audio diproses secara ketat di memori perangkat volatil menggunakan mesin DSP FFT dan Goertzel bergerbang transien kami untuk menghitung frekuensi fundamental `(0,1)` dan tepi lug `(1,1)`. **LugTone tidak pernah merekam, menyimpan, atau mengunggah audio mikrofon mentah.**

## 2. Penyimpanan Offline
Semua profil kit drum, target Hz batter dan resonan, pengukuran lug, dan catatan pergeseran ketegangan keausan kepala disimpan secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Anda dapat mengekspor atau menghapus data lokal Anda kapan saja.

## 3. Masuk Google Opsional & Sinkronisasi Vault Kit Cloud (Pro)
Masuk dengan Google melalui Android Credential Manager dan Autentikasi Firebase (terisolasi penyewa di bawah `fleet-04-maani`) adalah **100% opsional** dan tidak pernah diperlukan untuk menyetel drum secara offline. Jika Anda memilih untuk masuk dan mengaktifkan Sinkronisasi Vault Kit Cloud, ID pengguna, metadata tampilan, dan catatan kit/shell/pergeseran yang disimpan disimpan di jalur Cloud Firestore pribadi dan terlingkup penyewa Anda (`/users/{uid}/...`).

## 4. Penasihat Drumhead & Snare AI Opsional (Pro)
Saat Anda memanggil Penasihat Akustik AI Pro dengan foto yang dipilih dari Pemilih Foto Android dan ringkasan penyetelan shell terukur Anda, gambar dan ringkasan penyetelan shell terstruktur tersebut dikirim dengan aman melalui HTTPS ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk menghasilkan target penyetelan dan diagnostik dengung. Foto tidak pernah diakses di latar belakang.

## 5. Google Play Billing
Langganan dalam aplikasi dan pembukaan permanen (`lugtone_pro_monthly`, `lugtone_pro_yearly`, `lugtone_pro_lifetime`) diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 6. Kontak & Permintaan Penghapusan
Untuk meminta penghapusan akun cloud atau data yang disinkronkan, email `maanindersinghsidhu@gmail.com` dengan subjek `LugTone Data Deletion`.