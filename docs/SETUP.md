# Menjalankan KOPMA POS dari GitHub

[Aktor dan alur](README.md) · [Verifikasi laporan](LAPORAN.md)

Siapkan Git, JDK 17 atau 21, Maven 3.9, VS Code dengan **Extension Pack for Java**, serta MySQL 8.0.13+ atau MariaDB. Aplikasi telah diuji dengan MariaDB 10.4.32 di XAMPP. Apache tidak diperlukan jika menggunakan terminal MySQL.

## 1. Ambil proyek

Jalankan di PowerShell. Jika memakai **Code → Download ZIP**, ekstrak dahulu dan buka direktori yang berisi `pom.xml`.

```powershell
git clone https://github.com/Nooble-IdX/202553005-kopma-pos.git
cd 202553005-kopma-pos
java -version
javac -version
mvn -version
code .
```

Pastikan Java yang ditampilkan Maven juga versi 17 atau 21. Gunakan **Terminal → New Terminal** di VS Code untuk langkah berikutnya.

## 2. Siapkan database

Nyalakan **MySQL** di XAMPP. Dari direktori proyek, buka klien database:

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -u root -p
```

Masukkan sandi administrator lokal saat diminta. Jika klien sudah tersedia di PATH, gunakan `mysql -u root -p`.

**Instalasi baru:** hanya untuk database kosong, jalankan di prompt MySQL:

```sql
SOURCE sql/kopma_pos.sql;
USE kopma_pos;
SHOW TABLES;
SELECT COUNT(*) AS struk, SUM(neto) AS neto FROM penjualan WHERE status='LUNAS';
```

Hasil awal: lima tabel, 12 struk dan neto `225450`. Alternatif: impor `sql/kopma_pos.sql` melalui tab **Import** di phpMyAdmin.

**Database lama:** buat cadangan dan jalankan `USE kopma_pos;` tanpa mengimpor ulang data contoh. Periksa kedua kolom berikut. Jalankan skrip hanya untuk kolom yang belum ada, masing-masing sekali.

| Pemeriksaan | Perintah bila hasil kosong |
|---|---|
| `SHOW COLUMNS FROM produk LIKE 'foto';` | `SOURCE sql/tambah_foto_produk.sql;` |
| `SHOW COLUMNS FROM pelanggan LIKE 'aktif';` | `SOURCE sql/tambah_status_pelanggan.sql;` |

Semua pelanggan yang ada berstatus aktif setelah migrasi. Keluar dengan `exit`.

## 3. Hubungkan aplikasi

```powershell
Copy-Item db.properties.example db.properties
code db.properties
```

Jika `db.properties` sudah ada, gunakan berkas itu. Isi `user` dan `password` dengan akun **database lokal**. Sesuaikan port jika MySQL tidak memakai 3306.

```properties
url=jdbc:mysql://localhost:3306/kopma_pos?connectTimeout=4000&socketTimeout=15000
user=kopma
password=
```

`kopma` hanya contoh nama pengguna. Akun aplikasi memerlukan SELECT pada `petugas`, SELECT/INSERT/UPDATE/DELETE pada `pelanggan` dan `produk`, serta SELECT/INSERT pada `penjualan` dan `detail_penjualan`. Berkas `db.properties` tidak masuk Git.

## 4. Jalankan dan periksa

```powershell
mvn clean package
mvn exec:java
```

Maven memerlukan internet saat pertama mengunduh dependensi. Alternatif: tekan **F5 → KOPMA POS** di VS Code. Untuk peluncur Windows, jalankan `mvn dependency:copy-dependencies "-DincludeScope=runtime" "-DoutputDirectory=lib"` sekali, lalu `.\jalankan.bat`.

![Halaman masuk KOPMA POS](../Hasil/Tangkapan%20layar/01-masuk.png)

Gunakan akun **simulasi kasir** `rani` / `kopma-rani` atau `dimas` / `kopma-dimas`. Pilih tanggal **22-12-2026**, klik **Muat**, lalu cocokkan empat struk dengan neto Rp78.150.

![Beranda dengan data contoh tanggal 22 Desember](../Hasil/Tangkapan%20layar/02-beranda.png)

| Gejala | Yang perlu diperiksa |
|---|---|
| `mvn` tidak dikenali | Tambahkan direktori `bin` Maven ke PATH, lalu buka terminal baru. |
| Koneksi ditolak | Periksa layanan MySQL, port JDBC dan izin akun database. |
| Kolom `foto` tidak ditemukan | Ikuti langkah pembaruan database lama di atas. |
| Beranda kosong | Pilih tanggal data simulasi, bukan tanggal hari ini. |

`mvn test` menjalankan uji model dan PDF. Untuk 12 uji integrasi, buat salinan data **terpisah** bernama `kopma_pos_uji` dengan mengganti nama database pada `CREATE DATABASE` dan `USE` di salinan SQL. Arahkan `db-test.properties` ke salinan itu menggunakan akun uji dengan izin CRUD dan TRIGGER. Jalankan `mvn clean package "-Dkopma.db=db-test.properties"`. Hasil pengujian ada di `target/surefire-reports/` dan PDF di `target/laporan/`.
