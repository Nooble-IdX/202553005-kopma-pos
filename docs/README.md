# KOPMA POS · Aktor dan alur kerja

[Instalasi](SETUP.md) · [Laporan dan contoh hasil](LAPORAN.md) · [Daftar 17 diagram](#daftar-diagram)

## Siapa yang menggunakan sistem?

**Kasir** adalah satu-satunya aktor yang mengoperasikan aplikasi. Rani dan Dimas adalah dua contoh akun dengan tugas yang sama. Pelanggan bertransaksi melalui kasir. Pelanggan umum dan anggota bukan dua peran login yang berbeda.

![Use case kasir KOPMA POS](diagram/png/01_Use_Case.png)

`include` menunjukkan langkah wajib: saat mencatat penjualan, sistem memeriksa stok dan menghitung total. `extend` menunjukkan pilihan tambahan, misalnya mengekspor laporan ke PDF. Kasir bisa membaca hasil tanpa mengekspornya.

## 1. Masuk dan periksa beranda

Kasir memasukkan nama pengguna dan sandi. Jika verifikasi gagal, kasir tetap di halaman masuk. Setelah berhasil, identitas petugas dipakai untuk mencatat penjualan. Pada Beranda, pilih tanggal lalu klik batang grafik untuk melihat struk pembentuknya. Pilihan batang menyaring daftar struk tanpa mengubah total periode.

![Alur masuk dan pemeriksaan akun](diagram/png/02_Aktivitas_Login.png)

## 2. Kelola pelanggan dan produk

| Tugas kasir | Respons aplikasi |
|---|---|
| Cari pelanggan lewat nama atau kode. Pilih pelanggan umum, klik **Daftarkan anggota**, lalu konfirmasi. | Sistem membuat nomor unik saat menyimpan. Pelanggan umum sebelumnya memiliki `no_anggota = NULL`. Diskon anggota 5% berlaku untuk transaksi berikutnya. |
| Pilih baris lalu konfirmasikan **Nonaktifkan pelanggan** atau **Aktifkan kembali**. | Kolom Status menampilkan Aktif atau Nonaktif. Penjualan hanya menawarkan pelanggan aktif dan memeriksa kembali status saat pembayaran. Nomor anggota dan laporan lama tetap tersedia. |
| Klik **Tambah** di Produk, isi kode, nama, satuan, harga, stok dan batas minimum. Klik **Pilih foto**, periksa gambar, lalu **Simpan**. | JPG atau PNG hingga 5 MB disalin ke database dalam bentuk PNG 192 × 192 piksel. Berkas sumber boleh dipindahkan. |
| Ubah stok atau hapus data yang dipilih. | Jika stok berubah sejak dibaca, kasir harus memuat ulang. Data yang dirujuk struk tidak dapat dihapus. |

![Alur tambah, ubah status, pendaftaran anggota dan foto](diagram/png/03_Aktivitas_Master.png)

Contoh: setelah Ayu dinonaktifkan, nomor `M001` tetap ada. Untuk melayani Ayu lagi, pilih barisnya, klik **Aktifkan kembali**, lalu konfirmasi. Jika kasir lain sudah membuka keranjang untuk Ayu, pembayaran akan ditolak selama statusnya nonaktif.

![Status Nonaktif dan tombol Aktifkan kembali pada formulir pelanggan](status-pelanggan.png)

## 3. Layani penjualan

1. Pilih **Penjualan** dan pelanggan **C01 – Ayu**. Ketik `buku`, pilih Buku tulis, masukkan `2`, lalu tekan **Tambah**.
2. Ketik `pasir` atau `P05`. Rak dan daftar menyaring barang yang sama. Tambahkan `0,75` kg Gula pasir. Kuantitas `pcs` harus bulat, sedangkan `kg` boleh sampai tiga angka desimal.
3. Periksa bruto Rp22.000 dan diskon Rp1.100. Masukkan `25000`. Neto Rp20.900 dan kembalian Rp4.100. Untuk latihan tanpa mengubah data, pilih **Batalkan struk** sebelum membayar.
4. Untuk penjualan sebenarnya, tekan **Bayar dan buka struk**, lalu konfirmasi. Jika uang kurang, perbaiki nominal. Jika stok atau harga berubah, periksa kembali keranjang.

![Aktivitas kasir dari pemilihan barang sampai kembalian](diagram/png/05_Aktivitas_Penjualan.png)

## 4. Apa yang terjadi saat pembayaran?

`FormPenjualan` meneruskan keranjang ke `PenjualanService.simpan()`. Layanan mengunci pelanggan dan produk berdasarkan urutan kode, memeriksa ulang data, lalu meminta `PenjualanDao` menyimpan header, detail, dan pengurangan stok dalam satu koneksi. Jika rincian kedua gagal, perubahan pertama ikut dibatalkan. Bila hasil commit belum diketahui, aplikasi memeriksa nomor struk yang sama sebelum mencoba lagi.

![Urutan pemanggilan saat pembayaran berhasil](diagram/png/12_Urutan_Pembayaran.png)

## 5. Telusuri dan cetak hasil

Di **Laporan**, pilih L2-01, isi periode 20–22 Desember 2026 dan klik **Tampilkan**. Pilih Ayu, lalu pilih `PJ-001` dari **Struk terkait** dan klik **Buka struk**. Jika pencetakan gagal, buka kembali nomor itu lewat L1. Pembayaran tidak perlu diulang.

![Alur pemilihan parameter, pratinjau, cetak dan ekspor](diagram/png/08_Aktivitas_Laporan.png)

## 6. Hubungan kelas dan tabel

`Pelanggan` menentukan diskon melalui `Umum` atau `AnggotaKoperasi`. `ProdukSatuan` dan `ProdukTimbang` memeriksa kuantitas sesuai satuan. Setiap `DetailPenjualan` memakai implementasi `hitungSubtotal()` milik produk yang dipilih.

![Pewarisan pelanggan dan produk serta komposisi detail penjualan](diagram/png/09_Kelas_Domain.png)

Satu petugas dan satu pelanggan dapat memiliki banyak struk. Satu struk lunas berisi minimal satu baris detail. Pasangan `no` dan `produk_id` menjadi kunci detail, sehingga barang yang sama digabung. Nama, harga dan diskon saat penjualan tetap tersedia ketika data master berubah.

![ERD lima tabel dengan kunci utama dan kunci asing](diagram/png/11_ERD.png)

## Berkas diagram

[Buka indeks diagram](Buka_Diagram.html) · [PDF](Diagram_KOPMA_POS.pdf) · [Word](Diagram_KOPMA_POS.docx) · [Semua tab draw.io](diagram/KOPMA_POS.drawio)

Setelah mengekstrak ZIP, buka **Buka_Diagram.html** di peramban. Pilih satu diagram lalu klik **Edit di draw.io**. Untuk membuka semua tab, muat berkas **KOPMA_POS.drawio** melalui **File → Open From → Device** di [app.diagrams.net](https://app.diagrams.net/).

## Acuan implementasi

Gunakan 17 tab ini sebagai pengganti lima diagram lama. Sumber yang bisa disunting berada di `diagram/KOPMA_POS.drawio` atau `diagram/drawio/` per tab. Setelah menyunting, perbarui juga gambar, pratinjau, dan dokumen yang memakai diagram itu.

- **Master dan kasir**: diagram 03 mencakup pendaftaran anggota dan pemilihan foto. Diagram 05 mencakup pencarian berdasarkan nama atau kode. `PelangganDao.daftar()` menghasilkan nomor saat simpan dengan perlindungan indeks unik. `FotoProduk.siapkan()` menghasilkan PNG kecil untuk kolom `produk.foto` (MEDIUMBLOB). Kolom ini memakai data biner kosong untuk gambar bawaan.
- **Transaksi**: diagram 12 mengelompokkan `PelangganDao`, `ProdukDao`, dan `PenjualanDao` sebagai DAO master dan penjualan. `PenjualanService` mengatur satu koneksi dan satu transaksi. Nilai yang dihitung di model disalin ke database ketika pembayaran berhasil.

- **D1** memakai diagram 09 dan 10 untuk kelas serta 11 untuk ERD. Kelas abstrak ditulis miring. Nomor anggota hanya wajib bagi anggota koperasi. Pelanggan umum memakai nilai NULL.
- **L1** memakai diagram 16. Struk dicetak ulang dari data saat penjualan dengan nomor yang sama.
- **L2** memakai diagram 08 dan 13 untuk rekap periode serta 17 untuk pemeriksaan kas. Ringkas detail per nomor sebelum menjumlahkan neto. Selisih kas dihitung dari kas fisik dikurangi modal awal dan penjualan neto.

## Daftar diagram

| No. | Jenis | Pratinjau SVG | Berkas |
| --- | --- | --- | --- |
| 01 | Use case diagram | [Kasir koperasi mahasiswa](diagram/svg/01_Use_Case.svg) | [draw.io](diagram/drawio/01_Use_Case.drawio) · [PNG](diagram/png/01_Use_Case.png) |
| 02 | Activity diagram | [Masuk ke aplikasi](diagram/svg/02_Aktivitas_Login.svg) | [draw.io](diagram/drawio/02_Aktivitas_Login.drawio) · [PNG](diagram/png/02_Aktivitas_Login.png) |
| 03 | Activity diagram | [Tambah dan ubah pelanggan atau produk](diagram/svg/03_Aktivitas_Master.svg) | [draw.io](diagram/drawio/03_Aktivitas_Master.drawio) · [PNG](diagram/png/03_Aktivitas_Master.png) |
| 04 | Activity diagram | [Hapus pelanggan atau produk](diagram/svg/04_Aktivitas_Hapus.svg) | [draw.io](diagram/drawio/04_Aktivitas_Hapus.drawio) · [PNG](diagram/png/04_Aktivitas_Hapus.png) |
| 05 | Activity diagram | [Penjualan di kasir](diagram/svg/05_Aktivitas_Penjualan.svg) | [draw.io](diagram/drawio/05_Aktivitas_Penjualan.drawio) · [PNG](diagram/png/05_Aktivitas_Penjualan.png) |
| 06 | Activity diagram | [Penyimpanan satu transaksi](diagram/svg/06_Aktivitas_Transaksi.svg) | [draw.io](diagram/drawio/06_Aktivitas_Transaksi.drawio) · [PNG](diagram/png/06_Aktivitas_Transaksi.png) |
| 07 | Activity diagram | [Ringkasan penjualan dan stok](diagram/svg/07_Aktivitas_Beranda.svg) | [draw.io](diagram/drawio/07_Aktivitas_Beranda.drawio) · [PNG](diagram/png/07_Aktivitas_Beranda.png) |
| 08 | Activity diagram | [Pratinjau, cetak, dan ekspor laporan](diagram/svg/08_Aktivitas_Laporan.svg) | [draw.io](diagram/drawio/08_Aktivitas_Laporan.drawio) · [PNG](diagram/png/08_Aktivitas_Laporan.png) |
| 09 | Class diagram | [Model penjualan](diagram/svg/09_Kelas_Domain.svg) | [draw.io](diagram/drawio/09_Kelas_Domain.drawio) · [PNG](diagram/png/09_Kelas_Domain.png) |
| 10 | Class diagram | [Antarmuka DAO dan layanan transaksi](diagram/svg/10_Kelas_Akses_Data.svg) | [draw.io](diagram/drawio/10_Kelas_Akses_Data.drawio) · [PNG](diagram/png/10_Kelas_Akses_Data.png) |
| 11 | Entity relationship diagram | [Basis data KOPMA POS](diagram/svg/11_ERD.svg) | [draw.io](diagram/drawio/11_ERD.drawio) · [PNG](diagram/png/11_ERD.png) |
| 12 | Sequence diagram | [Pembayaran berhasil](diagram/svg/12_Urutan_Pembayaran.svg) | [draw.io](diagram/drawio/12_Urutan_Pembayaran.drawio) · [PNG](diagram/png/12_Urutan_Pembayaran.png) |
| 13 | Sequence diagram | [Dari rekap pelanggan ke daftar struk](diagram/svg/13_Urutan_Rekap.svg) | [draw.io](diagram/drawio/13_Urutan_Rekap.drawio) · [PNG](diagram/png/13_Urutan_Rekap.png) |
| 14 | State machine diagram | [Siklus keranjang belanja](diagram/svg/14_Status_Keranjang.svg) | [draw.io](diagram/drawio/14_Status_Keranjang.drawio) · [PNG](diagram/png/14_Status_Keranjang.png) |
| 15 | Package diagram | [Susunan paket Java](diagram/svg/15_Paket_Java.svg) | [draw.io](diagram/drawio/15_Paket_Java.drawio) · [PNG](diagram/png/15_Paket_Java.png) |
| 16 | Activity diagram | [L1 · Cetak ulang struk](diagram/svg/16_Aktivitas_Struk.svg) | [draw.io](diagram/drawio/16_Aktivitas_Struk.drawio) · [PNG](diagram/png/16_Aktivitas_Struk.png) |
| 17 | Activity diagram | [L2 · Pemeriksaan selisih kas](diagram/svg/17_Aktivitas_Selisih_Kas.svg) | [draw.io](diagram/drawio/17_Aktivitas_Selisih_Kas.drawio) · [PNG](diagram/png/17_Aktivitas_Selisih_Kas.png) |
