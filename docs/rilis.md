# Rilis xypi — catatan T9

Dokumen ini adalah bahan pengisian Play Console dan catatan ukuran untuk rilis pertama.
Bagian yang ditandai **[manusia]** harus dilengkapi/di-hosting oleh pemilik proyek sebelum upload.

> **Snapshot historis (diperbarui 23 Des 2026).** Angka artefak §1 adalah keadaan T9 (22 Des 2026) dan sudah tidak berlaku: APK rilis sesudahnya 1.734.746 byte (lihat `docs/performa.md`), dan perubahan bahasa di working tree (`values-en/`, plurals, pemilih bahasa) mengubah ukuran lagi. Ukur ulang artefak dan hash sebelum upload; jangan memakai angka §1 untuk submit. Rilis publik pertama sudah terbit di GitHub sebagai v0.7.4 (23 Des 2026); jalur Play di dokumen ini belum dijalankan.

## 1. Artefak dan ukuran (terverifikasi 22 Des 2026)

Perintah: `./gradlew lint testDebugUnitTest assembleDebug assembleRelease bundleRelease`

| Artefak | Byte | SHA-256 |
|---|---|---|
| APK rilis unsigned | 1.629.554 (~1,55 MiB) | `25b2ce50264fc5b7bd2269332a5ba8583aa0081f135cd95d934b99179091cba6` |
| AAB rilis unsigned | 3.831.072 (~3,65 MiB) | `7350c105520d8df44d5223a2c063ad71968b9dce27f3788a3c120a40dd0076cd` |

- Target metrik PRD §8 **APK rilis < 5 MB: TERPENUHI** (1,63 MB).
- APK rilis di atas **belum ditandatangani** — hanya artefak pengukuran, tidak bisa di-install.
- Verifikasi aapt2 pada APK rilis: `targetSdkVersion 36`, `minSdkVersion 26`, tidak ada
  `application-debuggable`, `allowBackup=false`, izin persis seperti §3 (ditambah permission
  signature otomatis `id.xypi.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` dari AndroidX).
- Lint rilis: 0 error. Unit test saat itu: 48/48 lolos. Jumlah test bertumbuh sejak itu (107 metode `@Test` per 23 Des 2026, termasuk test bahasa dan sesi); jalankan ulang untuk angka rilis berikutnya.

## 2. Status metrik PRD §8

| Metrik | Target | Status |
|---|---|---|
| Ukuran APK rilis | < 5 MB | **Terpenuhi** — 1.734.746 byte pada snapshot performa 23 Des 2026 (sebelum perubahan i18n working-tree; ukur ulang sebelum submit) |
| Cold start | < 500 ms (HP kelas menengah-bawah) | Terukur di Redmi 9: TTID median 600 ms — **belum terpenuhi** (lihat `docs/performa.md`). Baseline profile tangan 5 aturan terbundel (`assets/dexopt/baseline.prof`); profil penuh tergenerate menunggu perangkat API 34+ yang Perfetto-nya sehat |
| Scroll tanpa jank | Tanpa jank terlihat | Terukur di Redmi 9: frame scroll P99 15 ms (**terpenuhi**), frame seret rel P99 21 ms (membaik dari 77 ms, masih sedikit di atas anggaran 16,7 ms) |
| Masih default di hari ke-14 | ≥ 40% dari 10–20 penguji | Tugas T6 — uji pengguna di akhir, di luar kode |
| Jeda berakhir "Tidak jadi" | ≥ 25% | Penghitung lokal belum diimplementasikan; ukur lewat wawancara T6, atau tambah penghitung lokal sebelum closed testing bila diinginkan |

## 3. Izin dan deklarasi Play Console

Aplikasi **tidak** memiliki izin `INTERNET` atau `QUERY_ALL_PACKAGES`. Aplikasi memiliki layanan aksesibilitas `CleanerAccessibilityService` (izin bind `BIND_ACCESSIBILITY_SERVICE`) **hanya** untuk Clean Apps di bawah pengecualian `AGENTS.md`: membaca Info aplikasi/penyimpanan Settings di perangkat dan mengetuk "Clear cache" atas inisiasi pengguna. Risiko deklarasi AccessibilityService di review Play tetap ada; v1 Clean Apps **ditahan** (belum dirilis). Daftar aplikasi dibaca lewat `LauncherApps` dengan deklarasi `<queries>` MAIN/LAUNCHER (PRD §7).

| Izin | Alasan (siap tempel ke form deklarasi) |
|---|---|
| `PACKAGE_USAGE_STATS` | Fungsi inti aplikasi: membaca aplikasi yang sedang di depan dari UsageStatsManager untuk menegakkan sesi jeda sadar yang dipilih pengguna sendiri (15/30/60/kustom 1-120 menit, dapat diperpanjang) dan untuk menghitung sisa waktu sesi. Izin diberikan pengguna secara sadar lewat Pengaturan Android; data diproses dan disimpan hanya di perangkat, tidak pernah dikirim keluar |
| `SYSTEM_ALERT_WINDOW` | Menampilkan modal pilihan durasi sesi dan layar "Waktu habis" di atas aplikasi lain, termasuk ketika aplikasi pengganggu dibuka lewat notifikasi atau Recents. Tanpa izin ini sesi tidak bisa ditegakkan dari service latar. Diberikan pengguna lewat Pengaturan Android |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | Memantau aplikasi di depan secara berkala agar batas waktu bisa ditegakkan real-time (termasuk saat aplikasi target sedang dipakai). Berjalan dengan notifikasi menetap yang terlihat pengguna dan bisa dihentikan kapan saja. Subtype yang dideklarasikan di manifest: "Memantau aplikasi di depan untuk menampilkan layar batas waktu pada uji prototipe T1" |
| `POST_NOTIFICATIONS` | Menampilkan notifikasi foreground service (indikator batas waktu aktif) dan pemberitahuan bila izin penggunaan dicabut |
| `BIND_ACCESSIBILITY_SERVICE` (service `CleanerAccessibilityService`) | Bukan `uses-permission`. Hanya untuk Clean Apps yang diinisiasi pengguna: membuka Info aplikasi (Settings) dan mengetuk "Clear cache" pada aplikasi yang dipilih pengguna, fail-closed (teks nama paket target harus terlihat, "Clear storage"/hapus data ditolak, berhenti pada timeout/izin dicabut/proses mati). Tidak membaca layar di luar paket target, tidak mencatat atau mengirim isi layar, tanpa tangkapan layar dan tanpa jaringan; dapat dicabut kapan saja di Pengaturan Android. v1 ditahan (belum dirilis) |

- **Data safety (form Play):** tidak ada data yang dikumpulkan atau dibagikan. Tidak ada akun,
  tidak ada analytics, tidak ada jaringan. Data yang diproses di perangkat: daftar aplikasi
  terinstal (label/nama paket), preferensi pengguna (favorit, batas, jeda), hitungan pakai harian,
  dan — hanya untuk Clean Apps atas inisiasi pengguna — layar Info aplikasi/penyimpanan Settings
  yang dibaca lokal untuk memverifikasi paket target dan mengetuk "Clear cache" (tidak direkam
  atau dikirim, tanpa tangkapan layar; izin aksesibilitas dapat dicabut kapan saja di Pengaturan
  Android). Semuanya diproses hanya di perangkat dan tersimpan lokal (DataStore + file log
  internal), dikecualikan dari backup cloud, transfer antarperangkat, dan `adb backup`
  (`allowBackup=false` + `data_extraction_rules.xml` + `backup_rules.xml`).
- **Iklan:** tidak ada. **Advertising ID:** tidak dipakai.

## 4. Kebijakan privasi (teks siap hosting)

> **[manusia: hosting teks ini di URL publik dan isi kontak sebelum submit]**
>
> Terakhir diperbarui: [tanggal rilis]
>
> xypi adalah launcher Android teks dengan batas waktu aplikasi. Kebijakan ini menjelaskan data yang diproses aplikasi.
>
> **Data yang tidak dikumpulkan.** xypi tidak mengumpulkan, mengirim, atau membagikan data pribadi apa pun. Aplikasi tidak memiliki izin akses internet, tidak memiliki akun pengguna, dan tidak memuat analytics atau pelacak iklan.
>
> **Data yang diproses di perangkat Anda.** Demi menjalankan fitur, aplikasi menyimpan secara lokal di perangkat Anda: daftar aplikasi yang terinstal beserta labelnya, pilihan Anda (favorit, batas waktu, durasi jeda, aplikasi tersembunyi, tanda pengganggu, nama kustom), hitungan waktu pakai harian per aplikasi, dan catatan log internal untuk keperluan diagnosis batas waktu. Bila Anda mengizinkan akses penggunaan (Usage Access), aplikasi membaca aplikasi yang sedang di depan untuk menegakkan batas yang Anda atur; pembacaan ini terjadi hanya di perangkat.
>
> **Backup.** Data aplikasi tidak ikut dicadangkan ke cloud, tidak ditransfer antarperangkat, dan tidak dapat diambil lewat `adb backup`.
>
> **Perubahan.** Bila kebijakan ini berubah, teks di halaman yang sama akan diperbarui beserta tanggalnya.
>
> **Kontak:** [email pengembang]

## 5. Signing [manusia]

1. Buat upload key **di luar repo** dan simpan salinannya terpisah dari perangkat utama, mis.:
   `keytool -genkeypair -v -keystore ~/xypi-upload.keystore -alias xypi -keyalg RSA -keysize 2048 -validity 10000`
2. `*.keystore`, `*.jks`, dan `keystore.properties` sudah masuk `.gitignore` — jangan pernah commit keystore.
3. Daftarkan aplikasi ke Play App Signing saat membuat listing pertama (Google memegang signing key final).
4. **[manusia]** Putuskan nama final aplikasi dan `applicationId` **sebelum** upload pertama —
   keduanya tidak bisa diubah untuk listing yang sama. Nilai saat ini sementara: label `xypi`, `applicationId id.xypi`.

## 6. Closed testing [manusia]

1. Buat aplikasi di Play Console, upload AAB yang sudah ditandatangani, isi deklarasi §3,
   data safety (tidak ada data dikumpulkan/dibagikan), dan URL kebijakan privasi §4.
2. Buat track **closed testing**, tambahkan 10–20 penguji (kebutuhan jumlah penguji & durasi
   opt-in untuk akses production ditentukan kebijakan Play saat ini — periksa di Console;
   untuk akun personal baru umumnya 20 penguji selama 14 hari).
3. Penguji yang sama menjalankan uji T6: setelah 14 hari catat yang masih menjadikan xypi
   launcher default (target ≥40%) dan hasil jeda "Tidak jadi" (target ≥25%), plus sesi 24 jam
   prototipe batas waktu (minimal 2 merek HP — lihat `T1-PANDUAN-UJI.md`) sebelum production.
4. Produksi hanya diajukan setelah hasil T1/T6 tercatat dan targetSdk memenuhi syarat Play yang berlaku saat upload.

## 7. Sisa pekerjaan non-kode sebelum rilis

- Ikon aplikasi: ikon adaptif launcher sudah ada (`@mipmap/ic_launcher`, commit logo XyPi). Konfirmasikan kualitasnya untuk listing **[manusia]**; larangan ikon hanya berlaku untuk UI aplikasi.
- Nama final aplikasi dan `applicationId` (PRD §9, §5 di atas) — putuskan sebelum upload pertama.
- Baseline profile penuh: modul `:macrobenchmark` sudah ada dan terkompilasi; generator profil perlu perangkat API 34+ yang Perfetto-nya sehat (di Redmi 9 API 33, library Macrobenchmark gagal karena crash `traced_probes` dan reset data — bukti di `docs/performa.md`).
- Bahasa: Inggris masih `candidate-batch-1` (draft AI, menunggu native review) di `docs/i18n-inventory.md` — belum boleh dirilis ke Play; locale build saat ini difilter `in,en`, jadi putuskan admission atau cabut `en` dari build rilis sebelum submit.
- Ukur ulang artefak (§1) sesudah perubahan bahasa, dan jalankan `python3 tools/check_i18n.py .`.
- Syarat targetSdk Play dapat berubah sebelum tanggal upload; periksa kembali saat submit.
