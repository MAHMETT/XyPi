# Panduan Uji T1 — Risiko Batas Waktu (24 jam)

> **Status (23 Des 2026): dokumen historis/prototipe.** T1 selesai sebagai prototipe dan mekanismenya sudah berevolusi menjadi penegakan sesi saat ini (PRD F3/F4): tidak ada lagi prototipe overlay 60 detik, panel bawah "Mulai uji", atau notifikasi "Uji T1 batas waktu berjalan". Skenario ketahanan di bawah (keterandalan 24 jam, buka dari notifikasi/Recents, reboot, baterai) masih berguna sebagai daftar cek uji sesi di 2 merek, tetapi label UI dan langkah preparasinya merujuk UI lama dan harus disesuaikan sebelum dipakai. Uji 24 jam di 2 merek ini masih terbuka di `TASKS.md` (T1).

Prototipe menguji satu hal: **apakah pembacaan `UsageStatsManager` + foreground service + overlay cukup andal di HP nyata**, termasuk saat aplikasi dibuka dari notifikasi/Recents dan saat HP idle semalaman. Perilaku prototipe:

- Service berjalan dengan notifikasi menetap “Uji T1 batas waktu berjalan” (ada tombol **Berhenti** di notifikasi).
- Tiap 2 detik service membaca aplikasi di depan. Aplikasi yang sama terus di depan **60 detik** (layar menyala) → muncul layar **“Waktu \<app\> habis.”** + tombol **Kembali**.
- Pindah aplikasi, membuka xypi/Home, atau matikan layar = hitungan mulai dari 0 lagi. Setelah **Kembali**, kembali ke aplikasi yang sama mulai hitungan baru (bisa terblokir lagi setelah 60 detik berikutnya) — ini perilaku prototipe yang memang dicatat, bukan kegagalan.
- Log internal tersimpan di `files/t1-log.txt` (baris `FOREGROUND`, `OVERLAY_REQUEST`, `OVERLAY_FAIL`, `USAGE_PERMISSION_MISSING`, `SCREEN_OFF`, `SERVICE_STOPPED`).

## Persiapan

Perangkat 1 (sudah terpasang dari adb, serial `1803905c0411`): **Xiaomi Redmi 9, Android 13**.
Perangkat 2 (merek lain, mis. Oppo/Vivo/Samsung — oleh penguji kedua): …diisi saat uji…

1. Buka xypi → panel bawah layar utama, aktifkan tiga izin (status harus **Aktif**):
   - **Izin akses penggunaan** → cari “xypi”, nyalakan. Alasan di layar: “Untuk menghitung waktu pakai, izinkan akses penggunaan. Data tetap di HP ini.”
   - **Izin tampil di atas aplikasi** → nyalakan untuk xypi. Alasan: “Untuk menampilkan layar batas waktu di atas aplikasi lain, izinkan tampil di atas aplikasi.”
   - **Izin notifikasi** → izinkan (notifikasi service harus terlihat).
2. Tekan **Mulai uji**. Pastikan notifikasi “Uji T1 batas waktu berjalan” muncul.
3. **Fase A (default pabrik): jangan ubah pengaturan baterai/autostart dulu.** Fase ini mengukur keandalan tanpa bantuan. Pengaturan baterai baru diubah di Fase B setelah hasil Fase A tercatat.

## Uji berskrip (kerjakan Fase A, catat tiap baris di tabel akhir)

Ukurlah latensi dengan stopwatch dari saat aplikasi selesai terbuka penuh. Overlay diharapkan muncul pada detik 60–62 (polling 2 detik). Lewat dari detik 65 = dicatat sebagai gagal target ≤5 detik (standar F4 di PRD).

| # | Skenario | Lulus bila |
|---|---|---|
| 1 | Buka 1 aplikasi target (mis. browser/media sosial), diam 70 detik | Overlay muncul ≤ detik 65 |
| 2 | Tekan **Kembali**, diam di aplikasi yang sama 70 detik | Overlay muncul lagi ≈60 dtk setelah kembali (hitungan reset) |
| 3 | Di tengah menit pertama, pindah ke aplikasi lain 10 detik, kembali ke aplikasi pertama | Overlay **tidak** muncul sebelum 60 dtk penuh di aplikasi pertama |
| 4 | Tutup paksa/mati latar aplikasi target, buka lagi **lewat ketukan notifikasi** aplikasi itu | 60 dtk di depan → overlay muncul |
| 5 | Buka aplikasi target dari **Recents** (tahan tombol Home / gesture recents) | 60 dtk di depan → overlay muncul |
| 6 | Di detik ~30 matikan layar 5 menit, nyalakan, lanjutkan di aplikasi yang sama | Tidak langsung terblokir; overlay baru setelah 60 dtk sejak layar menyala lagi |
| 7 | Saat service jalan, cabut **Izin akses penggunaan** di Pengaturan, diam 70 dtk di aplikasi target, lalu nyalakan lagi izin | Selama izin mati: tidak ada overlay, teks notifikasi berubah jadi “Izin penggunaan belum aktif…”. Setelah izin hidup lagi: pemantauan lanjut (overlay ~60 dtk sejak aplikasi terdeteksi lagi) |
| 8 | Saat service jalan, cabut **Izin tampil di atas aplikasi**, diam 70 dtk | Catat apa yang terjadi (overlay gagal/tidak muncul adalah temuan sah — cocokkan log `OVERLAY_REQUEST`/`OVERLAY_FAIL`), lalu nyalakan lagi dan ulangi skenario 1 |

## Uji ketahanan 24 jam (Fase A dilanjutkan)

1. Biarkan service jalan semalaman (HP tidak sedang dipakai, tidak dicharge-margin: bebas, catat apa adanya).
2. Catat: pagi harinya apakah notifikasi masih ada? Buka xypi — status **Berhenti**/**Mulai uji** menunjukkan apa?
3. Cek **Pengaturan → Baterai → penggunaan baterai per aplikasi** untuk xypi (catat %).
4. Ulangi skenario 1 dan 4 di pagi hari.
5. Uji reboot: mulai ulang HP; service diprediksi **tidak** menyala sendiri (prototipe tidak punya boot receiver). Catat waktunya — hilang/tidak yang Anda amati tetap dicatat apa adanya.
6. Tarik log dari HP (hubungkan USB):
   `adb exec-out run-as id.xypi cat files/t1-log.txt > t1-log.txt`
   (alternatif selama sesi berjalan: `adb logcat -s XypiT1`)

## Fase B (mitigasi — hanya setelah Fase A tercatat)

Ubah pengaturan baterai xypi menjadi **tanpa batasan/tak dibatasi** (di MIUI: Kelola aplikasi → xypi → Penghemat baterai → Tanpa batasan; aktifkan juga autostart bila ada. Di Oppo/Vivo: setara “izinkan berjalan di latar” + kunci di recents bila tersedia). Ulangi: uji idle 2 jam dan skenario 1. Kemudian berhenti membandingkan — tujuan Fase B hanya mengetahui apakah mitigasi menolong.

## Yang harus dikembalikan ke orchestrator

1. File ini dengan tabel hasil terisi (di bawah), untuk kedua perangkat bila sudah ada.
2. `t1-log.txt` dari tiap perangkat.
3. Foto/video layar overlay (opsional, sangat membantu).

| Waktu | Perangkat (merek/model/Android) | Skenario # | Aplikasi | Overlay muncul? (detik ke-) | Kembali bekerja? | Fase baterai | Catatan singkat |
|---|---|---|---|---|---|---|---|
| | Xiaomi Redmi 9 / Android 13 | | | | | Default (Fase A) | |
| | | | | | | | |

Jawaban minimum yang dibutuhkan untuk keputusan lanjut/ubah pendekatan (PRD §9):

- Skenario 1, 4, 5 di kedua merek: berhasil berapa kali dari berapa, latensi detik keberapa?
- Semalaman: notifikasi & log selamat, atau service mati pada jam berapa (baris log terakhir)?
- Ada kegagalan total (tidak pernah muncul sama sekali, atau muncul tanpa pemicu)?

## Keluar / membersihkan

Tekan **Berhenti** di aplikasi atau di notifikasi, cabut izin bila mau, dan uninstall seperti biasa. Tidak ada data yang keluar HP: log hanya di penyimpanan internal aplikasi.
