# KOPMA POS

Program kasir koperasi mahasiswa untuk praktikum Pemrograman Berorientasi Objek.
Versi awal ini menghitung transaksi di konsol menggunakan Java 17.

## Contoh transaksi PJ-001

Ayu membeli dua buku tulis seharga Rp5.000 per buah dan 0,75 kg gula seharga
Rp16.000 per kg. Total belanjanya Rp22.000. Sebagai anggota koperasi, Ayu
mendapat diskon 5% sehingga cukup membayar Rp20.900. Jika uang tunainya
Rp25.000, kembaliannya Rp4.100.

Untuk membandingkan hasilnya, program menghitung kembali isi keranjang yang
sama untuk pelanggan umum. Totalnya tetap Rp22.000.

## Menjalankan program

Buka `src/main/java/id/kopma/Main.java` di VS Code lalu pilih **Run**,
atau jalankan perintah berikut dari direktori proyek dengan Maven:

```sh
mvn compile exec:java
```

Jalankan `mvn test` untuk memeriksa perhitungan keranjang, pembulatan,
validasi jumlah barang, dan pembayaran yang kurang.
