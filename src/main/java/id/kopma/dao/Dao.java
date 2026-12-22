package id.kopma.dao;

import java.sql.SQLException;
import java.util.List;

public interface Dao<T> {
    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(String id) throws SQLException;

    List<T> cariSemua() throws SQLException;

    default List<T> cari(String teks) throws SQLException {
        return cari(teks, "");
    }

    List<T> cari(String teks, String jenis) throws SQLException;
}
