# TugasKu

Aplikasi pengingat tugas dan jadwal kuliah mahasiswa. Offline-first, tanpa akun, dan tanpa mengirim data ke luar perangkat. Dibuat dengan Kotlin + Jetpack Compose.

## Fitur

- Tugas: tambah, ubah, hapus, sub-tugas, prioritas, catatan, pencarian, filter, dan pengelompokan Terlambat/Hari ini/Minggu ini/Nanti.
- Jadwal kuliah mingguan: hari, jam, ruang, dosen, pengingat, dan status harian (Masuk/Online/Sakit/Kosong/Libur).
- Impor jadwal dari PDF KRS SIKADU yang dipilih sendiri: dibaca di perangkat, ada pratinjau yang bisa diubah, deteksi jadwal duplikat, dan baris yang gagal dibaca ditampilkan apa adanya.
- Notifikasi lokal: pengingat tugas, pengingat kuliah, ringkasan harian 07:00.
- Navigasi pill 5 tab (termasuk Cari) dengan gaya **Lite** (default) atau **Liquid Glass** dan gestur geser.
- Riwayat & progres tugas, profil lokal, pembaruan aplikasi, dan feedback WhatsApp.
- Mode gelap, font Plus Jakarta Sans + Open Sans yang dibundel (tetap jalan offline).

## Build

Butuh **JDK 17+** dan **Android SDK Platform 37.1 + Build Tools 37.0.0**. Jika memakai Android Studio, arahkan `JAVA_HOME` ke JBR-nya. Jika tidak, pasang JDK 17 dan SDK command-line tools, lalu buat `local.properties`:

```properties
sdk.dir=C:/Users/<nama>/AppData/Local/Android/Sdk
```

Build debug:

```powershell
$env:JAVA_HOME = "<path-jdk-17>"
.\gradlew.bat :app:assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`

Build release untuk tes di HP (R8 + shrink resources, ditandatangani debug key):

```powershell
.\gradlew.bat :app:assembleRelease
```

APK release: `app/build/outputs/apk/release/app-release.apk`

Pasang ke HP yang terhubung lewat USB debugging:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\release\app-release.apk
```

## Tes

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## Konfigurasi Feedback

Isi nomor WhatsApp developer di satu tempat:

`app/src/main/java/com/tugasku/app/util/FeedbackConfig.kt` → `FEEDBACK_WA_NUMBER`

Format internasional tanpa `+` dan tanpa `0` di depan, misalnya `6281234567890`. Selama masih kosong, tombol kirim feedback dinonaktifkan.

## Catatan

- SIKADU belum terhubung: tidak ada login otomatis, scraping, cookie, atau captcha bypass. Impor KRS hanya membaca file PDF yang dipilih pengguna lewat pemilih file Android, dan file diproses sepenuhnya di perangkat.
- Impor KRS memakai PdfBox-Android untuk ekstraksi teks. NIM, nama mahasiswa, program studi, dan dosen pembimbing akademik tidak diambil, tidak ditampilkan, dan tidak disimpan; tidak ada salinan sementara file yang dibuat.
- Log feedback hanya berisi info teknis (versi, perangkat, stack trace). Tidak ada judul tugas, catatan, mata kuliah, atau dosen.
- Perilaku pengingat setelah restart, ganti waktu/zona waktu ditangani oleh `BootReceiver`, tetapi tetap perlu diuji di HP asli (terutama Xiaomi/Oppo/Vivo/Realme).
- APK release saat ini memakai debug key untuk tes lokal. Ganti dengan signing key rilis sebelum distribusi.
