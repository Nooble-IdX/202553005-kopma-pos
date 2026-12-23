-- Jalankan pada basis data kosong. Tidak menghapus riwayat yang sudah ada.
CREATE DATABASE IF NOT EXISTS kopma_pos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kopma_pos;
SET NAMES utf8mb4;

CREATE TABLE petugas (
  id VARCHAR(24) PRIMARY KEY, nama VARCHAR(100) NOT NULL,
  username VARCHAR(60) UNIQUE NOT NULL, password_hash VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
  id VARCHAR(24) PRIMARY KEY, nama VARCHAR(100) NOT NULL,
  jenis ENUM('Umum','Anggota') NOT NULL, no_anggota VARCHAR(24) UNIQUE,
  aktif BOOLEAN NOT NULL DEFAULT TRUE CHECK (aktif IN (0,1)),
  CHECK (CHAR_LENGTH(TRIM(nama)) > 0),
  CHECK ((jenis='Umum' AND no_anggota IS NULL) OR
         (jenis='Anggota' AND no_anggota IS NOT NULL AND CHAR_LENGTH(TRIM(no_anggota))>0))
) ENGINE=InnoDB;

CREATE TABLE produk (
  id VARCHAR(24) PRIMARY KEY, nama VARCHAR(100) NOT NULL, satuan ENUM('pcs','kg') NOT NULL,
  harga DECIMAL(16,0) NOT NULL, stok DECIMAL(12,3) NOT NULL, stok_min DECIMAL(12,3) NOT NULL,
  foto MEDIUMBLOB NOT NULL DEFAULT (X''),
  CHECK (harga>0 AND stok>=0 AND stok_min>=0 AND CHAR_LENGTH(TRIM(nama))>0),
  CHECK (satuan='kg' OR (stok=FLOOR(stok) AND stok_min=FLOOR(stok_min)))
) ENGINE=InnoDB;

CREATE TABLE penjualan (
  no VARCHAR(48) PRIMARY KEY, waktu DATETIME NOT NULL,
  petugas_id VARCHAR(24) NOT NULL, nama_petugas VARCHAR(100) NOT NULL,
  pelanggan_id VARCHAR(24) NOT NULL, nama_pelanggan VARCHAR(100) NOT NULL,
  jenis_pelanggan ENUM('Umum','Anggota') NOT NULL, diskon_persen DECIMAL(5,2) NOT NULL,
  bruto DECIMAL(16,0) NOT NULL, diskon DECIMAL(16,0) NOT NULL, neto DECIMAL(16,0) NOT NULL,
  tunai DECIMAL(16,0) NOT NULL, kembali DECIMAL(16,0) NOT NULL,
  status ENUM('LUNAS') NOT NULL,
  FOREIGN KEY (petugas_id) REFERENCES petugas(id),
  FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id),
  INDEX(waktu,no), INDEX(petugas_id,waktu), INDEX(pelanggan_id,waktu),
  CHECK (tunai>=neto AND kembali>=0 AND bruto>0 AND diskon>=0 AND neto>=0)
) ENGINE=InnoDB;

CREATE TABLE detail_penjualan (
  no VARCHAR(48) NOT NULL, produk_id VARCHAR(24) NOT NULL, nama_produk VARCHAR(100) NOT NULL,
  satuan ENUM('pcs','kg') NOT NULL, harga DECIMAL(16,0) NOT NULL,
  jumlah DECIMAL(12,3) NOT NULL, subtotal DECIMAL(16,0) NOT NULL,
  PRIMARY KEY(no,produk_id), INDEX(produk_id),
  FOREIGN KEY (no) REFERENCES penjualan(no),
  FOREIGN KEY (produk_id) REFERENCES produk(id),
  CHECK (jumlah>0 AND harga>0 AND subtotal>0 AND (satuan='kg' OR jumlah=FLOOR(jumlah)))
) ENGINE=InnoDB;

-- Data simulasi dari 05_Data. Hash PBKDF2WithHmacSHA256 (salt:hash, Base64).
START TRANSACTION;

INSERT INTO petugas (id, nama, username, password_hash) VALUES
  ('K1', 'Rani', 'rani', 'CyOrkVGyBlzW44qTUt548A==:p7hc5mS3rlGYa3bSsTu0i07wfYfs2SItlfart1mLKXA='),
  ('K2', 'Dimas', 'dimas', 'KAOC9s52lwNRh9oa10SI9g==:ti8hj0UOANwuPK+V+lniij6Kt44Na7f3edEQIrGUn8E=');

INSERT INTO pelanggan (id, nama, jenis, no_anggota) VALUES
  ('C01', 'Ayu', 'Anggota', 'M001'),
  ('C02', 'Bima', 'Umum', NULL),
  ('C03', 'Citra', 'Anggota', 'M003'),
  ('C04', 'Danu', 'Umum', NULL),
  ('C05', 'Eka', 'Anggota', 'M005'),
  ('C06', 'Fira', 'Umum', NULL);

INSERT INTO produk (id, nama, satuan, harga, stok, stok_min) VALUES
  ('P01', 'Buku tulis', 'pcs', '5000', '12', '3'),
  ('P02', 'Pulpen', 'pcs', '3000', '20', '5'),
  ('P03', 'Air mineral', 'pcs', '4000', '10', '3'),
  ('P04', 'Roti isi', 'pcs', '6000', '12', '3'),
  ('P05', 'Gula pasir', 'kg', '16000', '4', '1'),
  ('P06', 'Kacang', 'kg', '32000', '3', '1'),
  ('P07', 'Penggaris', 'pcs', '4500', '5', '2');

INSERT INTO penjualan (no, waktu, petugas_id, nama_petugas, pelanggan_id, nama_pelanggan, jenis_pelanggan, diskon_persen, bruto, diskon, neto, tunai, kembali, status) VALUES
  ('PJ-001', '2026-12-20 08:10:00', 'K1', 'Rani', 'C01', 'Ayu', 'Anggota', '5', '22000', '1100', '20900', '25000', '4100', 'LUNAS'),
  ('PJ-002', '2026-12-20 09:40:00', 'K1', 'Rani', 'C02', 'Bima', 'Umum', '0', '11000', '0', '11000', '20000', '9000', 'LUNAS'),
  ('PJ-003', '2026-12-20 12:10:00', 'K2', 'Dimas', 'C03', 'Citra', 'Anggota', '5', '20000', '1000', '19000', '20000', '1000', 'LUNAS'),
  ('PJ-004', '2026-12-20 12:30:00', 'K2', 'Dimas', 'C04', 'Danu', 'Umum', '0', '18000', '0', '18000', '20000', '2000', 'LUNAS'),
  ('PJ-005', '2026-12-21 08:05:00', 'K1', 'Rani', 'C05', 'Eka', 'Anggota', '5', '18000', '900', '17100', '20000', '2900', 'LUNAS'),
  ('PJ-006', '2026-12-21 10:40:00', 'K1', 'Rani', 'C02', 'Bima', 'Umum', '0', '32000', '0', '32000', '50000', '18000', 'LUNAS'),
  ('PJ-007', '2026-12-21 12:15:00', 'K2', 'Dimas', 'C01', 'Ayu', 'Anggota', '5', '14000', '700', '13300', '20000', '6700', 'LUNAS'),
  ('PJ-008', '2026-12-21 12:50:00', 'K2', 'Dimas', 'C06', 'Fira', 'Umum', '0', '16000', '0', '16000', '20000', '4000', 'LUNAS'),
  ('PJ-009', '2026-12-22 08:10:00', 'K1', 'Rani', 'C03', 'Citra', 'Anggota', '5', '24000', '1200', '22800', '25000', '2200', 'LUNAS'),
  ('PJ-010', '2026-12-22 09:25:00', 'K1', 'Rani', 'C04', 'Danu', 'Umum', '0', '24000', '0', '24000', '50000', '26000', 'LUNAS'),
  ('PJ-011', '2026-12-22 12:05:00', 'K1', 'Rani', 'C01', 'Ayu', 'Anggota', '5', '13000', '650', '12350', '20000', '7650', 'LUNAS'),
  ('PJ-012', '2026-12-22 12:40:00', 'K2', 'Dimas', 'C05', 'Eka', 'Anggota', '5', '20000', '1000', '19000', '20000', '1000', 'LUNAS');

INSERT INTO detail_penjualan (no, produk_id, nama_produk, satuan, harga, jumlah, subtotal) VALUES
  ('PJ-001', 'P01', 'Buku tulis', 'pcs', '5000', '2', '10000'),
  ('PJ-001', 'P05', 'Gula pasir', 'kg', '16000', '0.75', '12000'),
  ('PJ-002', 'P01', 'Buku tulis', 'pcs', '5000', '1', '5000'),
  ('PJ-002', 'P02', 'Pulpen', 'pcs', '3000', '2', '6000'),
  ('PJ-003', 'P03', 'Air mineral', 'pcs', '4000', '2', '8000'),
  ('PJ-003', 'P04', 'Roti isi', 'pcs', '6000', '2', '12000'),
  ('PJ-004', 'P03', 'Air mineral', 'pcs', '4000', '1', '4000'),
  ('PJ-004', 'P04', 'Roti isi', 'pcs', '6000', '1', '6000'),
  ('PJ-004', 'P06', 'Kacang', 'kg', '32000', '0.25', '8000'),
  ('PJ-005', 'P01', 'Buku tulis', 'pcs', '5000', '3', '15000'),
  ('PJ-005', 'P02', 'Pulpen', 'pcs', '3000', '1', '3000'),
  ('PJ-006', 'P05', 'Gula pasir', 'kg', '16000', '1', '16000'),
  ('PJ-006', 'P06', 'Kacang', 'kg', '32000', '0.5', '16000'),
  ('PJ-007', 'P03', 'Air mineral', 'pcs', '4000', '2', '8000'),
  ('PJ-007', 'P04', 'Roti isi', 'pcs', '6000', '1', '6000'),
  ('PJ-008', 'P03', 'Air mineral', 'pcs', '4000', '1', '4000'),
  ('PJ-008', 'P04', 'Roti isi', 'pcs', '6000', '2', '12000'),
  ('PJ-009', 'P01', 'Buku tulis', 'pcs', '5000', '2', '10000'),
  ('PJ-009', 'P02', 'Pulpen', 'pcs', '3000', '2', '6000'),
  ('PJ-009', 'P05', 'Gula pasir', 'kg', '16000', '0.5', '8000'),
  ('PJ-010', 'P06', 'Kacang', 'kg', '32000', '0.25', '8000'),
  ('PJ-010', 'P05', 'Gula pasir', 'kg', '16000', '1', '16000'),
  ('PJ-011', 'P03', 'Air mineral', 'pcs', '4000', '1', '4000'),
  ('PJ-011', 'P04', 'Roti isi', 'pcs', '6000', '1', '6000'),
  ('PJ-011', 'P02', 'Pulpen', 'pcs', '3000', '1', '3000'),
  ('PJ-012', 'P01', 'Buku tulis', 'pcs', '5000', '2', '10000'),
  ('PJ-012', 'P02', 'Pulpen', 'pcs', '3000', '2', '6000'),
  ('PJ-012', 'P03', 'Air mineral', 'pcs', '4000', '1', '4000');


-- CSV memuat saldo awal. Kurangi satu kali, bukan setiap kali aplikasi dimulai.
UPDATE produk p JOIN (
  SELECT produk_id,SUM(jumlah) AS terjual FROM detail_penjualan GROUP BY produk_id
) d ON p.id=d.produk_id SET p.stok=p.stok-d.terjual;
COMMIT;
