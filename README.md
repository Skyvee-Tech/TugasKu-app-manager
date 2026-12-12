# TugasKu

Aplikasi pengingat tugas dan jadwal kuliah mahasiswa. Offline-first, tanpa akun, dan data tugas tetap di perangkat. Satu-satunya koneksi internet adalah pemeriksaan info rilis dan unduhan APK pembaruan dari GitHub. Dibuat dengan Kotlin + Jetpack Compose.

## Fitur

- Tugas: tambah, ubah, hapus, sub-tugas, prioritas, catatan, pencarian, filter, dan pengelompokan Terlambat/Hari ini/Minggu ini/Nanti.
- Jadwal kuliah mingguan: hari, jam, ruang, dosen, pengingat, dan status harian (Masuk/Online/Sakit/Kosong/Libur).
- Impor jadwal dari PDF KRS SIKADU yang dipilih sendiri: dibaca di perangkat, ada pratinjau yang bisa diubah, deteksi jadwal duplikat, dan baris yang gagal dibaca ditampilkan apa adanya.
- Notifikasi lokal: pengingat tugas, pengingat kuliah, ringkasan harian 07:00.
- Navigasi pill 5 tab (termasuk Cari) dengan gaya **Lite** (default) atau **Liquid Glass** dan gestur geser.
- Riwayat & progres tugas, profil lokal, pembaruan aplikasi, dan feedback WhatsApp.
- Periksa dan pasang pembaruan dari rilis GitHub: otomatis maksimal sekali per 24 jam atau manual dari Pengaturan, menampilkan versi, catatan rilis, dan ukuran APK. Unduhan punya progres dan bisa dibatalkan; APK disimpan di penyimpanan privat aplikasi, diverifikasi ukuran/struktur/checksum opsional, lalu dipasang lewat konfirmasi sistem Android.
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
- Pemeriksaan dan unduhan pembaruan hanya melakukan GET ke GitHub: info rilis dari `api.github.com`, lalu APK (dan checksum opsional) dari `browser_download_url` rilis. Tidak ada data pengguna yang dikirim. Gagal jaringan diabaikan agar aplikasi tetap jalan offline.
- Tag rilis yang dipakai aplikasi harus berformat `vMAJOR.MINOR.PATCH`, misalnya `v0.3.0` dan `v0.4.0`. Kode pembaruan tetap menerima tag lama tanpa `v` seperti `0.3.0`. Nama asset APK tidak di-hardcode; aplikasi memakai asset pertama yang berakhiran `.apk`.
- Checksum opsional: unggah asset bernama `<nama-apk>.sha256` atau `<nama-apk>.sha256.txt` berisi hash SHA-256. Kalau tidak ada, verifikasi dilewati dan dicatat di log lokal. Sebelum dipasang, ukuran file selalu dicocokkan dengan info rilis dan APK harus bisa dibaca sistem; file terpotong/rusak dihapus lalu pengguna diminta mengunduh ulang.
- Pemasangan pembaruan membutuhkan izin "Install unknown apps". APK disimpan di penyimpanan privat aplikasi (`filesDir`, bukan cache agar tidak dihapus sistem saat penyimpanan menipis), lalu disalin ke sesi `PackageInstaller` milik sistem. Pemasang tidak perlu membuka file/URI aplikasi; file dihapus setelah pemasangan selesai/dibatalkan.
- Unduhan berjalan selama proses aplikasi hidup (termasuk saat di background). Kalau proses dimatikan sistem, sisa file pembaruan dibersihkan saat aplikasi dibuka lagi dan pengguna bisa memeriksa pembaruan ulang.
- Perilaku pengingat setelah restart, ganti waktu/zona waktu ditangani oleh `BootReceiver`, tetapi tetap perlu diuji di HP asli (terutama Xiaomi/Oppo/Vivo/Realme).
- APK release saat ini memakai debug key untuk tes lokal. Semua build pembaruan **wajib memakai signing key yang sama** dengan aplikasi yang terpasang; kalau berbeda, aplikasi menolak memasang dan pengguna harus mencopot aplikasi lama (data lokal hilang). Ganti ke signing key rilis hanya sebelum distribusi pertama atau saat siap mencopot aplikasi lama.
