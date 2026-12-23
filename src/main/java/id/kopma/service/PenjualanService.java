package id.kopma.service;

import id.kopma.dao.*;
import id.kopma.model.*;
import id.kopma.util.Koneksi;

import java.sql.*;
import java.util.*;

public final class PenjualanService {
    private final PenjualanDao transaksi = new PenjualanDao();
    private final PelangganDao pelanggan = new PelangganDao();
    private final ProdukDao produk = new ProdukDao();

    public String simpan(Penjualan jual) throws SQLException {
        if (jual.getDetail().isEmpty() || jual.getPelanggan() == null || jual.getPetugas() == null)
            throw new IllegalArgumentException("Lengkapi pelanggan, kasir dan keranjang.");
        jual.getKembali();
        List<DetailPenjualan> urutan = new ArrayList<>(jual.getDetail());
        urutan.sort(Comparator.comparing(d -> d.getProduk().getId()));
        boolean mulaiCommit = false;
        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);
            try {
                periksa(c, jual.getPelanggan(), urutan);
                transaksi.simpan(c, jual, urutan);
                mulaiCommit = true;
                c.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException gagal) {
                    e.addSuppressed(gagal);
                }
                throw e;
            }
        } catch (SQLException e) {
            if (!mulaiCommit) throw e;
            try {
                if (transaksi.tersimpan(jual)) return jual.getNo();
            } catch (SQLException cek) {
                e.addSuppressed(cek);
            }
            throw new StatusBelumPasti(jual.getNo(), e);
        }
        return jual.getNo();
    }

    private void periksa(Connection c, Pelanggan pilih, List<DetailPenjualan> urutan)
            throws SQLException {
        Pelanggan terbaru = pelanggan.kunci(c, pilih.getId());
        if (!terbaru.isAktif())
            throw new IllegalArgumentException("Pelanggan sudah nonaktif. Pilih pelanggan aktif.");
        if (!terbaru.getNama().equals(pilih.getNama())
                || !terbaru.getJenis().equals(pilih.getJenis())
                || terbaru.getDiskonPersen().compareTo(pilih.getDiskonPersen()) != 0)
            throw new IllegalArgumentException("Data pelanggan berubah. Periksa kembali diskon.");
        for (DetailPenjualan d : urutan) {
            Produk lama = d.getProduk(), baru = produk.kunci(c, lama.getId());
            if (baru.getHarga().compareTo(lama.getHarga()) != 0
                    || !baru.getSatuan().equals(lama.getSatuan())
                    || !baru.getNama().equals(lama.getNama()))
                throw new IllegalArgumentException(
                        "Data " + lama.getNama() + " berubah. Periksa ulang pesanan.");
            if (baru.getStok().compareTo(d.getJumlah()) < 0)
                throw new IllegalArgumentException("Stok " + baru.getNama() + " tidak cukup.");
            if (baru.hitungSubtotal(d.getJumlah()).compareTo(d.hitungSubtotal()) != 0)
                throw new IllegalArgumentException("Subtotal berubah. Periksa ulang pesanan.");
        }
    }

    public static final class StatusBelumPasti extends SQLException {
        public StatusBelumPasti(String no, SQLException sebab) {
            super("Periksa struk " + no + " sebelum melakukan pembayaran lain.", sebab);
        }
    }
}
