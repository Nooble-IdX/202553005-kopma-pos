# Laporan penjualan KOPMA POS

[Setup](SETUP.md) · [Aktor dan alur](README.md)

Gunakan data contoh sebelum menambah transaksi. Buka **Laporan**, pilih jenis laporan, isi parameter lalu klik **Tampilkan**. Untuk rekap, gunakan **20–22 Desember 2026**. Kedua tanggal termasuk dalam hasil. Semua waktu menggunakan WIB dan nominal menggunakan rupiah.

![Rekap per pelanggan dan daftar struk terkait](../Hasil/Tangkapan%20layar/06-rekap.png)

## Membaca hasil

Pilih baris **C01 Ayu**. Tiga nomor muncul pada panel **Struk terkait**: `PJ-001`, `PJ-007` dan `PJ-011`. Neto ketiganya Rp46.550. Pilih `PJ-001` lalu klik **Buka struk**. Dua buku dan 0,75 kg gula menghasilkan bruto Rp22.000. Diskon anggota 5% sebesar Rp1.100 mengurangi tagihan menjadi Rp20.900.

![Urutan dari rekap pelanggan sampai rincian struk](diagram/png/13_Urutan_Rekap.png)

## Sepuluh contoh PDF

Klik nama laporan untuk membuka contoh hasil. Struk memakai kertas A5, sedangkan sembilan rekap memakai A4.

| Kode | Laporan | Hasil yang dapat diperiksa |
|---|---|---|
| L1 | [Struk penjualan](../Hasil/PDF/L1%20Struk%20penjualan.pdf) | Masukkan `PJ-001`. Tunai Rp25.000 dan kembalian Rp4.100. |
| L2-01 | [Penjualan per pelanggan](../Hasil/PDF/L2-01%20Penjualan%20per%20pelanggan.pdf) | 6 pelanggan, 12 struk, bruto Rp232.000, diskon Rp6.550, neto Rp225.450. |
| L2-02 | [Selisih kas per petugas](../Hasil/PDF/L2-02%20Selisih%20kas%20per%20petugas.pdf) | K1 pada 22 Desember: kekurangan Rp1.000 dengan parameter di bawah. |
| L2-03 | [Manfaat diskon anggota](../Hasil/PDF/L2-03%20Manfaat%20diskon%20anggota.pdf) | 7 struk anggota menerima diskon Rp6.550. Lima struk umum tidak mendapat diskon. |
| L2-04 | [Penjualan per produk](../Hasil/PDF/L2-04%20Penjualan%20per%20produk.pdf) | 33 pcs dan 4,25 kg. Satuan berbeda dijumlahkan terpisah. |
| L2-05 | [Prioritas pemeriksaan stok](../Hasil/PDF/L2-05%20Prioritas%20pemeriksaan%20stok.pdf) | P01, P03 dan P05 perlu diperiksa. Stok dibaca saat laporan dibuat, bukan pada akhir periode. |
| L2-06 | [Jam transaksi terpadat](../Hasil/PDF/L2-06%20Jam%20transaksi%20terpadat.pdf) | Pukul 12.00–12.59 memuat 6 dari 12 struk. |
| L2-07 | [Pemeriksaan konsistensi struk](../Hasil/PDF/L2-07%20Pemeriksaan%20konsistensi%20struk.pdf) | Tidak ada ketidaksesuaian perhitungan pada 12 struk contoh. |
| L2-08 | [Pasangan produk dalam keranjang](../Hasil/PDF/L2-08%20Pasangan%20produk%20dalam%20keranjang.pdf) | Air mineral dan roti isi muncul bersama pada 5 dari 12 struk (41,67%). |
| L2-09 | [Perubahan penjualan harian](../Hasil/PDF/L2-09%20Perubahan%20penjualan%20harian.pdf) | Neto harian Rp68.900, Rp78.400 dan Rp78.150. Hari terakhir turun Rp250. |

## Mengapa kas kurang tetapi audit struk bersih?

Pilih **L2-02**, tanggal **22-12-2026**, petugas **K1 Rani**. Isi modal `100000` dan kas fisik `158150`. Neto tiga struk Rani adalah Rp59.150. Kas seharusnya Rp159.150, sehingga kas fisik kurang Rp1.000. Bila modal dan kas fisik dikosongkan, selisih belum dihitung.

![Pemeriksaan kas Rani dengan penanda selisih negatif](../Hasil/Tangkapan%20layar/07-kas.png)

L2-02 membandingkan uang di laci dengan nilai yang tercatat. L2-07 memeriksa hitungan pada struk. Selisih uang fisik tidak selalu berarti ada kesalahan pada struk.

## Pratinjau, cetak, dan simpan

Klik **Pratinjau** untuk memeriksa kop, periode, tabel, ringkasan, petugas dan halaman. Gunakan **Cetak** untuk memilih printer atau **Ekspor PDF** untuk menyimpan berkas. Ketiga tindakan memakai hasil yang sama. Setelah mengganti filter, klik **Tampilkan** kembali.

![Pratinjau rekap dengan tombol cetak dan ekspor PDF](../Hasil/Tangkapan%20layar/preview-Penjualan%20per%20pelanggan.png)
