package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.util.Tema.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.*;
import id.kopma.dao.LaporanDao.*;
import id.kopma.model.*;

import net.miginfocom.swing.MigLayout;

import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

final class Beranda extends JPanel {
    private final Pemuatan pemuatan;
    private final LaporanDao dao = new LaporanDao();
    private final JSpinner tanggal = tanggal(LocalDate.now(WIB));
    private final JLabel hari = judul("Penjualan"),
            judulStruk = sub("Daftar struk", "receipt-text"),
            waktu = info(""),
            judulGrafik = sub("Penjualan neto", "chart-no-axes-column");
    private final JLabel[] angka = new JLabel[4];
    private final JTable tabel = tabel(), stok = tabel();
    private final JButton satu = aksi("1 hari", () -> periode(false)),
            tiga = aksi("3 hari", () -> periode(true));
    private final PanelGrafikPenjualan grafik = new PanelGrafikPenjualan(this::saring);
    private final JButton semua = aksi("Tampilkan semua", () -> grafik.pilih(-1));
    private final JCheckBox gerak = new JCheckBox("Animasi", Efek.aktif());
    private List<Ringkas> daftar = List.of();
    private final List<Ringkas> terlihat = new ArrayList<>();
    private boolean panjang;

    private record Data(List<Ringkas> struk, List<Kelompok> grafik, List<Produk> rendah) {}

    Beranda(Petugas kasir, Runnable jual, Runnable produk, Pemuatan pemuatan) {
        super(
                new MigLayout(
                        "insets 0,gap 14 12,fill",
                        "[grow,fill][34%,fill]",
                        "[] [96!] [218:232:300,grow,fill] [130:250:inf,grow,fill]"));
        setOpaque(false);
        this.pemuatan = pemuatan;
        JPanel atas = panel("[]push[][][]");
        atas.add(hari);
        atas.add(Kaca.isian(tanggal), "w 148!,h 40!");
        atas.add(tombol("Muat", "rotate-cw", false, this::muat), "h 39!");
        atas.add(tombol("Penjualan baru", "plus", true, jual), "h 41!,w 180!");
        add(atas, "span,wrap");
        JPanel ringkas =
                Dekorasi.pita(
                        "insets 10 24 10 192,fill,gap 21 0",
                        "[grow,fill,sg][][grow,fill,sg][][grow,fill,sg][][grow,fill,sg]");
        ringkas.putClientProperty("toko", true);
        String[] teks = {"Penjualan neto", "Struk lunas", "Diskon anggota", "Stok perlu dicek"};
        String[] ikon = {
            "wallet-light", "receipt-text-light", "badge-percent-light", "package-search-light"
        };
        for (int i = 0; i < 4; i++) {
            JPanel item = panel("[grow]");
            JLabel keterangan = label(teks[i], 15, false, TEKS_PITA);
            keterangan.setIcon(ikon(ikon[i]));
            keterangan.setIconTextGap(8);
            item.add(keterangan, "wrap 5");
            angka[i] = label("—", 29, true, i == 0 ? KUNING : KERTAS);
            item.add(angka[i]);
            ringkas.add(item, "growx");
            if (i < 3) {
                JSeparator garis = new JSeparator(SwingConstants.VERTICAL);
                garis.setForeground(SEKAT);
                ringkas.add(garis, "h 50!");
            }
        }
        add(ringkas, "span,grow,wrap");
        JPanel plot = kertas("[grow,fill][][][]");
        plot.add(judulGrafik);
        gerak.setForeground(REDUP);
        gerak.setToolTipText("Gerakan grafik, transisi menu, dan kilau total pembayaran");
        gerak.addActionListener(e -> Efek.atur(gerak.isSelected()));
        plot.add(gerak);
        plot.add(satu);
        plot.add(tiga, "wrap");
        plot.add(grafik, "span,grow,pushy,hmin 85");
        add(plot);
        JPanel cek = kertas("[grow,fill][]");
        cek.add(sub("Cek persediaan", "triangle-alert"));
        cek.add(aksi("Produk", produk), "wrap");
        cek.add(gulir(stok), "span,grow,pushy,hmin 40");
        add(cek, "wrap");
        stok.setRowHeight(32);
        tabel.setRowHeight(33);
        JPanel daftarStruk = kertas("[grow,fill][][]");
        daftarStruk.add(judulStruk);
        daftarStruk.add(waktu);
        daftarStruk.add(semua, "hidemode 2,wrap");
        daftarStruk.add(gulir(tabel), "cell 0 1 3 1,grow,pushy,hmin 50");
        add(daftarStruk, "span,grow");
        bukaBaris(tabel, i -> Pratinjau.struk(this, terlihat.get(i).no(), kasir));
        tanggal.getAccessibleContext().setAccessibleName("Tanggal akhir beranda");
        tanggal.addChangeListener(e -> SwingUtilities.invokeLater(this::muat));
    }

    private void periode(boolean tigaHari) {
        panjang = tigaHari;
        muat();
    }

    private Data ambilData(Periode p, boolean perJam) throws java.sql.SQLException {
        List<Produk> rendah = new ArrayList<>();
        for (Produk item : new ProdukDao().cariSemua()) {
            if (item.getStok().compareTo(item.getStokMin()) <= 0) rendah.add(item);
        }
        return new Data(dao.riwayat(p), dao.kelompok(p, perJam), rendah);
    }

    void muat() {
        if (!isShowing()) return;
        LocalDate akhir = tanggal(tanggal);
        Periode p = new Periode(panjang ? akhir.minusDays(2) : akhir, akhir);
        satu.setBackground(panjang ? KERTAS : MINT);
        tiga.setBackground(panjang ? MINT : KERTAS);
        satu.putClientProperty("menuAktif", !panjang);
        tiga.putClientProperty("menuAktif", panjang);
        boolean perJam = !panjang;
        pemuatan.baca(
                this,
                () -> ambilData(p, perJam),
                data -> {
                    daftar = data.struk();
                    hari.setText(
                            panjang
                                    ? p.toString()
                                    : akhir.format(
                                            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID)));
                    waktu.setText(
                            "Semua kasir   /   Diperbarui "
                                    + LocalTime.now(WIB)
                                            .format(DateTimeFormatter.ofPattern("HH:mm"))
                                    + " WIB");
                    BigDecimal neto = BigDecimal.ZERO, diskon = BigDecimal.ZERO;
                    for (var s : daftar) {
                        neto = neto.add(s.neto());
                        diskon = diskon.add(s.diskon());
                    }
                    angka[0].setText(rp(neto));
                    angka[1].setText(String.valueOf(daftar.size()));
                    angka[2].setText(rp(diskon));
                    angka[3].setText(data.rendah().size() + " produk");
                    for (JLabel nilai : angka) {
                        int panjangTeks = nilai.getText().length();
                        nilai.setFont(
                                TEBAL.deriveFont(
                                        panjangTeks > 15 ? 15f : panjangTeks > 11 ? 21f : 29f));
                        nilai.setToolTipText(nilai.getText());
                    }
                    Object[][] rows = new Object[data.rendah().size()][3];
                    for (int i = 0; i < rows.length; i++) {
                        Produk x = data.rendah().get(i);
                        String unit = " " + x.getSatuan();
                        rows[i] =
                                new Object[] {
                                    new Ui.NamaProduk(x),
                                    desimal(x.getStok()) + unit,
                                    desimal(x.getStokMin()) + unit
                                };
                    }
                    isi(stok, rows, "Produk", "Sisa", "Batas");
                    stok.getColumnModel().getColumn(0).setMinWidth(137);
                    stok.getColumnModel().getColumn(1).setMinWidth(87);
                    judulGrafik.setText(panjang ? "Neto per hari" : "Neto per jam");
                    grafik.tampil(data.grafik(), gerak.isSelected());
                    saring(null);
                },
                e -> {
                    waktu.setText("Gagal memperbarui. Pilih Muat.");
                    pesan(this, e);
                });
    }

    private void saring(Kelompok filter) {
        terlihat.clear();
        BigDecimal total = BigDecimal.ZERO;
        for (var s : daftar) {
            String kunci =
                    panjang
                            ? s.waktu().toLocalDate().toString()
                            : String.valueOf(s.waktu().getHour());
            if (filter == null || kunci.equals(filter.kunci())) {
                terlihat.add(s);
                total = total.add(s.neto());
            }
        }
        Object[][] rows = new Object[terlihat.size()][6];
        for (int i = 0; i < rows.length; i++) {
            var s = terlihat.get(i);
            rows[i] =
                    new Object[] {
                        s.no(),
                        WAKTU.format(s.waktu()),
                        s.kasir(),
                        s.pelanggan(),
                        rp(s.diskon()),
                        rp(s.neto())
                    };
        }
        semua.setVisible(filter != null);
        judulStruk.setText(
                filter == null
                        ? (terlihat.isEmpty() ? "Belum ada penjualan" : "Daftar struk")
                        : filter.label()
                                + "   /   "
                                + terlihat.size()
                                + " struk   /   "
                                + rp(total));
        isi(tabel, rows, "Nomor", "Waktu WIB", "Kasir", "Pelanggan", "Diskon", "Neto");
        tabel.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(135);
    }
}
