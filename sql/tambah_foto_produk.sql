-- Khusus database lama, jalankan sekali setelah memilih database KOPMA.
-- Data kosong menggunakan gambar bawaan atau ikon produk.
ALTER TABLE produk ADD COLUMN foto MEDIUMBLOB NOT NULL DEFAULT (X'');
