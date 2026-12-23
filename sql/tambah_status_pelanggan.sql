-- Jalankan sekali pada database lama. Semua pelanggan lama tetap aktif.
ALTER TABLE pelanggan
  ADD COLUMN aktif BOOLEAN NOT NULL DEFAULT TRUE CHECK (aktif IN (0,1));
