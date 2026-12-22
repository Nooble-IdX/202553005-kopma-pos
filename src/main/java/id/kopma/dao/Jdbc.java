package id.kopma.dao;

import id.kopma.util.Koneksi;

import java.sql.*;

final class Jdbc {
    private Jdbc() {}

    static void isi(PreparedStatement ps, Object... nilai) throws SQLException {
        for (int i = 0; i < nilai.length; i++) ps.setObject(i + 1, nilai[i]);
    }

    static void tulis(String sql, Object... nilai) throws SQLException {
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, nilai);
            if (ps.executeUpdate() != 1)
                throw new IllegalArgumentException(
                        "Data sudah berubah. Muat ulang sebelum menyimpan.");
        }
    }
}
