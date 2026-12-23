# Pengujian KOPMA POS

[Beranda proyek](../README.md) · [White Box](#white-box) · [Black Box](#black-box) · [25 skenario UAS](#skenario-uas) · [Menjalankan tes](#menjalankan-tes-otomatis)

**Hasil Maven · 24 Desember 2026:** 30 tes dijalankan, 0 gagal, 0 kesalahan, 0 dilewati. Pengujian memakai database terpisah `kopma_pos_uji`.

## White Box

[WhiteBoxTest.java](../src/test/java/id/kopma/WhiteBoxTest.java) mengikuti alur [Penjualan.tambahDetail()](../src/main/java/id/kopma/model/Penjualan.java#L28-L37). Kasus uji dipilih berdasarkan urutan validasi, perulangan pencarian kode dan jalur keluar saat produk ditemukan.

```mermaid
flowchart TD
    A[Tambah produk] --> B{Jumlah valid?}
    B -- Tidak --> X[Tolak tanpa mengubah keranjang]
    B -- Ya --> C{Masih ada baris?}
    C -- Ya --> D{Kode sama?}
    D -- Tidak --> C
    D -- Ya --> E[Gabungkan jumlah dengan baris lama]
    C -- Tidak --> F[Siapkan detail baru]
    E --> G{Jumlah melebihi stok?}
    F --> G
    G -- Ya --> X
    G -- Tidak --> H[Simpan perubahan di keranjang]
```

| ID | Jalur yang diuji | Hasil aktual |
|:---|:---|:---|
| WB-01 | Loop kosong saat menambah P01, lalu kode P02 berbeda meski nama sama | Dua baris terpisah, bruto Rp19.000 |
| WB-02 | Lewati P02, temukan P01 di baris kedua melalui objek lain dengan kode sama | P02 tetap 1, P01 menjadi 3, bruto Rp18.000 |
| WB-03 | Masukkan 0 saat P01 sudah ada | Validasi menolak sebelum penggabungan. Bruto tetap Rp5.000 |
| WB-04 | Tambahkan 2 buku ke 2 buku yang sudah dipilih, stok hanya 3 | Jumlah tetap 2 setelah penolakan. Penambahan 1 berikutnya berhasil, bruto Rp15.000 |

WB-04 juga memeriksa urutan di [DetailPenjualan.setJumlah()](../src/main/java/id/kopma/model/DetailPenjualan.java#L22-L28): pemeriksaan stok harus selesai sebelum nilai lama diganti.

## Black Box

[BlackBoxTest.java](../src/test/java/id/kopma/BlackBoxTest.java) menguji aturan penjualan melalui masukan dan keluaran publik, tanpa membaca isi internal keranjang. Data uji: gula Rp16.000/kg, stok 0,750 kg. Bima adalah pelanggan umum, Ayu anggota dengan diskon 5%.

| ID | Masukan | Hasil yang diharapkan | Hasil aktual |
|:---|:---|:---|:---|
| BB-01 | Bima, 0,001 kg | Berat positif terkecil diterima | Rp16 |
| BB-02 | Bima, 0,749 kg | Satu gram di bawah stok diterima | Rp11.984 |
| BB-03 | Bima, 0,750 kg | Seluruh stok boleh dibeli | Rp12.000 |
| BB-04 | Bima, 0 kg | Tolak jumlah nol | Ditolak, tagihan Rp0 |
| BB-05 | Bima, 0,751 kg | Tolak kelebihan satu gram | Ditolak, tagihan Rp0 |
| BB-06 | Bima, 0,0001 kg | Tolak lebih dari tiga desimal | Ditolak, tagihan Rp0 |
| BB-07 | Ayu, 0,750 kg, bayar Rp11.400 | Uang pas setelah diskon | Kembali Rp0 |
| BB-08 | Ayu, 0,750 kg, bayar Rp11.401 | Kembali satu rupiah | Kembali Rp1 |
| BB-09 | Ayu, 0,750 kg, bayar Rp11.399 lalu Rp15.000 | Tampilkan kekurangan dan izinkan koreksi | Kurang Rp1, lalu kembali Rp3.600 tanpa mengulang pesanan |

## Skenario UAS

**25 dari 25 skenario lulus** pada salinan data uji. Nomor di bawah mengikuti tabel 7.1 laporan UAS. Skenario ini mencakup pemeriksaan manual dan otomatis yang sebagian saling beririsan. Jumlahnya tidak dijumlahkan dengan hasil JUnit.

### Masuk dan mengelola data

| No. | Skenario dan input | Hasil yang diharapkan | Hasil aktual |
|---:|---|---|---|
| 1 | Masuk sebagai `rani` dengan sandi salah | Akses ditolak | [Pesan kredensial salah](../Hasil/Tangkapan%20layar/01b-ditolak.png) |
| 2 | Masuk dengan akun simulasi Rani dan pilih 22 Desember 2026 | Beranda terbuka | [4 struk tampil](../Hasil/Tangkapan%20layar/02-beranda.png) |
| 3 | Simpan `CTEST` tanpa nama | Pelanggan tidak tersimpan | [Pesan nama wajib diisi](../Hasil/Tangkapan%20layar/03b-validasi.png) |
| 4 | Tambah Lala, ubah menjadi Lili, cari dan hapus | Lili ditemukan, lalu hilang | 1 baris sebelum penghapusan, 0 sesudahnya |
| 5 | Tambah `PTEST`, ubah stok 8 menjadi 7, lalu hapus | Perubahan dan penghapusan tersimpan | Stok 7, lalu 0 baris |
| 17 | Daftarkan Lili sebagai anggota | Nomor dibuat otomatis | [M006, hanya baca](../Hasil/Tangkapan%20layar/03d-anggota.png) |
| 19 | Simpan foto PNG pada `PFOTO`, lalu ubah nama produk | Foto tidak berubah | Data PNG identik setelah dibaca ulang |

### Keranjang dan pembayaran

| No. | Skenario dan input | Hasil yang diharapkan | Hasil aktual |
|---:|---|---|---|
| 6 | Ayu membeli 2 buku dan 0,75 kg gula | Diskon 5% dari Rp22.000 | [Diskon Rp1.100, neto Rp20.900](../Hasil/Tangkapan%20layar/05-penjualan.png) |
| 7 | Konfirmasi uang tunai Rp25.000 | Satu struk, dua detail | [Kembalian Rp4.100](Bukti-transaksi.txt) |
| 15 | Dengan 8 produk, pilih Penghapus di halaman kedua lalu Buku tulis di halaman pertama | Pilihan mengikuti produk yang diklik | [Penghapus](../Hasil/Tangkapan%20layar/05c-rak.png), lalu Buku tulis |
| 16 | Gunakan Rp20.000, Rp50.000 dan **Uang pas** | Tampilkan kekurangan, kembalian, lalu nominal pas | Kurang Rp900, kembali Rp29.100, tunai Rp20.900 |
| 20 | Cari `hapus` setelah menambah Penghapus | Rak dan daftar menampilkan produk yang sama | [PTEST · Penghapus](../Hasil/Tangkapan%20layar/05d-nama.png) |

### Status pelanggan

| No. | Skenario dan input | Hasil yang diharapkan | Hasil aktual |
|---:|---|---|---|
| 22 | Pilih C01, tekan **Nonaktifkan pelanggan**, lalu **No** | Status tidak berubah | C01 tetap aktif |
| 23 | Ulangi dan pilih **Yes** | Ayu tidak dapat dipilih di Penjualan | 5 pilihan tersisa, C01 tidak muncul |
| 24 | Nonaktifkan C01 setelah keranjang berisi 2 buku dan 0,75 kg gula | Pembayaran ditolak tanpa mengurangi stok | Tidak ada struk baru, stok P01 tetap |
| 25 | Cari Ayu dan pilih **Aktifkan kembali** | Nomor M001 tetap berlaku | 6 pilihan kembali tersedia, M001 aktif |

<details>
<summary><b>Lihat tampilan setelah pelanggan dinonaktifkan</b></summary>

![Ayu masih tercatat sebagai anggota M001 dengan status Nonaktif](status-pelanggan.png)

Struk `PJ-001` tetap bernilai Rp20.900 dan rekap L2-01 tetap Rp225.450 saat Ayu nonaktif.

</details>

### Beranda dan laporan

| No. | Skenario dan input | Hasil yang diharapkan | Hasil aktual |
|---:|---|---|---|
| 8 | Pilih jam 12.00 pada 22 Desember | Dua struk, total harian tetap | [Rp31.350 dari Rp78.150](../Hasil/Tangkapan%20layar/02b-jam.png) |
| 9 | Buka `PJ-001` melalui L1 | Dua baris sesuai transaksi awal | [Neto Rp20.900](../Hasil/PDF/L1%20Struk%20penjualan.pdf) |
| 10 | Buka L2-01 untuk 20–22 Desember 2026 | 6 pelanggan, 12 struk | [Neto Rp225.450](../Hasil/PDF/L2-01%20Penjualan%20per%20pelanggan.pdf) |
| 11 | L2-02, K1, 22 Desember, modal Rp100.000 dan kas fisik Rp158.150 | Kas fisik kurang dari Rp159.150 | [Selisih −Rp1.000](../Hasil/Tangkapan%20layar/07-kas.png) |
| 21 | Buat rekap PDF berisi 65 baris | Kop dan judul kolom berulang, total di akhir | Total Rp65.000 pada halaman terakhir |

## Integrasi dan transaksi bersamaan

Empat skenario berikut memerlukan database uji. Skenario 19 dan 24 di atas juga memiliki pemeriksaan langsung melalui JDBC.

| No. | Skenario dan input | Hasil yang diharapkan | Hasil aktual |
|---:|---|---|---|
| 12 | Picu kegagalan pada penyimpanan detail kedua, P05 | Seluruh transaksi dibatalkan | 0 header, 0 detail baru, stok tetap |
| 13 | Dua kasir membeli sisa stok P01 dan P05 bersamaan | Hanya satu pembayaran berhasil | 1 transaksi berhasil, stok akhir 0 |
| 14 | Ubah kembalian `PJ-001` menjadi Rp3.100 pada salinan uji | Audit menemukan selisih Rp1.000 | 1 struk ditandai |
| 18 | Daftarkan `CTEST1` dan `CTEST2` secara bersamaan | Nomor anggota berbeda | M006 dan M007 |

## Menjalankan tes otomatis

JUnit menghitung setiap kombinasi parameter sebagai satu eksekusi. Totalnya **30 tes**: 4 White Box, 9 Black Box, [4 model](../src/test/java/id/kopma/ModelTest.java), [12 integrasi](../src/test/java/id/kopma/IntegrasiTest.java) dan [1 PDF](../src/test/java/id/kopma/LaporanTest.java).

**Hanya White Box dan Black Box** (13 tes, tanpa database), dari direktori `pom.xml`:

```powershell
mvn test "-Dtest=WhiteBoxTest,BlackBoxTest"
```

**Semua tes tanpa database** (18 tes, termasuk model dan PDF):

```powershell
mvn test
```

**Dengan JDBC**, gunakan salinan simulasi sekali pakai. Tes integrasi menulis data, mengubah stok, dan membuat trigger untuk menguji rollback.

1. Salin [sql/kopma_pos.sql](../sql/kopma_pos.sql). Pada salinan, ganti nama database menjadi `kopma_pos_uji` di perintah `CREATE DATABASE` dan `USE`. Impor ke database kosong.
2. Salin [db.properties.example](../db.properties.example) menjadi `db-test.properties`. Arahkan URL ke `kopma_pos_uji` dan gunakan akun uji dengan hak CRUD dan `TRIGGER`.
3. Jalankan semua tes sebelum membuat transaksi lain pada salinan tersebut.

```powershell
mvn clean package "-Dkopma.db=db-test.properties"
```

Periksa `target/surefire-reports/` dan 10 PDF di `target/laporan/`. Salin hasil yang ingin disimpan sebelum menjalankan `mvn clean` lagi.

Lingkungan pengujian: Corretto 21.0.13.1, Maven 3.9.11, MariaDB 11.8.9, Connector/J 9.7.0. Proyek dikompilasi dengan `--release 17`.
