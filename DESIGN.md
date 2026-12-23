# DESIGN.md

## Arah: "Halaman indeks"
HP terasa seperti indeks di belakang buku: tenang, teratur, cepat dicari. Hierarki hanya dari ukuran, bobot, dan jarak.

**Satu elemen khas:** rel huruf. Sisanya dibuat sediam mungkin.

## Prinsip
1. Teks adalah antarmuka: tanpa logo, kartu, bayangan, atau gradasi; ikon hanya untuk tombol aksi.
2. Rata kiri, dalam jangkauan jempol.
3. Tidak ada yang meminta perhatian: tanpa badge, angka merah, atau animasi otomatis.
4. Bahasa netral, tidak menghakimi.

## Warna
| Token | Terang | Gelap | Pakai |
|---|---|---|---|
| `bg` | #FFFFFF | #000000 | latar |
| `ink` | #111111 | #E8E8E8 | teks utama |
| `muted` | #5C5C5C | #9A9A9A | tanggal, keterangan |
| `line` | #D6D6D6 | #2A2A2A | pemisah seperlunya |

Tidak ada warna aksen. Status aktif = bobot tebal atau inversi (`ink` jadi latar).
Dynamic color Android dimatikan.

## Tipografi
**Atkinson Hyperlegible Next** (lisensi OFL, dibundel di APK): huruf mirip seperti I, l, 1 mudah dibedakan.

| Gaya | Ukuran / tinggi baris | Bobot |
|---|---|---|
| `clock` | 64 / 68 sp | 300 |
| `app` | 20 / 28 sp | 400 |
| `title` | 22 / 28 sp | 600 |
| `body` | 16 / 24 sp | 400 |
| `meta` | 14 / 20 sp | 400 |
| `rail` | 12 / 16 sp | 600 |

Angka jam dan hitung mundur memakai tabular figures. Semua ukuran `sp`.

## Tata letak
Margin samping 32 dp · kelipatan 8 dp · target sentuh minimal 48 dp.

```
Semua aplikasi adalah tampilan utama (tidak ada Home terpisah)
┌──────────────────┐
│ Favorit          │  ★ (paling atas di rel huruf)
│ WhatsApp         │
│ Kamera           │  A
│                  │  B
│ C              ( C)│
│ Calculator       │  D
│ Camera           │  E
│ Chrome           │  G
└──────────────────┘
Pill aksi: panah kecil melayang di pojok kanan bawah; ketuk untuk melebar ke kiri berisi sembunyikan, aplikasi tersembunyi, waktu layar, dan pengaturan.

Jeda (pilih durasi)        Waktu habis
┌────────────────────┐     ┌────────────────────┐
│ Buka Instagram?    │     │ Waktu Instagram    │
│ Pilih durasi untuk │     │ habis.             │
│ membuka aplikasi   │     │ Sesi untuk         │
│ ini.               │     │ aplikasi ini sudah │
│                    │     │ berakhir.          │
│ 15 menit           │     │                    │
│ 30 menit           │     │             Keluar │
│ 60 menit           │     │         Perpanjang │
│ Kustom             │     └────────────────────┘
│ Menit (1-120)      │
│                    │
│         Tidak jadi │
│               Buka │
└────────────────────┘
```

## Rel huruf (direvisi 22 Des 2026, keputusan pemilik)
- Area sentuh selebar 48 dp dan lebih tinggi daripada kelompok hurufnya (padding sentuh 24 dp di atas dan bawah). Huruf kecil (gaya rail kompak 10/14 sp), rapat satu sama lain, dan seluruh kelompoknya di tengah secara vertikal; bukan tersebar dari ujung ke ujung layar.
- Saat idle rel tidak aktif: semua huruf redup dengan skala normal. Rel hanya aktif ketika ada aksi (drag pada rel atau scroll animasi menuju huruf berjalan).
- Saat diseret: huruf melengkung mengikuti posisi jari secara interaktif dan intuitif. Lengkungan mengikuti jarak vertikal dari jari (gaussian) dengan batas tegas: geseran ke dalam maksimal 44 dp, tidak pernah lebih. Seret sampai mentok atas atau bawah tetap memilih huruf pertama/terakhir (seperti Niagara dan Minimalist Phone), walaupun daftar tidak bisa bergeser lebih jauh. Huruf yang sedang digeser dilingkari utuh pada posisi jempol (skala sekitar 1,3x, lingkaran ikut bergeser dan tidak terpotong tepi layar).
- Tidak ada popup huruf terpisah; lingkaran pada rel itu sendiri penanda huruf aktifnya.
- Daftar bergerak dengan animasi scroll menuju seksi huruf tujuan, ke atas maupun ke bawah.
- Getar `TextHandleMove` sekali per pergantian huruf.
- TalkBack: rel dibaca sebagai penggeser dengan nilai huruf aktif.

## Gerak
- Transisi layar: fade 120 ms. Gelombang rel: pegas tanpa pantulan.
- Jeda: modal pilihan dan modal waktu habis muncul tanpa animasi masuk. Meninggalkan aplikasi menjeda waktu; membukanya kembali melanjutkan sisa waktu.
- Hormati pengaturan "hapus animasi" di sistem.

## Komponen
- **Item aplikasi:** teks penuh selebar baris; ditekan = latar `line`.
- **Menu tekan lama:** bottom sheet berisi daftar teks.
- **Tombol:** teks `title`. Aksi yang dianjurkan di urutan pertama dan ditebalkan; aksi sekunder di bawahnya dengan ukuran sama dan bobot normal.
- **Toggle:** kata "Aktif" / "Mati".
- **Search bar:** garis bawah teks di atas daftar dengan ikon cari di kanan; teks placeholder "Cari aplikasi". Mengetik menyaring daftar menjadi daftar datar hasil pencarian dengan debounce 120 ms agar hardware tidak terbebani keystroke cepat. Bisa dimatikan dari Pengaturan.
- **Ukuran font:** pengaturan Kecil/Normal/Besar/Sangat besar mengalikan density global, sehingga font, ikon, input, dan tinggi baris daftar semuanya ikut membesar atau mengecil bersama. Halaman pengaturannya menampilkan pratinjau langsung.
- **Navigasi kembali:** tombol kembali di halaman Pengaturan dan Waktu layar berupa ikon panah kecil icon-only di kiri atas (area sentuh 48 dp), bukan baris teks sebesar judul. Tombol kembali sistem pada subhalaman Pengaturan kembali ke menu Pengaturan.
- **Pill kanan bawah:** satu wadah melayang. Saat ciut hanya tombol panah kiri "Tampilkan aksi"; ketuk untuk melebar ke kiri menjadi [panah kanan "Sembunyikan aksi"] | [gembok "Aplikasi tersembunyi"] [batang "Waktu layar"] | [gear "Pengaturan"]. Garis pemisah hanya sesudah tombol ciut dan sesudah statistik. Tombol panah adalah satu simpul yang sama saat ciut dan melebar agar fokus TalkBack tidak hilang. Melebar dan menciut dengan fade dan lebar 120 ms, seketika bila animasi sistem dimatikan. Selama transisi tombol aksi diabaikan. Waktu layar dan Pengaturan menciut lalu membuka tujuannya; gembok tidak menciut, hanya membuka sheet setelah kunci layar terverifikasi (batal berarti pill tetap melebar). Tombol kembali sistem menciutkan pill saat melebar.
- **Aplikasi tersembunyi:** aplikasi yang disembunyikan lewat menu tekan lama tidak tampil di daftar utama. Gembok di pill dan baris "Aplikasi tersembunyi" di Pengaturan membuka gerbang kunci layar: tanpa kunci layar aktif muncul dialog "Kunci layar belum aktif" dengan tombol "Tutup"; dengan kunci layar muncul prompt kunci sistem "Buka kunci perangkat untuk melanjutkan.". Kunci yang dibatalkan tidak mengubah apa pun. Setelah kunci berhasil, launcher menciutkan pill lalu membuka sheet aplikasi tersembunyi; ketuk baris membuka aplikasinya lewat jalur biasa. Sheet punya keadaan memuat, gagal dengan "Coba lagi", dan kosong dengan petunjuk tekan lama. Halaman Pengaturan "Aplikasi tersembunyi" menampilkan semua aplikasi dengan status "Tersembunyi" (tebal) atau "Tampil"; ketuk baris membalik statusnya.
- **Waktu layar (anti brainrot):** total pada rentang terpilih, tren 7 hari sebagai bar vertikal, aplikasi paling dipakai (donut monokrom grayscale + daftar), dan porsi pengganggu vs lainnya sebagai busur setengah lingkaran. Rentang dipilih lewat dropdown dinamis: 1 jam terakhir, 3 jam terakhir, 12 jam terakhir, 1 hari terakhir, Kemarin, 7 hari, dan 30 hari. Rentang di bawah satu hari dan Kemarin dihitung dari event foreground (akurat per detik), rentang hari dihitung dari bucket harian UsageStats. Semua angka dari UsageStats di perangkat, tanpa gradasi.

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

## Checklist UI
- [ ] Terbaca pada ukuran font sistem 200%
- [ ] Terang dan gelap diperiksa di HP asli
- [ ] Bisa dipakai satu tangan dan dengan TalkBack
- [ ] Nama aplikasi panjang dipotong dengan elipsis
