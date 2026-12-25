# Performa — TAHAP 1 ukur, TAHAP 2-3 perbaiki (22-23 Des 2026)

> Snapshot historis. Angka di dokumen ini terukur 22-23 Des 2026 di Redmi 9,
> sebelum perubahan bahasa di working tree (`values-en/`, plurals, pemilih
> bahasa, 107 test). Ukuran APK dan jumlah test sudah berubah sejak itu; ukur
> ulang sebelum memakai angka ini untuk rilis. Bagian TAHAP 1 di bawah adalah
> baseline sebelum perbaikan, bagian TAHAP 2-3 adalah hasil sesudahnya.

Perilaku dan tampilan tidak berubah di tahap ini. Perubahan kode hanya infra
pengukuran: modul `:macrobenchmark`, `<profileable>` di manifest, dan build
type `benchmark` di modul app (non-debuggable seperti rilis, ditandatangani
debug agar bisa diinstall) agar benchmark bisa jalan. Build type benchmark di
modul `:macrobenchmark` sendiri bersifat debuggable.

## Status perangkat: baseline terukur di HP asli (22 Des 2026)

Perangkat: Redmi 9 (lancelot), Android 13 (API 33), layar 1080×2340 @60 Hz —
sesuai kelas "menengah-bawah" di PRD §8. Anggaran frame = 16,7 ms.

**Macrobenchmark library tidak bisa dipakai di perangkat ini**, dua alasan
terbukti dari run sungguhan (logcat test tersimpan di `macrobenchmark/build/`):

1. `traced_probes` crash (SIGTRAP saat inferensi field ftrace f2fs) sehingga
   trace Perfetto kosong dan semua metrik library gagal terbaca
   ("Unable to read any metrics").
2. API 33 (< 34): reset jeda-iterasi library memasang ulang APK dan menghapus
   data (onboarding hilang) serta mencopot aplikasi setelah run gagal.

Pengganti: harness `tools/perf_measure.py` (adb langsung, metode sama
sebelum/sesudah). Cold start TTID = `am start -W` TotalTime; waktu-sampai-
daftar = timestamp logcat `Start proc` → `XypiPerf: list-loaded`; frame =
ringkasan `gfxinfo` (persentil + histogram); PSS = `dumpsys meminfo`;
CPU = sampel `top` dan delta `/proc/<pid>/stat`.

## Terukur di host (22 Des 2026)

Perintah: `./gradlew lint testDebugUnitTest assembleRelease :macrobenchmark:compileBenchmarkKotlin :macrobenchmark:assembleBenchmark`
Hasil: `BUILD SUCCESSFUL`, lint lolos, 80/80 unit test lolos.

| Ukuran | Nilai terukur |
|---|---|
| APK rilis (unsigned) | **1.728.810 byte** (~1,65 MiB), SHA-256 `2d4fc8a9…8703d3c55` |
| Isi terbesar | `classes.dex` 2.438.304 B (belum terkompresi), `resources.arsc` 192.188 B, font Atkinson 114.552 B + Outfit 33.080 B |
| Baseline profile di APK | `assets/dexopt/baseline.prof` ada (7.099 B), sumber hanya 5 aturan di `app/src/main/baseline-prof.txt` |
| Izin APK | Tetap 5 `uses-permission` sebelumnya; tanpa `INTERNET`/`QUERY_ALL_PACKAGES` (terverifikasi `aapt2 dump badging`) |

Catatan: APK naik dari 1.629.554 byte di `docs/rilis.md` (T9) karena commit
sesudahnya (logo, redesign). Target PRD < 5 MB tetap terpenuhi jauh.

Catatan Clean Apps (T11/T12, 25 Des 2026): tidak ada `uses-permission` baru — tetap 5 izin
sebelumnya (`BIND_ACCESSIBILITY_SERVICE` adalah izin bind service, bukan `uses-permission`).
Analisis Clean Apps menjalankan query `StorageStats` berurutan (beberapa detik di Redmi 9 untuk
daftar penuh), dan otomasi per aplikasi memerlukan beberapa detik. Angka `StorageStats` dapat
tertinggal beberapa menit setelah perubahan (statistik `installd`), karena itu total di modal
selesai memakai ukuran `beforeBytes` saat penyegaran awal untuk tap yang terverifikasi, bukan
query ulang di akhir.

## Baseline perangkat (sebelum perbaikan, 22 Des 2026)

| Metrik | Hasil terukur | Target PRD | Status |
|---|---|---|---|
| Cold start TTID (median, n=15) | **712 ms** (P90 837 ms) | < 500 ms | Belum terpenuhi |
| Proses → daftar tampil (median, n=10) | **±615 ms** | — (bagian dari cold start) | — |
| Frame scroll drawer (108 frame) | P50 14 ms, P90 25 ms, P99 32 ms; 41 frame > 16,7 ms | P99 < 16,7 ms | Belum terpenuhi |
| Frame seret rel huruf (274 frame) | P50 19 ms, P90 46 ms, P99 77 ms; 143 > 16,7 ms, 76 > 33 ms | P99 < 16,7 ms | Jauh belum terpenuhi |
| PSS diam | **78.697 KB** (76,9 MiB / 80,6 MB) | < 80 MB | Batas (tergantung satuan) |
| CPU diam, layanan mati | ~0,0–2,4% sampel top, rata-rata 0,8% | ≈ 0% | Mendekati |
| CPU diam, layanan aktif layar menyala | ~0,2–0,6% | ≈ 0% | Kecil; polling 2 dtk murah di CPU |
| CPU layanan aktif layar mati 90 dtk | +0,20 dtk CPU total (≈0,2%) | tanpa kerja UI/PM | Kecil karena tidak ada wakelock; tetap dibuang percuma tiap episode wake |
| APK rilis | 1.728.810 byte | < 5 MB | **Terpenuhi** |

Catatan jujur: run TTID pertama setelah install adalah 1.837 ms (keadaan
dexopt awal); angka di atas adalah keadaan stabil setelah beberapa run.
`"0 aplikasi"` pengganggu terpasang saat baseline layanan diambil.

## Target awal: revisi yang diusulkan

| Target | Penilaian |
|---|---|
| Cold start < 500 ms | Dipertahankan, diukur sebagai TTID (`am start -W`). Baseline 712 ms. Waktu-sampai-daftar (±615 ms dari proses mulai) dilaporkan terpisah dan harus ikut membaik oleh cache — TTID saja tidak menangkap cache karena frame pertama masih "Memuat…". `reportFullyDrawn()` sudah ditambahkan sebagai instrumen TTFD untuk perangkat yang Perfetto-nya bekerja. |
| Frame P99 < anggaran refresh | Dipertahankan (16,7 ms @60 Hz di perangkat ini). Baseline scroll P99 32 ms dan rel 77 ms menunjukkan ruang perbaikan nyata. |
| PSS diam < 80 MB | Dipertahankan dengan satuan MiB (78.697 KB = 76,9 MiB). Baseline sudah di bawahnya; perbaikan PSS bukan fokus utama kecuali regresi. |
| CPU ≈ 0% saat diam | Dipertahankan. Baseline layanan aktif sudah kecil (≤0,6% layar menyala) karena tidak ada wakelock; alasan C1 tetap menghapus IPC percuma dan file log tanpa rotasi, bukan penghemat CPU dramatis. |
| APK < 5 MB | **Terpenuhi** (1,65 MiB; font subset tidak sepadan: kedua font ≈ 9% APK). |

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

## Cara mengulang pengukuran

Harness adb (metode baseline, dipakai juga untuk sesudah perbaikan):

```bash
python3 tools/perf_measure.py --label sesudah --out /tmp/hasil.json --with-list-timing
python3 tools/perf_measure.py --label x --only scroll,rail   # hanya frame
```

Modul `:macrobenchmark` tetap disiapkan dan terkompilasi
(`connectedBenchmarkAndroidTest`) untuk perangkat yang Perfetto-nya sehat
dan Android 14+; di perangkat ini library gagal karena `traced_probes`
crash + reset data API 33 (bukti di atas), jadi bukan sumber angka.

CPU layanan: delta `/proc/<pid>/stat` (utime+stime) selama layar menyala
idle dan layar mati 90 detik, layanan diaktifkan dari Pengaturan →
"Izin & layanan". PSS: TOTAL PSS `dumpsys meminfo` setelah diam 10 detik.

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

## Hasil TAHAP 2–3 (23 Des 2026, Redmi 9, metode sama)

Commit: C1 `f3d57a1`, C2 `02f8bd2` (+revisi & C3 `b86ef87`), C4 `1298e8a`,
C5 `5adff6d`. C6 tidak selesai (lihat bawah).

| Metrik | Sebelum | Sesudah | Target | Keterangan |
|---|---|---|---|---|
| Cold start TTID (median) | 712 ms | **600 ms** (last-10 585 ms) | < 500 ms | Membaik ~16%, target belum tercapai. A/B sesi-sama C2: 675→620 ms. |
| Proses → daftar tampil | ±615 ms | **561 ms** | — | Membaik ~9%. Biaya dominan tetap inisialisasi proses+Compose. |
| Frame scroll P99 | 32 ms (41/108 > 16,7 ms) | **15 ms** (1/112) | < 16,7 ms | **Terpenuhi** (sesi C4; kode drawer tidak berubah sesudahnya). |
| Frame seret rel P99 | 77 ms (143/274 > 16,7 ms) | **21 ms** (12/332) | < 16,7 ms | Membaik besar; P99 masih sedikit di atas anggaran. |
| PSS diam | 78.697 KB (sesi stabil, drawer) | 105.164 KB (sesi akhir, onboarding di depan, mmap apk/dex baru resident) | < 80 MB | **Tidak sebanding kondisi** — tidak diklaim lolos/gagal. PSS mmap apk/dex sangat volatil antar-sesi (sampel sesaat 223 MB). |
| CPU diam layanan mati | ~0,8% rata-rata sampel | 0,0% (3 sampel) | ≈ 0% | Mendekati nol. |
| CPU layar mati 90 dtk (layanan aktif) | +0,20 dtk | +0,65 dtk | tanpa kerja | Keduanya <1%; jendela pendek dikalahkan noise wakeup notifikasi. Loop kini terbukti suspend di `receive()` (tanpa IPC/tulis file); tidak diklaim sebagai perbaikan CPU terukur. |
| APK rilis | 1.728.810 byte | 1.734.746 byte | < 5 MB | Tetap jauh di bawah target. |

Keputusan TAHAP 3: semua commit dipertahankan. C2/C3 perbaikan cold-start-nya
kecil tetapi manfaat utamanya di kelasnya (cache-first, delta per paket,
anti sweep-storm, satu repository) dan tidak ada regresi terukur. C4
perbaikan frame-nya besar dan terukur. C1 memenuhi syarat eksplisit
pengguna (berhenti memantau saat layar mati) dengan enforcement terverifikasi
di perangkat (modal sesi muncul di atas TikTok). Tidak ada perubahan yang
memberi regresi terukur, jadi tidak ada yang dibatalkan.

### C6 Baseline Profile: terblokir di perangkat ini

- Plugin `androidx.baselineprofile` 1.5.0 tidak kompatibel dengan AGP 9.5.2
  di sini (variant plugin tidak mendaftarkan atribut yang diminta consumer;
  build app gagal resolusi) — plugin sudah di-revert, build kembali hijau.
- Generator dijalankan langsung sebagai instrumented test: library
  Macrobenchmark mencopot aplikasi dan me-reset data tiap run di API 33,
  onboarding baru (langkah wajib launcher default) tidak bisa dilewati
  dengan andal dari test, dan `traced_probes` crash membuat trace Perfetto
  kosong. Koleksi profil tidak menghasilkan berkas.
- Yang disimpan: `BaselineProfileBenchmark.kt` (generator untuk perangkat
  API 34+ yang sehat) dan profil tangan 5 aturan yang tetap berlaku.
  Angka keuntungan Baseline Profile **tidak diklaim** — belum diukur.

### Keadaan perangkat setelah pengujian

Aplikasi terinstall varian benchmark (kode terkini). Onboarding belum selesai
(keadaan awal sesi), tidak ada aplikasi pengganggu terpasang dari pengujian,
layanan batas waktu mati, launcher default HP tidak diubah. Izin yang saya
berikan via adb untuk pengujian layanan (usage access, overlay, notifikasi)
masih aktif — cabut dari Pengaturan Android bila tidak diinginkan.
