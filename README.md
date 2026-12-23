# KOPMA POS

[Mulai dari GitHub](docs/SETUP.md) · [Aktor dan alur kasir](docs/README.md) · [10 laporan dan contoh PDF](docs/LAPORAN.md) · [Diagram](docs/Diagram_KOPMA_POS.pdf)

![Beranda kasir dengan grafik penjualan, stok dan riwayat struk](Hasil/Tangkapan%20layar/02-beranda.png)

Untuk mencoba aplikasi, ikuti **[Setup di Windows dan VS Code](docs/SETUP.md)**. Setelah masuk, pilih tanggal **22 Desember 2026** untuk mencocokkan Beranda dengan gambar di atas.

Kasir koperasi mahasiswa, varian digit 5. Java SE 17+, Swing, FlatLaf, MigLayout, JDBC MySQL Connector/J 9.7.0, Apache PDFBox. Lima tabel InnoDB, dua master, satu transaksi. Waktu penjualan dan filter tanggal memakai WIB.

## Menjalankan di Windows

1. Buka folder repositori yang berisi `pom.xml` di VS Code dengan Extension Pack for Java. Cek `java -version` dan `javac -version`. Gunakan JDK 17 atau 21.
2. Nyalakan MySQL 8 atau MariaDB. Dari terminal di folder ini, buka `mysql -u root -p`, lalu jalankan:

   ```sql
   SOURCE sql/kopma_pos.sql;
   ```

   Alternatif: impor file yang sama di MySQL Workbench atau phpMyAdmin. Skrip membuat `kopma_pos` dan mengisi data simulasi. Jalankan sekali pada database kosong. Untuk pemulihan, gunakan database kosong terpisah dan ubah nama database pada `CREATE DATABASE` dan `USE` di salinan SQL. Jangan mengimpor ulang ke data aktif.

   **Pembaruan database lama:** cadangkan dulu dengan `mysqldump --single-transaction --hex-blob -u root -p kopma_pos > kopma_pos.sql`. Jalankan `USE kopma_pos;` lalu periksa kolom sesuai [panduan setup](docs/SETUP.md). Jika `pelanggan.aktif` belum ada, jalankan `SOURCE sql/tambah_status_pelanggan.sql;` sekali. Untuk `produk.foto` yang belum ada, jalankan `SOURCE sql/tambah_foto_produk.sql;`. Instalasi baru sudah memiliki kedua kolom.
3. Salin `db.properties.example` ke `db.properties` di samping `pom.xml`. Sesuaikan host, port, nama database, user dan sandi **database lokal**. Contoh `user=kopma` bukan akun yang otomatis dibuat. Gunakan akun MySQL yang memiliki izin SELECT, INSERT, UPDATE dan DELETE pada `kopma_pos`. Konfigurasi lokal diabaikan Git.
4. Jalankan dari terminal di direktori proyek dengan Maven, atau buka `Main.java` di VS Code dan tekan F5:

   ```text
   mvn clean package
   mvn exec:java
   ```

   Maven mengambil dependensi pada penggunaan pertama. Untuk menjalankan `jalankan.bat`, siapkan `lib/` sekali dengan `mvn dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=lib`. `mvn -o package` dapat dipakai setelah seluruh dependensi dan plugin tersedia.
5. Akun **simulasi aplikasi**: `rani` dengan `kopma-rani`, atau `dimas` dengan `kopma-dimas`. Ini berbeda dari akun MySQL. Seed hanya menyimpan salt dan hash PBKDF2. Untuk demonstrasi OOP tanpa database, gunakan `.\jalankan.bat --contoh` atau `mvn exec:java -Dexec.args=--contoh`.

## Demo cepat

![Penjualan](Hasil/Tangkapan%20layar/05-penjualan.png)

[Contoh laporan PDF](Hasil/PDF) · [Tangkapan layar](Hasil/Tangkapan%20layar) · [Diagram sistem](docs/Diagram_KOPMA_POS.pdf)

Untuk melihat efek antarmuka tanpa menyiapkan database, buka `Hasil/Demo-KOPMA.mp4` dari folder hasil. Di aplikasi, arahkan kursor ke batang grafik untuk membaca nominal dan jumlah struk. Klik untuk menyaring tabel, lalu klik lagi untuk membatalkan pilihan. Sorotan baris mengikuti kursor. Kilau singkat pada bidang **Total** menandai perubahan tagihan.

Kotak **Animasi** di Beranda mengatur transisi menu, pertumbuhan grafik saat data dimuat, dan kilau total selama aplikasi terbuka. Untuk memulai tanpa gerakan, gunakan opsi JVM `-Dkopma.tanpaAnimasi=true`. Sorotan, filter, dan perhitungan tetap berfungsi.

Di **Penjualan**, ketik sebagian nama atau kode, misalnya `gula`, `pasir` atau `P05`. Rak dan daftar **Produk** langsung mengikuti pencarian. Klik foto atau tekan Enter untuk beralih ke **Jumlah**. Ketik jumlahnya, lalu tekan Enter atau **Tambah**. Rak kembali menampilkan katalog, tujuh produk per halaman. Tombol panah muncul bila katalog lebih panjang.

Di **Pelanggan**, pilih pelanggan umum atau isi kode dan nama pelanggan baru, lalu klik **Daftarkan anggota** dan konfirmasikan. Nomor seperti `M006` dibuat otomatis saat penyimpanan. Anggota memperoleh diskon 5% pada struk baru. Struk lama memakai jenis pelanggan dan diskon saat transaksi.

Pilih satu baris lalu klik **Nonaktifkan pelanggan** untuk menghentikan transaksi baru tanpa menghapus data. Pelanggan tetap bisa dicari di menu **Pelanggan**. Pilih **Aktifkan kembali** untuk memulihkan akses ke penjualan dengan nomor anggota yang sama.

Di **Produk**, pilih **Tambah** atau klik baris produk, lalu **Pilih foto**. Gunakan JPG/PNG hingga 5 MB, maksimum 32 megapiksel dan 12.000 piksel per sisi. Periksa pratinjau, lalu **Simpan**. Foto disalin menjadi PNG 192 × 192 piksel di database. Berkas asli boleh dipindahkan. **Hapus foto** mengembalikan gambar bawaan atau ikon paket setelah disimpan.

Setelah barang dan pelanggan dipilih, **Uang pas** mengisi nilai neto. Tombol **20.000**, **50.000** dan **100.000** mengganti nilai tunai. Nominal lain bisa langsung diketik. Pastikan uang sesuai sebelum menekan **Bayar dan buka struk**.

Gunakan seed sebelum memasukkan penjualan baru. Jika tanggal komputer sudah berbeda, pilih **22-12-2026**, lalu **Muat**. Rentang laporan contoh **20-12-2026** s.d. **22-12-2026**.

* Beranda: empat struk Rp78.150. Pilih batang 12.00: dua struk Rp31.350. Ringkasan periode tetap. Klik nomor struk atau tekan Enter. Tekan Esc untuk menutup pratinjau. Batang juga dapat dipilih dengan tombol arah dan Enter. Opsi animasi tersedia di sisi grafik.
* Alt+1 sampai Alt+5 memilih beranda, penjualan, pelanggan, produk, laporan. Ketik sebagian nama/kode lalu Cari. Pilih baris untuk mengubah. Data yang sudah dirujuk struk tidak dapat dihapus.
* Penjualan: pilih C01, tambahkan P01 sebanyak 2 dan P05 sebanyak `0,75`. Rupiah diketik tanpa tanda baca. Tunai `25000` menghasilkan kembali Rp4.100. Pastikan total sebelum konfirmasi. Tekan Bayar hanya untuk transaksi sungguhan pada salinan latihan. Setelah berhasil, nomor baru muncul dan struk bisa diekspor. Jika cetak gagal, cari nomor itu di L1.
* Laporan: pilih jenis, atur filter dan tekan **Tampilkan**. Pilih sebuah baris untuk menelusuri nomor struk. L1 memakai `PJ-001`; L2-01 menghasilkan 6 pelanggan, 12 struk, bruto Rp232.000, diskon Rp6.550, neto Rp225.450. L2-02: 22 Des, K1, modal `100000`, fisik `158150`, hasil kurang Rp1.000. Periode akhir inklusif. L2-05 melaporkan stok saat dibaca, bukan saldo akhir tanggal lampau.
* L2-03 diskon, L2-04 produk, L2-06 jam ramai, L2-07 audit struk, L2-08 pasangan dan L2-09 perubahan harian menggunakan transaksi yang sama. PDFBox membuat dua tata letak: struk A5 dan rekap A4. Pratinjau dan cetak memakai dokumen PDF. Cetak fisik memerlukan printer yang dikonfigurasi pada komputer.

## Pengujian

`mvn test` menjalankan uji model dan tata letak PDF tanpa server. Uji integrasi berikut menulis data, membuat trigger kegagalan dan mengubah stok sementara. Gunakan **salinan simulasi sekali pakai**, bukan database kasir.

1. Di **salinan** `sql/kopma_pos.sql`, ganti `kopma_pos` menjadi `kopma_pos_uji` pada dua perintah pertama. Impor ke database kosong. Jangan tambahkan transaksi sendiri sebelum tes.
2. Salin contoh konfigurasi ke `db-test.properties`, arahkan ke `kopma_pos_uji`. Akun uji memerlukan hak TRIGGER selain hak CRUD. Pengujian dibatasi ke nama database tersebut.
3. Jalankan `mvn clean package "-Dkopma.db=db-test.properties"`. Periksa `target/surefire-reports/` dan 10 PDF di `target/laporan/`. Bila server melarang trigger, gunakan MariaDB lokal khusus pengujian. File tersebut akan dihapus oleh `mvn clean`, jadi salin dulu bila dibutuhkan.

Lingkungan verifikasi: Corretto 21.0.13.1, Maven 3.9.11, MariaDB 11.8.9, Connector/J 9.7.0. Sumber kompatibel Java 17 (`--release 17`). Hasil JDBC memakai MariaDB; uji koneksi kembali pada server yang dipakai saat ujian.

## Peta kode

Diagram utama ada di [KOPMA_POS.drawio](docs/KOPMA_POS.drawio) dengan 17 tab. Untuk D1, buka [09 Model penjualan](docs/Class-Diagram.png), [10 Akses data](docs/10_Kelas_Akses_Data.png) dan [11 ERD](docs/ERD.png). Versi HTML, Word, PDF dan berkas per tab tersedia di [indeks diagram](docs/Buka_Diagram.html) setelah repositori diunduh.

`src/main/java/id/kopma/Main.java` membuka `view/Jendela`. `model` menangani validasi dan perhitungan; `dao` berisi SQL; `service/PenjualanService` mengatur satu transaksi; `service/Pdf` menghasilkan dokumen. `util/Koneksi` membaca konfigurasi dan `util/Tema` menyatukan token tampilan. Baca [panduan lisan](docs/Panduan-lisan.md), [diagram](docs/KOPMA_POS.drawio) dan [bukti transaksi](docs/Bukti-transaksi.txt).

Ilustrasi kios dan logo tas dibuat untuk KOPMA POS. Latar, ilustrasi keranjang dan tujuh foto produk diolah dari `03_UI` rancangan. Produk tanpa foto memakai ikon paket. Font Instrument Sans (OFL) dan ikon Lucide tersedia lokal dengan teks lisensi di `src/main/resources`. Dependensi dicatat di `pom.xml`.
