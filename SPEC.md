# EMBRYA — Spec (Compose, Material 3, MVVM, Navigation Compose, StateFlow)
Prototipe/simulasi: tanpa backend, data dummy in-memory, tidak ada data dikirim keluar. UI Bahasa Indonesia, tema terang saja, frame 393x852 dp. Gunakan Color.kt/Theme.kt yang sudah ada (primary teal ~#006A60, navy ~#1E3A6E untuk Pakar, background ~#F4F7F6, RiskColors hijau/kuning/merah). Status risiko selalu ikon + teks, bukan warna saja. Touch target minimal 44dp, semua ikon punya contentDescription.

## Model & logika
enum RiskLevel { GREEN, YELLOW, RED }
SpkkEngine (class terpisah, bisa diuji unit):
- MERAH: pusing hebat + pandangan kabur, ATAU TD ≥ 140/90, ATAU perdarahan/flek, ATAU gerakan janin berkurang, ATAU tanda bahaya berulang 3 hari.
- KUNING: mual muntah terus-menerus, bengkak wajah/jari, lemas berat, atau keluhan menetap 2 hari.
- HIJAU: tidak ada gejala dicentang.

## Komponen reusable
EmbryaTopBar, RiskBadge(level), RiskBanner, SymptomChecklistItem, PrimaryButton (pill, 52-56dp), SecondaryButton, StatCard, PatientRowCard, InfoDialog, toast/snackbar.

## Navigasi
Login -> graph Ibu Hamil (bottom nav: Beranda, Cek Harian, Kontrol Rutin) atau graph Pakar (bottom nav navy: Rekap, Kelola SPKK).

## Layar
1. Login & Pilih Peran: logo perisai-lokasi, judul "Embrya", subjudul "Sistem Pendukung Keputusan Klinis Pemantauan Kesehatan Ibu Hamil". Kartu "Masuk ke Akun Anda": "Email / No. HP" (prefilled siti.aminah@email.com) dan "Kata Sandi" (prefilled, toggle mata). "Pilih Peran Akun" + label "Wajib dipilih". Dua kartu radio: "Masuk sebagai Ibu Hamil / Keluarga Pendamping" ("Pemantauan harian, pengingat suplemen, dan laporan kesehatan.") dan "Masuk sebagai Pakar / Tenaga Kesehatan (Sp.OG / Bidan)" ("Pengelolaan basis pengetahuan SPKK dan pemantauan rekap pasien."). Terpilih = border teal tebal + centang, default Ibu Hamil. Tombol "Masuk →", teks "Aplikasi Embrya • Terhubung dengan Puskesmas & Sp.OG". Dialog "Akun demo Embrya".
2. Beranda Ibu Hamil: top bar "Halo, Ibu Siti (28 Mg)" + "Usia Kehamilan: 28 Minggu" + tombol profil (dialog Profil: nama, usia kehamilan, "Keluar dari akun", "Tutup"). Kartu "Status Risiko Terakhir" ("Pemantauan hari ini") dengan panel "STATUS HARI INI: AMAN — Tidak ada tanda bahaya tercatat. Lanjutkan pemantauan harian." (warna mengikuti hasil terakhir). Tombol "+ CEK KELUHAN". Kartu "Pengingat Suplemen" ("Jadwal Tablet Tambah Darah (TTD) — Malam ini pukul 20.00", "Belum Diminum", tombol "Tandai" -> state "Sudah dicatat"). Kartu "Rekap Mingguan" badge kuning "Belum Melapor", "Rekap minggu ke-28 belum dikirim", tombol "Kirim Rekap Sekarang" -> badge hijau "Terkirim", "Rekap sebelumnya diterima bidan dan dr. Andini, Sp.OG pada 10 Des 2026."
3. Cek Keluhan Harian: kembali + judul. Pemilih minggu kehamilan 4-42 (default 28). "Checklist Gejala Harian" ("Ketuk keluhan yang dirasakan ibu hari ini."): Mual muntah terus-menerus; Pusing / sakit kepala hebat; Pandangan kabur; Bengkak pada wajah atau jari; Gerakan janin berkurang; Perdarahan / flek; Lemas berat. "Checklist Asupan Harian": Sudah minum suplemen/TTD hari ini; Pola makan gizi seimbang. "Catatan Tambahan" (multi-baris). Footer sticky "ANALISIS KONDISI" -> SpkkEngine -> layar hasil.
4. Hasil Analisis (satu composable, 3 varian): banner "KLASIFIKASI RISIKO: HIJAU/KUNING/MERAH" dengan judul "KONDISI AMAN" / "WASPADA" / "SEGERA KE IGD", legenda 3 tingkat (Hijau=Aman, Kuning=Waspada, Merah=Darurat). Kuning/Merah: kartu "Peringatan Tren Otomatis" ("Contoh tren 2 hari: keluhan menetap. Hubungi bidan untuk evaluasi." / "Contoh tren 3 hari: tanda bahaya berulang. Jangan menunggu balasan."). Kartu "Langkah berikutnya" bernomor (Hijau: "Tips pemantauan mandiri"):
   - Merah: Segera ke IGD terdekat untuk pemeriksaan; jangan menunggu hasil rekap. / Minta keluarga atau pendamping mengantar. Jangan berkendara sendiri. / Jika mudah dijangkau, bawa Buku KIA atau hasil kontrol terakhir.
   - Kuning: Hubungi bidan untuk membahas keluhan atau hasil pemeriksaan yang tercatat. / Minum sedikit demi sedikit jika mual. Catat perubahan keluhan. / Jika muncul tanda bahaya, segera cari pertolongan; jangan menunggu rekap.
   - Hijau: Lanjutkan kontrol sesuai jadwal yang diberikan bidan atau dokter. / Konsumsi makanan bergizi seimbang dan minum air yang cukup. / Catat keluhan baru dan pantau gerakan janin sesuai arahan tenaga kesehatan.
   Teks "Keterangan hasil simulasi" (bukan diagnosis medis). Bilah bawah: Merah = "WA Nakes" + "Simpan Rekap"; Kuning = "WA Bidan" + "Simpan Rekap"; Hijau = "Simpan Riwayat". Tombol WA -> dialog ("Ini simulasi. Tidak ada data kesehatan yang dikirim. Dalam keadaan darurat, jangan menunggu balasan sebelum ke IGD.", "Buka WhatsApp" via wa.me tanpa data pasien, "Tutup"). Simpan -> dialog "Hasil tersimpan" ("Hasil analisis terbaru tersedia di bagian Riwayat Pemantauan.", tombol "Buka pemeriksaan dan riwayat").
5. Kontrol Rutin & Riwayat: top bar + profil. Form "Catat Kontrol Klinik / Puskesmas": Berat Badan (kg), Kadar Hb (g/dL), Tekanan Darah (mmHg), "Foto Buku Kontrol / USG" (kamera/galeri; state awal -> kamera -> pratinjau -> terlampir -> ulang). Sticky "Simpan Kontrol" -> dialog "Kontrol disimpan". Daftar kronologis "Riwayat Pemantauan": item Merah, Kuning, Hijau ("Kontrol bulanan 5 Desember — ANC Puskesmas Melati. BB 64.5 kg · TD 118/76 · Hb 11.4 g/dL"); ketuk = dialog detail. Bottom nav tab Kontrol Rutin aktif.
6. Dashboard Pakar: top bar navy "EMBRYA KLINIS", "Dashboard Pakar — dr. Andini, Sp.OG", tombol keluar. StatCard: Total Pasien Dipantau 24; Status Merah / Risiko Tinggi 2; Belum Melapor Minggu Ini 3. "Rekap Laporan Pasien" + "Prioritas Risiko". Filter chip: Semua, Merah, Kuning, Hijau, Belum Lapor (berfungsi). Pasien: Ibu Siti Aminah 28 Mg "Pusing & bengkak" Merah; Ibu Ratna Dewi 34 Mg "TD 145/95 mmHg" Merah; Ibu Maya Putri 22 Mg "Mual berulang" Kuning + chip "Belum mengisi laporan mingguan" + tombol "Ingatkan Pasien" (toast simulasi); Ibu Nurul Hidayah 19 Mg "Kondisi stabil" Hijau. Bottom nav navy: Rekap, Kelola SPKK.
7. Detail Rekap Pasien: kembali + "Detail Rekap Pasien" + "Ibu Siti Aminah · 28 minggu". Grafik tren berat badan & tekanan darah minggu 25-28 (Canvas Compose, 2 seri + legenda), ringkasan 65.4 kg dan 142/92 mmHg. "Keluhan Harian (7 Hari Terakhir)" 3 item + RiskBadge. "Lampiran Foto Lab / USG": 2 thumbnail (USG Mg 28 • 05 Des; Buku KIA • Lab Hb), ketuk = dialog zoom. "Umpan Balik / Instruksi Medis" + sticky "Kirim Instruksi" -> toast "Instruksi tercatat. Simulasi · Tidak ada pesan yang dik mengirim." Pasien lain: versi ringkas (ringkasan + "Laporan terakhir" + "Kembali ke Rekap"; Maya Putri punya "Ingatkan Pasien").
8. Kelola Aturan Keputusan SPKK: top bar navy + tombol (+). "Aturan simulasi · tidak terhubung ke hasil" + "+ Tambah". Aturan: "Sakit kepala hebat + Pandangan kabur", "Tekanan Darah ≥ 140/90 mmHg", "Mual muntah berlebih", "Bengkak wajah/jari berulang" (badge risiko, Edit, Hapus). Form tambah/edit: nama, kondisi, risiko Hijau/Kuning/Merah, Simpan -> state tersimpan. Hapus -> konfirmasi dulu.

## Tahap A (selesai)
Rombak MainActivity: hapus Greeting template, pasang EmbryaTheme + NavHost dengan graph Login -> Ibu Hamil dan Pakar. Buat komponen reusable dasar (PrimaryButton, RiskBadge, EmbryaCard, EmbryaTopBar) dan bottom nav kedua peran. Implementasikan penuh Layar 1 (Login) dan Layar 2 (Beranda). Layar lain berupa stub dengan judul. Tambahkan @Preview, jalankan ./gradlew assembleDebug sampai sukses, lalu berhenti.

## Tahap B (Transformasi Aplikasi Fungsional Nyata)
- **Penyimpanan Lokal**: Room Database (dengan export schema di `app/schemas`) + Preferences DataStore.
- **Dependency Injection**: Manual DI via `AppContainer` dan `ViewModelFactory`.
- **Keamanan Akun & Data Sensitif**:
  - Password hashing: `PBKDF2WithHmacSHA256` dengan salt acak 16 byte, min 120.000 iterasi. Pembanding konstan-time (`MessageDigest.isEqual`).
  - Sesi login disimpan di DataStore (`userId`). Keluar akun membersihkan back stack (`popUpTo`, `inclusive`).
  - Data kesehatan dan kredensial sensitif tidak dimasukkan ke dalam log (`Log.d`/`println`).
- **Kredensial Akun Demo (untuk pengujian internal)**:
  - Pakar: `dr.andini@email.com` / `password123` (Kode Undangan Pendaftaran Pakar: `EMBRYA-PAKAR`)
  - Ibu Hamil: `siti.aminah@email.com` / `password123` (Siti Aminah, 28 Mg)
- **Manajemen File & Privasi Media**:
  - Lampiran foto disimpan privat di `filesDir/photos/`. `PhotoUtils` memastikan penghapusan hanya berlaku untuk file cache/internal aplikasi, galeri asli tidak pernah dihapus.

## Verifikasi Integrasi (26 Desember 2026)

### Akun demo untuk pengujian lokal
- Pakar: `dr.andini@email.com` / `password123`
- Ibu Hamil: `siti.aminah@email.com` / `password123`
- Kode undangan pendaftaran Pakar: `EMBRYA-PAKAR`
- Akun dan data demo disimpan lokal di Room; aplikasi ini belum menyinkronkan data antarperangkat.

### Pemeriksaan yang dijalankan
- `.\gradlew.bat testDebugUnitTest assembleDebug` — **berhasil**. 27 unit test lulus, 0 gagal; APK debug berhasil dibuat.
- `.\gradlew.bat compileDebugAndroidTestKotlin` — **berhasil**. Sumber instrumented test berhasil dikompilasi.
- `.\gradlew.bat connectedDebugAndroidTest` — **belum dapat dijalankan** karena Gradle melaporkan `No connected devices!`; APK test berhasil dikompilasi sebelum task perangkat gagal.
- Build menampilkan peringatan konfigurasi AGP experimental dan Kotlin menggunakan target JVM 24 karena target JDK 25 belum didukung sepenuhnya.

### Pengujian emulator yang masih perlu dilakukan
Pada pemeriksaan ini tidak ada emulator AVD maupun perangkat Android yang terhubung. Oleh karena itu, instrumented test dan alur UI manual belum dijalankan. Setelah emulator/perangkat tersedia:

1. Jalankan `.\gradlew.bat connectedDebugAndroidTest` untuk menjalankan `EmbryaDatabaseSeedTest` dan instrumented test lain.
2. Buka aplikasi dan masuk sebagai Pakar demo. Pastikan dashboard menampilkan Siti, Ratna, Maya, dan Nurul beserta tingkat risiko demo.
3. Keluar, daftarkan akun Ibu Hamil dengan memilih Pakar demo, lalu simpan cek keluhan. Masuk kembali sebagai Pakar dan periksa pasien serta risiko pada dashboard dan detail rekap.
4. Coba kode undangan Pakar yang salah dan `EMBRYA-PAKAR`; pastikan yang salah ditolak dan yang benar diterima.
5. Coba mendaftarkan ulang email yang sudah dipakai; pastikan aplikasi menolak duplikasi.

Jangan memasukkan kata sandi atau data kesehatan ke log saat menjalankan pengujian. Hasil langkah emulator belum diklaim berhasil sampai benar-benar dijalankan.
