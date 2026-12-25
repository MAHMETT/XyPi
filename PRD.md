# PRD: Launcher Teks Anti-Brainrot (nama sementara: "xypi")

Status: rilis publik pertama v0.7.4 (23 Des 2026) · Platform: Android · Target awal: mahasiswa (asumsi)

Snapshot implementasi (23 Des 2026, termasuk working tree `feat/multi-language` yang belum dirilis): daftar teks + rel huruf, favorit maks. 7, pencarian, aplikasi tersembunyi (gerbang kunci layar), sesi jeda sadar, statistik Waktu layar, 4 ukuran font, dan onboarding 4 langkah sudah terimplementasi. Yang belum selesai: uji T1 24 jam di 2 merek dan uji pengguna T6 (lihat `TASKS.md`), rilis Play non-kode (lihat `docs/rilis.md`), serta bahasa Inggris yang masih draft AI menunggu native review (lihat `docs/i18n-inventory.md`).

## 1. Masalah
Mahasiswa sering membuka HP tanpa tujuan, lalu tertahan di video pendek atau media sosial. Grid ikon berwarna dan badge mengundang ketukan refleks. Ini masih hipotesis dan perlu diuji lewat wawancara.

## 2. Tujuan
1. Mengurangi pembukaan aplikasi pengganggu secara impulsif.
2. Membuka aplikasi yang dibutuhkan dalam maksimal 2 gerakan.
3. Terasa instan dan ringan.
4. Data tidak pernah keluar dari HP.

## 3. Bukan tujuan (v1)
| Tidak dikerjakan | Alasan |
|---|---|
| Blokir Reels/Shorts di dalam aplikasi | Butuh AccessibilityService, berisiko di review Play. Catatan (25 Des 2026): AccessibilityService kini dipakai **hanya** untuk Clean Apps di bawah pengecualian `AGENTS.md`; risiko deklarasi Play tetap ada dan v1 Clean Apps ditahan (belum dirilis) |
| iOS | Tidak mengizinkan launcher pengganti |
| Akun, sinkronisasi, backend | Bertentangan dengan ringan dan privat |
| Widget, tema warna, ikon | Di luar arah produk |
| Pembayaran / Pro | Setelah retensi terbukti |

## 4. User story
- Sebagai mahasiswa, saya ingin melihat hanya aplikasi penting di layar utama agar tidak tergoda.
- Saya ingin melompat ke aplikasi lewat huruf di samping dengan satu jempol.
- Saya ingin dijeda sebelum membuka aplikasi pengganggu agar sempat berpikir.
- Saya ingin batas harian per aplikasi agar tidak kebablasan.

## 5. Kebutuhan P0

### F1. Daftar aplikasi utama (direvisi 22 Des 2026, keputusan pemilik)
- [x] Tidak ada Home screen terpisah (jam/tanggal dihapus). Tampilan utama langsung daftar semua aplikasi, urut abjad.
- [x] Maksimal 7 aplikasi favorit tampil sebagai grup "Favorit" paling atas (sekaligus tetap muncul di posisi alfabetisnya), dan grup itu juga menjadi entri paling atas di rel huruf.
- [x] Pill melayang di pojok kanan bawah daftar berisi: buka aplikasi tersembunyi (kunci), Waktu layar, dan Pengaturan.
- [x] Aplikasi baru atau terhapus langsung tercermin.
- [x] Aplikasi profil kerja ikut tampil.
- [x] Tekan lama: favorit, ganti nama, tandai pengganggu, info aplikasi, sembunyikan.
- [x] Kolom pencarian opsional (toggle di Pengaturan, debounce 120 ms); aplikasi tersembunyi tidak tampil di daftar utama dan halamannya dijaga gerbang kunci layar perangkat. Kolom pencarian yang sama (komponen `DebouncedSearchField`) juga ada di halaman Batas aplikasi dan Aplikasi tersembunyi di Pengaturan.

### F2. Scroll huruf
- [x] Rel huruf di kanan (opsi kiri lewat dropdown inline di Pengaturan), hanya huruf yang punya aplikasi. Rel berbentuk kurva mengikuti jari.
- [x] Menyeret jari melompatkan daftar, dengan getar ringan per huruf.
- [x] Nama diawali angka atau simbol masuk `#`.
- [x] Bisa dipakai dengan TalkBack (rel dibaca sebagai penggeser dengan nilai huruf aktif).

### F3. Jeda sadar (direvisi 22 Des 2026, keputusan pemilik)
- [x] Membuka aplikasi bertanda "pengganggu" menampilkan modal pilihan durasi sesi: preset 15/30/60 menit atau kustom 1-120 menit. Bukan timer hitung mundur.
- [x] "Tidak jadi" selalu tersedia. Pilihan durasi langsung membuka aplikasi dengan izin sesi hingga durasi itu berakhir; sesi yang masih aktif membuat aplikasi bisa dibuka lagi tanpa modal sampai habis.
- [x] Berlaku juga bila aplikasi dibuka lewat notifikasi atau Recents (ditegakkan service). Sesi yang habis saat aplikasi dibuka dari mana pun menampilkan modal waktu habis.
- [x] Saat sesi berakhir ketika aplikasi sedang dipakai, modal dua pilihan muncul di atas aplikasi: "Perpanjang" (membuka modal pilihan durasi yang sama) dan "Keluar" (kembali ke launcher). "Keluar" jadi tombol utama di atas dan tebal, "Perpanjang" di bawahnya. Dari drawer, "Keluar" kembali ke drawer; dari service, kembali ke launcher; "Perpanjang" kembali ke aplikasi target.
- [x] Sesi disimpan per paket dan dipakai bersama lintas profil. Segmen berhenti saat pengguna meninggalkan aplikasi dan lanjut saat dibuka lagi; waktu tidak terpakai saat service mati, HP reboot, atau jam diubah. Saat layanan batas waktu tidak aktif, sesi tersimpan dianggap kedaluwarsa ketika aplikasi pengganggu dibuka dari drawer dan modal waktu habis ditampilkan; pemberian sesi baru dari pemilih durasi mengganti sesi basi tersebut, tetapi tidak pernah menimpa sesi aktif yang sedang dilacak layanan.
- [x] Di Pengaturan, halaman "Batas aplikasi" hanya berisi toggle aktif/tidak per aplikasi (tanpa pemilih menit), dan pengaturan jeda sadar berada di dalamnya sebagai satu alur yang sama: aplikasi aktif membuka modal sesi di atas.
- [x] Tidak ada lagi halaman Jeda terpisah dan tidak ada hitung mundur detik. Pause/Block dirender langsung di window Activity translucent (bukan `Dialog`), dan service mencoba ulang membuka modal tiap 30 detik selama aplikasi pengganggu di depan.

### F4. Batas waktu harian (digantikan sesi, 22 Des 2026)
- [x] Batas menit harian per aplikasi (15/30/60/kustom, reset tengah malam, "Tambah 5 menit") **digantikan** oleh sistem sesi F3 sebagai satu satunya penegakan. Keputusan pemilik: pengguna dapat memperpanjang sesi berulang kali lewat modal Perpanjang.
- [x] Data batas harian lama dibiarkan dormant di penyimpanan dan tidak lagi ditegakkan.
- [x] Layanan batas waktu dinyalakan manual atau otomatis saat sesi diberikan dari pemilih durasi; tanpa autostart atau boot otomatis.
- [x] Jika izin akses penggunaan dicabut, layanan dimatikan sistem, atau izin tampil di atas aplikasi hilang saat modal tertunda, pengguna diberi tahu lewat notifikasi.
- [x] Telepon, kontak, kontak darurat, Pengaturan, dan launcher ini tidak bisa diblokir.

### F5. Onboarding
- [x] Jadikan launcher default, pilih favorit, pilih pengganggu (4 langkah termasuk izin).
- [x] Izin (akses penggunaan, tampil di atas aplikasi, notifikasi) ditawarkan di langkah izin onboarding disertai alasannya; boleh dilewati.
- [x] Launcher tetap berfungsi jika izin ditolak.

### F6. Tampilan
- [x] Monokrom gelap saja (keputusan pemilik, 23 Des 2026). Lihat `DESIGN.md`.
- [x] Empat ukuran font pilihan pengguna (Kecil, Normal, Besar, Sangat besar) di samping skala font sistem.
- [x] Bahasa: Indonesia adalah fallback terakhir. Inggris disertakan sebagai draft AI yang menunggu native review. Locale tambahan hanya diadmit sesuai gate `docs/i18n-inventory.md` (terjemahan lengkap + native review; audit RTL bila relevan). Pemilih bahasa manual di Pengaturan tersedia di API 33+, API 26-32 mengikuti bahasa sistem.

### F7. Statistik waktu layar
- [x] Halaman Waktu layar: total rentang, tren 7 hari, aplikasi teratas (donut + legenda), dan porsi aplikasi pengganggu (gauge + legenda), semua grayscale.
- [x] Rentang pilihan: 1 jam, 3 jam, 12 jam, 24 jam terakhir, kemarin, 7 hari, 30 hari. Label durasi memakai plural yang benar per locale.

### F8. Pembersih cache / Clean Apps (25 Des 2026, keputusan pemilik; v1 ditahan)
- [x] Ikon pembersih di pill layar utama membuka halaman "Pembersih cache": analisis `StorageStats` per paket aplikasi terlihat (berurutan, bisa beberapa detik; angka dapat tertinggal beberapa menit dari keadaan sebenarnya).
- [x] Daftar aplikasi launchable urut cache terbesar dulu, dengan checkbox "Ikut dibersihkan"/"Dikecualikan"; v1 hanya profil utama (profil kerja tidak ikut).
- [x] "Bersihkan" memakai `CleanerAccessibilityService` di bawah pengecualian `AGENTS.md` (izin aksesibilitas adalah opsi keempat di "Izin & layanan", hitung "dari 4"; tanpa izin, tombol membuka modal permintaan izin; auto-start sekali lewat flag pending setelah izin aktif): membuka Info aplikasi (Settings) per aplikasi dan mengetuk "Clear cache" secara fail-closed — teks nama paket target wajib terlihat sebelum mengetuk, "Clear storage"/hapus data ditolak, berhenti pada ketidakcocokan identitas/label, timeout, izin dicabut, atau proses mati.
- [x] Widget melayang (`TYPE_ACCESSIBILITY_OVERLAY`, tanpa izin overlay) menampilkan progres dan tombol Hentikan/Jeda/Lanjutkan, dapat diseret; selesai/berhenti mengembalikan ke Pembersih cache. Hentikan tidak memunculkan modal selesai.
- [x] Modal selesai: total "dibersihkan" = jumlah ukuran saat penyegaran awal untuk tap terverifikasi (aproksimasi; `StorageStats` dapat tertinggal sehingga tidak mengukur ulang di akhir) dan ruang kosong `StatFs`.
- [x] Batasan v1: paket Settings terverifikasi hanya `com.android.settings` (paket Settings OEM lain gagal-aman dilewati), label layanan hanya locale sistem Indonesia/Inggris (locale lain gagal-aman); sel Android 16, Samsung/OneUI, dan locale Indonesia belum diuji di perangkat; risiko deklarasi Play tetap ada; v1 **ditahan** (belum dirilis) sesuai keputusan pemilik.

## 6. P1 / P2
- P1: jadwal fokus, cadangan lokal. (Statistik Waktu layar, pencarian, dan ukuran teks sudah diimplementasikan lewat revisi Desember 2026; lihat F1, F6, F7.)
- P2: mode ketat, Pro sekali bayar. Bahasa: lihat F6.

## 7. Teknis
- Kotlin, Jetpack Compose, DataStore. **Tidak ada Room** dan tanpa framework DI. Dua modul Gradle: `:app` dan `:macrobenchmark`. `minSdk 26`, `targetSdk 36`, `compileSdk 37` (minor 2), Java/Kotlin 17. R8 + resource shrinking untuk rilis; build type `benchmark` (non-debuggable, tanda tangan debug) untuk Macrobenchmark.
- Daftar aplikasi: `LauncherApps` dengan cache disk+memori dan delta per paket; deklarasi `<queries>` MAIN/LAUNCHER, tanpa `QUERY_ALL_PACKAGES`.
- Batas waktu/sesi: `UsageStatsManager` (Usage Access), overlay (`SYSTEM_ALERT_WINDOW`), foreground service tipe `specialUse` yang perlu dijelaskan saat review Play.
- Tanpa izin `INTERNET` dan `QUERY_ALL_PACKAGES`. Izin yang ada persis lima `uses-permission`: `PACKAGE_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS`; `BIND_ACCESSIBILITY_SERVICE` adalah izin bind milik `CleanerAccessibilityService` (bukan `uses-permission`), hanya untuk pengecualian Clean Apps di `AGENTS.md`.
- Locale: sumber string Indonesia di `values/` (fallback terakhir), terjemahan di `values-<locale>/`; filter locale build saat ini `in,en` dengan locale config tergenerate. Locale hanya dirilis jika lengkap dan direview native (gate `docs/i18n-inventory.md`); validasi `python3 tools/check_i18n.py .`

## 8. Metrik
| Metrik | Target (hipotesis) | Cara ukur |
|---|---|---|
| Cold start | < 500 ms di HP kelas menengah-bawah | Macrobenchmark |
| Ukuran APK rilis | < 5 MB | Build output |
| Scroll | Tanpa jank terlihat | Macrobenchmark |
| Masih default di hari ke-14 | ≥ 40% dari 10–20 penguji | Tanya langsung |
| Jeda berakhir "Tidak jadi" | ≥ 25% | Penghitung lokal, dibagikan sukarela |

Status terukur 23 Des 2026 di Redmi 9 (sumber `docs/performa.md`, snapshot sebelum perubahan i18n working-tree): APK rilis 1.734.746 byte (target terpenuhi), cold start TTID median 600 ms (target belum terpenuhi), frame scroll P99 15 ms (terpenuhi), frame seret rel P99 21 ms (membaik dari 77 ms, masih sedikit di atas anggaran 16,7 ms).

## 9. Pertanyaan terbuka
- **Menghambat:** apakah overlay + service cukup andal di Xiaomi, Oppo, dan Vivo? Penegakan sesi terbukti di Redmi 9 saat uji performa, tetapi uji T1 24 jam di minimal 2 merek belum dijalankan (lihat `T1-PANDUAN-UJI.md` dan `TASKS.md`).
- Apakah panjang sesi 15/30/60 menit terasa membantu atau mengganggu? (uji pengguna T6) Pertanyaan lama soal jeda 5 detik sudah tidak berlaku: tidak ada lagi hitung mundur detik, jeda kini berbentuk pilihan durasi sesi.
- Nama final aplikasi? `applicationId id.xypi` dan label `xypi` masih nilai sementara sampai diputuskan sebelum upload Play pertama (lihat `docs/rilis.md` §5).
