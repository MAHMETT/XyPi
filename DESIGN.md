# DESIGN.md

## Arah: "Halaman indeks"
HP terasa seperti indeks di belakang buku: tenang, teratur, cepat dicari. Hierarki hanya dari ukuran, bobot, dan jarak.

**Satu elemen khas:** rel huruf. Sisanya dibuat sediam mungkin.

## Prinsip
1. Teks adalah antarmuka: tanpa ikon, logo, kartu, bayangan, atau gradasi.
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
| `app` | 24 / 32 sp | 400 |
| `title` | 22 / 28 sp | 600 |
| `body` | 16 / 24 sp | 400 |
| `meta` | 14 / 20 sp | 400 |
| `rail` | 12 / 16 sp | 600 |

Angka jam dan hitung mundur memakai tabular figures. Semua ukuran `sp`.

## Tata letak
Margin samping 32 dp · kelipatan 8 dp · target sentuh minimal 48 dp.

```
Home                     Semua aplikasi
┌──────────────────┐     ┌──────────────────┐
│                  │     │ C              A │
│ 09.41            │     │ Calculator     B │
│ Selasa, 22 Des   │     │ Camera       ( C)│
│                  │     │ Chrome         D │
│                  │     │                E │
│ WhatsApp         │     │ D              G │
│ Kamera           │     │ Drive          I │
│ Catatan          │     │                K │
│ Peta             │     │ E              M │
└──────────────────┘     └──────────────────┘

Jeda                     Waktu habis
┌──────────────────┐     ┌──────────────────┐
│                  │     │                  │
│ Buka Instagram?  │     │ Waktu Instagram  │
│                  │     │ hari ini habis.  │
│ 5                │     │ 30 dari 30 menit │
│                  │     │                  │
│ Tidak jadi       │     │ Kembali          │
│ Buka             │     │ Tambah 5 menit   │
└──────────────────┘     └──────────────────┘
```

## Rel huruf
- Area sentuh selebar 40 dp, huruf tersebar rata secara vertikal.
- Saat diseret: huruf aktif membesar (sampai 2x) dan bergeser ke dalam agar tidak tertutup jempol; tetangganya mengikuti seperti gelombang.
- Daftar langsung melompat, tanpa animasi scroll panjang.
- Getar `TextHandleMove` sekali per pergantian huruf.
- TalkBack: rel dibaca sebagai penggeser dengan nilai huruf aktif.

## Gerak
- Transisi layar: fade 120 ms. Gelombang rel: pegas tanpa pantulan.
- Jeda: angka berganti tiap detik, tanpa lingkaran progres.
- Hormati pengaturan "hapus animasi" di sistem.

## Komponen
- **Item aplikasi:** teks penuh selebar baris; ditekan = latar `line`.
- **Menu tekan lama:** bottom sheet berisi daftar teks.
- **Tombol:** teks `title`. Aksi yang dianjurkan diletakkan di atas dan ditebalkan.
- **Toggle:** kata "Aktif" / "Mati".

## Teks antarmuka
| Situasi | Teks |
|---|---|
| Favorit kosong | Tekan lama aplikasi untuk menambah favorit. |
| Izin dibutuhkan | Untuk menghitung waktu pakai, izinkan akses penggunaan. Data tetap di HP ini. |
| Layanan mati | Batas waktu tidak aktif. Ketuk untuk menyalakan lagi. |

## Checklist UI
- [ ] Terbaca pada ukuran font sistem 200%
- [ ] Terang dan gelap diperiksa di HP asli
- [ ] Bisa dipakai satu tangan dan dengan TalkBack
- [ ] Nama aplikasi panjang dipotong dengan elipsis
