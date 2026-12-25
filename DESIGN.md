# DESIGN.md

## Arah: "Pengaturan iOS gelap"

Launcher teks yang tenang dan cepat dipindai, memakai bahasa visual pengaturan iOS dalam mode gelap: latar hitam, kartu terkelompok, switch hijau, tombol kembali biru, dan section header/footer abu. Motif identitas yang dipertahankan adalah huruf Atkinson Hyperlegible Next dan rel huruf di tepi daftar.

**Keputusan pemilik, 23 Des 2026:**
- **R-30 (clone produk populer) di-override eksplisit.** Pemilik meminta tampilan mengikuti iOS Apple dengan referensi screenshot pengaturan iOS. Yang diambil adalah pola pengelompokan, warna, dan kontrol; ikon aplikasi Apple, logo, dan konten Apple tidak ditiru.
- **R-21 (dark mode) di-override eksplisit.** Aplikasi gelap saja, tanpa tema terang dan tanpa mengikuti mode sistem. Alasan: keputusan pemilik, launcher dipakai malam hari, dan satu tema mengurangi permukaan uji.
- **PREVIEW:** semua preview memakai tema gelap. Aturan preview terang di AGENTS.md sudah diganti menjadi gelap dan font 200%.
- **Ikon:** tidak ada ikon aplikasi di UI. Hanya ikon aksi dari `material-icons-core` yang sudah ada (cari, hapus, chevron, kunci, gear, centang, panah), ditambah satu glyph sapu khusus untuk aksi pembersih di pill yang digambar dari bentuk `Ink` (bukan ikon library).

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

**Atkinson Hyperlegible Next** dibundel di APK; bobot 300, 400, 600. Tidak ada font lain di UI Compose. Semua ukuran `sp`.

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

**Pengecualian widget melayang pembersih:** widget adalah View `WindowManager` native, bukan Compose, sehingga tidak memuat Atkinson Hyperlegible Next. Teksnya memakai sans-serif sistem dengan ukuran dp tetap (12 dp untuk status dan nama aplikasi, 14 dp untuk aksi) dan tidak ikut skala font sistem. Teks UI lain tetap `sp` dan ikut skala font.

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
| | Izin & layanan    2 dari 4 > | |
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
- **SubtitleCheckRow:** baris pilih dua baris untuk daftar pembersih: label `bodyLarge` `Ink` 1 baris elipsis, baris pendukung `bodyMedium` `Secondary` 1 baris elipsis (mis. ukuran cache); seluruh baris `toggleable` dengan peran `Checkbox` dan `stateDescription` dari pemanggil ("Ikut dibersihkan"/"Dikecualikan"); centang `Link` 24 dp di kanan saat terpilih, tanpa membalik warna baris. Status: terpilih, tidak terpilih, pressed `CardPressed`, fokus `Focus` 2 dp, disabled `Secondary`. Dipakai dengan `groupedRowShape` dan `CardDivider` sehingga tetap satu kartu.
- **ActionRow:** baris aplikasi tanpa chevron; nama 1 baris elipsis; pressed `CardPressed`; mendukung tekan lama dengan label aksesibilitas ("Menu aplikasi").
- **SheetActionRow:** aksi penuh di tengah, tinggi minimal 48 dp, pemisah hairline; normal `Link`, utama SemiBold, destructive `Error`, disabled `Secondary`.
- **SearchField:** kapsul `Card` radius 10 dp, border `SwitchOff` 1 dp, fokus putih 2 dp. Ikon cari kiri dekoratif, placeholder `Placeholder`, tombol hapus 48 dp hanya saat teks terisi. Field sendiri stateless. Pencarian aplikasi memakai komponen reusable `DebouncedSearchField` (drawer, Batas aplikasi, Aplikasi tersembunyi di Pengaturan): nilai mentah `rememberSaveable` dipegang komponen dan tidak dibaca parent; emit ke parent ditunda 120 ms ke query terapan, sehingga ketikan tidak me-recompose daftar. Fokus, Back (hapus fokus), dan IME diatur `DebouncedSearchField`; rail disembunyikan saat query terapan drawer tidak kosong. Pencarian di halaman Bahasa memakai komponen yang sama (120 ms).
- **XypiTextField:** label terlihat di atas; kotak `FieldFill` dengan outline `Secondary`; fokus `Link` 2 dp; error `Error` 2 dp. Teks error/helper selalu di bawah kotak pada permukaan induk, tidak pernah di atas `FieldFill`. Placeholder dan teks disabled memakai `Placeholder`. Di Pause, label "Kustom" dan helper "Menit (1-120)" memakai komponen ini; error menggantikan helper saat input tidak valid.
- **PageHeader:** satu bar tanpa kartu atau divider: slot kiri 48 dp berisi ikon chevron `Link` dengan contentDescription "Kembali" (atau `Spacer` 48 dp bila tanpa tombol kembali, misalnya langkah 0 Onboarding), judul `titleMedium` SemiBold `Ink` di tengah maksimal 2 baris dengan ellipsis dan `semantics { heading() }`, slot kanan `Spacer` 48 dp. Helper dan progress berada di bawah bar. Scaffold memakai `topMargin` default 8 dp di bawah `safeDrawing`; tidak ada judul halaman besar terpisah atau back link berlabel.
- **XypiAlertCard dan XypiDialog:** `XypiAlertCard` adalah kartu alert `Card` radius 14 dp, lebar maksimum 320 dp, judul `headlineSmall` di tengah, konten dapat digulir, `imePadding`, aksi `SheetActionRow`. `XypiDialog` membungkusnya dalam `Dialog` dan dipakai Rename, HiddenNoLock, modal izin aksesibilitas pembersih, serta modal selesai pembersih. Pause dan Block tidak memakai `Dialog`: keduanya merender `XypiAlertCard` langsung di window Activity translucent lewat `ModalScrim` (latar `scrim` alpha 0,54, tap scrim memanggil batal/keluar, `BackHandler` yang sama, kartu menelan tap, padding `safeDrawing` dan IME). Tidak ada animasi masuk khusus.
- **Sheet:** `ModalBottomSheet` berlatar `Card`, sudut atas 10 dp, grabber `SwitchOff`. Hidden sheet memakai judul `headlineSmall` `Ink` di tengah, baris `ActionRow` langsung di permukaan (sudut baris tetap persegi karena sheet adalah kartunya), dan empty satu baris terpusat. Context menu memakai header nama aplikasi `headlineSmall` SemiBold `Ink` di tengah maksimal 2 baris; urutan aksi netral Favorit, Ganti nama, Tandai/Hapus pengganggu, Info aplikasi (Normal, `Link`); jarak 8 dp; Sembunyikan (`Error`, destructive); jarak 8 dp; Batal (SemiBold, `Link`, memanggil `onDismiss`). Daftar dapat digulir; alasan favorit penuh tampil sebagai footer di bawah baris Favorit.
- **Pill melayang:** kapsul `FieldFill` tanpa border (alasan: kontrol melayang ala iOS tanpa garis dekoratif; ikon `Ink` 13,94:1), ikon `Ink` (batang grafik mini bersudut membulat penuh), divider `Ink` alpha 0,18 (dekoratif), pressed `Ink` alpha 0,10 di atas `FieldFill` (umpan balik sesaat, 1,37:1, bersama ripple), fokus `Focus` 2 dp. Radius `pill`. Ciut/melebar 120 ms dengan fade dan lebar; tombol nonaktif selama transisi. Tombol panah adalah simpul yang sama saat ciut dan melebar. Lima aksi saat melebar dengan urutan toggle | kunci, Waktu layar, pembersih | Pengaturan; glyph pembersih adalah sapu kustom `Ink` (gagang dan tiga bulu membulat, beda dari batang grafik Waktu layar). Lebar melebar 242 dp (5 tombol 48 dp + 2 pemisah 1 dp) dan muat di layar 320 dp; ciut 48 dp. `contentDescription` tiap aksi memakai judul tujuannya ("Aplikasi tersembunyi", "Waktu layar", "Pembersih cache", "Pengaturan") dan toggle "Tampilkan aksi"/"Sembunyikan aksi". Back saat melebar menutup pill; aksi navigasi menutup pill lalu membuka tujuannya. Aksi pembersih membuka `CleanerActivity` (layar sendiri, bukan sheet).
- **Pembersih cache (`CleanerActivity`):** halaman mandiri dari aksi pembersih di pill: `PageHeader` "Pembersih cache" dengan chevron kembali, tanpa rel huruf, `DebouncedSearchField` 120 ms (Cari aplikasi / Hapus pencarian). `XypiScaffold` tidak diubah; daftar `LazyColumn` mengisi sisa tinggi dan footer menempel di bawah layar sebagai konten scaffold lokal layar (`scrollable = false`, `bottomMargin = Space.sm`) yang dipisah hairline, berisi satu `PrimaryAction` "Bersihkan" (56 dp) yang aktif hanya bila ada baris cleanable dan state Idle. Hanya aplikasi launchable terlihat profil utama yang diukur dan ditampilkan (batas v1: profil lain belum didukung); aplikasi tersembunyi tidak ikut. Urutan baris stabil: cache terbesar dulu, lalu terukur 0, lalu tak terukur, lalu label. Baris memakai `SubtitleCheckRow`: nama aplikasi + ukuran cache di baris kedua, seluruh baris adalah checkbox "Ikut dibersihkan"/"Dikecualikan"; mencentang atau mengecualikan tidak memindahkan baris. Di bawah header: helper `Total cache %1$s. Hapus centang untuk mengecualikan aplikasi.` (total ukuran baris yang dicentang) dan catatan `Sebagian ukuran cache tidak dapat dibaca.` bila ada ukuran null. Status teks saja: `Menghitung cache...` saat mengukur, `Ukuran cache gagal dihitung.` + Coba lagi bila semua tak terbaca, `Tidak ada cache yang perlu dibersihkan.` bila daftar kosong atau semua terukur 0, `Tidak ada aplikasi yang cocok.` saat pencarian kosong; daftar gagal muat memakai pesan + Coba lagi dan banner parsial. Gerbang izin akses penggunaan mengikuti pola Stats: `StateMessage` `Untuk menghitung ukuran cache, izinkan akses penggunaan. Data tetap di HP ini.` + `Buka Pengaturan`. Gerbang izin dibaca ulang pada ON_RESUME. Saat "Bersihkan" ditekan dan layanan aksesibilitas mati, tampil modal izin `XypiDialog` (judul `Izin aksesibilitas dibutuhkan`, empat paragraf penjelasan, aksi `Buka Pengaturan Aksesibilitas` lalu `Batal` sekunder); setelah izin diaktifkan di Pengaturan sistem dan pengguna kembali, pembersihan mulai otomatis sekali (flag pending). Jika layanan aktif, ukuran cache aplikasi cleanable diukur ulang di awal (refresh-at-start), lalu antrean dibangun dari baris yang masih dicentang dan terukur > 0; baris yang menjadi 0 atau tak terbaca saat ukur ulang tidak masuk antrean. Layanan membuka Info aplikasi tiap target, mengetuk Penyimpanan lalu Hapus cache hanya setelah teks package target terlihat, dan setelah satu target selesai langsung membuka Info aplikasi target berikutnya tanpa kembali ke layar pembersih. Saat selesai atau dihentikan, layar pembersih dibawa ke depan. Saat layanan terputus di tengah run, state menjadi Interrupted dan modal yang sama tampil dengan kalimat `Layanan aksesibilitas tidak aktif. Pembersihan berhenti di %1$d dari %2$d aplikasi.` di atas paragraf penjelasan; aksi utama membuka Pengaturan Aksesibilitas, Batal mereset, dan bila layanan diaktifkan lagi saat kembali ke layar, state direset dan ukuran dihitung ulang tanpa auto-lanjut. Selama berjalan, daftar dan pencarian diganti status teks `Membersihkan %1$d dari %2$d...` (atau `Dijeda di %1$d dari %2$d.`) dengan progress 2 dp (`Separator` track, `Link` fill, (index+1)/total) dan nama aplikasi aktif; footer Running berisi `Hentikan` (teks biasa) + `Jeda`, footer Paused berisi `Hentikan` + tombol utama `Lanjutkan`. Ini permukaan cadangan di dalam aplikasi dengan kontrol yang sama seperti widget; tidak ada modal saat stop, stop langsung menghentikan dan menghitung ulang. Modal selesai memakai `XypiDialog`: judul `Pembersihan selesai` (atau `Tidak ada cache yang dibersihkan` bila 0), konten dapat digulir, dua fakta terpusat (`Ukuran cache yang dibersihkan` dengan `headlineMedium` SemiBold `Ink`, dan `Ruang penyimpanan kosong` dari `StatFs` atau `Tidak tersedia`), baris parsial `%1$d dari %2$d aplikasi tidak dapat dibersihkan.` hanya bila ada target tak terverifikasi, dan satu aksi `Selesai` (bukan merah). Nilai dibersihkan adalah jumlah `beforeBytes` hasil ukur ulang saat mulai untuk target berstatus VERIFIED_TAP; ini aproksimasi, bukan angka pasti ruang yang benar-benar bebas.
- **Widget melayang pembersih:** overlay `WindowManager` milik `CleanerAccessibilityService` dengan `TYPE_ACCESSIBILITY_OVERLAY` dan `FLAG_NOT_FOCUSABLE`, tanpa scrim, bayangan, atau blur; kartu `Card` radius 14 dp dengan border `SwitchOff` 1 dp, lebar `min(240 dp, lebar layar - 32 dp)`, tinggi 107 dp, posisi awal kanan bawah (16 dp dari tepi kanan, 96 dp dari bawah). Header 48 dp adalah area seret tanpa ikon grip; seret dibatasi layar dengan margin 8 dp. Status 12 dp sans-serif-medium putih berisi `Membersihkan %1$d dari %2$d...` atau `Dijeda di %1$d dari %2$d.` (tanpa prefiks "Sekarang:") dan nama aplikasi 12 dp `Secondary`, masing-masing 1 baris elipsis. Progress 2 dp (`Separator` track, `Link` fill, (index+1)/total), divider hairline `Separator` inset 16 dp, baris aksi 48 dp berisi `Hentikan` dan `Jeda`/`Lanjutkan`, keduanya teks 14 dp `Link` berbobot normal, pressed `CardPressed` radius 10 dp. Semua teks memakai dp tetap dan tidak ikut skala font sistem. Widget tampil saat Running/Paused dan dihapus saat Finished/Stopped/Interrupted/unbind; TalkBack dapat menjelajah teks dan kedua tombol (progress dan divider disembunyikan); status diumumkan hanya saat transisi Running↔Paused, bukan saat widget pertama tampil atau indeks berganti.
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
- Modal selesai pembersih: hanya angka `Ukuran cache yang dibersihkan` yang naik 600 ms dengan `FastOutSlowInEasing` dari 0 ke nilai akhir; angka lain statis. Nilai berakhir tepat di teks final, langsung final saat skala animasi 0 atau nilai 0, dan TalkBack hanya membaca nilai akhir. Ini pengecualian fungsional; dial tetap ENERGY 1 / RHYTHM 2 / MOTION 2.
- Widget melayang pembersih: muncul, diperbarui, dan hilang langsung tanpa animasi; pengumuman TalkBack hanya saat Running↔Paused. Ini pengecualian fungsional, bukan nilai dial baru.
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
| Izin & layanan | Layanan batas waktu, Izin akses penggunaan, Izin tampil di atas aplikasi, Izin notifikasi, Aksesibilitas, Aktif / Mati, %1$d dari 4 aktif |
| Pill | Tampilkan aksi / Sembunyikan aksi; deskripsi aksi: Aplikasi tersembunyi, Waktu layar, Pembersih cache, Pengaturan |
| Pembersih: gerbang akses penggunaan | Untuk menghitung ukuran cache, izinkan akses penggunaan. Data tetap di HP ini., Buka Pengaturan |
| Pembersih: izin aksesibilitas | Izin aksesibilitas dibutuhkan, Untuk membersihkan cache tanpa membuka tiap aplikasi, aktifkan layanan aksesibilitas xypi. Data tetap di HP ini., Saat berjalan, xypi membaca layar Info aplikasi dan mengetuk Hapus cache untuk aplikasi yang dicentang. xypi tidak membaca layar aplikasi lain., Android menampilkan peringatan bahwa xypi dapat melihat isi layar. Peringatan itu bawaan sistem untuk semua layanan aksesibilitas., Pembersihan bisa dihentikan kapan saja dari xypi. Layanan bisa dimatikan kapan saja di Pengaturan sistem, menu Aksesibilitas., Buka Pengaturan Aksesibilitas, Batal |
| Pembersih: layanan terputus | Layanan aksesibilitas tidak aktif. Pembersihan berhenti di %1$d dari %2$d aplikasi. |
| Pembersih: daftar | Memuat aplikasi..., Daftar aplikasi gagal dimuat. + Coba lagi, Sebagian aplikasi tidak dapat dimuat. + Coba lagi, Total cache %1$s. Hapus centang untuk mengecualikan aplikasi., status TalkBack: Ikut dibersihkan / Dikecualikan, Menghitung cache..., Ukuran cache gagal dihitung. + Coba lagi, Sebagian ukuran cache tidak dapat dibaca., Tidak ada cache yang perlu dibersihkan., Tidak tersedia, Bersihkan |
| Pembersih: berjalan | Membersihkan %1$d dari %2$d..., Dijeda di %1$d dari %2$d., Hentikan, Jeda, Lanjutkan; deskripsi TalkBack widget: Hentikan pembersihan, Jeda pembersihan, Lanjutkan pembersihan |
| Pembersih: selesai | Pembersihan selesai / Tidak ada cache yang dibersihkan, Ukuran cache yang dibersihkan, Ruang penyimpanan kosong, %1$d dari %2$d aplikasi tidak dapat dibersihkan., Selesai |
| Larangan copy | Tidak boleh ada em dash di teks UI, kecuali locale reviewer menetapkannya lewat konvensi. |

## Checklist UI

- [ ] Tampilan gelap saja, tanpa jalur tema terang.
- [ ] Terbaca pada font sistem 200% dan semua opsi Ukuran font.
- [ ] Nama aplikasi panjang terpotong elipsis 1 baris; label pengaturan boleh 2 baris.
- [ ] Semua kontrol interaktif punya state pressed, fokus, disabled; dialog/sheet punya state loading/kosong/error bila memuat data.
- [ ] Tidak ada ikon aplikasi, logo, atau font selain Atkinson Hyperlegible Next; pengecualian hanya teks widget melayang pembersih (sans-serif sistem, dp tetap).
- [ ] Target sentuh minimal 48 dp; satu tangan; TalkBack mengumumkan peran Switch/Checkbox/RadioButton/Button dan statusnya.
- [ ] Rel bisa dipakai TalkBack, arah kiri/kanan, getar, dan tidak tumpang tindih pada font 200%.
- [ ] Header halaman satu bar: TalkBack membaca tombol kembali lalu judul sebagai heading; judul panjang maksimal 2 baris/ellipsis pada font 200%; tidak ada judul halaman ganda di konten.
- [ ] Posisi rel huruf adalah dropdown inline di menu Pengaturan; TalkBack mengumumkan nilai, tombol, dan aksi buka/tutup; tidak ada halaman rel terpisah.
- [ ] Context sheet: urutan dan emphasis sesuai; Sembunyikan merah destructive; Batal memanggil dismiss; footer favorit penuh hanya saat aksi favorit disabled; dapat digulir pada font 200%.
- [ ] Empty hidden sheet satu baris terpusat dan empty drawer terpusat; tidak ada copy dua baris.
- [ ] Search (drawer, Batas aplikasi, Aplikasi tersembunyi, Bahasa): ketikan cepat hanya memicu satu pembaruan daftar setelah 120 ms; query mentah tidak me-recompose daftar; state loading, gagal, daftar kosong, dan hasil kosong menampilkan pesan; hapus dan Back menangani fokus.
- [ ] Bahasa: opsi hanya locale `admitted`; nama endonim tanpa bendera; baris nonaktif + footer penjelasan di bawah API 33; pencarian bahasa terdebounce 120 ms dan menormalkan diakritik; TalkBack mengumumkan pilihan terpilih.
- [ ] Modal Pause/Block tampil langsung di window Activity translucent; tap scrim dan Back memanggil callback yang sama; perilaku sesi mengikuti bagian Sesi dan modal.
- [ ] Pill 5 aksi: urutan toggle | kunci, Waktu layar, pembersih | Pengaturan; lebar melebar 242 dp muat di layar 320 dp; tiap aksi punya deskripsi TalkBack; Back saat melebar menutup pill; aksi pembersih membuka halaman Pembersih cache sendiri.
- [ ] Pembersih cache: halaman mandiri tanpa rel huruf, search 120 ms, `PageHeader` + helper total, `SubtitleCheckRow` satu target TalkBack (nama, ukuran, "Ikut dibersihkan"/"Dikecualikan"), urutan baris stabil saat centang diubah, footer Bersihkan menempel dan nonaktif bila tidak ada baris cleanable; gerbang izin akses penggunaan serta status menghitung/gagal/kosong/pencarian kosong berupa teks saja.
- [ ] Gerbang izin Pembersih cache dibaca ulang pada ON_RESUME; Bersihkan tanpa izin aksesibilitas membuka modal `XypiDialog` (Buka Pengaturan Aksesibilitas / Batal) dan memulai otomatis sekali setelah izin aktif; layanan terputus menampilkan modal yang sama dengan jumlah berhenti dan tidak auto-lanjut.
- [ ] Selama pembersihan: status teks + progress 2 dp; kontrol Hentikan/Jeda/Lanjutkan sama di halaman (Running: Hentikan + Jeda; Paused: Hentikan + Lanjutkan) dan di widget (Hentikan kiri, toggle Jeda/Lanjutkan kanan); widget dapat dijangkau dan dioperasikan, diseret terbatas margin 8 dp, hilang saat Finished/Stopped/Interrupted/unbind, teks 12/14 dp tidak ikut font sistem, TalkBack membaca status + nama aplikasi + deskripsi tombol, pengumuman hanya saat Running↔Paused.
- [ ] Modal selesai Pembersih cache: dua fakta (ukuran cache dibersihkan, ruang penyimpanan kosong), baris parsial hanya bila ada yang gagal, satu aksi Selesai non-merah, dapat digulir pada font 200%; angka dibersihkan = jumlah `beforeBytes` hasil ukur ulang awal untuk tap terverifikasi (aproksimasi); hitung naik 600 ms berakhir tepat di nilai final, TalkBack hanya membaca nilai akhir, langsung final saat skala animasi 0.
- [ ] Kontras terverifikasi: `Ink/Card` 17,01; `Secondary/Card` 5,22; `Secondary/Bg` 6,44; `Link/Card` 5,34; `Link/CardPressed` 4,86; `Link/Bg` 6,59; `Ink/Primary` 4,92; `Ink/PrimaryPressed` 6,42; `Ink/SwitchOn` 3,44; `SwitchOn/Card` 4,95; `Ink/SwitchOff` 5,23; `SwitchOff/Card` 3,25; `SwitchOff/Bg` 4,02; `Error/Card` 4,99; `Placeholder/FieldFill` 6,30; `Placeholder/Card` 7,69; `Secondary/FieldFill` 4,27 untuk outline; `Ink/FieldFill` 13,94; `Bg/Ink` 21,00 untuk huruf rel aktif; `Focus/Card` 17,01.
- [ ] `Card/Bg` 1,23, `Separator/Card` 1,14, `FieldFill/Bg` 1,51, `FieldFill/Card` 1,22, dan pemisah pill `Ink` 18%/FieldFill 1,79 dicatat sebagai dekoratif, bukan batas kontrol.
- [ ] Diperiksa manual di HP: TalkBack, keyboard/IME, font 200%, animasi sistem 0, layar pendek untuk rel, alur Pembersih cache dengan layanan aksesibilitas aktif (Info aplikasi lalu Hapus cache lalu lanjut ke aplikasi berikutnya tanpa kembali ke layar), seret widget melayang di atas layar Pengaturan, dan label menu "Penyimpanan"/"Storage" serta "Hapus cache"/"Clear cache" pada OEM (ROM belum teruji fail-closed).
