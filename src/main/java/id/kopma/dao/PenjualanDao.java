package id.kopma.dao;

import id.kopma.model.*;
import id.kopma.util.Koneksi;

import java.sql.*;
import java.util.*;

public final class PenjualanDao {
    public void simpan(Connection c, Penjualan jual, List<DetailPenjualan> urutan)
            throws SQLException {
        Pelanggan p = jual.getPelanggan();
        Petugas kasir = jual.getPetugas();
        String sql =
                """
                INSERT INTO penjualan(no,waktu,petugas_id,nama_petugas,pelanggan_id,nama_pelanggan,
                jenis_pelanggan,diskon_persen,bruto,diskon,neto,tunai,kembali,status)
                VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,'LUNAS')
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            Jdbc.isi(
                    ps,
                    jual.getNo(),
                    jual.getWaktu(),
                    kasir.getId(),
                    kasir.getNama(),
                    p.getId(),
                    p.getNama(),
                    p.getJenis(),
                    p.getDiskonPersen(),
                    jual.getBruto(),
                    jual.getDiskon(),
                    jual.hitungTotal(),
                    jual.getTunai(),
                    jual.getKembali());
            ps.executeUpdate();
        }
        String detail =
                "INSERT INTO"
                    + " detail_penjualan(no,produk_id,nama_produk,satuan,harga,jumlah,subtotal)"
                    + " VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement baris = c.prepareStatement(detail);
                PreparedStatement stok =
                        c.prepareStatement(
                                "UPDATE produk SET stok=stok-? WHERE id=? AND stok>=?")) {
            for (DetailPenjualan item : urutan) {
                Produk produk = item.getProduk();
                Jdbc.isi(
                        baris,
                        jual.getNo(),
                        produk.getId(),
                        produk.getNama(),
                        produk.getSatuan(),
                        produk.getHarga(),
                        item.getJumlah(),
                        item.hitungSubtotal());
                baris.executeUpdate();
                Jdbc.isi(stok, item.getJumlah(), produk.getId(), item.getJumlah());
                if (stok.executeUpdate() != 1)
                    throw new SQLException("Stok berubah saat menyimpan.");
            }
        }
    }

    // Setelah koneksi terputus, satu nomor saja belum membuktikan isinya cocok.
    public boolean tersimpan(Penjualan j) throws SQLException {
        String sql =
                """
                SELECT h.*,d.* FROM penjualan h JOIN detail_penjualan d ON h.no=d.no
                WHERE h.no=? AND h.petugas_id=? AND h.pelanggan_id=? AND h.tunai=? AND h.neto=?
                AND h.diskon=? AND h.bruto=? AND h.kembali=? AND h.waktu=? AND h.status='LUNAS'
                """;
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {
            Jdbc.isi(
                    ps,
                    j.getNo(),
                    j.getPetugas().getId(),
                    j.getPelanggan().getId(),
                    j.getTunai(),
                    j.hitungTotal(),
                    j.getDiskon(),
                    j.getBruto(),
                    j.getKembali(),
                    j.getWaktu());
            Map<String, DetailPenjualan> sisa = new HashMap<>();
            for (var d : j.getDetail()) sisa.put(d.getProduk().getId(), d);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    var d = sisa.remove(r.getString("produk_id"));
                    if (d == null
                            || d.getJumlah().compareTo(r.getBigDecimal("jumlah")) != 0
                            || d.getProduk().getHarga().compareTo(r.getBigDecimal("harga")) != 0
                            || d.hitungSubtotal().compareTo(r.getBigDecimal("subtotal")) != 0
                            || !d.getProduk().getSatuan().equals(r.getString("satuan"))
                            || !d.getProduk().getNama().equals(r.getString("nama_produk"))
                            || !j.getPelanggan().getNama().equals(r.getString("nama_pelanggan"))
                            || !j.getPelanggan().getJenis().equals(r.getString("jenis_pelanggan"))
                            || !j.getPetugas().getNama().equals(r.getString("nama_petugas"))
                            || j.getPelanggan()
                                            .getDiskonPersen()
                                            .compareTo(r.getBigDecimal("diskon_persen"))
                                    != 0) return false;
                }
                return sisa.isEmpty() && !j.getDetail().isEmpty();
            }
        }
    }
}
