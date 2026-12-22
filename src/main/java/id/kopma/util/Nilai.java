package id.kopma.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Nilai {
    public static final ZoneId WIB = ZoneId.of("Asia/Jakarta");
    public static final Locale ID = Locale.forLanguageTag("id-ID");
    public static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    public static final DateTimeFormatter WAKTU =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", ID);

    private Nilai() {}

    public static String teks(String s, String label, int max) {
        if (s == null
                || s.isBlank()
                || s.strip().length() > max
                || s.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException(
                    label + " wajib diisi, maksimum " + max + " karakter.");
        return s.strip();
    }

    public static String kode(String s) {
        String id = teks(s, "Kode", 24);
        if (!id.matches("[A-Za-z0-9_-]+"))
            throw new IllegalArgumentException("Kode hanya boleh berisi huruf, angka, - atau _.");
        return id.toUpperCase(Locale.ROOT);
    }

    public static BigDecimal angka(String s) {
        if (s == null || !s.strip().matches("[0-9]+(,[0-9]{1,3})?"))
            throw new IllegalArgumentException(
                    "Isi angka tanpa pemisah ribuan. Gunakan koma untuk berat, misalnya 0,75.");
        return new BigDecimal(s.strip().replace(',', '.'));
    }

    public static BigDecimal uang(BigDecimal n) {
        if (n == null || n.signum() < 0 || n.scale() > 0 || n.precision() - n.scale() > 16)
            throw new IllegalArgumentException(
                    "Rupiah harus bulat, tidak negatif, maksimal 16 digit.");
        return n;
    }

    public static BigDecimal jumlah(BigDecimal n, int skala) {
        if (n == null
                || n.signum() < 0
                || n.stripTrailingZeros().scale() > skala
                || n.scale() > 3
                || n.precision() - n.scale() > 9)
            throw new IllegalArgumentException(
                    "Jumlah atau stok tidak valid. Maksimal 9 digit, pcs bulat dan kg hingga 3"
                        + " desimal.");
        return n;
    }

    public static BigDecimal bulat(BigDecimal n) {
        return n.setScale(0, RoundingMode.HALF_UP);
    }

    public static String desimal(BigDecimal n) {
        return n.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    public static String rp(BigDecimal n) {
        return (n.signum() < 0 ? "−" : "") + "Rp" + String.format(ID, "%,.0f", n.abs());
    }
}
