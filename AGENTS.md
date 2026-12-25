# AGENTS.md

Baca `PRD.md`, `DESIGN.md`, dan `TASKS.md` sebelum bekerja.

## Stack
Kotlin, Jetpack Compose, DataStore, Coroutines/Flow. Tanpa Room, tanpa framework DI. Dua modul Gradle: `:app` dan `:macrobenchmark` (benchmark, di luar APK aplikasi).
`minSdk 26`, `targetSdk 36`, `compileSdk 37`. Baca versi dan dependensi aktual di `app/build.gradle.kts`, jangan menebak dari dokumen ini.

## Struktur
```
app/src/main/java/<paket>/
  data/      # repository, DataStore, logika sesi/statistik
  limit/     # usage, service, overlay
  ui/components/  ui/drawer/  ui/home/  ui/pause/  ui/settings/  ui/stats/  ui/theme/
macrobenchmark/  # modul benchmark terpisah (:macrobenchmark)
tools/check_i18n.py  # validasi kelengkapan string/plural antar-locale
```

## Aturan wajib
- Dilarang: izin `INTERNET`, `QUERY_ALL_PACKAGES`, analytics, ikon aplikasi di UI, dan AccessibilityService kecuali pengecualian berikut.
  - **Pengecualian AccessibilityService (Clean Apps):** hanya untuk Clean Apps atas inisiasi pengguna, terbatas pada mengklik Clear cache (bukan Clear storage/data) di Info aplikasi aplikasi yang dipilih pengguna pada paket Settings terverifikasi; wajib berhenti pada ketidakcocokan identitas/label, timeout, izin dicabut, atau proses mati; layanan dilarang membaca layar di luar paket target, mencatat atau mengirim isi layar, mengambil tangkapan layar, atau bertindak tanpa interaksi awal pengguna; pengecualian ditinjau ulang sebelum rilis publik/Play dan tidak berlaku otomatis untuk kegunaan lain.
- Library atau izin baru harus disetujui manusia.
- Warna, ukuran, dan font hanya dari `ui/theme`.
- Sumber string di `values/strings.xml`, bahasa Indonesia sebagai fallback terakhir; terjemahan di `values-<locale>/`, hanya dirilis jika lengkap dan direview native sesuai `docs/i18n-inventory.md`; string UI baru ditambahkan ke sumber Indonesia dulu, lalu diterjemahkan per batch; `app_name` ("xypi") tidak diterjemahkan.
- Tidak ada I/O atau query paket di main thread. Daftar aplikasi di-cache.
- Kerjakan hanya tugas yang diminta. Jika PRD ambigu, tanya.

## Peran
- **Orchestrator:** pecah satu tugas dari `TASKS.md`, delegasikan, verifikasi kriteria.
- **Designer:** hanya `ui/`, ikuti `DESIGN.md`, sertakan `@Preview` gelap dan font 200%.
- **Coding:** data, logika, dan tes.

## Selesai berarti
1. `./gradlew lint testDebugUnitTest assembleDebug` lolos. Jika menyentuh string/plural/locale, `python3 tools/check_i18n.py .` juga lolos.
2. Kriteria penerimaan terpenuhi, dengan langkah uji manual ditulis.
3. Logika waktu dan sesi (sisa waktu sesi, kedaluwarsa, durasi/plural) punya unit test.
4. Satu tugas, satu commit. Jangan klaim sudah diuji di HP jika belum.
