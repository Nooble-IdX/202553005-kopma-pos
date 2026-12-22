package id.kopma.util;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.Properties;

public final class Koneksi {
    private Koneksi() {}

    public static Connection buka() throws SQLException {
        Properties db = new Properties();
        Path file = Path.of(System.getProperty("kopma.db", "db.properties"));
        try (InputStream in = Files.newInputStream(file)) {
            db.load(in);
        } catch (IOException e) {
            throw new SQLException(
                    "Salin db.properties.example menjadi db.properties lalu isi konfigurasi MySQL.",
                    "08001",
                    e);
        }
        return DriverManager.getConnection(
                db.getProperty("url"), db.getProperty("user"), db.getProperty("password"));
    }
}
