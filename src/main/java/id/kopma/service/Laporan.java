package id.kopma.service;

import static id.kopma.util.Nilai.*;

import java.time.*;
import java.util.*;

/** Hasil sekali baca. Tabel, pratinjau, cetak dan ekspor memakai data yang sama. */
public final class Laporan {
    public static final String[] JUDUL = {
        "Struk penjualan",
        "Penjualan per pelanggan",
        "Selisih kas per petugas",
        "Manfaat diskon anggota",
        "Penjualan per produk",
        "Prioritas pemeriksaan stok",
        "Jam transaksi terpadat",
        "Pemeriksaan konsistensi struk",
        "Pasangan produk dalam keranjang",
        "Perubahan penjualan harian"
    };

    public record Baris(String kunci, String[] isi) {}

    private final int jenis;
    private final String periode;
    private final String dibuat = WAKTU.format(LocalDateTime.now(WIB)) + " WIB";
    private final String[] kolom;
    private final List<Baris> data = new ArrayList<>();
    private final List<String> catatan = new ArrayList<>();
    private final Map<String, List<String>> nomor = new HashMap<>();

    public Laporan(int jenis, String periode, String... kolom) {
        this.jenis = jenis;
        this.periode = periode;
        this.kolom = kolom;
    }

    public void tambah(String kunci, String... isi) {
        data.add(new Baris(kunci, isi));
    }

    public void catat(String teks) {
        catatan.add(teks);
    }

    public void tautkan(String kunci, String no) {
        nomor.computeIfAbsent(kunci, k -> new ArrayList<>()).add(no);
    }

    public List<String> nomor(int indeks) {
        return nomor.getOrDefault(data.get(indeks).kunci(), List.of());
    }

    public int jenis() {
        return jenis;
    }

    public String judul() {
        return JUDUL[jenis];
    }

    public String kode() {
        return jenis == 0 ? "L1" : "L2-0" + jenis;
    }

    public static boolean angka(String kolom) {
        return switch (kolom) {
            case "Struk",
                    "Harga",
                    "Jumlah",
                    "Subtotal",
                    "Bruto",
                    "Neto",
                    "Diskon",
                    "Rerata diskon",
                    "Tunai",
                    "Kembali",
                    "Terjual",
                    "Stok",
                    "Stok kini",
                    "Sisa",
                    "Batas",
                    "Minimum",
                    "Seharusnya",
                    "Tercatat",
                    "Selisih",
                    "Perubahan",
                    "Porsi struk",
                    "Porsi" ->
                    true;
            default -> false;
        };
    }

    public String periode() {
        return periode;
    }

    public String dibuat() {
        return dibuat;
    }

    public String[] kolom() {
        return kolom;
    }

    public List<Baris> data() {
        return Collections.unmodifiableList(data);
    }

    public List<String> catatan() {
        return Collections.unmodifiableList(catatan);
    }
}
