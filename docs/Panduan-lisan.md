# Menelusuri satu penjualan

## 1. Mengapa dua harga dihitung dengan cara berbeda?

`Main.contoh()` membuat dua referensi `Produk`. Di `Penjualan.getBruto()`, loop mengunjungi setiap `DetailPenjualan`. `hitungSubtotal()` memanggil implementasi sesuai objek: buku harus bulat, gula boleh tiga desimal. Setelah penggabungan per kode, pembulatan `HALF_UP` dilakukan per baris. `Pelanggan.hitungDiskon()` bekerja sekali atas bruto.

**Latihan:** di salinan kerja ubah `PERSEN` dalam `AnggotaKoperasi.java` menjadi 7. Jalankan `--contoh`, periksa Rp20.460 dan kembalikan ke 5. **Pertanyaan:** mengapa tidak perlu mengganti loop di `Penjualan`? Karena Java memilih override berdasarkan objek sebenarnya saat pemanggilan.

## 2. Dari login ke data pelanggan

`Jendela.login()` → `PetugasDao.login()` → `Koneksi.buka()` → verifikasi PBKDF2. Yang masuk ke jendela utama adalah `Petugas` tanpa hash. `FormMaster.simpan()` membaca model dari `FormPelanggan.baca()`, kemudian memanggil `Dao.simpan` atau `ubah`. `PreparedStatement` memisahkan nilai masukan dari SQL. Tidak ada SQL di form.

**Latihan:** masukkan CTEST sebagai umum, pilih barisnya, klik **Daftarkan anggota**, periksa nomor otomatis, cari dan hapus. `PelangganDao.daftar()` mengambil nomor M berikutnya. Jika dua kasir mendapat nomor sama, indeks UNIQUE menolak duplikat dan DAO mencoba kembali. Pembaruan hanya berlaku untuk pelanggan yang masih umum. **Pertanyaan:** mengapa pelanggan umum memakai NULL? Nomor anggota tidak berlaku, sedangkan string kosong akan berbenturan pada indeks unik.

## 3. Mengapa edit stok perlu data lama?

`FotoProduk.siapkan()` memeriksa format dan ukuran, lalu membuat gambar kecil tanpa mengubah proporsi. `Produk` menyimpan salinan privat `byte[]` dan `ProdukDao` mengikatnya ke `produk.foto`. Master tetap dua, tabel tetap lima. Foto dapat diganti tanpa mengubah nilai struk lama.

`FormProduk.ubah()` meneruskan stok sebelum edit ke `ProdukDao.ubah`. Predikat stok mencegah kasir menimpa stok yang sudah berkurang di loket lain. `NOT EXISTS` melindungi satuan setelah penjualan. `FormMaster.muat()` menggunakan `cari(teks)` atau `cari(teks, jenis)` menurut filter.

**Latihan:** cari P05 menggunakan filter kg lalu pcs. **Pertanyaan:** apa perbedaan overload dan override? Overload memilih tanda tangan saat kompilasi; override memilih implementasi saat program berjalan.

## 4. Apa yang terjadi jika detail kedua gagal?

`FormPenjualan.muat()` mengambil katalog sekali. `saring()` mencocokkan nama atau kode tanpa membedakan huruf besar dan kecil. Rak dan daftar pilihan memakai hasil yang sama. `RakProduk` meneruskan objek ke `pilihProduk()` melalui `Consumer<Produk>`. Stok dan penggabungan barang tetap berdasarkan ID. **Uang pas** mengambil `keranjang.hitungTotal()` sesudah diskon, tanpa menyimpan transaksi.

`FormPenjualan.bayar()` membentuk permintaan dengan nomor baru. `PenjualanService.simpan()` memeriksa pembayaran, mengurutkan ID produk lalu mengunci baris pelanggan dan produk pada satu koneksi. `PenjualanDao.simpan()` menulis salinan harga/nama, detail dan perubahan stok. Semua berhasil → commit, satu gagal → rollback. Nomor yang sama diperiksa ulang jika hasil commit belum diketahui. Cetak terjadi setelah konfirmasi penyimpanan.

**Latihan:** baca `IntegrasiTest.rollbackDetailKedua()` dan bandingkan dengan `duaKasir()`. **Pertanyaan:** mengapa DAO tidak membuka koneksi sendiri? Rollback hanya membatalkan pekerjaan pada transaksi koneksi yang bersangkutan.

## 5. Menelusuri laporan

`FormLaporan.tampilkan()` → `LaporanDao.rekap()` → `pelanggan()` → objek `Laporan` → `Pdf.buat()`. L2-01 menjumlahkan detail per nomor dahulu, kemudian mengelompokkan header per pelanggan. `SUM(DISTINCT neto)` salah karena dua pembelian dengan nilai sama tetap dua struk. `PanelGrafikPenjualan` memakai data jam/hari dan menyaring tabel, bukan menghitung ulang total periode.

**Latihan:** bandingkan Rp78.150 untuk semua kasir dengan Rp59.150 untuk K1. Selisih Rp19.000 adalah transaksi K2, bukan kekurangan kas. **Pertanyaan:** mengapa L2-07 bersih padahal L2-02 kurang Rp1.000? Audit menguji konsistensi angka struk, sedangkan kas fisik diperoleh dari hitungan uang di laci.

## Bagaimana animasi bekerja?

`Jendela.buka()` menampilkan halaman dengan `CardLayout`, memuat datanya, lalu memanggil `Efek.Layar.tampil()`. `javax.swing.Timer` meminta penggambaran ulang selama transisi. `PanelGrafikPenjualan` mengubah tinggi gambar batang, sementara nilai neto tetap berasal dari hasil kueri. Di kasir, `Efek.kilau()` hanya mengubah tampilan bidang total.

**Latihan:** matikan **Animasi**, pilih 3 hari lalu 1 hari. Arahkan kursor ke 12.00, lalu klik. **Pertanyaan:** mengapa sorotan tidak menyaring tabel? `mouseMoved` mengubah indeks sorotan lalu memanggil `repaint()`. Klik atau Enter memanggil `pilih()` dan meneruskan kelompok ke `Beranda.saring()`.

## Sesi kelas

Pulihkan seed pada basis data terpisah, jalankan, dan uraikan satu transaksi dari tombol sampai SQL. Catat perubahan, penyebab masalah dan commit `uas-live` sesuai tugas yang benar-benar diundi.
