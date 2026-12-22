# AGENTS.md

Baca `PRD.md`, `DESIGN.md`, dan `TASKS.md` sebelum bekerja.

## Stack
Kotlin, Jetpack Compose, DataStore, Room, Coroutines/Flow. Satu modul `app`.
`minSdk 26`, `targetSdk 36`. Tanpa framework DI di MVP.

## Struktur
```
app/src/main/java/<paket>/
  data/      # repository, DataStore, Room
  limit/     # usage, service, overlay
  ui/home/  ui/drawer/  ui/pause/  ui/settings/  ui/theme/
```

## Aturan wajib
- Dilarang: izin `INTERNET`, `QUERY_ALL_PACKAGES`, AccessibilityService, analytics, ikon aplikasi di UI.
- Library atau izin baru harus disetujui manusia.
- Warna, ukuran, dan font hanya dari `ui/theme`.
- String di `strings.xml`, bahasa Indonesia.
- Tidak ada I/O atau query paket di main thread. Daftar aplikasi di-cache.
- Kerjakan hanya tugas yang diminta. Jika PRD ambigu, tanya.

## Peran
- **Orchestrator:** pecah satu tugas dari `TASKS.md`, delegasikan, verifikasi kriteria.
- **Designer:** hanya `ui/`, ikuti `DESIGN.md`, sertakan `@Preview` terang, gelap, dan font 200%.
- **Coding:** data, logika, dan tes.

## Selesai berarti
1. `./gradlew lint testDebugUnitTest assembleDebug` lolos.
2. Kriteria penerimaan terpenuhi, dengan langkah uji manual ditulis.
3. Logika waktu (reset harian, sisa waktu) punya unit test.
4. Satu tugas, satu commit. Jangan klaim sudah diuji di HP jika belum.
