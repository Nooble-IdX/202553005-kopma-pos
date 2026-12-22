package id.kopma.dao;

import id.kopma.model.Petugas;
import id.kopma.util.*;

import java.security.*;
import java.sql.*;
import java.util.*;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PetugasDao {
    public Petugas login(String username, char[] sandi) throws SQLException {
        try (Connection c = Koneksi.buka();
                PreparedStatement ps =
                        c.prepareStatement("SELECT * FROM petugas WHERE username=?")) {
            ps.setString(1, Nilai.teks(username, "Nama pengguna", 60));
            try (ResultSet r = ps.executeQuery()) {
                if (r.next() && cocok(sandi, r.getString("password_hash"))) return baca(r);
                throw new IllegalArgumentException("Nama pengguna atau kata sandi salah.");
            }
        } finally {
            Arrays.fill(sandi, '\0');
        }
    }

    private boolean cocok(char[] sandi, String simpan) {
        String[] bagian = simpan.split(":");
        Base64.Decoder decoder = Base64.getDecoder();
        PBEKeySpec spec = new PBEKeySpec(sandi, decoder.decode(bagian[0]), 600000, 256);
        try {
            byte[] hasil =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                            .generateSecret(spec)
                            .getEncoded();
            return MessageDigest.isEqual(hasil, decoder.decode(bagian[1]));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Verifikasi sandi tidak tersedia.", e);
        } finally {
            spec.clearPassword();
        }
    }

    private Petugas baca(ResultSet r) throws SQLException {
        return new Petugas(r.getString("id"), r.getString("nama"), r.getString("username"));
    }

    public List<Petugas> semua() throws SQLException {
        List<Petugas> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka();
                PreparedStatement ps =
                        c.prepareStatement("SELECT id,nama,username FROM petugas ORDER BY id");
                ResultSet r = ps.executeQuery()) {
            while (r.next()) hasil.add(baca(r));
        }
        return hasil;
    }
}
