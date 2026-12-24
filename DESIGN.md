# DESIGN.md

## Arah: "Pengaturan iOS gelap"

Launcher teks yang tenang dan cepat dipindai, memakai bahasa visual pengaturan iOS dalam mode gelap: latar hitam, kartu terkelompok, switch hijau, tombol kembali biru, dan section header/footer abu. Motif identitas yang dipertahankan adalah huruf Atkinson Hyperlegible Next dan rel huruf di tepi daftar.

**Keputusan pemilik, 23 Des 2026:**
- **R-30 (clone produk populer) di-override eksplisit.** Pemilik meminta tampilan mengikuti iOS Apple dengan referensi screenshot pengaturan iOS. Yang diambil adalah pola pengelompokan, warna, dan kontrol; ikon aplikasi Apple, logo, dan konten Apple tidak ditiru.
- **R-21 (dark mode) di-override eksplisit.** Aplikasi gelap saja, tanpa tema terang dan tanpa mengikuti mode sistem. Alasan: keputusan pemilik, launcher dipakai malam hari, dan satu tema mengurangi permukaan uji.
- **PREVIEW:** semua preview memakai tema gelap. Aturan preview terang di AGENTS.md sudah diganti menjadi gelap dan font 200%.
- **Ikon:** tidak ada ikon aplikasi di UI. Hanya ikon aksi dari `material-icons-core` yang sudah ada (cari, hapus, chevron, kunci, gear, centang, panah).

Dial: **ENERGY 1 / RHYTHM 2 / MOTION 2**. Tenang, tanpa dekorasi; kartu seragam dengan variasi di Stats dan Onboarding; gerak hanya untuk transisi fungsional.

## Prinsip

1. Satu lapisan kontainer: kartu terkelompok di atas latar hitam. Tidak ada kartu di dalam kartu, bayangan, blur, glow, atau gradasi.
2. Kartu adalah pengelompokan, bukan tombol. Baris di dalamnya yang interaktif.
3. Teks adalah antarmuka. Hierarki dari ukuran, bobot, jarak, dan warna peran. Tanpa emoji, badge dekoratif, atau angka dekoratif.
4. Satu aksen interaktif: biru. Hijau hanya status switch aktif. Merah hanya error dan aksi destruktif. Tidak ada warna status dekoratif lain.
5. Bahasa Indonesia netral, tidak menghakimi; copy non-Indonesia mengikuti nada yang sama. Data tidak pernah keluar dari HP.
6. Target sentuh minimal 48 dp; margin halaman 20 dp.
7. Nama bahasa ditampilkan sebagai endonim tanpa bendera atau ikon; locale RTL hanya dirilis setelah audit RTL layar utama.

## Warna (gelap saja)

| Token | Nilai | Pakai | Alasan singkat |
|---|---|---|---|
| `Bg` | #000000 | latar halaman | Latar gelap iOS, hemat OLED |
| `Card` | #1C1C1E | kartu, sheet, alert, search field | Pengelompokan iOS tanpa garis dekoratif |
| `CardPressed` | #242426 | baris ditekan | Umpan balik tekan; teks abu dan biru tetap lolos AA |
| `Separator` | #272729 | garis pemisah di dalam kartu | Hairline dekoratif, bukan batas kontrol |
| `Ink` | #FFFFFF | teks utama, ikon aktif | Kontras maksimum di kartu gelap |
| `Secondary` | #8E8E93 | section header/footer, nilai, tanggal, chevron | Abu sekunder iOS; 5,22:1 di kartu |
| `Link` | #2A91FF | ikon kembali, aksi teks, centang terpilih | Biru interaktif; #0A84FF hanya 4,25:1 di `CardPressed`, dinaikkan agar 4,86:1 |
| `Primary` | #1A6FD4 | isi tombol utama | Biru lebih gelap agar teks putih 4,92:1 |
| `PrimaryPressed` | #155DB6 | tombol utama ditekan | Tetap 6,42:1 untuk teks putih |
| `SwitchOn` | #2E9E4B | track switch aktif | #2ED259 dengan thumb putih hanya 2,00:1; digelapkan agar 3,44:1 |
| `SwitchOff` | #6C6C70 | track switch mati, border field/search | #3A393E di kartu hanya 1,49:1; dinaikkan agar 3,25:1 |
| `Error` | #FF453A | error validasi dan aksi destruktif | Merah status iOS; 4,99:1 di kartu |
| `FieldFill` | #2C2C2E | isi field teks di dialog, latar pill melayang | Memisahkan field dari kartu (dibatasi outline) dan pill dari latar tanpa garis dekoratif |
| `Placeholder` | #AEAEB2 | placeholder field dan teks field nonaktif | #8E8E93 di #2C2C2E hanya 4,27:1 |
| `Focus` | #FFFFFF | outline fokus 2 dp | 17,01:1 di kartu |

**Pengecualian dekoratif yang terdokumentasi:** `Card` terhadap `Bg` 1,23:1, `Separator` terhadap `Card` 1,14:1, `FieldFill` terhadap `Bg` 1,51:1 dan `Card` 1,22:1 (latar pill melayang), dan `Ink` alpha 0,18 terhadap `FieldFill` 1,79:1 (pemisah pill). Semua rasio dekoratif itu bukan batas kontrol yang perlu dikenali; kartu dan pill dikenali dari area, ikon, dan teksnya; ikon pill `Ink` di atas `FieldFill` 13,94:1. Semua batas kontrol memakai `SwitchOff`, `Focus`, `Link`, atau `Error` dengan rasio minimal 3:1.

**Penyimpangan sadar dari nilai iOS terukur:** `Link` #0A84FF menjadi #2A91FF, `Primary` memakai #1A6FD4, `SwitchOn` #2ED259 menjadi #2E9E4B, dan `SwitchOff` #3A393E menjadi #6C6C70. Semua karena pasangan teks/thumb asli gagal ambang kontras.

Tidak ada dynamic color Android. Tidak ada token terang.

## Tipografi

**Atkinson Hyperlegible Next** dibundel di APK; bobot 300, 400, 600. Tidak ada font lain. Semua ukuran `sp`.

| Peran | Gaya Material | Ukuran / tinggi | Bobot |
|---|---|---|---|
| Judul bar halaman | `titleMedium` | 16 / 24, maks 2 baris, ellipsis | 600 |
| Judul dialog/sheet | `headlineSmall` | 20 / 28 | 600 |
| Label baris | `bodyLarge` | 16 / 24 | 400 |
| Nilai baris | `bodyLarge` | 16 / 24 | 400 |
| Aksi dialog/sheet | `titleLarge` | 22 / 28 | 600 utama, 400 sekunder |
| Nama aplikasi di daftar | `bodyLarge` | 16 / 24, 1 baris elipsis | 400 |
| Section header | `bodySmall` huruf besar, tracking 0,04 em | 12 / 16 | 400 |
| Footer dan body dialog | `bodyMedium` | 14 / 20 | 400 |
| Body Onboarding | `bodyLarge` | 16 / 24 | 400 |
| Tombol utama | `titleLarge` | 22 / 28 | 600 |
| Input dan placeholder | `bodyLarge` | 16 / 24 | 400 |
| Total Statistik | `headlineMedium` | 28 / 36 | 600 |
| Label hari tren | `labelSmall` | 12 / 16 | 600 |
| Persen gauge | `headlineSmall` | 20 / 28 | 600 |
| Rel huruf kompak | `labelMedium` | 10 / 14 | 600 |

Nama aplikasi panjang dipotong elipsis satu baris. Label pengaturan boleh dua baris. Judul bar halaman maksimal dua baris dengan ellipsis dan teks penuh tetap dibaca TalkBack; judul dialog membungkus.

## Bentuk dan ukuran

| Peran | Nilai |
|---|---|
| Margin halaman | 20 dp |
| Radius kartu, field, search | 10 dp |
| Radius dialog | 14 dp |
| Radius tombol utama | 12 dp |
| Rel dan pill | bentuk kapsul penuh hanya untuk pill melayang |
| Tinggi minimum baris | 48 dp |
| Padding horizontal baris | 20 dp |
| Padding vertikal baris | 8 dp |
| Tinggi tombol utama | 56 dp |
| Jarak antarbagian | 32 dp sebelum section header, 8 dp header ke kartu/footer |
| Lebar rel | 48 dp; gutter sisi rel 68 dp |
| Lebar maksimum dialog | 320 dp; margin horizontal 24 dp |
| Garis | 1 dp; fokus 2 dp |

Tidak ada bayangan dan tidak ada blur.

## Tata letak

```
Drawer (rel di kanan)
+----------------------------------+
| [ Cari aplikasi             x ]  |
|                                  |
| FAVORIT                          |
| +------------------------------+ |
| | WhatsApp                     | |
| | Instagram                    | |
| +------------------------------+ |
| A                                |
| +------------------------------+ |
| | Kamera                       | |
| +------------------------------+ |
| B                                |
| +------------------------------+ |
| | Browser                      | |
| +------------------------------+ |
|                              A   |
|                              C   |
|                              G   |
|                    [<][kunci][=] |
+----------------------------------+

Pengaturan (Menu)
+----------------------------------+
| <           Pengaturan           |
| UMUM                             |
| +------------------------------+ |
| | Izin & layanan    2 dari 3 > | |
| | Batas aplikasi    1 aplikasi>| |
| | Aplikasi tersembunyi 0 apps >| |
| +------------------------------+ |
| TAMPILAN                         |
| +------------------------------+ |
| | Kolom pencarian      ( on )  | |
| | Posisi rel huruf       Kanan >| |
| | Ukuran font            Normal>| |
| | Bahasa                 Otomatis>| |
| +------------------------------+ |
+----------------------------------+
```

Kartu memakai inset 20 dp di sisi tanpa rel; di sisi rel, daftar memakai gutter 68 dp agar rel 48 dp tidak menutupi baris. Rel tidak tampil saat pencarian aktif. Header halaman adalah satu bar: chevron kembali di kiri, judul di tengah, slot kanan 48 dp; helper dan progress berada di bawah bar.

## Komponen

- **GroupedCard:** permukaan `Card`, radius 10 dp, anak berupa baris. Untuk daftar lazy, tiap baris memakai `Surface` dengan bentuk atas, tengah, atau bawah agar tampil sebagai satu kartu tanpa menyusun seluruh daftar sekaligus.
- **CardDivider:** hairline `Separator` 1 dp, inset kiri 20 dp, tidak muncul setelah baris terakhir.
- **ValueRow:** label `Ink`, nilai `Secondary`, chevron dekoratif kanan. Status: default, pressed (`CardPressed`), fokus (outline putih 2 dp), disabled (teks `Secondary`). Parameter opsional `expanded` menambah aksi semantics buka/tutup untuk pemicu dropdown. "Posisi rel huruf" di Pengaturan memakai baris ini dengan dropdown inline, bukan halaman terpisah.
- **ChoiceDropdownMenuItem:** item dropdown pilihan tunggal: teks `bodyLarge` `Ink`, tinggi minimal 48 dp, centang `Link` 24 dp hanya saat terpilih, semantics `selected`. Dipakai dropdown rentang Stats dan posisi rel huruf.
- **SwitchRow:** seluruh baris dapat diketuk; `toggleable` dengan peran `Switch` dan `stateDescription` dari pemanggil ("Aktif"/"Mati"/"Tersembunyi"/"Tampil"). Track `SwitchOn`/`SwitchOff`, thumb putih, border transparan. Status: on, off, pressed, fokus, disabled. Tidak ada teks status terlihat.
- **CheckRow:** centang biru `Link` di kanan saat terpilih, tanpa membalik warna baris. Peran `Checkbox` untuk multi-pilih dan `RadioButton` di dalam `selectableGroup` untuk pilihan tunggal. Status: terpilih, tidak terpilih, pressed, fokus, disabled.
- **ActionRow:** baris aplikasi tanpa chevron; nama 1 baris elipsis; pressed `CardPressed`; mendukung tekan lama dengan label aksesibilitas ("Menu aplikasi").
- **SheetActionRow:** aksi penuh di tengah, tinggi minimal 48 dp, pemisah hairline; normal `Link`, utama SemiBold, destructive `Error`, disabled `Secondary`.
- **SearchField:** kapsul `Card` radius 10 dp, border `SwitchOff` 1 dp, fokus putih 2 dp. Ikon cari kiri dekoratif, placeholder `Placeholder`, tombol hapus 48 dp hanya saat teks terisi. Field sendiri stateless. Pencarian aplikasi memakai komponen reusable `DebouncedSearchField` (drawer, Batas aplikasi, Aplikasi tersembunyi di Pengaturan): nilai mentah `rememberSaveable` dipegang komponen dan tidak dibaca parent; emit ke parent ditunda 120 ms ke query terapan, sehingga ketikan tidak me-recompose daftar. Fokus, Back (hapus fokus), dan IME diatur `DebouncedSearchField`; rail disembunyikan saat query terapan drawer tidak kosong. Pencarian di halaman Bahasa memakai komponen yang sama (120 ms).
- **XypiTextField:** label terlihat di atas; kotak `FieldFill` dengan outline `Secondary`; fokus `Link` 2 dp; error `Error` 2 dp. Teks error/helper selalu di bawah kotak pada permukaan induk, tidak pernah di atas `FieldFill`. Placeholder dan teks disabled memakai `Placeholder`. Di Pause, label "Kustom" dan helper "Menit (1-120)" memakai komponen ini; error menggantikan helper saat input tidak valid.
- **PageHeader:** satu bar tanpa kartu atau divider: slot kiri 48 dp berisi ikon chevron `Link` dengan contentDescription "Kembali" (atau `Spacer` 48 dp bila tanpa tombol kembali, misalnya langkah 0 Onboarding), judul `titleMedium` SemiBold `Ink` di tengah maksimal 2 baris dengan ellipsis dan `semantics { heading() }`, slot kanan `Spacer` 48 dp. Helper dan progress berada di bawah bar. Scaffold memakai `topMargin` default 8 dp di bawah `safeDrawing`; tidak ada judul halaman besar terpisah atau back link berlabel.
- **XypiAlertCard dan XypiDialog:** `XypiAlertCard` adalah kartu alert `Card` radius 14 dp, lebar maksimum 320 dp, judul `headlineSmall` di tengah, konten dapat digulir, `imePadding`, aksi `SheetActionRow`. `XypiDialog` membungkusnya dalam `Dialog` dan dipakai Rename serta HiddenNoLock. Pause dan Block tidak memakai `Dialog`: keduanya merender `XypiAlertCard` langsung di window Activity translucent lewat `ModalScrim` (latar `scrim` alpha 0,54, tap scrim memanggil batal/keluar, `BackHandler` yang sama, kartu menelan tap, padding `safeDrawing` dan IME). Tidak ada animasi masuk khusus.
- **Sheet:** `ModalBottomSheet` berlatar `Card`, sudut atas 10 dp, grabber `SwitchOff`. Hidden sheet memakai judul `headlineSmall` `Ink` di tengah, baris `ActionRow` langsung di permukaan (sudut baris tetap persegi karena sheet adalah kartunya), dan empty satu baris terpusat. Context menu memakai header nama aplikasi `headlineSmall` SemiBold `Ink` di tengah maksimal 2 baris; urutan aksi netral Favorit, Ganti nama, Tandai/Hapus pengganggu, Info aplikasi (Normal, `Link`); jarak 8 dp; Sembunyikan (`Error`, destructive); jarak 8 dp; Batal (SemiBold, `Link`, memanggil `onDismiss`). Daftar dapat digulir; alasan favorit penuh tampil sebagai footer di bawah baris Favorit.
- **Pill melayang:** kapsul `FieldFill` tanpa border (alasan: kontrol melayang ala iOS tanpa garis dekoratif; ikon `Ink` 13,94:1), ikon `Ink` (batang grafik mini bersudut membulat penuh), divider `Ink` alpha 0,18 (dekoratif), pressed `Ink` alpha 0,10 di atas `FieldFill` (umpan balik sesaat, 1,37:1, bersama ripple), fokus `Focus` 2 dp. Radius `pill`. Ciut/melebar 120 ms dengan fade dan lebar; tombol nonaktif selama transisi. Tombol panah adalah simpul yang sama saat ciut dan melebar.
- **Rel huruf:** lihat bagian khusus. Pengaturan posisi rel ada di menu Pengaturan sebagai dropdown inline "Kanan / Kiri"; tidak ada halaman rel terpisah.
- **Stats:** kartu ringkasan rentang + total; kartu tren 7 hari; kartu aplikasi teratas dengan donut + legenda; kartu pengganggu dengan gauge + legenda. Semua grafik grayscale, tanpa aksen biru/hijau. Gauge memakai `Column` lebar 180 dp: Canvas 100 dp lalu persen dan label di bawahnya, sehingga tinggi kartu mengikuti teks dan tidak terpotong pada font 200%. Dropdown rentang memakai `ChoiceDropdownMenuItem` dengan pilihan 1 jam, 3 jam, 12 jam, 24 jam terakhir, kemarin, 7 hari, 30 hari; label durasi memakai plural locale (`duration_hours`/`duration_minutes`), bukan gabungan string manual.
- **Halaman Bahasa:** baris "Bahasa" di menu Pengaturan (ValueRow, Tampilan) membuka halaman berisi `SearchField`, opsi "Ikuti bahasa sistem" (`RadioButton` dalam `selectableGroup`), lalu satu `CheckRow`/`RadioButton` per bahasa yang diadmit dengan nama endonim tanpa bendera atau ikon. Di bawah API 33 baris "Bahasa" nonaktif disertai footer penjelasan bahwa xypi mengikuti bahasa perangkat. Locale yang belum didukung jatuh ke fallback Indonesia; daftar opsi harus sama dengan folder `values-*` yang dirilis (status `admitted` di `docs/i18n-inventory.md`).

## Rel huruf

- Huruf hanya untuk seksi yang ada. Favorite adalah entri paling atas dengan simbol bintang.
- Saat idle semua huruf `Secondary` tanpa alpha tambahan. Saat aktif, lingkaran `Ink` penuh dengan huruf aktif `Bg` (alasan: penanda aktif solid ala iOS, kontras 21:1); huruf lain tetap `Secondary`.
- Area sentuh selebar 48 dp dan lebih tinggi dari kelompok huruf; tinggi mengikuti batas induk. Tinggi baris dihitung dari line height (`max(20 dp, lineHeight)`) lalu dibatasi tinggi yang tersedia dikurangi padding sentuh atas-bawah. Bila dibatasi, ukuran glyph dan lingkaran mengecil proporsional agar tidak tumpang tindih.
- **Caveat font 200%:** pada layar pendek dengan 28 huruf, glyph rel tidak bisa tetap 200% tanpa menggulir atau mengecil. Implementasi membatasi glyph pada tinggi tersedia; ini disengaja dan perlu uji perangkat.
- Seret: gelombang dan lengkungan mengikuti jari, geser ke dalam maksimal 44 dp, ujung atas/bawah tetap memilih huruf pertama/terakhir, lingkaran mengikuti jari dan tidak terpotong tepi.
- Getar `TextHandleMove` sekali per pergantian huruf. Daftar bergerak ke seksi huruf tujuan.
- TalkBack: rel dibaca sebagai penggeser dengan nilai huruf aktif (`progressBarRangeInfo` + `setProgress`), bukan popup huruf.
- Saat skala animasi sistem 0: tanpa spring, tanpa bulge/push, pilihan huruf langsung melompat.

## Gerak

- Pill: fade + lebar 120 ms; saat skala animasi 0 memakai `snap`.
- Rel: pegas tanpa pantulan dan gelombang interaktif; saat skala 0 semua snap dan tanpa deformasi.
- Switch: animasi thumb/track bawaan Material3; ikut skala animasi sistem.
- Sheet: transisi bawaan `ModalBottomSheet`; Rename dan HiddenNoLock memakai kemunculan window `Dialog` bawaan; Pause dan Block tampil langsung di window Activity dengan `ModalScrim` tanpa animasi masuk khusus.
- **Catatan implementasi:** `LocalMotionDurationScale` tidak tersedia di compose-ui 1.13.1. Skala animasi sistem dibaca reaktif lewat `ContentObserver` pada `Settings.Global.ANIMATOR_DURATION_SCALE`, sehingga perubahan setelan berlaku tanpa membuka ulang layar.
- Tidak ada animasi masuk kartu, loop, shimmer, parallax, atau scroll-reveal.

## Sesi dan modal

- Setelah pengaturan selesai dimuat, tap aplikasi pengganggu saat data sesi belum `loaded` diperlakukan sebagai tanpa sesi sehingga pemilih durasi tampil; aplikasi non-pengganggu dan exempt menunggu data sesi.
- Aplikasi pengganggu dibuka langsung dari drawer hanya bila layanan batas waktu sedang melacak dan sesi aktif masih punya sisa waktu.
- Bila layanan batas waktu tidak aktif, sesi tersimpan dianggap kedaluwarsa saat aplikasi pengganggu dibuka dari drawer; yang tampil adalah modal waktu habis dengan pilihan Keluar dan Perpanjang.
- Pemberian sesi baru dari pemilih durasi mengganti sesi basi, tetapi tidak pernah menimpa sesi aktif yang sedang dilacak layanan dan masih punya sisa waktu. Bila layanan batas waktu belum berjalan, pemberian sesi dari pemilih durasi ikut menyalakannya; tanpa autostart saat boot.
- Layanan batas waktu mencoba ulang membuka modal setiap 30 detik selama aplikasi pengganggu masih di depan, dan mencatat `MODAL_ATTEMPT` (`kind=pause` atau `kind=block`) ke log batas waktu.
- Pause dan Block memakai `ModalScrim` langsung di window Activity translucent; tap scrim dan tombol Back memanggil callback batal/keluar yang sama seperti sebelumnya.

## Teks antarmuka

| Situasi | Teks |
|---|---|
| Favorit kosong | Tekan lama aplikasi untuk menambah favorit. |
| Aplikasi tersembunyi kosong | Belum ada aplikasi tersembunyi. Tekan lama aplikasi, lalu pilih Sembunyikan. |
| Halaman Aplikasi tersembunyi | Aplikasi tersembunyi tidak tampil di daftar utama. Ketuk baris untuk menyembunyikan atau menampilkan. |
| Gerbang kunci | Buka kunci perangkat untuk melanjutkan. |
| Kunci layar belum aktif | Buat kunci layar di pengaturan HP dulu untuk membuka aplikasi tersembunyi. |
| Izin dibutuhkan | Untuk menghitung waktu pakai, izinkan akses penggunaan. Data tetap di HP ini. |
| Izin tampil di atas aplikasi belum aktif | Izin tampil di atas aplikasi belum aktif. Ketuk untuk membuka xypi. |
| Layanan mati | Batas waktu tidak aktif. Ketuk untuk menyalakan lagi. |
| Pencarian kosong | Tidak ada aplikasi yang cocok. |
| Drawer kosong | Tidak ada aplikasi. |
| Tombol pencarian | Cari aplikasi / Hapus pencarian |
| Menu aplikasi | Tambah favorit / Hapus dari favorit, Ganti nama, Tandai pengganggu / Hapus tanda pengganggu, Info aplikasi, Sembunyikan, Batal |
| Favorit penuh | Favorit sudah 7. Hapus satu favorit untuk menambah yang lain. |
| Jeda sadar | Buka (aplikasi)?, Pilih durasi untuk membuka aplikasi ini., 15/30/60 menit, Kustom, Menit (1-120), Tidak jadi, Buka |
| Jeda habis | Waktu (aplikasi) habis., Sesi untuk aplikasi ini sudah berakhir., Keluar, Perpanjang |
| Ganti nama | Ganti nama, Nama tampilan, Kosongkan untuk memakai nama asli., Simpan, Batal |
| Onboarding | Langkah x dari 4, Jadikan xypi launcher default, Sudah default, Pilih favorit, Tandai pengganggu, Semua aplikasi, Lewati, Lanjut, Selesai |
| Bahasa | Bahasa, Otomatis, Ikuti bahasa sistem, Cari bahasa, Hapus pencarian, Tidak ada bahasa yang cocok., Bahasa yang belum didukung memakai bahasa Indonesia., Pilihan bahasa manual tersedia di Android 13 ke atas. Di versi lebih lama, xypi mengikuti bahasa perangkat. |
| Larangan copy | Tidak boleh ada em dash di teks UI, kecuali locale reviewer menetapkannya lewat konvensi. |

## Checklist UI

- [ ] Tampilan gelap saja, tanpa jalur tema terang.
- [ ] Terbaca pada font sistem 200% dan semua opsi Ukuran font.
- [ ] Nama aplikasi panjang terpotong elipsis 1 baris; label pengaturan boleh 2 baris.
- [ ] Semua kontrol interaktif punya state pressed, fokus, disabled; dialog/sheet punya state loading/kosong/error bila memuat data.
- [ ] Tidak ada ikon aplikasi, logo, atau font selain Atkinson Hyperlegible Next.
- [ ] Target sentuh minimal 48 dp; satu tangan; TalkBack mengumumkan peran Switch/Checkbox/RadioButton/Button dan statusnya.
- [ ] Rel bisa dipakai TalkBack, arah kiri/kanan, getar, dan tidak tumpang tindih pada font 200%.
- [ ] Header halaman satu bar: TalkBack membaca tombol kembali lalu judul sebagai heading; judul panjang maksimal 2 baris/ellipsis pada font 200%; tidak ada judul halaman ganda di konten.
- [ ] Posisi rel huruf adalah dropdown inline di menu Pengaturan; TalkBack mengumumkan nilai, tombol, dan aksi buka/tutup; tidak ada halaman rel terpisah.
- [ ] Context sheet: urutan dan emphasis sesuai; Sembunyikan merah destructive; Batal memanggil dismiss; footer favorit penuh hanya saat aksi favorit disabled; dapat digulir pada font 200%.
- [ ] Empty hidden sheet satu baris terpusat dan empty drawer terpusat; tidak ada copy dua baris.
- [ ] Search (drawer, Batas aplikasi, Aplikasi tersembunyi, Bahasa): ketikan cepat hanya memicu satu pembaruan daftar setelah 120 ms; query mentah tidak me-recompose daftar; state loading, gagal, daftar kosong, dan hasil kosong menampilkan pesan; hapus dan Back menangani fokus.
- [ ] Bahasa: opsi hanya locale `admitted`; nama endonim tanpa bendera; baris nonaktif + footer penjelasan di bawah API 33; pencarian bahasa terdebounce 120 ms dan menormalkan diakritik; TalkBack mengumumkan pilihan terpilih.
- [ ] Modal Pause/Block tampil langsung di window Activity translucent; tap scrim dan Back memanggil callback yang sama; perilaku sesi mengikuti bagian Sesi dan modal.
- [ ] Kontras terverifikasi: `Ink/Card` 17,01; `Secondary/Card` 5,22; `Secondary/Bg` 6,44; `Link/Card` 5,34; `Link/CardPressed` 4,86; `Link/Bg` 6,59; `Ink/Primary` 4,92; `Ink/PrimaryPressed` 6,42; `Ink/SwitchOn` 3,44; `SwitchOn/Card` 4,95; `Ink/SwitchOff` 5,23; `SwitchOff/Card` 3,25; `SwitchOff/Bg` 4,02; `Error/Card` 4,99; `Placeholder/FieldFill` 6,30; `Placeholder/Card` 7,69; `Secondary/FieldFill` 4,27 untuk outline; `Ink/FieldFill` 13,94; `Bg/Ink` 21,00 untuk huruf rel aktif; `Focus/Card` 17,01.
- [ ] `Card/Bg` 1,23, `Separator/Card` 1,14, `FieldFill/Bg` 1,51, `FieldFill/Card` 1,22, dan pemisah pill `Ink` 18%/FieldFill 1,79 dicatat sebagai dekoratif, bukan batas kontrol.
- [ ] Diperiksa manual di HP: TalkBack, keyboard/IME, font 200%, animasi sistem 0, dan layar pendek untuk rel.
