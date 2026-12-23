# DESIGN.md

## Arah: "Pengaturan iOS gelap"

Launcher teks yang tenang dan cepat dipindai, memakai bahasa visual pengaturan iOS dalam mode gelap: latar hitam, kartu terkelompok, switch hijau, back link biru, dan section header/footer abu. Motif identitas yang dipertahankan adalah huruf Atkinson Hyperlegible Next dan rel huruf di tepi daftar.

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
4. Satu aksen interaktif: biru. Hijau hanya status switch aktif. Merah hanya error. Tidak ada warna status dekoratif lain.
5. Bahasa Indonesia netral, tidak menghakimi. Data tidak pernah keluar dari HP.
6. Target sentuh minimal 48 dp; margin halaman 20 dp.

## Warna (gelap saja)

| Token | Nilai | Pakai | Alasan singkat |
|---|---|---|---|
| `Bg` | #000000 | latar halaman | Latar gelap iOS, hemat OLED |
| `Card` | #1C1C1E | kartu, sheet, alert, search field | Pengelompokan iOS tanpa garis dekoratif |
| `CardPressed` | #242426 | baris ditekan | Umpan balik tekan; teks abu dan biru tetap lolos AA |
| `Separator` | #272729 | garis pemisah di dalam kartu | Hairline dekoratif, bukan batas kontrol |
| `Ink` | #FFFFFF | teks utama, ikon aktif | Kontras maksimum di kartu gelap |
| `Secondary` | #8E8E93 | section header/footer, nilai, tanggal, chevron | Abu sekunder iOS; 5,22:1 di kartu |
| `Link` | #2A91FF | back link, aksi teks, centang terpilih | Biru interaktif; #0A84FF hanya 4,25:1 di `CardPressed`, dinaikkan agar 4,86:1 |
| `Primary` | #1A6FD4 | isi tombol utama | Biru lebih gelap agar teks putih 4,92:1 |
| `PrimaryPressed` | #155DB6 | tombol utama ditekan | Tetap 6,42:1 untuk teks putih |
| `SwitchOn` | #2E9E4B | track switch aktif | #2ED259 dengan thumb putih hanya 2,00:1; digelapkan agar 3,44:1 |
| `SwitchOff` | #6C6C70 | track switch mati, border field/pill/search | #3A393E di kartu hanya 1,49:1; dinaikkan agar 3,25:1 |
| `Error` | #FF453A | teks dan garis error validasi | Merah status iOS; 4,99:1 di kartu |
| `FieldFill` | #2C2C2E | isi field teks di dialog | Memisahkan field dari kartu; dibatasi outline |
| `Placeholder` | #AEAEB2 | placeholder field dan teks field nonaktif | #8E8E93 di #2C2C2E hanya 4,27:1 |
| `Focus` | #FFFFFF | outline fokus 2 dp | 17,01:1 di kartu |

**Pengecualian dekoratif yang terdokumentasi:** `Card` terhadap `Bg` 1,23:1 dan `Separator` terhadap `Card` 1,14:1. Keduanya bukan batas kontrol yang perlu dikenali; kartu dikenali dari area dan teksnya, pemisah hanya visual. Semua batas kontrol memakai `SwitchOff`, `Focus`, `Link`, atau `Error` dengan rasio minimal 3:1.

**Penyimpangan sadar dari nilai iOS terukur:** `Link` #0A84FF menjadi #2A91FF, `Primary` memakai #1A6FD4, `SwitchOn` #2ED259 menjadi #2E9E4B, dan `SwitchOff` #3A393E menjadi #6C6C70. Semua karena pasangan teks/thumb asli gagal ambang kontras.

Tidak ada dynamic color Android. Tidak ada token terang.

## Tipografi

**Atkinson Hyperlegible Next** dibundel di APK; bobot 300, 400, 600. Tidak ada font lain. Semua ukuran `sp`.

| Peran | Gaya Material | Ukuran / tinggi | Bobot |
|---|---|---|---|
| Judul halaman | `headlineLarge` | 32 / 40 | 600 |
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
| Rel huruf kompak | `labelMedium` | 10 / 14 | 600 |

Nama aplikasi panjang dipotong elipsis satu baris. Label pengaturan boleh dua baris. Judul halaman dan dialog membungkus.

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
| < Kembali                        |
| Pengaturan                       |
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
| +------------------------------+ |
+----------------------------------+
```

Kartu memakai inset 20 dp di sisi tanpa rel; di sisi rel, daftar memakai gutter 68 dp agar rel 48 dp tidak menutupi baris. Rel tidak tampil saat pencarian aktif.

## Komponen

- **GroupedCard:** permukaan `Card`, radius 10 dp, anak berupa baris. Untuk daftar lazy, tiap baris memakai `Surface` dengan bentuk atas, tengah, atau bawah agar tampil sebagai satu kartu tanpa menyusun seluruh daftar sekaligus.
- **CardDivider:** hairline `Separator` 1 dp, inset kiri 20 dp, tidak muncul setelah baris terakhir.
- **ValueRow:** label `Ink`, nilai `Secondary`, chevron dekoratif kanan. Status: default, pressed (`CardPressed`), fokus (outline putih 2 dp), disabled (teks `Secondary`).
- **SwitchRow:** seluruh baris dapat diketuk; `toggleable` dengan peran `Switch` dan `stateDescription` dari pemanggil ("Aktif"/"Mati"/"Tersembunyi"/"Tampil"). Track `SwitchOn`/`SwitchOff`, thumb putih, border transparan. Status: on, off, pressed, fokus, disabled. Tidak ada teks status terlihat.
- **CheckRow:** centang biru `Link` di kanan saat terpilih, tanpa membalik warna baris. Peran `Checkbox` untuk multi-pilih dan `RadioButton` di dalam `selectableGroup` untuk pilihan tunggal. Status: terpilih, tidak terpilih, pressed, fokus, disabled.
- **ActionRow:** baris aplikasi tanpa chevron; nama 1 baris elipsis; pressed `CardPressed`; mendukung tekan lama dengan label aksesibilitas ("Menu aplikasi").
- **SheetActionRow:** aksi penuh biru `Link` di tengah, tinggi minimal 48 dp, pemisah hairline; utama SemiBold, sekunder Normal; disabled `Secondary`.
- **SearchField:** kapsul `Card` radius 10 dp, border `SwitchOff` 1 dp, fokus putih 2 dp. Ikon cari kiri dekoratif, placeholder `Placeholder`, tombol hapus 48 dp hanya saat teks terisi. Debounce, fokus, dan IME diatur pemanggil.
- **XypiTextField:** label terlihat di atas; kotak `FieldFill` dengan outline `Secondary`; fokus `Link` 2 dp; error `Error` 2 dp. Teks error/helper selalu di bawah kotak pada permukaan induk, tidak pernah di atas `FieldFill`. Placeholder dan teks disabled memakai `Placeholder`.
- **BackHeader + PageTitle:** back link biru berisi chevron dan label ("Kembali" atau "Pengaturan"), target 48 dp; judul halaman `PageTitle` ada di konten, bukan di bar, agar aman pada font 200%.
- **XypiDialog:** alert `Card` radius 14 dp, lebar maksimum 320 dp, judul tengah, konten dapat digulir, `imePadding`, aksi `SheetActionRow`. Tanpa animasi masuk khusus.
- **Sheet:** `ModalBottomSheet` berlatar `Card`, sudut atas 10 dp, grabber `SwitchOff`. Hidden sheet berisi baris `ActionRow` langsung di permukaan; context menu berisi header abu di tengah dan aksi `SheetActionRow` biru.
- **Pill melayang:** kapsul `Card` dengan border 1 dp `SwitchOff`, ikon `Ink`, divider `Separator`, pressed `CardPressed`, radius `pill`. Ciut/melebar 120 ms dengan fade dan lebar; tombol nonaktif selama transisi. Tombol panah adalah simpul yang sama saat ciut dan melebar.
- **Rel huruf:** lihat bagian khusus.
- **Stats:** kartu ringkasan rentang + total; kartu tren 7 hari; kartu aplikasi teratas dengan donut + legenda; kartu pengganggu dengan gauge + legenda. Semua grafik grayscale, tanpa aksen biru/hijau.

## Rel huruf

- Huruf hanya untuk seksi yang ada. Favorite adalah entri paling atas dengan simbol bintang.
- Saat idle semua huruf `Secondary` tanpa alpha tambahan. Saat aktif, huruf aktif putih dengan lingkaran; huruf lain tetap `Secondary`.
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
- Sheet: transisi bawaan `ModalBottomSheet`; dialog memakai kemunculan window bawaan tanpa animasi kustom.
- **Catatan implementasi:** `LocalMotionDurationScale` tidak tersedia di compose-ui 1.13.1. Skala animasi sistem dibaca reaktif lewat `ContentObserver` pada `Settings.Global.ANIMATOR_DURATION_SCALE`, sehingga perubahan setelan berlaku tanpa membuka ulang layar.
- Tidak ada animasi masuk kartu, loop, shimmer, parallax, atau scroll-reveal.

## Teks antarmuka

| Situasi | Teks |
|---|---|
| Favorit kosong | Tekan lama aplikasi untuk menambah favorit. |
| Aplikasi tersembunyi kosong | Tidak ada aplikasi tersembunyi. Tekan lama aplikasi di daftar, lalu pilih Sembunyikan untuk menambahkannya. |
| Halaman Aplikasi tersembunyi | Aplikasi tersembunyi tidak tampil di daftar utama. Ketuk baris untuk menyembunyikan atau menampilkan. |
| Gerbang kunci | Buka kunci perangkat untuk melanjutkan. |
| Kunci layar belum aktif | Buat kunci layar di pengaturan HP dulu untuk membuka aplikasi tersembunyi. |
| Izin dibutuhkan | Untuk menghitung waktu pakai, izinkan akses penggunaan. Data tetap di HP ini. |
| Izin tampil di atas aplikasi belum aktif | Izin tampil di atas aplikasi belum aktif. Ketuk untuk membuka xypi. |
| Layanan mati | Batas waktu tidak aktif. Ketuk untuk menyalakan lagi. |
| Pencarian kosong | Tidak ada aplikasi yang cocok. |
| Tombol pencarian | Cari aplikasi / Hapus pencarian |
| Menu aplikasi | Tambah favorit, Hapus dari favorit, Ganti nama, Sembunyikan, Tandai pengganggu, Hapus tanda pengganggu, Info aplikasi |
| Jeda sadar | Buka (aplikasi)?, Pilih durasi untuk membuka aplikasi ini., 15/30/60 menit, Kustom, Menit (1-120), Tidak jadi, Buka |
| Jeda habis | Waktu (aplikasi) habis., Sesi untuk aplikasi ini sudah berakhir., Keluar, Perpanjang |
| Ganti nama | Ganti nama, Nama tampilan, Kosongkan untuk memakai nama asli., Simpan, Batal |
| Onboarding | Langkah x dari 4, Jadikan xypi launcher default, Sudah default, Pilih favorit, Tandai pengganggu, Semua aplikasi, Lewati, Lanjut, Selesai |
| Larangan copy | Tidak boleh ada em dash di teks UI. |

## Checklist UI

- [ ] Tampilan gelap saja, tanpa jalur tema terang.
- [ ] Terbaca pada font sistem 200% dan semua opsi Ukuran font.
- [ ] Nama aplikasi panjang terpotong elipsis 1 baris; label pengaturan boleh 2 baris.
- [ ] Semua kontrol interaktif punya state pressed, fokus, disabled; dialog/sheet punya state loading/kosong/error bila memuat data.
- [ ] Tidak ada ikon aplikasi, logo, atau font selain Atkinson Hyperlegible Next.
- [ ] Target sentuh minimal 48 dp; satu tangan; TalkBack mengumumkan peran Switch/Checkbox/RadioButton/Button dan statusnya.
- [ ] Rel bisa dipakai TalkBack, arah kiri/kanan, getar, dan tidak tumpang tindih pada font 200%.
- [ ] Kontras terverifikasi: `Ink/Card` 17,01; `Secondary/Card` 5,22; `Secondary/Bg` 6,44; `Link/Card` 5,34; `Link/CardPressed` 4,86; `Link/Bg` 6,59; `Ink/Primary` 4,92; `Ink/PrimaryPressed` 6,42; `Ink/SwitchOn` 3,44; `SwitchOn/Card` 4,95; `Ink/SwitchOff` 5,23; `SwitchOff/Card` 3,25; `SwitchOff/Bg` 4,02; `Error/Card` 4,99; `Placeholder/FieldFill` 6,30; `Secondary/FieldFill` 4,27 untuk outline; `Focus/Card` 17,01.
- [ ] `Card/Bg` 1,23 dan `Separator/Card` 1,14 dicatat sebagai dekoratif, bukan batas kontrol.
- [ ] Diperiksa manual di HP: TalkBack, keyboard/IME, font 200%, animasi sistem 0, dan layar pendek untuk rel.
