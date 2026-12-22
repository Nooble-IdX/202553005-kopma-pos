package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.util.Tema.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.*;
import id.kopma.model.Petugas;
import id.kopma.service.*;

import net.miginfocom.swing.MigLayout;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.swing.*;

final class FormLaporan extends JPanel {
    private final Petugas kasir;
    private final Pemuatan pemuatan;
    private final LaporanDao dao = new LaporanDao();
    private final JComboBox<String> jenis = new JComboBox<>();
    private final JComboBox<Petugas> petugas = new JComboBox<>();
    private final JTextField nomor = new JTextField();
    private final KolomRupiah modal = new KolomRupiah(), fisik = new KolomRupiah();
    private final JSpinner awal = tanggal(LocalDate.now(WIB).minusDays(2)),
            akhir = tanggal(LocalDate.now(WIB));
    private final JPanel parameter = panel("[][][][]");
    private final JLabel judul = sub("Hasil laporan"),
            periode = info(""),
            kode = label("", 14, true, HIJAU),
            petunjuk = info("Pilih filter lalu tekan Tampilkan.");
    private final JTable tabel = tabel();
    private final DefaultListModel<String> nomorStruk = new DefaultListModel<>();
    private final JList<String> daftar = new JList<>(nomorStruk), catatan = new JList<>();
    private final JScrollPane ringkas = new JScrollPane(catatan);
    private final JPanel tautan = kaca("[grow,fill]"), aksi = panel("push[][][]");
    private final JButton buka = aksi("Buka struk", this::buka);
    private Laporan hasil;

    FormLaporan(Petugas kasir, Pemuatan pemuatan) {
        super(
                new MigLayout(
                        "insets 0,fill,gap 14 12", "[grow,fill][216!,fill]", "[][][grow,fill][]"));
        this.kasir = kasir;
        this.pemuatan = pemuatan;
        setOpaque(false);
        add(judul("Laporan"), "span,wrap");
        JPanel filter = panel("[]10[grow,fill]10[]");
        for (int i = 0; i < Laporan.JUDUL.length; i++)
            jenis.addItem((i == 0 ? "L1" : "L2-0" + i) + "   " + Laporan.JUDUL[i]);
        jenis.setSelectedIndex(1);
        jenis.addActionListener(e -> parameter());
        filter.add(bidang("Jenis laporan", jenis), "w 295!");
        filter.add(parameter, "wmin 0");
        parameter.setLayout(new MigLayout("insets 0,gap 9 0", "[][][][]"));
        filter.add(tombol("Tampilkan", null, true, this::tampilkan), "h 40!,aligny bottom");
        add(filter, "span,wrap");
        JPanel utama = kertas("[grow,fill][]");
        JPanel kop = panel("[]10[grow,fill][]");
        kop.setLayout(new MigLayout("insets 0,gap 10 0,fillx", "[][grow,fill][]"));
        kop.add(
                new JLabel(
                        new ImageIcon(
                                gambar("tas")
                                        .getScaledInstance(38, 38, java.awt.Image.SCALE_SMOOTH))),
                "spany 2");
        kop.add(label("KOPMA POS", 17, true, HUTAN));
        kop.add(kode, "right,wrap");
        kop.add(info("Koperasi Mahasiswa Universitas Muria Kudus"), "wmin 0");
        kop.add(periode, "right,wrap");
        utama.add(kop, "span,growx,wrap 5");
        JSeparator garis = new JSeparator();
        garis.setForeground(HIJAU);
        utama.add(garis, "span,growx,wrap 4");
        utama.add(judul, "span,wrap 7");
        tabel.putClientProperty("laporan", true);
        utama.add(gulir(tabel), "span,pushy,grow,hmin 55,wrap");
        catatan.setFont(TEBAL);
        catatan.setForeground(HIJAU);
        tabel.setRowHeight(38);
        catatan.setFixedCellHeight(29);
        catatan.setCellRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public java.awt.Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean selected,
                            boolean focus) {
                        String s = value.toString();
                        boolean kurang = s.startsWith("Selisih   −");
                        boolean total = s.startsWith("Total   ") || s.startsWith("Selisih   ");
                        super.getListCellRendererComponent(list, s, index, false, false);
                        setHorizontalAlignment(total ? RIGHT : LEFT);
                        setForeground(kurang ? STOK : total ? KUNING : HUTAN);
                        setBackground(kurang ? PERINGATAN : total ? HUTAN : LATAR);
                        setBorder(
                                BorderFactory.createCompoundBorder(
                                        BorderFactory.createMatteBorder(
                                                0,
                                                4,
                                                0,
                                                0,
                                                kurang ? JINGGA : total ? KUNING : PUDAR),
                                        BorderFactory.createEmptyBorder(0, 10, 0, 14)));
                        setToolTipText(s);
                        return this;
                    }
                });
        ringkas.setBorder(BorderFactory.createEmptyBorder());
        utama.add(ringkas, "span,growx,h 29:pref:116,wmin 0,hidemode 3,wrap");
        utama.add(petunjuk, "span");
        add(utama, "wmin 0");
        tautan.add(sub("Struk terkait", "receipt-text"), "wrap");
        tautan.add(Dekorasi.sobekan(), "growx,h 4!,wrap");
        daftar.setOpaque(false);
        daftar.setCellRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public java.awt.Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean selected,
                            boolean focus) {
                        super.getListCellRendererComponent(list, value, index, selected, focus);
                        setOpaque(selected);
                        setIcon(ikon("receipt-text"));
                        setIconTextGap(8);
                        setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));
                        return this;
                    }
                });
        daftar.setFixedCellHeight(40);
        daftar.setSelectionForeground(HUTAN);
        daftar.setFont(TEBAL);
        daftar.setForeground(HIJAU);
        daftar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        daftar.setSelectionBackground(MENTEGA);
        JScrollPane nomorGulir = new JScrollPane(daftar);
        nomorGulir.setOpaque(false);
        nomorGulir.getViewport().setOpaque(false);
        nomorGulir.setBorder(BorderFactory.createEmptyBorder());
        tautan.add(nomorGulir, "grow,pushy,hmin 40,wrap");
        tautan.add(Dekorasi.sobekan(), "growx,h 4!,wrap");
        tautan.add(buka, "h 40!");
        add(tautan, "wrap");
        aksi.add(aksi("Pratinjau", () -> Pratinjau.buka(this, hasil, kasir)));
        aksi.add(
                tombol(
                        "Cetak",
                        "printer",
                        false,
                        () ->
                                proses(
                                        this,
                                        () -> Pdf.buat(hasil, kasir.getNama()),
                                        pdf -> Pratinjau.cetak(this, pdf))));
        aksi.add(
                tombol(
                        "Ekspor PDF",
                        "file-down",
                        true,
                        () ->
                                proses(
                                        this,
                                        () -> Pdf.buat(hasil, kasir.getNama()),
                                        pdf -> Pratinjau.ekspor(this, pdf, hasil.judul()))));
        add(aksi, "span,growx");
        tabel.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            if (!e.getValueIsAdjusting()) tautkan();
                        });
        daftar.addListSelectionListener(e -> buka.setEnabled(daftar.getSelectedIndex() >= 0));
        parameter();
    }

    void muat() {
        if (petugas.getItemCount() == 0) {
            pemuatan.baca(
                    this,
                    () -> new PetugasDao().semua(),
                    semua -> {
                        for (var p : semua) {
                            petugas.addItem(p);
                            if (p.getId().equals(kasir.getId())) petugas.setSelectedItem(p);
                        }
                        muatRekap();
                    });
        } else muatRekap();
    }

    private void muatRekap() {
        if (jenis.getSelectedIndex() != 0) {
            try {
                tampilkan();
            } catch (IllegalArgumentException e) {
                pesan(this, e);
            }
        }
    }

    private void parameter() {
        parameter.removeAll();
        int i = jenis.getSelectedIndex();
        if (i == 0) parameter.add(bidang("Nomor struk", nomor), "w 244!");
        else if (i == 2) {
            parameter.add(bidang("Tanggal", akhir), "w 140!");
            parameter.add(bidang("Petugas", petugas), "w 110!");
            parameter.add(bidang("Modal (Rp)", modal), "w 119!");
            parameter.add(bidang("Kas fisik (Rp)", fisik), "w 125!");
        } else {
            parameter.add(bidang("Tanggal awal", awal), "w 155!");
            parameter.add(bidang("Tanggal akhir", akhir), "w 155!");
        }
        hasil = null;
        isi(tabel, new Object[0][], "Hasil");
        catatan.setListData(new String[0]);
        ringkas.setVisible(false);
        kode.setText(i == 0 ? "L1" : "L2-0" + i);
        judul.setText(Laporan.JUDUL[i]);
        periode.setText("");
        petunjuk.setText("Pilih filter lalu tekan Tampilkan.");
        aksi.setVisible(false);
        tautkan();
        parameter.revalidate();
        parameter.repaint();
    }

    private BigDecimal uangOpsional(KolomRupiah t) {
        return t.getText().isBlank() ? null : t.nilai();
    }

    private void tampilkan() {
        int i = jenis.getSelectedIndex();
        String no = nomor.getText();
        if (i == 0) {
            pemuatan.baca(this, () -> dao.struk(no), this::hasil);
            return;
        }
        LocalDate tgl = tanggal(akhir);
        var p = new LaporanDao.Periode(i == 2 ? tgl : tanggal(awal), tgl);
        Petugas pilih = (Petugas) petugas.getSelectedItem();
        BigDecimal m = i == 2 ? uangOpsional(modal) : null, f = i == 2 ? uangOpsional(fisik) : null;
        pemuatan.baca(
                this,
                () -> dao.rekap(i, p, pilih == null ? null : pilih.getId(), m, f),
                this::hasil);
    }

    private void hasil(Laporan l) {
        hasil = l;
        judul.setText(l.judul());
        kode.setText(l.kode());
        periode.setText(l.periode());
        Object[][] data = new Object[l.data().size()][];
        for (int i = 0; i < data.length; i++) data[i] = l.data().get(i).isi();
        isi(tabel, data, l.kolom());
        catatan.setListData(l.catatan().toArray(String[]::new));
        ringkas.setPreferredSize(new java.awt.Dimension(100, 29 * Math.min(4, l.catatan().size())));
        ringkas.setVisible(!l.catatan().isEmpty());
        if (!l.catatan().isEmpty()) catatan.ensureIndexIsVisible(0);
        if (data.length > 0) tabel.setRowSelectionInterval(0, 0);
        petunjuk.setText(
                data.length == 0 && l.jenis() != 7
                        ? "Tidak ada data. Coba periode lain."
                        : kasir.getNama() + "   /   " + l.dibuat() + "   /   Rupiah (IDR)");
        tautkan();
        aksi.setVisible(true);
    }

    private void tautkan() {
        nomorStruk.clear();
        int i = tabel.getSelectedRow();
        if (hasil != null && i >= 0 && i < hasil.data().size())
            for (String no : hasil.nomor(i)) nomorStruk.addElement(no);
        if (!nomorStruk.isEmpty()) daftar.setSelectedIndex(0);
        buka.setEnabled(!nomorStruk.isEmpty());
    }

    private void buka() {
        if (daftar.getSelectedValue() != null)
            Pratinjau.struk(this, daftar.getSelectedValue(), kasir);
    }
}
