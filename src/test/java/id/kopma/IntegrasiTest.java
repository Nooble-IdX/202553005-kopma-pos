package id.kopma;

import static id.kopma.util.Nilai.*;

import static org.junit.jupiter.api.Assertions.*;

import id.kopma.dao.*;
import id.kopma.dao.LaporanDao.Periode;
import id.kopma.model.*;
import id.kopma.service.*;
import id.kopma.util.Koneksi;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

@EnabledIfSystemProperty(named = "kopma.db", matches = "db-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class IntegrasiTest {
    private final PelangganDao orang = new PelangganDao();
    private final ProdukDao barang = new ProdukDao();
    private final PenjualanService layanan = new PenjualanService();
    private final LaporanDao laporan = new LaporanDao();
    private final LocalDate akhir = LocalDate.of(2026, 12, 22);
    private final Periode periode = new Periode(akhir.minusDays(2), akhir);
    private final Petugas rani = new Petugas("K1", "Rani", "rani");

    @BeforeAll
    static void cekDatabase() throws Exception {
        try (Connection c = Koneksi.buka()) {
            assertEquals("kopma_pos_uji", c.getCatalog(), "Wajib database uji terpisah");
        }
    }

    private static void perintah(String sql, Object... arg) throws Exception {
        try (Connection c = Koneksi.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < arg.length; i++) ps.setObject(i + 1, arg[i]);
            ps.executeUpdate();
        }
    }

    @Test
    void login() throws Exception {
        PetugasDao dao = new PetugasDao();
        assertEquals("Rani", dao.login("rani", "kopma-rani".toCharArray()).getNama());
        assertThrows(
                IllegalArgumentException.class, () -> dao.login("rani", "salah".toCharArray()));
    }

    @Test
    void crudPelanggan() throws Exception {
        Pelanggan p = new Umum("CTEST", "Lala");
        orang.simpan(p);
        try {
            assertThrows(SQLException.class, () -> orang.simpan(p));
            p.setNama("Lili");
            orang.ubah(p);
            assertEquals("CTEST", orang.cari("Lili", "Umum").get(0).getId());
            assertEquals("C01", orang.cari("Ayu", "Anggota").get(0).getId());
            assertTrue(orang.cari("Ayu", "Umum").isEmpty());
            assertThrows(
                    SQLException.class,
                    () -> orang.ubah(new AnggotaKoperasi("CTEST", "Lili", "M001")));
        } finally {
            orang.hapus("CTEST");
        }
        assertTrue(orang.cari("CTEST").isEmpty());
    }

    @Test
    void pendaftaranBersamaan() throws Exception {
        Umum a = new Umum("CTEST1", "Anisa"), b = new Umum("CTEST2", "Nanda");
        orang.simpan(a);
        var kasir = Executors.newFixedThreadPool(2);
        try {
            var mulai = new CyclicBarrier(2);
            var satu =
                    kasir.submit(
                            () -> {
                                mulai.await();
                                return orang.daftar(a, false);
                            });
            var dua =
                    kasir.submit(
                            () -> {
                                mulai.await();
                                return orang.daftar(b, true);
                            });
            var nomor =
                    Set.of(
                            satu.get(10, TimeUnit.SECONDS).getNoAnggota(),
                            dua.get(10, TimeUnit.SECONDS).getNoAnggota());
            assertEquals(Set.of("M006", "M007"), nomor);
            var terdaftar = orang.cari("CTEST1", "Anggota").get(0);
            assertEquals(500, terdaftar.hitungDiskon(angka("10000")).intValueExact());
            assertThrows(IllegalArgumentException.class, () -> orang.daftar(a, false));
            assertThrows(IllegalArgumentException.class, () -> orang.ubah(a, a));
            assertEquals(terdaftar.getNoAnggota(), orang.cari("CTEST1").get(0).getNoAnggota());
        } finally {
            kasir.shutdownNow();
            perintah("DELETE FROM pelanggan WHERE id IN (?,?)", a.getId(), b.getId());
        }
    }

    @Test
    void fotoProdukTersimpanSaatGantiNama(@org.junit.jupiter.api.io.TempDir Path dir)
            throws Exception {
        Path file = dir.resolve("foto.png");
        try (var in = getClass().getResourceAsStream("/tas.png")) {
            Files.copy(in, file);
        }
        byte[] data = FotoProduk.siapkan(file);
        var p = new ProdukSatuan("PFOTO", "Contoh", angka("1000"), angka("4"), angka("1"));
        p.setFoto(data);
        barang.simpan(p);
        try {
            Files.writeString(file, "bukan gambar");
            assertThrows(IllegalArgumentException.class, () -> FotoProduk.siapkan(file));
            Produk ada = barang.cari("PFOTO").get(0);
            ada.setNama("Nama baru");
            barang.ubah(ada);
            assertArrayEquals(data, barang.cari("PFOTO").get(0).getFoto());
            ada.setFoto(new byte[0]);
            barang.ubah(ada);
            assertEquals(0, barang.cari("PFOTO").get(0).getFoto().length);
        } finally {
            barang.hapus("PFOTO");
        }
    }

    @Test
    void crudProduk() throws Exception {
        Produk p = new ProdukSatuan("PTEST", "Tes", angka("400"), angka("3"), angka("1"));
        barang.simpan(p);
        try {
            p.setStok(angka("5"));
            barang.ubah(p, angka("3"));
            assertEquals("5", desimal(barang.cari("PTEST", "pcs").get(0).getStok()));
            assertThrows(IllegalArgumentException.class, () -> barang.ubah(p, angka("3")));
            assertThrows(SQLException.class, () -> barang.hapus("P01"));
            assertThrows(
                    IllegalArgumentException.class,
                    () ->
                            barang.ubah(
                                    new ProdukTimbang(
                                            "P01", "Ganti", angka("10"), angka("1"), angka("1"))));
        } finally {
            barang.hapus("PTEST");
        }
        assertTrue(barang.cari("PTEST").isEmpty());
    }

    @Test
    void riwayatHarga() throws Exception {
        Produk buku = barang.cari("P01").get(0);
        try {
            buku.setHarga(angka("7000"));
            barang.ubah(buku);
            Laporan struk = laporan.struk("PJ-001");
            assertEquals("Rp5.000", struk.data().get(0).isi()[2]);
            assertTrue(struk.catatan().toString().contains("Rp20.900"));
        } finally {
            buku.setHarga(angka("5000"));
            barang.ubah(buku);
        }
    }

    @Test
    void grafikDanTanggal() throws Exception {
        Periode hari = new Periode(akhir, akhir);
        var struk = laporan.riwayat(hari);
        assertEquals(4, struk.size());
        assertEquals(78150, struk.stream().mapToLong(s -> s.neto().longValueExact()).sum());
        var jam = laporan.kelompok(hari, true);
        assertEquals(5, jam.size());
        assertEquals(0, jam.get(2).struk());
        assertEquals(2, jam.get(4).struk());
        assertEquals(31350, jam.get(4).neto().intValueExact());
        assertTrue(laporan.riwayat(new Periode(akhir.plusDays(1), akhir.plusDays(1))).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new Periode(akhir, akhir.minusDays(1)));
    }

    @Test
    void cekSepuluhPdf() throws Exception {
        String[] target = {
            "20.900",
            "225.450",
            "1.000",
            "6.550",
            "232.000",
            "3 produk",
            "50,00%",
            "0 struk bermasalah",
            "41,67%",
            "250"
        };
        for (int i = 0; i < 10; i++) {
            Laporan l =
                    i == 0
                            ? laporan.struk("PJ-001")
                            : laporan.rekap(
                                    i,
                                    i == 2 ? new Periode(akhir, akhir) : periode,
                                    "K1",
                                    angka("100000"),
                                    angka("158150"));
            if (i == 1) {
                assertEquals(6, l.data().size());
                assertEquals("Rp46.550", l.data().get(0).isi()[4]);
                assertEquals(3, l.nomor(0).size());
            }
            if (i == 2) assertTrue(l.catatan().toString().contains("−Rp1.000"));
            if (i == 4) assertTrue(l.catatan().toString().contains("33 pcs     4,25 kg"));
            if (i == 5) assertEquals(7, l.data().size());
            if (i == 9) assertEquals("−Rp250", l.data().get(2).isi()[3]);
            byte[] pdf = Pdf.buat(l, "Rani");
            try (var doc = Loader.loadPDF(pdf)) {
                String teks = new PDFTextStripper().getText(doc);
                assertTrue(teks.contains(target[i]), teks);
            }
            Path dir = Files.createDirectories(Path.of("target", "laporan"));
            Files.write(dir.resolve((i == 0 ? "L1" : "L2-0" + i) + " " + l.judul() + ".pdf"), pdf);
        }
    }

    @Test
    void salahKembali() throws Exception {
        try {
            perintah("UPDATE penjualan SET kembali=3100 WHERE no='PJ-001'");
            var audit = laporan.rekap(7, periode, null, null, null);
            assertEquals(1, audit.data().size());
            assertEquals("−Rp1.000", audit.data().get(0).isi()[4]);
        } finally {
            perintah("UPDATE penjualan SET kembali=4100 WHERE no='PJ-001'");
        }
    }

    private Penjualan keranjang() throws Exception {
        Penjualan j = new Penjualan(orang.cari("C01").get(0), rani);
        j.tambahDetail(barang.cari("P01").get(0), angka("2"));
        j.tambahDetail(barang.cari("P05").get(0), angka("0,75"));
        j.setTunai(angka("25000"));
        return j;
    }

    @Test
    void pelangganNonaktifTidakBisaMembayarKeranjangLama() throws Exception {
        Penjualan lama = keranjang();
        String nomor = lama.getPelanggan().getNoAnggota();
        var stok = barang.cari("P01").get(0).getStok();
        orang.ubahStatus("C01", false);
        try {
            var p = orang.cari("C01", "Anggota").get(0);
            assertFalse(p.isAktif());
            assertEquals(nomor, p.getNoAnggota());
            assertTrue(orang.cariAktif().stream().noneMatch(x -> x.getId().equals("C01")));
            assertThrows(IllegalArgumentException.class, () -> orang.ubahStatus("C01", false));
            var e = assertThrows(IllegalArgumentException.class, () -> layanan.simpan(lama));
            assertTrue(e.getMessage().contains("nonaktif"));
            assertFalse(new PenjualanDao().tersimpan(lama));
            assertEquals(stok, barang.cari("P01").get(0).getStok());
            assertTrue(laporan.struk("PJ-001").catatan().toString().contains("Rp20.900"));
            assertTrue(
                    laporan.rekap(1, periode, null, null, null)
                            .catatan()
                            .toString()
                            .contains("Rp225.450"));
        } finally {
            orang.ubahStatus("C01", true);
        }
        assertTrue(orang.cariAktif().stream().anyMatch(p -> nomor.equals(p.getNoAnggota())));
    }

    @Test
    void rollbackDetailKedua() throws Exception {
        Penjualan j = keranjang();
        perintah(
                "CREATE TRIGGER gagal_uji BEFORE INSERT ON detail_penjualan FOR EACH ROW BEGIN IF"
                        + " NEW.produk_id='P05' THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Uji"
                        + " kedua'; END IF; END");
        try {
            SQLException e = assertThrows(SQLException.class, () -> layanan.simpan(j));
            assertEquals("45000", e.getSQLState());
            assertEquals("2", desimal(barang.cari("P01").get(0).getStok()));
            assertEquals("0,75", desimal(barang.cari("P05").get(0).getStok()));
            try (Connection c = Koneksi.buka();
                    PreparedStatement ps =
                            c.prepareStatement(
                                    "SELECT (SELECT COUNT(*) FROM penjualan WHERE no=?)+(SELECT"
                                            + " COUNT(*) FROM detail_penjualan WHERE no=?)")) {
                ps.setString(1, j.getNo());
                ps.setString(2, j.getNo());
                try (ResultSet r = ps.executeQuery()) {
                    assertTrue(r.next());
                    assertEquals(0, r.getInt(1));
                }
            }
        } finally {
            perintah("DROP TRIGGER gagal_uji");
        }
    }

    @Test
    @Order(100)
    void duaKasir() throws Exception {
        Penjualan a = keranjang(), b = keranjang();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Boolean>> tugas = new ArrayList<>();
            for (Penjualan j : List.of(a, b))
                tugas.add(
                        () -> {
                            try {
                                layanan.simpan(j);
                                return new PenjualanDao().tersimpan(j);
                            } catch (IllegalArgumentException gagal) {
                                return false;
                            }
                        });
            var hasil = pool.invokeAll(tugas);
            assertNotEquals(hasil.get(0).get(), hasil.get(1).get());
            assertEquals("0", desimal(barang.cari("P01").get(0).getStok()));
            assertEquals("0", desimal(barang.cari("P05").get(0).getStok()));
        } finally {
            pool.shutdown();
            perintah("DELETE FROM detail_penjualan WHERE no IN (?,?)", a.getNo(), b.getNo());
            perintah("DELETE FROM penjualan WHERE no IN (?,?)", a.getNo(), b.getNo());
            perintah("UPDATE produk SET stok=2 WHERE id='P01'");
            perintah("UPDATE produk SET stok=0.75 WHERE id='P05'");
        }
    }
}
