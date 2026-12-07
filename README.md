# ArNotification

**Package:** `com.arnotif.proultramax16`  
**Version:** `v1.first.ultrapromax`  
**Stack:** Kotlin · Jetpack Compose · Room SQLite (Retensi 30 Hari) · WorkManager

Aplikasi Android native ringan untuk menangkap, membaca, dan mengarsipkan setiap notifikasi yang masuk ke perangkat secara lokal hingga **30 hari (1 bulan)** dengan pembersihan otomatis.

## Fitur Utama
- **Splash Screen 0.5 Detik:** Transisi cepat (500ms) dengan logo vektor khusus ArNotification.
- **Database Lokal 30 Hari:** Disimpan lokal menggunakan Room SQLite; notifikasi berusia lebih dari 30 hari dibersihkan otomatis tiap 24 jam lewat WorkManager.
- **Pengelompokan Harian (Daily Timeline):** Mengelompokkan riwayat per tanggal (*Hari Ini*, *Kemarin*, dan tanggal kalender) lengkap dengan penghitung harian.
- **Pengelompokan Aplikasi (App Clusters):** Mengelompokkan seluruh notifikasi berdasarkan aplikasi pengirim (WhatsApp, Bank, Instagram, Gmail, dll) dalam tumpukan yang dapat dibuka.
- **Pencarian Instan & Detail Inspektor:** Cari judul, isi pesan, atau nama aplikasi, lalu salin teks notifikasi kapan saja (termasuk pesan yang sudah ditarik/dihapus pengirim).
- **Ringan & Tanpa Internet:** Tidak memerlukan izin internet sama sekali—100% privasi lokal di perangkat.

## Cara Build APK via GitHub Actions
1. Ekstrak file `.zip` ini ke folder baru.
2. Buat repository baru di GitHub, lalu upload/push seluruh isi folder (pastikan folder `.github/workflows/android-build.yml` ikut ter-upload).
3. Buka tab **Actions** di repository GitHub Anda.
4. Workflow **Build ArNotification APK** akan berjalan otomatis (atau klik *Run workflow* secara manual).
5. Setelah selesai (~2-3 menit), unduh file APK pada bagian **Artifacts** (`ArNotification-v1.first.ultrapromax-APKs`).
6. Install `ArNotification-v1.first.ultrapromax-debug.apk` di Android Anda dan aktifkan izin **Akses Notifikasi** saat pertama kali dibuka.
