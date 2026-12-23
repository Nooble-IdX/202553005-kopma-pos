package id.kopma.dao;

import id.kopma.model.*;
import id.kopma.util.Koneksi;

import java.sql.*;
import java.util.*;

public final class PelangganDao implements Dao<Pelanggan> {
    /** Nomor baru ditetapkan saat menyimpan. UNIQUE menangani persaingan dua kasir. */
    public AnggotaKoperasi daftar(Umum calon, boolean baru) throws SQLException {
        String sql =
                """
                SELECT COALESCE(MAX(CAST(SUBSTRING(no_anggota,2) AS DECIMAL(23,0))),0)+1
                FROM pelanggan WHERE no_anggota REGEXP '^M[0-9]+$'
                """;
        try (Connection c = Koneksi.buka();
                PreparedStatement baca = c.prepareStatement(sql);
                PreparedStatement tulis =
                        c.prepareStatement(
                                baru
                                        ? "INSERT INTO pelanggan(nama,no_anggota,id,jenis)"
                                                + " VALUES(?,?,?,'Anggota')"
                                        : "UPDATE pelanggan SET nama=?,no_anggota=?,jenis='Anggota'"
                                                + " WHERE id=? AND jenis='Umum' AND aktif=TRUE")) {
            for (int upaya = 1; ; upaya++) {
                String nomor;
                try (ResultSet r = baca.executeQuery()) {
                    r.next();
                    nomor =
                            String.format(
                                    Locale.ROOT, "M%03d", r.getBigDecimal(1).toBigIntegerExact());
                }
                var anggota = new AnggotaKoperasi(calon.getId(), calon.getNama(), nomor);
                Jdbc.isi(tulis, anggota.getNama(), nomor, anggota.getId());
                try {
                    if (tulis.executeUpdate() != 1)
                        throw new IllegalArgumentException(
                                "Status pelanggan sudah berubah. Muat ulang data.");
                    return anggota;
                } catch (SQLException e) {
                    if (e.getErrorCode() != 1062
                            || upaya >= 4
                            || e.getMessage().contains("PRIMARY")) throw e;
                }
            }
        }
    }

    public void ubah(Pelanggan lama, Pelanggan baru) throws SQLException {
        try (Connection c = Koneksi.buka();
                PreparedStatement ps =
                        c.prepareStatement(
                                "UPDATE pelanggan SET nama=?,jenis=?,no_anggota=? WHERE id=? AND"
                                        + " no_anggota <=> ? AND aktif=?")) {
            Jdbc.isi(
                    ps,
                    baru.getNama(),
                    baru.getJenis(),
                    baru.getNoAnggota(),
                    lama.getId(),
                    lama.getNoAnggota(),
                    lama.isAktif());
            if (ps.executeUpdate() != 1)
                throw new IllegalArgumentException("Status pelanggan berubah. Muat ulang data.");
        }
    }

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        Jdbc.tulis(
                "INSERT INTO pelanggan (id,nama,jenis,no_anggota,aktif) VALUES (?,?,?,?,?)",
                p.getId(),
                p.getNama(),
                p.getJenis(),
                p.getNoAnggota(),
                p.isAktif());
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        Jdbc.tulis(
                "UPDATE pelanggan SET nama=?,jenis=?,no_anggota=? WHERE id=?",
                p.getNama(),
                p.getJenis(),
                p.getNoAnggota(),
                p.getId());
    }

    public void ubahStatus(String id, boolean aktif) throws SQLException {
        Jdbc.tulis("UPDATE pelanggan SET aktif=? WHERE id=? AND aktif<>?", aktif, id, aktif);
    }

    @Override
    public void hapus(String id) throws SQLException {
        Jdbc.tulis("DELETE FROM pelanggan WHERE id=?", id);
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    @Override
    public List<Pelanggan> cari(String teks, String jenis) throws SQLException {
        return cari(teks, jenis, false);
    }

    public List<Pelanggan> cariAktif() throws SQLException {
        return cari("", "", true);
    }

    private List<Pelanggan> cari(String teks, String jenis, boolean hanyaAktif)
            throws SQLException {
        List<Pelanggan> hasil = new ArrayList<>();
        String sql =
                "SELECT * FROM pelanggan WHERE (LOCATE(?,nama)>0 OR LOCATE(?,id)>0) AND (?='' OR"
                        + " jenis=?) AND (?=FALSE OR aktif=TRUE) ORDER BY id";
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {
            Jdbc.isi(ps, teks, teks, jenis, jenis, hanyaAktif);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) hasil.add(baca(r));
            }
        }
        return hasil;
    }

    public Pelanggan kunci(Connection c, String id) throws SQLException {
        try (PreparedStatement ps =
                c.prepareStatement("SELECT * FROM pelanggan WHERE id=? FOR UPDATE")) {
            ps.setString(1, id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next())
                    throw new IllegalArgumentException("Pelanggan tidak ditemukan. Pilih kembali.");
                return baca(r);
            }
        }
    }

    private Pelanggan baca(ResultSet r) throws SQLException {
        String id = r.getString("id"), nama = r.getString("nama");
        Pelanggan p =
                r.getString("jenis").equals("Anggota")
                        ? new AnggotaKoperasi(id, nama, r.getString("no_anggota"))
                        : new Umum(id, nama);
        p.setAktif(r.getBoolean("aktif"));
        return p;
    }
}
