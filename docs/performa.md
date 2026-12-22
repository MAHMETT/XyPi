# Performa — TAHAP 1: ukur (22 Des 2026)

Perilaku dan tampilan tidak berubah di tahap ini. Perubahan kode hanya infra
pengukuran: modul `:macrobenchmark`, `<profileable>` di manifest, dan build
type `benchmark` (seperti rilis, tanda tangan debug) agar benchmark bisa jalan.

## Status perangkat: belum ada pengukuran di HP

`adb devices` kosong dan paket emulator belum terinstall di mesin ini.
Angka cold start, frame P50/P90/P99, PSS, dan CPU **belum terukur** — tabel
di bawah hanya berisi yang benar-benar diukur di host. Jangan pakai angka
HP sebelum benchmark dijalankan di perangkat fisik (lihat perintah di bawah).

## Terukur di host (22 Des 2026)

Perintah: `./gradlew lint testDebugUnitTest assembleRelease :macrobenchmark:compileBenchmarkKotlin :macrobenchmark:assembleBenchmark`
Hasil: `BUILD SUCCESSFUL`, lint lolos, 80/80 unit test lolos.

| Ukuran | Nilai terukur |
|---|---|
| APK rilis (unsigned) | **1.728.810 byte** (~1,65 MiB), SHA-256 `2d4fc8a9…8703d3c55` |
| Isi terbesar | `classes.dex` 2.438.304 B (belum terkompresi), `resources.arsc` 192.188 B, font Atkinson 114.552 B + Outfit 33.080 B |
| Baseline profile di APK | `assets/dexopt/baseline.prof` ada (7.099 B), sumber hanya 5 aturan di `app/src/main/baseline-prof.txt` |
| Izin APK | Tetap 5 izin sebelumnya; tanpa `INTERNET`/`QUERY_ALL_PACKAGES` (terverifikasi `aapt2 dump badging`) |

Catatan: APK naik dari 1.629.554 byte di `docs/rilis.md` (T9) karena commit
sesudahnya (logo, redesign). Target PRD < 5 MB tetap terpenuhi jauh.

## Target awal: penilaian awal (belum terverifikasi di perangkat)

| Target | Penilaian |
|---|---|
| Cold start < 500 ms | Belum terukur. Definisi perlu dibelah dua: first frame vs daftar aplikasi tampil. `StartupTimingMetric` mengukur first frame — frame pertama saat ini teks "Memuat…" karena daftar menunggu query `LauncherApps` tanpa cache. Perbaikan cache (TAHAP 2) justru menargetkan waktu-sampai-daftar; metrik first-frame saja tidak menangkapnya. Usul: tambah pemanggilan `reportFullyDrawn()` satu baris setelah daftar tampil (perlu persetujuan, menyentuh kode app) atau ukur waktu-sampai-daftar dari trace Perfetto. |
| Frame P99 < anggaran refresh | Belum terukur. Anggaran = interval refresh (16,7 ms @60 Hz, 11,1 ms @90 Hz, 8,3 ms @120 Hz). `FrameTimingMetric` Macrobenchmark melaporkan durasi per frame; P99 dihitung dari JSON hasilnya. |
| PSS diam < 80 MB | Belum terukur, dan Macrobenchmark 1.5.0 tidak menyediakan PSS total (`MemoryUsageMetric.Mode.Last` hanya RSS/heap/GPU). Ukur lewat `adb shell dumpsys meminfo id.xypi` kolom TOTAL PSS setelah diam 10 detik. Target dipertahankan dulu sampai angka awal ada. |
| CPU ≈ 0% saat diam | Belum terukur. Tersangka utama statis: `LimitService` (lihat bottleneck #1). UI sendiri tidak punya polling terus-menerus. |
| APK < 5 MB | **Terpenuhi** (1,65 MiB terukur; font subset tidak sepadan: kedua font ≈ 9% APK). |

## 5 hambatan terbesar (audit statis; magnitudo = estimasi, bukan pengukuran)

1. **`LimitService` polling 2 detik selamanya, termasuk layar mati** —
   `LimitService.kt:99,278`: tiap poll memanggil AppOps (`:103`) *sebelum* cek
   layar, lalu `queryEvents` 5 menit + alokasi & sort daftar event
   (`:235-247`, `ForegroundTracker.kt:7`); cabang layar mati tetap delay
   2 detik dan heartbeat menulis file tiap 15 poll (`:120-130,214-221`),
   log tumbuh tanpa rotasi. Arah TAHAP 2: cek interaktif lebih dulu, suspend
   saat layar mati dan bangun lagi oleh `ACTION_SCREEN_ON`, lewati baca
   foreground bila tidak ada aplikasi pengganggu terpasang. Interval 2 detik
   saat layar menyala dipertahankan (batas sesi PRD F3 tetap terpenuhi).
2. **Cold start tergerbang query penuh tanpa cache** — `AppRepository.kt:31,98-107`:
   tidak ada cache memori/disk, frame pertama selalu "Memuat…"; setiap event
   `LauncherApps.Callback` (`:40-56`) memicu sweep penuh baru tanpa debounce
   atau pembatalan (event instalasi aplikasi = banyak sweep balapan);
   instan repository duplikat di `SettingsActivity.kt:50`, `PauseActivity.kt:65`,
   `OnboardingActivity.kt:53` menggandakan kerja itu. Sortir terjadi dua kali
   (`AppRepository.kt:109` + `AppDrawerScreen.kt:90`).
3. **Seretan rel huruf: recomposition per event pointer** — `AlphabetRail.kt:93-121`:
   `dragY` dibaca di badan komposisi, jadi tiap gerakan jari me-recompose
   rail dan menggambar ulang Canvas (`:224-283`). Layout *tidak* ikut berubah
   (tinggi hanya dari jumlah huruf, `:156`). Ditambah `scrollToItem` per
   pergantian huruf (`AppDrawerScreen.kt:254-262`). Arah TAHAP 2: posisi
   seret dibaca hanya di fase draw; `graphicsLayer` tidak cocok di sini
   (tidak ada penempatan yang dilewati, hanya fase baca yang dipindah).
4. **Drawer recompose utuh saat crossing seksi + tanpa `contentType`** —
   `AppDrawerScreen.kt:139-141,253,282`: `activeLetter` (derivedStateOf)
   dibaca di komposisi sehingga tiap crossing seksi me-recompose seluruh
   drawer dan membangun ulang `LazyListScope` (`:222-249`); `items` tanpa
   `contentType` (`:198,235`), kunci = gabungan string (`:237`); grouping ulang
   tiap `customLabels`/`favorites` berubah (`:91-115`).
5. **Halaman "Batas aplikasi" menyusun semua aplikasi sekaligus** —
   `SettingsScreen.kt:373-384` di dalam Column `verticalScroll`
   (`XypiScaffold.kt:33-34`): 200+ baris terkomposisi + terukur saat halaman
   dibuka, masing-masing `TextRow` membuat interaction source & collector
   (`TextRow.kt:53-54`), ditambah repository kedua (`SettingsActivity.kt:50`).

Sudah baik, jangan disentuh: tidak ada pemuatan ikon aplikasi di mana pun
(grep `loadIcon` bersih); R8 + resource shrinking sudah aktif
(`app/build.gradle.kts:29-36`); `LazyColumn` drawer sudah berkunci; pencarian
sudah debounce 120 ms; teks rel diukur sekali (`AlphabetRail.kt:143-152`);
statistik hanya dimuat saat halaman dibuka.

## Menjalankan benchmark di HP asli (setelah perangkat terhubung)

Prasyarat: HP fisik (library menolak emulator), USB debugging aktif,
onboarding selesai (`onboarding_completed=true`, jangan clear data sesudahnya),
disarankan Android 14+ agar data tidak ter-reset antar-iterasi, baterai > 20%.

```bash
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest
# satu benchmark:
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=id.xypi.benchmark.StartupBenchmark#coldStart
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=id.xypi.benchmark.ScrollBenchmark#scrollDrawer
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=id.xypi.benchmark.RailDragBenchmark#dragAlphabetRail
```

Catatan: benchmark dibatasi ke build type `benchmark` di modul
macrobenchmark (match ke build type `benchmark` pada `:app`, fallback release).

CPU/baterai layanan: bandingkan `adb shell dumpsys batterystats --reset`,
biarkan layar mati 10 menit dengan layanan aktif, lalu
`adb shell dumpsys batterystats id.xypi`. PSS:
`adb shell dumpsys meminfo id.xypi` (TOTAL PSS setelah diam 10 detik).

## Rencana TAHAP 2 (satu masalah per commit, setelah persetujuan)

1. `LimitService`: suspend saat layar mati, cek interaktif pertama, lewati
   baca foreground bila tak ada pengganggu. (CPU/baterai)
2. Cache daftar aplikasi: snapshot disk + memori, tampilkan cache di frame
   pertama, refresh background, debounce + single-flight, terapkan perubahan
   per paket dari callback, cache rusak dibangun ulang. (cold start)
3. Satu repository untuk semua activity; hapus instance duplikat. (cold start/CPU)
4. Drawer & rel: `contentType`, hapus sort ganda, persempit kunci remember,
   baca posisi seret di fase draw. (frame P99)
5. Halaman "Batas aplikasi" menjadi `LazyColumn` berkunci. (jank buka Pengaturan)
6. Baseline profile tergenerate dari perangkat menggantikan 5 aturan tangan. (cold start)

Urutan final dan perincian tiap commit mengikuti angka awal dari perangkat.
Perubahan yang tidak memberi perbaikan terukur dibatalkan (TAHAP 3).
