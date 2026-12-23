<h1 align="center">
  <img src="docs/kopma-pos.png" width="100%" alt="KOPMA POS — Kasir koperasi mahasiswa Universitas Muria Kudus">
</h1>

<p align="center">
  <a href="#demo-cepat"><b>Demo</b></a> &nbsp; · &nbsp;
  <a href="#menjalankan-di-windows"><b>Instalasi</b></a> &nbsp; · &nbsp;
  <a href="#mencoba-fitur-kasir"><b>Fitur</b></a> &nbsp; · &nbsp;
  <a href="docs/LAPORAN.md"><b>10 laporan</b></a> &nbsp; · &nbsp;
  <a href="docs/PENGUJIAN.md#white-box"><b>White Box</b></a> &nbsp; · &nbsp;
  <a href="docs/PENGUJIAN.md#black-box"><b>Black Box</b></a> &nbsp; · &nbsp;
  <a href="#peta-kode"><b>Arsitektur</b></a>
</p>

**KOPMA POS** membantu kasir melayani pembelian barang satuan dan timbang dalam satu struk. Kasir bisa mencari produk, menghitung diskon anggota, menerima uang tunai, lalu mencocokkan hasil penjualan dengan uang di laci.

## Demo cepat

[![Demonstrasi antarmuka KOPMA POS selama 21 detik. Klik untuk membuka video MP4.](Hasil/Demo-KOPMA.webp)](Hasil/Demo-KOPMA.mp4)

<p align="center">
  <a href="Hasil/Demo-KOPMA.mp4"><b>▶ Buka video demo</b></a> &nbsp; 21 detik · MP4 · 1280 × 800
</p>

## Dari keranjang ke struk

<table>
  <tr>
    <td width="51%" valign="top">
      <h3>Belanja Ayu · PJ-001</h3>
      <p>Ayu membeli dua buku tulis dan 0,75 kg gula pasir. Sebagai anggota, ia mendapat diskon <b>5%</b> dari total belanja.</p>
      <ol>
        <li>Pilih <b>C01 · Ayu</b> di Penjualan.</li>
        <li>Cari <code>P01</code>, tambahkan <code>2</code> buku. Cari <code>gula</code>, tambahkan <code>0,75</code> kg.</li>
        <li>Masukkan uang tunai <code>25000</code>. Tagihan <b>Rp20.900</b>, kembalian <b>Rp4.100</b>.</li>
      </ol>
      <a href="Hasil/PDF/L1%20Struk%20penjualan.pdf"><b>Buka struk A5 ↗</b></a>
    </td>
    <td width="49%" align="center">
      <a href="Hasil/PDF/L1%20Struk%20penjualan.pdf"><img src="docs/struk-pj-001.png" width="100%" alt="Struk PJ-001: bruto Rp22.000, diskon Rp1.100 dan neto Rp20.900"></a>
    </td>
  </tr>
</table>

> [!TIP]
> `PJ-001` sudah ada di data contoh. Buka **Laporan → L1** untuk melihatnya tanpa membuat transaksi baru. Jika hanya mencoba keranjang, pilih **Batalkan struk** sebelum membayar.

## Menjalankan di Windows

Siapkan **JDK 17 atau 21**, **Maven 3.9** dan **MySQL 8 atau MariaDB**. Jika memakai XAMPP, nyalakan layanan MySQL. Panduan bergambar untuk VS Code dan phpMyAdmin tersedia di [SETUP.md](docs/SETUP.md).

**1. Ambil proyek** dari PowerShell.

```powershell
git clone https://github.com/Nooble-IdX/202553005-kopma-pos.git
cd 202553005-kopma-pos
mysql -u root -p
```

**2. Impor data contoh** di terminal MySQL pada database kosong.

```sql
SOURCE sql/kopma_pos.sql;
exit
```

Sudah punya database KOPMA POS? [Cadangkan dan periksa kolom `foto` serta `aktif`](docs/SETUP.md#2-siapkan-database) sebelum menjalankan migrasi. Jangan impor ulang data contoh.

**3. Hubungkan aplikasi.** Salin konfigurasi jika belum ada, lalu isi `user` dan `password` dengan akun **database lokal**. Simpan berkas sebelum menjalankan Maven.

```powershell
if (!(Test-Path db.properties)) { Copy-Item db.properties.example db.properties }
notepad.exe db.properties
```

```powershell
mvn clean package
mvn exec:java
```

**4. Masuk dengan akun simulasi kasir.**

| Kasir | Nama pengguna | Sandi simulasi |
|:---|:---|:---|
| Rani | `rani` | `kopma-rani` |
| Dimas | `dimas` | `kopma-dimas` |

Di **Beranda**, pilih **22 Desember 2026** lalu klik **Muat**. Data awal menampilkan **4 struk** dengan neto **Rp78.150**. Klik batang pukul **12.00** untuk melihat dua struk senilai Rp31.350.

<details>
<summary><b>Alternatif: VS Code, peluncur Windows, atau contoh OOP tanpa database</b></summary>

- **VS Code:** buka folder yang berisi `pom.xml`, pasang *Extension Pack for Java*, lalu tekan **F5 → KOPMA POS**.
- **Windows:** siapkan dependensi sekali dengan `mvn dependency:copy-dependencies "-DincludeScope=runtime" "-DoutputDirectory=lib"`, lalu jalankan `.\jalankan.bat`.
- **Tanpa database:** jalankan `mvn exec:java "-Dexec.args=--contoh"` atau `.\jalankan.bat --contoh` untuk melihat perhitungan polimorfis di konsol.
- **Tanpa internet:** setelah Maven mengunduh semua dependensi dan plugin, gunakan `mvn -o package`.

</details>

## Mencoba fitur kasir

| Menu | Pintasan | Yang bisa dicoba |
|:---|:---:|:---|
| [Beranda](Hasil/Tangkapan%20layar/02-beranda.png) | `Alt+1` | Pilih jam pada grafik, lihat struk terkait, lalu tekan `Enter` untuk membuka rincian. |
| [Penjualan](Hasil/Tangkapan%20layar/05-penjualan.png) | `Alt+2` | Ketik `pasir` atau `P05` untuk menyaring rak dan daftar produk. Gunakan **Uang pas** atau nominal cepat. |
| [Pelanggan](docs/status-pelanggan.png) | `Alt+3` | Daftarkan anggota, nonaktifkan pelanggan, lalu aktifkan kembali dengan nomor yang sama. |
| [Produk](Hasil/Tangkapan%20layar/04-produk.png) | `Alt+4` | Ubah stok, atur batas minimum, dan simpan foto produk langsung di database. |
| [Laporan](docs/LAPORAN.md) | `Alt+5` | Pilih periode, buka struk dari rekap, lalu cetak atau ekspor PDF. |

<details>
<summary><b>Apa yang terjadi jika dua kasir menjual stok terakhir?</b></summary>

Saat pembayaran, [PenjualanService](src/main/java/id/kopma/service/PenjualanService.java) mengunci baris pelanggan dan produk, lalu memeriksa kembali status pelanggan, diskon, harga, satuan, dan stok. Jika stok hanya cukup untuk satu pembeli, hanya satu transaksi yang berhasil.

Header, detail, dan pengurangan stok memakai satu transaksi JDBC. Jika detail kedua gagal disimpan, `rollback()` membatalkan seluruh perubahan. Jika pencetak gagal setelah `commit()`, buka kembali struk lewat L1 tanpa mengulangi pembayaran.

</details>

<details>
<summary><b>Bagaimana nomor anggota, foto, dan animasi dikelola?</b></summary>

- **Anggota:** klik **Daftarkan anggota** dan konfirmasi. Aplikasi membuat nomor unik saat menyimpan. Pelanggan nonaktif tetap bisa dicari, tetapi tidak bisa dipakai untuk pembayaran baru. Diskon dan harga pada struk lama tetap tersimpan.
- **Foto:** pilih JPG atau PNG hingga 5 MB, maksimum 32 megapiksel dan 12.000 piksel per sisi. Aplikasi menyimpan salinan PNG 192 × 192 piksel. **Hapus foto** mengembalikan gambar bawaan setelah disimpan.
- **Animasi:** kotak **Animasi** di Beranda mengatur transisi menu, grafik, dan kilau total. Untuk memulai tanpa gerakan, gunakan opsi JVM `-Dkopma.tanpaAnimasi=true`.

</details>

### Membaca laporan

Gunakan periode **20–22 Desember 2026** pada data awal. Semua waktu mengikuti WIB.

| Pertanyaan | Contoh PDF | Hasil |
|:---|:---|---:|
| Berapa penjualan bersih koperasi? | [L2-01 · Rekap pelanggan](Hasil/PDF/L2-01%20Penjualan%20per%20pelanggan.pdf) | **Rp225.450** |
| Berapa diskon yang diterima anggota? | [L2-03 · Manfaat anggota](Hasil/PDF/L2-03%20Manfaat%20diskon%20anggota.pdf) | **Rp6.550** |
| Kapan kasir paling sibuk? | [L2-06 · Jam terpadat](Hasil/PDF/L2-06%20Jam%20transaksi%20terpadat.pdf) | **12.00–12.59** |
| Apakah hitungan struk konsisten? | [L2-07 · Audit struk](Hasil/PDF/L2-07%20Pemeriksaan%20konsistensi%20struk.pdf) | **12 dari 12** |

[Lihat 10 contoh PDF dan cara memeriksa selisih kas →](docs/LAPORAN.md)

## Pengujian

**30 tes otomatis lulus** pada 24 Desember 2026. Lihat [alur White Box](docs/PENGUJIAN.md#white-box), [nilai batas Black Box](docs/PENGUJIAN.md#black-box), atau [25 skenario laporan UAS bagian 7.1](docs/PENGUJIAN.md#skenario-uas).

| Pengujian otomatis | Cakupan | Hasil terakhir |
|:---|:---|---:|
| [White Box](src/test/java/id/kopma/WhiteBoxTest.java) | Percabangan, penggabungan produk, dan kondisi keranjang setelah gagal | 4/4 lulus |
| [Black Box](src/test/java/id/kopma/BlackBoxTest.java) | Batas berat, stok, tunai, dan koreksi pembayaran | 9/9 lulus |
| [Model](src/test/java/id/kopma/ModelTest.java) | Aturan produk, jumlah, dan perhitungan transaksi | 4/4 lulus |
| [Integrasi JDBC](src/test/java/id/kopma/IntegrasiTest.java) | CRUD, status pelanggan, transaksi bersamaan, rollback, dan rekap | 12/12 lulus |
| [PDF](src/test/java/id/kopma/LaporanTest.java) | Kop, kolom, dan total pada laporan beberapa halaman | 1/1 lulus |

Jalankan `mvn test` untuk 18 tes tanpa server. Untuk menyertakan 12 tes integrasi JDBC, ikuti [panduan database uji terpisah](docs/PENGUJIAN.md#menjalankan-tes-otomatis).

## Peta kode

**Java 17+** · Swing · FlatLaf · MigLayout · JDBC · MySQL Connector/J · Apache PDFBox

| Bagian | Peran |
|:---|:---|
| [Main](src/main/java/id/kopma/Main.java) → [view](src/main/java/id/kopma/view) | Membuka jendela, membaca input, dan menampilkan hasil. |
| [model](src/main/java/id/kopma/model) | `Pelanggan` menentukan diskon. `ProdukSatuan` dan `ProdukTimbang` menghitung subtotal sesuai jenis barang. |
| [service](src/main/java/id/kopma/service) | Mengatur pembayaran, memproses foto, dan membuat PDF. |
| [dao](src/main/java/id/kopma/dao) | Menjalankan SQL untuk lima tabel InnoDB lewat `PreparedStatement`. |
| [util](src/main/java/id/kopma/util) | Menyediakan koneksi, format rupiah, validasi, dan tema aplikasi. |

[Alur kasir](docs/README.md) · [Diagram kelas](docs/Class-Diagram.png) · [Akses data](docs/10_Kelas_Akses_Data.png) · [ERD](docs/ERD.png) · [17 diagram PDF](docs/Diagram_KOPMA_POS.pdf) · [draw.io](docs/KOPMA_POS.drawio)

<details>
<summary><b>Referensi proyek dan aset</b></summary>

[Bukti transaksi](docs/Bukti-transaksi.txt) · [Skema SQL](sql/kopma_pos.sql) · [Versi dependensi](pom.xml)

Ilustrasi kios dan logo tas dibuat untuk KOPMA POS. Latar, ilustrasi keranjang dan tujuh foto produk diolah dari rancangan `03_UI`. Lisensi [Instrument Sans](src/main/resources/InstrumentSans-LICENSE.txt) dan [Lucide](src/main/resources/Lucide-LICENSE.txt) tersedia di repositori.

</details>

---

<p align="center">
  <b>Muhammad Enggar Prabowo · 202553005</b><br>
  Sistem Informasi · Universitas Muria Kudus<br>
  Praktek Pemrograman Berorientasi Obyek · SOB213 · Varian 5
</p>
