# Embrya untuk expo

## Pengaturan

Proyek yang aktif adalah [Embrya di Supabase](https://supabase.com/dashboard/project/icawfmuinigkroulrbot). Tiga migrasi di folder `migrations` sudah diterapkan di proyek ini. Terapkan sesuai urutan nama hanya saat menyiapkan proyek kosong. Skema privat `embrya_private` memuat `profiles`, `records` `invites`, `events` dan `rules`. Aplikasi mengakses fungsi di skema `public` melalui HTTPS.

Gradle membaca `SUPABASE_URL` dan `SUPABASE_PUBLISHABLE_KEY` dari lingkungan atau `local.properties` di root proyek. Gunakan publishable key. Simpan sandi basis data dan service role di luar aplikasi.

## Akun expo

1. Buka [SQL Editor](https://supabase.com/dashboard/project/icawfmuinigkroulrbot/sql/new) sebagai pengelola. Lihat undangan yang masih aktif dengan kueri berikut.

```sql
select code as undangan_pakar from embrya_private.invites order by code;
```

2. Gunakan satu kode secara privat untuk mendaftar sebagai tenaga kesehatan. Konfirmasikan email lalu masuk. Kode terpakai saat akun dibuat. Jika persediaan habis, pengelola bisa menjalankan `insert into embrya_private.invites default values returning code;`.
3. Ibu mendaftar tanpa memilih Pakar. Setelah konfirmasi email dan masuk, buka Profil → Izinkan pemantauan → Saya setuju. Ibu dapat tetap mencatat tanpa berbagi. Pastikan kedua perangkat terhubung ke internet.
4. Catat keluhan, aktivitas atau kontrol. Dari Rekap, pakar membuka detail pasien lalu meninjau keluhan. Periksa kembali koreksi di riwayat ibu. Gunakan data sintetis untuk expo.

## Sinkronisasi

Setelah login, CloudSync membaca dokumen Supabase dan memperbarui Room per akun. Pemeriksaan perubahan berikutnya dilakukan saat layar aktif dengan jeda lima detik setelah setiap siklus. Data yang belum terkirim disimpan lokal dan dicoba kembali selama sesi aktif atau setelah login berikutnya. Saat proses aplikasi berakhir, pengguna perlu masuk lagi. ID DataStore saja tidak memberikan akses ke server.

Semua akun expo berada di tim expo. Daftar pasien ditentukan server dari persetujuan ibu dan keanggotaan tim. Akun lama tidak otomatis berbagi. Profil → Cabut izin → Cabut akses menghentikan akses server setelah terkonfirmasi. Salinan di perangkat Pakar dibersihkan saat sinkronisasi berikutnya. Kolom pakarId di Room adalah penanda untuk cache per sesi Pakar. Kolom expert lama di Supabase tidak menentukan akses lagi.

Ibu mengirim dokumen pribadi melalui embrya_patient_save. Pakar menambah koreksi, arahan dan pengingat melalui embrya_team_event. Riwayat koreksi menyimpan nama, waktu, kategori dan alasan. Bila Pakar lain sudah menyimpan koreksi, tutup dialog dan buka ulang sebelum menilai kembali. Aturan SPKK diatur per tim melalui embrya_team_rules. Konflik penyuntingan catatan ibu pada dua perangkat dengan akun yang sama memerlukan rekonsiliasi manual.

Room menyimpan riwayat, hasil, jurnal aktivitas dan kontrol, rekap, foto, instruksi, pengingat dan catatan suplemen. Jadwal ANC dan aturan SPKK juga disinkronkan. Preferensi tampilan, alarm perangkat, penanda baca dan daftar persiapan pribadi tetap lokal. Batas dokumen adalah 16 MB termasuk foto yang dikodekan dalam Base64. Foto tunggal di atas 10 MB harus diperkecil sebelum diunggah. Untuk expo gunakan gambar kecil. Akun Room lama tidak diimpor otomatis.

## Pengujian

ExpoPairTest memakai dua emulator dengan file privat no_backup/team.json berisi dua akun sintetis sesuai peran. Jalankan dengan argumen stage secara berurutan. Pixel 10 menjalankan 1, 3 dan 5 untuk persetujuan, tinjauan dan pencabutan. Expo Pakar menjalankan 2, 4 dan 6 untuk akses tim, penolakan versi lama, aturan bersama dan pembersihan cache. Tes menggunakan data simulasi dan dimulai tanpa izin. Jangan jalankan di akun pengguna nyata. Kredensial expo tidak disertakan dalam Git maupun APK.
