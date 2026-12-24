# TASKS.md

Kerjakan berurutan. Centang hanya setelah diverifikasi. Status per 23 Des 2026 (termasuk working tree `feat/multi-language` yang belum dirilis).

- [x] **T0 Kerangka.** Proyek Compose, tema monokrom gelap, font Atkinson dibundel, terdaftar sebagai HOME. *Selesai:* bisa di-install dan dipilih sebagai launcher.
- [ ] **T1 Uji risiko batas waktu.** Prototipe sekali pakai selesai dan penegakan sesi terbukti di Redmi 9 saat uji performa, tetapi uji berskrip 24 jam di minimal 2 merek HP (`T1-PANDUAN-UJI.md`) belum dijalankan. Instruksi di panduan itu merujuk prototipe lama (overlay 60 detik, panel "Mulai uji"); skenario ketahanannya masih dipakai, label UI-nya tidak. *Selesai:* hasil 24 jam di 2 merek dicatat. **Putuskan lanjut atau ubah pendekatan.**
- [x] **T2 Daftar aplikasi.** LauncherApps, cache disk+memori, delta per paket, update saat instal/hapus. *(PRD F1)*
- [x] **T3 Daftar utama dan favorit.** Tanpa Home terpisah, favorit maks. 7, menu tekan lama, pill melayang. *(F1)*
- [x] **T4 Rel huruf.** Kurva mengikuti jari, sisi kiri/kanan, TalkBack. *(F2)*
- [x] **T5 Jeda sadar.** Direvisi menjadi sesi pilihan durasi (15/30/60/kustom 1-120 menit) dengan modal Perpanjang/Keluar. *(F3)*
- [ ] **T6 Uji pengguna.** Bagikan ke 10-20 orang, catat masukan setelah 14 hari. T7/T10 boleh dikerjakan sambil menunggu.
- [x] **T7 Batas waktu.** Diimplementasikan sebagai penegakan sesi F3 (batas harian lama digantikan dan dibiarkan dormant). *(F4)*
- [x] **T8 Onboarding dan pengaturan.** Onboarding 4 langkah, Pengaturan (izin & layanan, Batas aplikasi, tersembunyi, tampilan), Statistik Waktu layar. *(F5, F6, F7)*
- [ ] **T9 Rilis.** Sisi kode selesai: R8, baseline profile tangan (5 aturan; profil penuh tergenerate masih menunggu perangkat API 34+ sehat, lihat `docs/performa.md`), dokumen dan deklarasi izin Play (`docs/rilis.md`). Rilis publik GitHub pertama v0.7.4 sudah terbit (23 Des 2026). Yang tersisa non-kode: signing key, hosting kebijakan privasi, closed testing Play, keputusan nama final/`applicationId`.
- [ ] **T10 Bahasa (belum dirilis).** Sumber Indonesia di `values/`, draft Inggris lengkap di `values-en/` + plural durasi + pemilih bahasa di Pengaturan (API 33+ manual; API 26-32 mengikuti sistem) ada di working tree branch `feat/multi-language`. Status Inggris: `candidate-batch-1`, belum `admitted`. *Selesai:* native review Inggris tercatat di `docs/i18n-inventory.md`, validasi `python3 tools/check_i18n.py .` lolos, baru boleh masuk rilis.

## Prompt pembuka untuk orchestrator
> Baca AGENTS.md, PRD.md, DESIGN.md, TASKS.md. Kerjakan hanya satu tugas yang belum tercentang dan disebutkan secara eksplisit. Tulis rencana singkat dulu dan tunggu persetujuan untuk tugas berisiko.
