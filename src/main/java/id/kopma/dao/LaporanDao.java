package id.kopma.dao;

import static id.kopma.util.Nilai.*;

import static java.math.BigDecimal.ZERO;

import id.kopma.service.Laporan;
import id.kopma.util.Koneksi;

import java.math.*;
import java.sql.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class LaporanDao {
    private static final String PERIODE = " h.status='LUNAS' AND h.waktu>=? AND h.waktu<? ";

    public record Periode(LocalDate awal, LocalDate akhir) {
        public Periode {
            if (awal.isAfter(akhir))
                throw new IllegalArgumentException("Tanggal awal melewati tanggal akhir.");
            if (ChronoUnit.DAYS.between(awal, akhir) > 3659)
                throw new IllegalArgumentException("Pilih rentang hingga 10 tahun.");
        }

        @Override
        public String toString() {
            return TANGGAL.format(awal)
                    + (awal.equals(akhir) ? "" : " sampai " + TANGGAL.format(akhir));
        }
    }

    public record Ringkas(
            String no,
            LocalDateTime waktu,
            String kasir,
            String pelanggan,
            BigDecimal diskon,
            BigDecimal neto) {}

    public record Kelompok(String kunci, String label, int struk, BigDecimal neto) {}

    @FunctionalInterface
    private interface Pembaca {
        void baca(ResultSet r) throws SQLException;
    }

    private void baca(Connection c, String sql, Periode p, Pembaca aksi, Object... lain)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, p.awal().atStartOfDay());
            ps.setObject(2, p.akhir().plusDays(1).atStartOfDay());
            for (int i = 0; i < lain.length; i++) ps.setObject(3 + i, lain[i]);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) aksi.baca(r);
            }
        }
    }

    public List<Ringkas> riwayat(Periode p) throws SQLException {
        List<Ringkas> hasil = new ArrayList<>();
        String sql = "SELECT * FROM penjualan h WHERE " + PERIODE + " ORDER BY waktu DESC,no DESC";
        try (Connection c = Koneksi.buka()) {
            baca(
                    c,
                    sql,
                    p,
                    r ->
                            hasil.add(
                                    new Ringkas(
                                            r.getString("no"),
                                            r.getObject("waktu", LocalDateTime.class),
                                            r.getString("nama_petugas"),
                                            r.getString("nama_pelanggan"),
                                            r.getBigDecimal("diskon"),
                                            r.getBigDecimal("neto"))));
        }
        return hasil;
    }

    public Laporan struk(String no) throws SQLException {
        String sql =
                """
                SELECT h.*,d.nama_produk,d.jumlah,d.satuan,d.harga,d.subtotal
                FROM penjualan h JOIN detail_penjualan d ON h.no=d.no
                WHERE h.no=? AND h.status='LUNAS' ORDER BY d.produk_id
                """;
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, teks(no, "Nomor struk", 48));
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next())
                    throw new IllegalArgumentException(
                            "Struk tidak ditemukan. Periksa nomor transaksi.");
                Laporan l =
                        new Laporan(
                                0,
                                r.getString("no")
                                        + "   /   "
                                        + WAKTU.format(r.getObject("waktu", LocalDateTime.class))
                                        + " WIB",
                                "Produk",
                                "Jumlah",
                                "Harga",
                                "Subtotal");
                l.catat(
                        "Kasir: "
                                + r.getString("nama_petugas")
                                + "   /   "
                                + r.getString("nama_pelanggan")
                                + " ("
                                + r.getString("jenis_pelanggan")
                                + ")");
                l.catat(
                        "Bruto "
                                + rp(r.getBigDecimal("bruto"))
                                + "    Diskon "
                                + desimal(r.getBigDecimal("diskon_persen"))
                                + "%   "
                                + rp(r.getBigDecimal("diskon")));
                l.catat("Total   " + rp(r.getBigDecimal("neto")));
                l.catat(
                        "Tunai "
                                + rp(r.getBigDecimal("tunai"))
                                + "    Kembali "
                                + rp(r.getBigDecimal("kembali")));
                do {
                    l.tambah(
                            no,
                            r.getString("nama_produk"),
                            desimal(r.getBigDecimal("jumlah")) + " " + r.getString("satuan"),
                            rp(r.getBigDecimal("harga")),
                            rp(r.getBigDecimal("subtotal")));
                } while (r.next());
                return l;
            }
        }
    }

    public Laporan rekap(int jenis, Periode p, String kasir, BigDecimal modal, BigDecimal fisik)
            throws SQLException {
        try (Connection c = Koneksi.buka()) {
            c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            c.setAutoCommit(false);
            Laporan l =
                    switch (jenis) {
                        case 1 -> pelanggan(c, p);
                        case 2 -> kas(c, p, kasir, modal, fisik);
                        case 3 -> diskon(c, p);
                        case 4 -> produk(c, p);
                        case 5 -> stok(c, p);
                        case 6, 9 -> waktu(c, p, jenis);
                        case 7 -> audit(c, p);
                        case 8 -> pasangan(c, p);
                        default -> throw new IllegalArgumentException("Pilih jenis laporan.");
                    };
            tautkan(c, p, l);
            c.commit();
            return l;
        }
    }

    private Laporan pelanggan(Connection c, Periode p) throws SQLException {
        Laporan l = new Laporan(1, p.toString(), "Pelanggan", "Struk", "Bruto", "Diskon", "Neto");
        // Satu baris per nomor sebelum JOIN, agar neto tidak berlipat sebanyak barang.
        String sql =
                """
                SELECT a.id,MAX(h.nama_pelanggan) AS nama,COUNT(*) AS struk,
                       SUM(h.bruto) AS bruto,SUM(h.diskon) AS diskon,SUM(h.neto) AS neto,
                       SUM(CASE WHEN d.total=h.bruto THEN 0 ELSE 1 END) AS beda
                FROM penjualan h JOIN pelanggan a ON h.pelanggan_id=a.id
                LEFT JOIN (SELECT no,SUM(subtotal) AS total FROM detail_penjualan GROUP BY no) d ON d.no=h.no
                WHERE
                """
                        + PERIODE
                        + " GROUP BY a.id ORDER BY a.id";
        Total total = new Total();
        baca(
                c,
                sql,
                p,
                r -> {
                    String id = r.getString("id");
                    total.tambah(r);
                    l.tambah(
                            id,
                            id + "   " + r.getString("nama"),
                            r.getString("struk"),
                            rp(r.getBigDecimal("bruto")),
                            rp(r.getBigDecimal("diskon")),
                            rp(r.getBigDecimal("neto")));
                    if (r.getInt("beda") > 0) l.catat("Periksa selisih detail untuk " + id + ".");
                });
        l.catat(total.teks());
        return l;
    }

    private static final class Total {
        private int struk;
        private BigDecimal bruto = ZERO, diskon = ZERO, neto = ZERO;

        void tambah(ResultSet r) throws SQLException {
            struk += r.getInt("struk");
            bruto = bruto.add(r.getBigDecimal("bruto"));
            diskon = diskon.add(r.getBigDecimal("diskon"));
            neto = neto.add(r.getBigDecimal("neto"));
        }

        String teks() {
            return struk
                    + " struk     Bruto "
                    + rp(bruto)
                    + "     Diskon "
                    + rp(diskon)
                    + "     Neto "
                    + rp(neto);
        }
    }

    private Laporan kas(Connection c, Periode p, String kasir, BigDecimal modal, BigDecimal fisik)
            throws SQLException {
        if (!p.awal().equals(p.akhir()))
            throw new IllegalArgumentException("Pilih satu tanggal kas.");
        Laporan l =
                new Laporan(
                        2,
                        p + "   /   " + teks(kasir, "Petugas", 24),
                        "Nomor",
                        "Jam",
                        "Kasir",
                        "Tunai",
                        "Kembali",
                        "Neto");
        String sql =
                "SELECT * FROM penjualan h WHERE "
                        + PERIODE
                        + " AND h.petugas_id=? ORDER BY waktu,no";
        BigDecimal[] jumlah = {ZERO, ZERO, ZERO};
        baca(
                c,
                sql,
                p,
                r -> {
                    String no = r.getString("no");
                    BigDecimal tunai = r.getBigDecimal("tunai"),
                            kembali = r.getBigDecimal("kembali"),
                            neto = r.getBigDecimal("neto");
                    jumlah[0] = jumlah[0].add(tunai);
                    jumlah[1] = jumlah[1].add(kembali);
                    jumlah[2] = jumlah[2].add(neto);
                    l.tambah(
                            no,
                            no,
                            r.getString("waktu").substring(11, 16),
                            r.getString("nama_petugas"),
                            rp(tunai),
                            rp(kembali),
                            rp(neto));
                    l.tautkan(no, no);
                },
                kasir);
        l.catat(
                l.data().size()
                        + " struk     Tunai "
                        + rp(jumlah[0])
                        + "     Kembali "
                        + rp(jumlah[1])
                        + "     Neto "
                        + rp(jumlah[2]));
        if (modal == null || fisik == null)
            l.catat("Selisih belum dihitung. Isi modal dan kas fisik.");
        else {
            BigDecimal ideal = uang(modal).add(jumlah[2]), selisih = uang(fisik).subtract(ideal);
            l.catat(
                    "Modal "
                            + rp(modal)
                            + "     Fisik "
                            + rp(fisik)
                            + "     Seharusnya "
                            + rp(ideal));
            l.catat("Selisih   " + rp(selisih));
        }
        return l;
    }

    private Laporan diskon(Connection c, Periode p) throws SQLException {
        Laporan l =
                new Laporan(
                        3,
                        p.toString(),
                        "Jenis",
                        "Struk",
                        "Bruto",
                        "Diskon",
                        "Rerata diskon",
                        "Neto");
        String sql =
                """
                SELECT jenis_pelanggan,COUNT(*) struk,SUM(bruto) bruto,SUM(diskon) diskon,
                       ROUND(AVG(diskon)) rerata,SUM(neto) neto
                FROM penjualan h WHERE
                """
                        + PERIODE
                        + " GROUP BY jenis_pelanggan";
        Total total = new Total();
        baca(
                c,
                sql,
                p,
                r -> {
                    total.tambah(r);
                    l.tambah(
                            r.getString(1),
                            r.getString(1),
                            r.getString(2),
                            rp(r.getBigDecimal(3)),
                            rp(r.getBigDecimal(4)),
                            rp(r.getBigDecimal(5)),
                            rp(r.getBigDecimal(6)));
                });
        l.catat(total.teks());
        return l;
    }

    private Laporan produk(Connection c, Periode p) throws SQLException {
        Laporan l = new Laporan(4, p.toString(), "Produk", "Struk", "Terjual", "Bruto");
        String sql =
                """
                SELECT produk_id,MAX(nama_produk),COUNT(DISTINCT h.no),SUM(jumlah),satuan,SUM(subtotal) bruto
                FROM penjualan h JOIN detail_penjualan d ON d.no=h.no WHERE
                """
                        + PERIODE
                        + " GROUP BY produk_id,satuan ORDER BY bruto DESC,produk_id";
        Map<String, BigDecimal> total = new HashMap<>();
        baca(
                c,
                sql,
                p,
                r -> {
                    String satuan = r.getString(5);
                    total.merge(satuan, r.getBigDecimal(4), BigDecimal::add);
                    total.merge("bruto", r.getBigDecimal(6), BigDecimal::add);
                    l.tambah(
                            r.getString(1),
                            r.getString(1) + "   " + r.getString(2),
                            r.getString(3),
                            desimal(r.getBigDecimal(4)) + " " + satuan,
                            rp(r.getBigDecimal(6)));
                });
        l.catat(
                desimal(total.getOrDefault("pcs", ZERO))
                        + " pcs     "
                        + desimal(total.getOrDefault("kg", ZERO))
                        + " kg     Bruto "
                        + rp(total.getOrDefault("bruto", ZERO)));
        return l;
    }

    private Laporan stok(Connection c, Periode p) throws SQLException {
        Laporan l =
                new Laporan(5, p.toString(), "Produk", "Terjual", "Stok kini", "Minimum", "Status");
        String sql =
                """
                SELECT a.*,COALESCE(d.total,0) terjual FROM produk a LEFT JOIN (
                  SELECT produk_id,SUM(jumlah) total FROM penjualan h JOIN detail_penjualan b ON h.no=b.no
                  WHERE
                """
                        + PERIODE
                        + " GROUP BY produk_id) d ON a.id=d.produk_id ORDER BY (a.stok<=a.stok_min)"
                        + " DESC,a.id";
        baca(
                c,
                sql,
                p,
                r -> {
                    String s = " " + r.getString("satuan");
                    BigDecimal stok = r.getBigDecimal("stok"), min = r.getBigDecimal("stok_min");
                    l.tambah(
                            r.getString("id"),
                            r.getString("id") + "   " + r.getString("nama"),
                            desimal(r.getBigDecimal("terjual")) + s,
                            desimal(stok) + s,
                            desimal(min) + s,
                            stok.compareTo(min) <= 0 ? "Cek stok" : "Cukup");
                });
        long rendah = l.data().stream().filter(b -> b.isi()[4].equals("Cek stok")).count();
        l.catat(rendah + " produk perlu dicek. Stok dibaca " + l.dibuat() + ".");
        return l;
    }

    public List<Kelompok> kelompok(Periode p, boolean jam) throws SQLException {
        try (Connection c = Koneksi.buka()) {
            return kelompok(c, p, jam);
        }
    }

    private List<Kelompok> kelompok(Connection c, Periode p, boolean jam) throws SQLException {
        String sql =
                "SELECT "
                        + (jam ? "HOUR(waktu)" : "DATE(waktu)")
                        + " AS grup,COUNT(*),SUM(neto) FROM penjualan h WHERE "
                        + PERIODE
                        + " GROUP BY grup ORDER BY grup";
        Map<Integer, Kelompok> grup = new TreeMap<>();
        baca(
                c,
                sql,
                p,
                r -> {
                    int indeks =
                            jam
                                    ? r.getInt(1)
                                    : (int)
                                            ChronoUnit.DAYS.between(
                                                    p.awal(), r.getObject(1, LocalDate.class));
                    grup.put(
                            indeks,
                            new Kelompok(r.getString(1), "", r.getInt(2), r.getBigDecimal(3)));
                });
        List<Kelompok> hasil = new ArrayList<>();
        if (jam && grup.isEmpty()) return hasil;
        int awal = jam ? Collections.min(grup.keySet()) : 0;
        int akhir =
                jam
                        ? Collections.max(grup.keySet())
                        : (int) ChronoUnit.DAYS.between(p.awal(), p.akhir());
        for (int i = awal; i <= akhir; i++) {
            LocalDate tanggal = p.awal().plusDays(i);
            Kelompok k = grup.getOrDefault(i, new Kelompok("", "", 0, ZERO));
            hasil.add(
                    new Kelompok(
                            jam ? String.valueOf(i) : tanggal.toString(),
                            jam ? "%02d.00".formatted(i) : TANGGAL.format(tanggal),
                            k.struk(),
                            k.neto()));
        }
        return hasil;
    }

    private Laporan waktu(Connection c, Periode p, int jenis) throws SQLException {
        boolean jam = jenis == 6;
        Laporan l =
                new Laporan(
                        jenis,
                        p.toString(),
                        jam ? "Jam WIB" : "Tanggal",
                        "Struk",
                        "Neto",
                        jam ? "Porsi struk" : "Perubahan");
        List<Kelompok> data = kelompok(c, p, jam);
        int total = 0, maks = 0;
        BigDecimal neto = ZERO, lalu = null;
        for (Kelompok k : data) {
            total += k.struk();
            maks = Math.max(maks, k.struk());
            neto = neto.add(k.neto());
        }
        List<String> ramai = new ArrayList<>();
        for (Kelompok k : data) {
            String delta = lalu == null ? "—" : rp(k.neto().subtract(lalu));
            l.tambah(
                    k.kunci(),
                    k.label(),
                    String.valueOf(k.struk()),
                    rp(k.neto()),
                    jam ? persen(k.struk(), total) : delta);
            lalu = k.neto();
            if (jam && k.struk() == maks) ramai.add(k.label());
        }
        l.catat(total + " struk     Neto " + rp(neto));
        if (!ramai.isEmpty()) l.catat("Terpadat: " + String.join(", ", ramai) + " WIB");
        return l;
    }

    private String persen(int n, int total) {
        return String.format(ID, "%.2f%%", total == 0 ? 0.0 : n * 100.0 / total);
    }

    private Laporan audit(Connection c, Periode p) throws SQLException {
        Laporan l =
                new Laporan(
                        7,
                        p.toString(),
                        "Nomor",
                        "Pemeriksaan",
                        "Seharusnya",
                        "Tercatat",
                        "Selisih");
        String sql =
                """
                SELECT h.*,d.total,d.baris FROM penjualan h LEFT JOIN (
                  SELECT no,SUM(subtotal) total,COUNT(*) baris FROM detail_penjualan GROUP BY no
                ) d ON h.no=d.no WHERE
                """
                        + PERIODE
                        + " ORDER BY h.no";
        Set<String> semua = new HashSet<>();
        baca(
                c,
                sql,
                p,
                r -> {
                    String no = r.getString("no");
                    semua.add(no);
                    l.tautkan(no, no);
                    if (r.getInt("baris") == 0)
                        l.tambah(no, no, "Detail hilang", "Minimal 1", "0", "—");
                    else cocok(l, no, "Bruto", r.getBigDecimal("total"), r.getBigDecimal("bruto"));
                    BigDecimal bruto = r.getBigDecimal("bruto"), neto = r.getBigDecimal("neto");
                    cocok(
                            l,
                            no,
                            "Diskon",
                            bulat(
                                    bruto.multiply(r.getBigDecimal("diskon_persen"))
                                            .movePointLeft(2)),
                            r.getBigDecimal("diskon"));
                    cocok(l, no, "Neto", bruto.subtract(r.getBigDecimal("diskon")), neto);
                    cocok(
                            l,
                            no,
                            "Kembali",
                            r.getBigDecimal("tunai").subtract(neto),
                            r.getBigDecimal("kembali"));
                });
        baca(
                c,
                "SELECT d.* FROM penjualan h JOIN detail_penjualan d ON d.no=h.no WHERE " + PERIODE,
                p,
                r ->
                        cocok(
                                l,
                                r.getString("no"),
                                "Subtotal " + r.getString("produk_id"),
                                bulat(r.getBigDecimal("harga").multiply(r.getBigDecimal("jumlah"))),
                                r.getBigDecimal("subtotal")));
        long salah = l.data().stream().map(Laporan.Baris::kunci).distinct().count();
        l.catat(salah + " struk bermasalah dari " + semua.size() + " struk yang diperiksa.");
        return l;
    }

    private void cocok(Laporan l, String no, String aturan, BigDecimal harap, BigDecimal aktual) {
        if (harap.compareTo(aktual) != 0)
            l.tambah(no, no, aturan, rp(harap), rp(aktual), rp(aktual.subtract(harap)));
    }

    private Laporan pasangan(Connection c, Periode p) throws SQLException {
        Laporan l =
                new Laporan(8, p.toString(), "Produk pertama", "Produk kedua", "Struk", "Porsi");
        String sql =
                """
                SELECT a.produk_id,b.produk_id,MAX(a.nama_produk),MAX(b.nama_produk),COUNT(DISTINCT h.no) frek
                FROM penjualan h JOIN detail_penjualan a ON h.no=a.no
                JOIN detail_penjualan b ON a.no=b.no AND a.produk_id<b.produk_id WHERE
                """
                        + PERIODE
                        + " GROUP BY a.produk_id,b.produk_id HAVING COUNT(DISTINCT h.no)>=2 ORDER"
                        + " BY frek DESC,a.produk_id,b.produk_id";
        int[] total = {0};
        baca(
                c,
                "SELECT COUNT(*) FROM penjualan h WHERE " + PERIODE,
                p,
                r -> total[0] = r.getInt(1));
        baca(
                c,
                sql,
                p,
                r ->
                        l.tambah(
                                r.getString(1) + ":" + r.getString(2),
                                r.getString(3),
                                r.getString(4),
                                r.getString(5),
                                persen(r.getInt(5), total[0])));
        l.catat("Frekuensi minimal 2 dari " + total[0] + " struk, termasuk pembelian satu produk.");
        return l;
    }

    private void tautkan(Connection c, Periode p, Laporan l) throws SQLException {
        String sql =
                switch (l.jenis()) {
                    case 1 -> "SELECT pelanggan_id,h.no FROM penjualan h";
                    case 3 -> "SELECT jenis_pelanggan,h.no FROM penjualan h";
                    case 4, 5 ->
                            "SELECT produk_id,h.no FROM penjualan h JOIN detail_penjualan d ON"
                                + " h.no=d.no";
                    case 6 -> "SELECT HOUR(waktu),h.no FROM penjualan h";
                    case 8 ->
                            "SELECT CONCAT(a.produk_id,':',b.produk_id),h.no FROM penjualan h JOIN"
                                + " detail_penjualan a ON a.no=h.no JOIN detail_penjualan b ON"
                                + " b.no=h.no AND a.produk_id<b.produk_id";
                    case 9 -> "SELECT DATE(waktu),h.no FROM penjualan h";
                    default -> null;
                };
        if (sql != null)
            baca(
                    c,
                    sql + " WHERE " + PERIODE + " ORDER BY h.waktu",
                    p,
                    r -> l.tautkan(r.getString(1), r.getString(2)));
    }
}
