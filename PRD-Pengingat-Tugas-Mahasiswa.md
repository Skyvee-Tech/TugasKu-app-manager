# PRD: TugasKu (Aplikasi Pengingat Tugas & Jadwal Kuliah Mahasiswa)

> Platform: Android | Bahasa: Kotlin native | Versi dokumen: 0.2
> Dokumen ini adalah SATU-SATUNYA sumber kebenaran fungsi aplikasi.
> Sumber kebenaran tampilan: desain Google Stitch di folder `design/` (lihat bagian 5).

---

## 0. Aturan Kerja untuk AI Agent (WAJIB DIBACA DULU)

1. Pemilik proyek adalah mahasiswa pemula coding. Jelaskan perubahan dalam bahasa Indonesia sederhana, dan beri komentar pada kode penting.
2. Jangan menambah atau mengubah fitur di luar dokumen ini. Kalau ada yang ambigu, tanya dulu.
3. Kerjakan bertahap sesuai fase di bagian 14. Selesaikan dan uji satu fase sebelum lanjut.
4. Jangan ganti bahasa atau tech stack tanpa persetujuan pemilik.
5. Sebelum mengubah kode yang sudah ada: laporkan dulu hasil audit (UI toolkit yang dipakai, cara build, daftar masalah performa), tunggu persetujuan.
6. Kalau desain Stitch dan PRD bertentangan: **fungsi ikut PRD, tampilan ikut desain**.
7. Jangan pernah menyimpan atau mengirim isi tugas, catatan, atau nama mata kuliah ke luar perangkat.

## 1. Ringkasan Produk

TugasKu membantu mahasiswa tidak melewatkan deadline tugas dan kelas kuliah. Pengguna mencatat tugas dan jadwal kuliah, lalu aplikasi mengingatkan lewat notifikasi lokal. Setiap kelas punya status harian: Masuk, Online, Sakit, Kosong, Libur.

## 2. Prinsip Produk

- **Offline-first:** semua fitur jalan tanpa internet.
- **Tanpa akun dan tanpa login.** Semua data disimpan lokal di perangkat.
- **Ringan di HP spek rendah:** performa lebih penting daripada efek visual (lihat bagian 8).
- **Cepat dipakai:** menambah tugas kurang dari 15 detik.

## 3. Di Luar Scope

- Sinkronisasi cloud / multi-device
- Login, akun pengguna, dan integrasi atau sinkronisasi otomatis dengan SIKADU
- Fitur kolaborasi / berbagi tugas
- Versi iOS
- Lampiran foto
- Tugas berulang, statistik, widget (boleh dipertimbangkan setelah semua fase selesai)

## 4. Fitur

### F1. Manajemen Tugas
- Tambah, lihat, ubah, hapus tugas. Hapus minta konfirmasi dan ada opsi urungkan sebentar.
- Field: judul (wajib, maks 100 karakter), mata kuliah (opsional), tanggal tenggat + jam (wajib), prioritas Rendah/Sedang/Tinggi (default Sedang), catatan/deskripsi (opsional), pengingat otomatis (default "2 jam sebelum tenggat"), status Belum/Selesai.
- **Sub-tugas:** daftar centang di dalam tugas, tampil progres "1 / 3 selesai" di layar Detail Tugas.
- Layar Detail Tugas: label mata kuliah, prioritas, batas waktu, pengingat, deskripsi, sub-tugas, tombol "Tandai selesai", ikon ubah.

### F2. Mata Kuliah
- Tambah, ubah, hapus. Field: kode (mis. IF-301), nama, dosen (opsional), warna label.
- Jika mata kuliah dihapus: tugas tetap ada sebagai "Tanpa mata kuliah"; jadwal kuliah terkait ikut terhapus (minta konfirmasi).

### F3. Pengingat Tugas (notifikasi lokal)
- Default: 1 hari sebelum dan 2 jam sebelum tenggat. Bisa diubah per tugas.
- Aksi pada notifikasi: **Tandai selesai** dan **Tunda 1 jam**.
- Notifikasi dibatalkan otomatis jika tugas selesai atau dihapus.
- Pengingat dijadwalkan ulang setelah HP restart dan setelah zona waktu atau jam sistem berubah.
- **Ringkasan Harian Pagi** (toggle, default aktif): notifikasi pukul 07:00 waktu setempat berisi jumlah tugas dan kuliah hari itu.

### F4. Halaman Tugas (Beranda)
- Kartu hero (hijau gelap): tugas dengan tenggat terdekat + sisa waktu + tombol "Tandai selesai".
- Kartu kecil "Kuliah hari ini": jumlah kelas, kelas berikutnya, tautan "Lihat jadwal".
- Chip filter: Semua / Belum selesai / Selesai (+ filter per mata kuliah).
- Daftar dikelompokkan: **Terlambat, Hari ini, Minggu ini, Nanti**, urut tenggat terdekat.
- Item: judul, chip mata kuliah, jam tenggat, titik prioritas. Swipe untuk tandai selesai.
- Teks sisa waktu ("2 jam lagi") diperbarui **paling sering sekali per menit**, bukan per detik.

### F5. Jadwal Kuliah
- **Jadwal mingguan:** mata kuliah, hari (Sen-Sab), jam mulai, jam selesai, ruang, dosen (opsional), waktu pengingat (15 menit / 30 menit / 1 jam sebelum kelas). Selalu berulang tiap minggu.
- **Layar Jadwal:** pemilih hari Sen-Min (hari ini ditandai), kartu "Kelas berikutnya" dengan hitung mundur, daftar kelas hari terpilih.
- **Status harian per kelas (hanya untuk hari ini):** Masuk, Online, Sakit, Kosong, Libur. Satu status aktif per kelas. Hari lain menampilkan teks "Status bisa diisi pada hari kuliah".
- Tombol "Atur semua kelas hari ini": Masuk semua / Online semua / Libur semua.
- **Notifikasi pengingat kuliah:** judul "Kuliah N menit lagi", isi "Mata kuliah - jam - ruang". Maksimal **3 tombol aksi** (batas Android): Masuk, Online, Sakit. Kosong dan Libur diatur dari aplikasi.
- **Efek status:** Sakit, Kosong, Libur membatalkan pengingat kelas tersebut untuk hari itu (opsi ini bisa dimatikan di Pengaturan). Status Masuk/Online menutup notifikasi.
- Pengingat mingguan: setelah satu kejadian lewat, jadwalkan kejadian berikutnya. Jadwalkan ulang setelah HP restart.

### F6. Pencarian
Cari tugas berdasarkan judul atau catatan.

### F7. Pengaturan
Kartu dan baris (urutan mengikuti desain):
- **Pengingat & Notifikasi:** Pengingat Tenggat Tugas (toggle), Ringkasan Harian Pagi (toggle), Pengingat Jadwal Kuliah (toggle), Waktu Pengingat Kuliah, Matikan pengingat jika status Sakit/Kosong/Libur (toggle, default aktif).
- **Tampilan & Preferensi:** **Gaya Navigasi Bawah** (F9), Mode Gelap, Waktu Pengingat Default, Hari Awal Minggu, Tentang TugasKu.
- **Bantuan:** Kirim Feedback (F8).
- Footer teks kecil: `Made By Skyvee Tech`.
- Nomor versi di "Tentang TugasKu" diambil dari versi build aplikasi, **jangan ditulis manual**.
- **Tema: kunci mode terang** sesuai desain Stitch. Jangan ikut tema gelap sistem dan jangan mengarang palet gelap sendiri. Mode Gelap baru dikerjakan di fase terakhir, setelah ada desain mode gelap dari Stitch. Kontras teks minimal 4.5:1; chip dan toggle aktif harus jelas terbaca.
- Tombol/jalan pintas untuk membuka pengaturan izin notifikasi dan optimasi baterai.

### F8. Kirim Feedback ke WhatsApp (dengan log)
- Baris "Kirim Feedback" membuka bottom sheet: chip kategori (Saran, Bug, Ide Fitur, Lainnya), kolom teks, kartu "Sertakan data diagnostik", tombol kirim.
- **Toggle diagnostik:**
  1. Info perangkat & versi aplikasi (default aktif): model HP, versi Android, versi aplikasi.
  2. Ringkasan log error terakhir (default aktif hanya jika kategori Bug).
  3. Lampirkan file log lengkap (default nonaktif, badge "Opsional").
- Tautan "Lihat data yang akan dikirim" menampilkan pratinjau teks yang akan dikirim.
- **Jalur A (teks):** buka `https://wa.me/<NOMOR>?text=<PESAN_URL_ENCODED>`. Pesan berisi kategori, isi feedback, info perangkat, ringkasan error. Potong pesan di sekitar 1000 karakter supaya tautan aman.
- **Jalur B (file log):** jika toggle 3 aktif, buat file `.txt` lalu buka menu bagikan Android (FileProvider), pengguna memilih WhatsApp dan kontak sendiri. Tombol berubah jadi "Lanjut ke WhatsApp". Catatan: link wa.me tidak bisa melampirkan file.
- **Nomor WhatsApp:** simpan di SATU konstanta konfigurasi bernama `FEEDBACK_WA_NUMBER` (format internasional tanpa + dan tanpa 0 di depan). Nilainya diisi pemilik, **jangan menebak nomor**.
- Jika WhatsApp tidak terpasang: buka lewat browser atau tampilkan pesan ramah. Tidak boleh crash.
- **Pembuatan log:** aplikasi menulis log sendiri ke file di penyimpanan internal (termasuk menangkap crash). Simpan hanya sekitar 500 baris terbaru. Rotasi otomatis.
- **Aturan privasi log (WAJIB):** log tidak boleh berisi judul tugas, catatan, sub-tugas, nama mata kuliah, nama dosen, atau data pribadi. Hanya info teknis (jenis error, stack trace, versi, perangkat). Data dikirim hanya jika pengguna menekan tombol kirim.

### F9. Gaya Navigasi Bawah: Liquid Glass / Lite
- Pengaturan memiliki pilihan **Liquid Glass** atau **Lite** (segmented selector + pratinjau mini + teks bantu "Lite menonaktifkan efek blur supaya aplikasi lebih lancar di HP spek rendah").
- **Bentuk navbar identik di kedua mode:** pill melayang (margin 16dp kiri/kanan/bawah, sudut penuh, tinggi sekitar 64dp), 4 tab (Tugas, Jadwal, Mata Kuliah, Pengaturan) dengan ikon outline tipis dan label kecil, tab aktif berupa kapsul kecil di dalam bar, tombol bulat "+" terpisah di kanan (disembunyikan di layar Pengaturan dan layar form). Hanya material permukaan yang berbeda.
- **Lite:** warna solid off-white (#FBFAF6), tanpa blur, tanpa gradient border, border 1px solid tipis, satu bayangan kecil. Kapsul aktif hijau muda solid.
- **Liquid Glass:** semi-transparan, border highlight gradasi tipis, bayangan lembut. **Jangan gunakan blur real-time di belakang bar** (berat di HP spek rendah). Efek kaca cukup dari transparansi tinggi + border gradasi.
- **Default: Lite.** Simpan pilihan di pengaturan lokal.
- **Animasi navbar (WAJIB, di kedua mode):** kapsul indikator tab aktif **bergeser halus** ke tab yang dipilih (spring atau easing, sekitar 250-300ms), warna ikon dan label berubah dengan crossfade. Tombol "+" muncul/hilang dengan fade + scale kecil. Referensi perilaku: bottom bar aplikasi YouTube Music.
- **Transisi antar layar tab:** fade-through singkat (sekitar 200ms) dengan pergeseran horizontal kecil (sekitar 24dp) searah urutan tab. State layar tidak hilang saat berpindah tab.
- Animasi hanya boleh mengubah posisi, alpha, atau scale. Tanpa blur, tanpa animasi layout berat. Hormati pengaturan sistem "hapus animasi". Uji di build release.
- **Konten tidak boleh tertutup navbar:** beri padding bawah pada semua layar sebesar tinggi navbar + margin, supaya teks tidak tembus atau terpotong di belakang bar.
- Jangan pakai garis tepi putih tebal. Border cukup 1px tipis dengan transparansi rendah.

## 5. Desain (Google Stitch)

- Desain tampilan dibuat di Google Stitch (proyek "TugasKu Student Task Manager"). Ekspor tiap layar ke folder **`design/`** di dalam proyek (screenshot `.png`, dan kode HTML/CSS bila tersedia). Penamaan: `01-tugas-home.png`, `02-detail-tugas.png`, `03-tambah-tugas.png`, `04-mata-kuliah.png`, `05-jadwal.png`, `06-tambah-jadwal.png`, `07-notifikasi-kuliah.png`, `08-pengaturan.png`, `09-feedback-sheet.png`, `10-navbar-lite.png`.
- **Cara pakai:** buka gambar di `design/` sebagai acuan visual. Cocokkan tata letak, urutan elemen, warna, jarak, radius sudut, ikon, dan teks (bahasa Indonesia).
- **Tulis ulang secara native Android.** HTML/CSS dari Stitch hanya referensi. **Dilarang memakai WebView** untuk menampilkan layar.
- Jika sebuah layar belum ada di `design/`, ikuti gaya yang sama dan tanyakan dulu.
- Gaya: terinspirasi portal akademik. Jangan menyalin logo atau identitas resmi SIKADU.

**Token desain (perkiraan dari desain, nilai final ikut desain Stitch):**

| Token | Nilai |
|-------|-------|
| Hijau utama | #0B3D2E |
| Hijau kartu hero | #0F4A38 (gradasi halus) |
| Emas aksen | #D9B75B |
| Latar halaman | #F7F6F2 |
| Teks utama | #1A1A1A |
| Radius kartu / chip | 20-24dp / pill penuh |
| Status Masuk | #2E7D5B |
| Status Online | #2F6FA8 |
| Status Sakit | #C65A5A |
| Status Kosong | #8A8F98 |
| Status Libur | #D9B75B |

Status selalu diberi ikon dan label, tidak hanya warna. Pola dekoratif (mis. motif batik) pada area hijau harus **tipis, kecil, dan diulang** atau berupa vector, bukan gambar bitmap besar.

**Elemen di desain yang TIDAK diimplementasikan (karena di luar scope):**
- Layar "Masuk SIKADU" (login)
- Badge "SIKADU Aktif", kartu profil akun SIKADU, baris "Sinkronisasi Otomatis SIKADU"
- Tombol "Keluar dari Akun SIKADU"
Sembunyikan atau abaikan elemen ini. Jangan membuat layar login.

## 6. Navigasi dan Alur Utama

- Tab bawah: **Tugas, Jadwal, Mata Kuliah, Pengaturan**.
- Tombol "+" mengikuti layar: di Tugas membuka "Tambah Tugas", di Jadwal membuka "Tambah Jadwal", di Mata Kuliah menambah mata kuliah.
- Pertama kali buka: sambutan singkat (maks 3 slide, bisa dilewati) lalu minta izin notifikasi (Android 13+), lalu masuk Beranda dengan keadaan kosong yang ramah.
- Tambah tugas: "+" > isi form > Simpan > pengingat terjadwal > muncul di daftar.
- Notifikasi diketuk: buka layar terkait (Detail Tugas atau Jadwal).

## 7. Model Data (konseptual)

| Entitas | Field |
|---------|-------|
| Course | id, code, name, lecturer, color |
| Task | id, title, course_id?, deadline, priority, note, is_done, done_at?, created_at |
| Subtask | id, task_id, title, is_done |
| Reminder | id, task_id, trigger_at, is_fired |
| ClassSchedule | id, course_id, weekday, start_time, end_time, room, lecturer?, remind_minutes |
| ClassStatus | id, schedule_id, **date**, status (MASUK/ONLINE/SAKIT/KOSONG/LIBUR) |
| Settings | gaya_navbar (LITE/GLASS, default LITE), tema, ringkasan_pagi, waktu_default, hari_awal_minggu, dll. |

**Penting:** `ClassSchedule` adalah templat mingguan. `ClassStatus` terikat **tanggal**, jadi hari berikutnya otomatis "belum diisi" tanpa reset.

## 8. Performa (Persyaratan Keras)

Target perangkat: HP Android spek rendah. Aplikasi sempat dilaporkan lemot dan tidak smooth.

- **Nilai performa hanya dari build release**, bukan debug. Sediakan build release yang bisa dipasang untuk tes (R8 minify + shrink resources aktif, ditandatangani debug key khusus untuk tes lokal). Beri perintah build dan lokasi APK.
- Kerja berat (database, file log, kalkulasi) tidak boleh di main thread (gunakan coroutine).
- Tidak ada timer yang memperbarui UI tiap detik.
- Daftar harus efisien: Compose pakai `key` stabil di item list dan hindari recomposition berlebih; XML pakai `ListAdapter` + `DiffUtil`.
- Hindari: blur real-time, banyak bayangan bertumpuk, gambar besar, animasi tidak perlu, library tidak terpakai.
- Target: cold start di bawah 2 detik di HP menengah, scroll lancar dengan 500 tugas, ukuran aplikasi sekecil mungkin.
- Jika Compose dipakai dan masih berat di HP spek rendah, usulkan migrasi ke XML + ViewBinding (butuh persetujuan pemilik).

## 9. Keandalan Notifikasi dan Izin

- Gunakan notification channel terpisah: Tugas, Kuliah, Ringkasan Harian.
- Android 13+: minta izin notifikasi; jika ditolak, tampilkan penjelasan dan tautan ke pengaturan.
- Android 12+: alarm presisi (exact alarm) perlu izin. Tangani kasus ditolak dengan fallback dan beri tahu pengguna. **Cek dokumentasi Android dan kebijakan Play Store terbaru** sebelum rilis.
- Jadwalkan ulang semua pengingat setelah HP restart, ganti zona waktu, atau ganti jam sistem.
- HP merek agresif (Xiaomi, Oppo, Vivo, Realme, dll.) bisa mematikan proses latar belakang: sediakan panduan singkat di aplikasi untuk mematikan optimasi baterai.

## 10. Tech Stack

- Bahasa: **Kotlin**, IDE Android Studio, build lewat Gradle.
- Saran: arsitektur MVVM sederhana (ViewModel + Repository), Room (database), AlarmManager (pengingat presisi) + receiver untuk reschedule, NotificationCompat, DataStore (pengaturan).
- UI toolkit (Compose atau XML): **ikuti yang sudah dipakai proyek, laporkan ke pemilik.** Keputusan final menunggu hasil tes performa build release.
- Minimal Android: API 26 (Android 8.0), perlu konfirmasi pemilik.
- Laptop pengembang RAM 4GB: sarankan pengujian di HP asli, bukan emulator. Batasi memori Gradle di `gradle.properties` bila perlu.

## 11. Non-Fungsional

- Semua data lokal, tanpa akun, tanpa pengumpulan data pribadi.
- Bahasa antarmuka: Indonesia.
- Aksesibilitas: ukuran teks mengikuti sistem, kontras cukup, target sentuh minimal 48dp.

## 12. Kriteria Penerimaan

- [ ] CRUD tugas, sub-tugas, dan mata kuliah berfungsi.
- [ ] Pengingat tugas muncul tepat waktu saat aplikasi ditutup dan setelah HP restart.
- [ ] Aksi notifikasi tugas (Tandai selesai, Tunda 1 jam) berfungsi.
- [ ] Jadwal kuliah mingguan tersimpan, pengingat kuliah muncul tepat waktu.
- [ ] Tombol status Masuk/Online/Sakit/Kosong/Libur berfungsi dari aplikasi; Masuk/Online/Sakit dari notifikasi.
- [ ] Status Sakit/Kosong/Libur membatalkan pengingat kelas hari itu; status hari berikutnya kembali "belum diisi".
- [ ] Beranda mengelompokkan Terlambat/Hari ini/Minggu ini/Nanti.
- [ ] Pilihan Lite/Liquid Glass tersimpan, bentuk navbar sama di kedua mode, default Lite.
- [ ] Kirim Feedback membuka WhatsApp dengan pesan terisi; log tidak berisi data tugas/mata kuliah; tidak crash tanpa WhatsApp.
- [ ] Tampilan layar sesuai desain di `design/` (kecuali elemen SIKADU yang dikecualikan).
- [ ] Build release terasa lancar di HP spek rendah (scroll dan buka aplikasi).
- [ ] Semua fitur utama jalan tanpa internet.

## 13. Risiko

| Risiko | Mitigasi |
|--------|----------|
| Notifikasi dimatikan sistem atau izin ditolak | Panduan di aplikasi + fallback + uji di beberapa merek HP |
| Aplikasi lemot di HP spek rendah | Fase 0 audit performa, build release, Lite default, tanpa blur real-time |
| Scope melebar karena banyak fitur | Kerjakan per fase, uji tiap fase |
| Desain Stitch memuat elemen di luar scope | Daftar pengecualian di bagian 5 |
| Nomor WhatsApp terlihat di kode | Pakai nomor khusus (mis. WA Business) untuk feedback |

## 14. Rencana Pengerjaan

0. **Audit dan baseline performa:** laporkan UI toolkit, cara build, buat build release, ukur kelancaran, laporkan penyebab lemot. Tunggu persetujuan.
1. **Fondasi:** database, CRUD tugas, sub-tugas, mata kuliah, tema dan komponen sesuai desain.
2. **Beranda dan pengingat tugas:** pengelompokan, filter, pencarian, notifikasi, reschedule setelah restart.
3. **Jadwal kuliah:** jadwal, status harian, kartu "Kuliah hari ini", pengingat kuliah, aksi notifikasi.
4. **Pengaturan, navbar, feedback:** Lite/Liquid Glass, Kirim Feedback + log, footer, Ringkasan Harian Pagi.
5. **Polesan:** mode gelap, empty state, uji di beberapa HP, build rilis.

## 15. Pertanyaan Terbuka

1. Nomor WhatsApp untuk `FEEDBACK_WA_NUMBER` (diisi pemilik).
2. Compose atau XML (menunggu hasil Fase 0).
3. Apakah ada kartu profil lokal (nama/NIM diisi sendiri) di Pengaturan, atau disembunyikan? Default: disembunyikan.
4. Minimal Android API 26 sudah sesuai HP target?
