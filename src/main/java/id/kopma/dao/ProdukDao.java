package id.kopma.dao;

import id.kopma.model.*;
import id.kopma.util.Koneksi;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public final class ProdukDao implements Dao<Produk> {
    @Override
    public void simpan(Produk p) throws SQLException {
        Jdbc.tulis(
                "INSERT INTO produk (id,nama,satuan,harga,stok,stok_min,foto) VALUES"
                    + " (?,?,?,?,?,?,?)",
                p.getId(),
                p.getNama(),
                p.getSatuan(),
                p.getHarga(),
                p.getStok(),
                p.getStokMin(),
                p.getFoto());
    }

    @Override
    public void ubah(Produk p) throws SQLException {
        ubah(p, null);
    }

    public void ubah(Produk p, BigDecimal stokAwal) throws SQLException {
        String sql =
                """
                UPDATE produk SET nama=?,harga=?,satuan=?,stok=?,stok_min=?,foto=?
                WHERE id=? AND (? IS NULL OR stok=?) AND (satuan=? OR NOT EXISTS
                (SELECT 1 FROM detail_penjualan WHERE produk_id=?))
                """;
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {
            Jdbc.isi(
                    ps,
                    p.getNama(),
                    p.getHarga(),
                    p.getSatuan(),
                    p.getStok(),
                    p.getStokMin(),
                    p.getFoto(),
                    p.getId(),
                    stokAwal,
                    stokAwal,
                    p.getSatuan(),
                    p.getId());
            if (ps.executeUpdate() != 1)
                throw new IllegalArgumentException(
                        "Muat ulang stok. Satuan produk yang pernah dijual tidak bisa diubah.");
        }
    }

    @Override
    public void hapus(String id) throws SQLException {
        Jdbc.tulis("DELETE FROM produk WHERE id=?", id);
    }

    @Override
    public List<Produk> cariSemua() throws SQLException {
        return cari("");
    }

    @Override
    public List<Produk> cari(String teks, String satuan) throws SQLException {
        List<Produk> hasil = new ArrayList<>();
        String sql =
                "SELECT * FROM produk WHERE (LOCATE(?,nama)>0 OR LOCATE(?,id)>0) AND (?='' OR"
                        + " satuan=?) ORDER BY id";
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {
            Jdbc.isi(ps, teks, teks, satuan, satuan);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) hasil.add(baca(r));
            }
        }
        return hasil;
    }

    public Produk kunci(Connection c, String id) throws SQLException {
        try (PreparedStatement ps =
                c.prepareStatement("SELECT * FROM produk WHERE id=? FOR UPDATE")) {
            ps.setString(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next())
                    throw new IllegalArgumentException("Produk " + id + " tidak ditemukan.");
                return baca(r);
            }
        }
    }

    private Produk baca(ResultSet r) throws SQLException {
        String id = r.getString("id"), nama = r.getString("nama");
        BigDecimal harga = r.getBigDecimal("harga"),
                stok = r.getBigDecimal("stok"),
                min = r.getBigDecimal("stok_min");
        Produk p =
                r.getString("satuan").equals("pcs")
                        ? new ProdukSatuan(id, nama, harga, stok, min)
                        : new ProdukTimbang(id, nama, harga, stok, min);
        p.setFoto(r.getBytes("foto"));
        return p;
    }
}
