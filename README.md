# Kontrol Keluarga — Panduan Setup

Aplikasi ini adalah aplikasi parental control **transparan**: ikon aplikasi selalu
terlihat di kedua HP, dan HP anak selalu menampilkan notifikasi permanen selama
lokasi dibagikan. Ini bukan aplikasi tersembunyi/spyware — dan sengaja memang begitu
dirancang.

## Fitur
- Lokasi GPS real-time (HP anak → dashboard orang tua)
- Blokir semua aplikasi kecuali whitelist yang diatur orang tua
- Kunci HP jarak jauh, dengan pesan suara (Text-to-Speech) kustom saat terkunci

## Yang perlu kamu siapkan

### 1. Android Studio
Buka folder ini di Android Studio (Hedgehog atau lebih baru). Biarkan Gradle sync.

### 2. Firebase
1. Buat project baru di https://console.firebase.google.com
2. Tambahkan aplikasi Android dengan package name: `com.parentalcontrol.app`
3. Download `google-services.json`, taruh di folder `app/`, ganti nama file
   `app/google-services.json.TEMPLATE` menjadi tidak dipakai (hapus saja).
4. Di Firebase Console, aktifkan **Firestore Database** (mode production) dan
   **Cloud Messaging**.
5. Atur Firestore Security Rules minimal (sesuaikan sebelum rilis sungguhan):
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /families/{familyCode}/{document=**} {
         allow read, write: if true; // SEMENTARA untuk testing.
         // Untuk produksi, batasi dengan Firebase Auth + custom claims.
       }
     }
   }
   ```

### 3. Install di 2 HP
- **HP kamu (orang tua)**: install APK, pilih "Saya Orang Tua", catat kode 6 digit
  yang muncul.
- **HP anak**: install APK, pilih "Ini HP Anak", masukkan kode 6 digit yang sama.
  Anak akan melihat banner "HP ini dipantau" dan diminta mengaktifkan:
  1. Izin lokasi
  2. Accessibility Service (untuk blokir aplikasi) — di pengaturan sistem, cari
     "Kontrol Keluarga" di bawah Accessibility
  3. Device Admin (untuk kunci jarak jauh)

### 4. Pakai
Dari dashboard di HP orang tua:
- Lihat lokasi terakhir & buka di Google Maps
- Tombol **Kunci HP Sekarang** → HP anak langsung terkunci + suara "Anak kecil
  jangan main HP terus, nanti matanya bengkak dan sakit loh!" diputar sebelum layar
  benar-benar terkunci
- Tombol **Blokir Semua Aplikasi** → semua aplikasi di HP anak tertutup otomatis
  kecuali yang ada di whitelist
- **Atur Aplikasi yang Diizinkan** → pilih aplikasi mana saja yang tetap boleh
  dibuka anak (misalnya Telepon, Kalkulator, aplikasi sekolah)

## Yang belum lengkap / perlu kamu kembangkan lagi
- Google Maps SDK untuk peta visual di dashboard (saat ini hanya menampilkan
  koordinat + tombol buka di aplikasi Maps) — butuh API key sendiri
- Riwayat lokasi (sudah tersimpan di `locationHistory`, tapi belum ada UI grafik/jejak)
- Firebase Authentication supaya pairing lebih aman (saat ini kode 6 digit = akses penuh)
- Push notification token disimpan ke Firestore (ada TODO di
  `ParentalFirebaseMessagingService.onNewToken`)
- Dukungan multi-anak dalam satu akun orang tua

## Catatan penting
- Aplikasi ini TIDAK bisa dan TIDAK dirancang untuk disembunyikan dari anak,
  mengambil foto/rekaman diam-diam, atau membaca pesan WhatsApp. Menambahkan
  kemampuan semacam itu akan membuat aplikasi ini melanggar kebijakan Google Play
  dan berpotensi melanggar hukum privasi.
- `Accessibility Service` dan `Device Admin` adalah izin sensitif — pastikan kamu
  membaca dokumentasi Android tentang kebijakan Google Play untuk kategori
  "parental control apps" sebelum publish ke Play Store:
  https://support.google.com/googleplay/android-developer/answer/9888379
