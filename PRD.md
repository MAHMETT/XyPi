# PRD: Launcher Teks Anti-Brainrot (nama sementara: "xypi")

Status: draf v0.1 · Platform: Android · Target awal: mahasiswa (asumsi)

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
| Blokir Reels/Shorts di dalam aplikasi | Butuh AccessibilityService, berisiko di review Play |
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
- [ ] Tidak ada Home screen terpisah (jam/tanggal dihapus). Tampilan utama langsung daftar semua aplikasi, urut abjad.
- [ ] Maksimal 7 aplikasi favorit tampil sebagai grup "Favorit" paling atas (sekaligus tetap muncul di posisi alfabetisnya), dan grup itu juga menjadi entri paling atas di rel huruf.
- [ ] Pengaturan dapat dibuka dari tombol ikon melayang di pojok kanan bawah daftar.
- [ ] Aplikasi baru atau terhapus langsung tercermin.
- [ ] Aplikasi profil kerja ikut tampil.
- [ ] Tekan lama: favorit, ganti nama, tandai pengganggu, info aplikasi, sembunyikan.

### F2. Scroll huruf
- [ ] Rel huruf di kanan (opsi kiri), hanya huruf yang punya aplikasi.
- [ ] Menyeret jari melompatkan daftar, dengan getar ringan per huruf.
- [ ] Nama diawali angka atau simbol masuk `#`.
- [ ] Bisa dipakai dengan TalkBack.

### F3. Jeda sadar (direvisi 22 Des 2026, keputusan pemilik)
- [ ] Membuka aplikasi bertanda "pengganggu" menampilkan modal pilihan durasi sesi: preset 15/30/60 menit atau kustom 1-120 menit. Bukan timer hitung mundur.
- [ ] "Tidak jadi" selalu tersedia. Pilihan durasi langsung membuka aplikasi dengan izin sesi hingga durasi itu berakhir; sesi yang masih aktif membuat aplikasi bisa dibuka lagi tanpa modal sampai habis.
- [ ] Berlaku juga bila aplikasi dibuka lewat notifikasi atau Recents (ditegakkan service). Sesi yang habis saat aplikasi dibuka dari mana pun menampilkan modal waktu habis.
- [ ] Saat sesi berakhir ketika aplikasi sedang dipakai, modal dua pilihan muncul di atas aplikasi: "Perpanjang" (membuka modal pilihan durasi yang sama) dan "Keluar" (kembali ke launcher). "Keluar" jadi tombol utama di atas dan tebal, "Perpanjang" di bawahnya. Dari drawer, "Keluar" kembali ke drawer; dari service, kembali ke launcher; "Perpanjang" kembali ke aplikasi target.
- [ ] Sesi disimpan per paket dan dipakai bersama lintas profil. Segmen berhenti saat pengguna meninggalkan aplikasi dan lanjut saat dibuka lagi; waktu tidak terpakai saat service mati, HP reboot, atau jam diubah. Saat layanan batas waktu tidak aktif, sesi tersimpan dianggap kedaluwarsa ketika aplikasi pengganggu dibuka dari drawer dan modal waktu habis ditampilkan; pemberian sesi baru dari pemilih durasi mengganti sesi basi tersebut, tetapi tidak pernah menimpa sesi aktif yang sedang dilacak layanan.
- [ ] Di Pengaturan, halaman "Batas aplikasi" hanya berisi toggle aktif/tidak per aplikasi (tanpa pemilih menit), dan pengaturan jeda sadar berada di dalamnya sebagai satu alur yang sama: aplikasi aktif membuka modal sesi di atas.
- [ ] Tidak ada lagi halaman Jeda terpisah dan tidak ada hitung mundur detik.

### F4. Batas waktu harian (digantikan sesi, 22 Des 2026)
- [ ] Batas menit harian per aplikasi (15/30/60/kustom, reset tengah malam, "Tambah 5 menit") **digantikan** oleh sistem sesi F3 sebagai satu satunya penegakan. Keputusan pemilik: pengguna dapat memperpanjang sesi berulang kali lewat modal Perpanjang.
- [ ] Data batas harian lama dibiarkan dormant di penyimpanan dan tidak lagi ditegakkan.
- [ ] Layanan batas waktu dinyalakan manual atau otomatis saat sesi diberikan dari pemilih durasi; tanpa autostart atau boot otomatis.
- [ ] Jika izin akses penggunaan dicabut, layanan dimatikan sistem, atau izin tampil di atas aplikasi hilang saat modal tertunda, pengguna diberi tahu lewat notifikasi.
- [ ] Telepon, kontak, kontak darurat, Pengaturan, dan launcher ini tidak bisa diblokir.

### F5. Onboarding
- [ ] Jadikan launcher default, pilih favorit, pilih pengganggu.
- [ ] Izin diminta hanya saat F4 pertama kali dipakai, disertai alasannya.
- [ ] Launcher tetap berfungsi jika izin ditolak.

### F6. Tampilan
- [ ] Monokrom gelap saja (keputusan pemilik, 23 Des 2026). Lihat `DESIGN.md`.

## 6. P1 / P2
- P1: jadwal fokus, cadangan lokal. (Statistik harian, pencarian, dan ukuran teks sudah diimplementasikan lebih awal lewat revisi Desember 2026.)
- P2: mode ketat, Pro sekali bayar, bahasa Inggris.

## 7. Teknis
- Kotlin, Jetpack Compose, DataStore, Room. `minSdk 26`, `targetSdk 36`.
- Daftar aplikasi: `LauncherApps`; deklarasi `<queries>` MAIN/LAUNCHER, tanpa `QUERY_ALL_PACKAGES`.
- Batas waktu: `UsageStatsManager` (Usage Access), overlay (`SYSTEM_ALERT_WINDOW`), foreground service tipe `specialUse` yang perlu dijelaskan saat review Play.
- Tanpa izin `INTERNET`.

## 8. Metrik
| Metrik | Target (hipotesis) | Cara ukur |
|---|---|---|
| Cold start | < 500 ms di HP kelas menengah-bawah | Macrobenchmark |
| Ukuran APK rilis | < 5 MB | Build output |
| Scroll | Tanpa jank terlihat | Macrobenchmark |
| Masih default di hari ke-14 | ≥ 40% dari 10–20 penguji | Tanya langsung |
| Jeda berakhir "Tidak jadi" | ≥ 25% | Penghitung lokal, dibagikan sukarela |

## 9. Pertanyaan terbuka
- **Menghambat:** apakah overlay + service cukup andal di Xiaomi, Oppo, dan Vivo? (uji T1)
- Apakah 5 detik terasa membantu atau mengganggu? (uji pengguna)
- Nama final aplikasi?
