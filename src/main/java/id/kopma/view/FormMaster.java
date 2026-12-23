package id.kopma.view;

import static id.kopma.util.Tema.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.Dao;

import net.miginfocom.swing.MigLayout;

import java.sql.SQLException;
import java.util.List;

import javax.swing.*;

abstract class FormMaster<T> extends JPanel {
    private final Dao<T> dao;
    private final Pemuatan pemuatan;
    private final String namaMaster;
    private final String[] kolom;
    private final JTable tabel = tabel();
    private final JTextField cari = new JTextField();
    private final JComboBox<String> filter;
    private final JLabel status = info(""), judulForm = sub("");
    private final JTextArea peringatan = new JTextArea();
    private final JButton hapus = tombol("Hapus", "trash-2", false, this::hapus);
    protected final JPanel form = kaca("[40%,fill][grow,fill]");
    protected final JTextField kode = new JTextField(), nama = new JTextField();
    protected final JComboBox<String> jenis;
    private List<T> data = List.of();
    private T terpilih;
    private boolean aturFilter;

    FormMaster(Pemuatan pemuatan, String master, Dao<T> dao, String[] pilihan, String... kolom) {
        super(
                new MigLayout(
                        "insets 0,fill,gap 14 14",
                        "[grow,fill][375:398:430,fill]",
                        "[] [grow,fill]"));
        setOpaque(false);
        this.dao = dao;
        this.pemuatan = pemuatan;
        namaMaster = master;
        this.kolom = kolom;
        tabel.setRowHeight(52);
        judulForm.setIcon(ikon(master.equals("pelanggan") ? "contact" : "package-open"));
        judulForm.setIconTextGap(10);
        add(judul("Data " + master), "span,wrap");
        JPanel daftar = kertas("[grow,fill][][][]");
        filter = new JComboBox<>();
        filter.addItem("Semua jenis");
        for (String x : pilihan) filter.addItem(x);
        jenis = new JComboBox<>(pilihan);
        cari.putClientProperty("JTextField.leadingIcon", ikon("search"));
        cari.putClientProperty("JTextField.placeholderText", "Kode atau nama");
        cari.getAccessibleContext().setAccessibleName("Cari berdasarkan kode atau nama");
        filter.getAccessibleContext().setAccessibleName("Filter jenis");
        daftar.add(Kaca.isian(cari), "wmin 100,h 40!");
        daftar.add(Kaca.isian(filter), "h 40!");
        daftar.add(aksi("Cari", this::muat), "h 40!");
        daftar.add(
                tombol(
                        "Tambah",
                        "plus",
                        true,
                        () -> {
                            kosong();
                            kode.requestFocusInWindow();
                        }),
                "h 40!,wrap 15");
        daftar.add(gulir(tabel), "span,grow,pushy,wrap");
        daftar.add(status, "span");
        add(daftar, "wmin 0");
        add(form);
        form.add(judulForm, "span,wrap 12");
        form.add(Dekorasi.sobekan(), "span,growx,h 4!,wrap");
        form.add(bidang("Kode", kode), "wmin 112");
        form.add(bidang("Nama " + master, nama), "growx,pushx,wmin 130,wrap");
        cari.addActionListener(e -> muat());
        filter.addActionListener(
                e -> {
                    if (!aturFilter) muat();
                });
        tabel.getSelectionModel()
                .addListSelectionListener(
                        e -> {
                            int i = tabel.getSelectedRow();
                            if (!e.getValueIsAdjusting() && i >= 0) {
                                terpilih = data.get(i);
                                kode.setEditable(false);
                                hapus.setEnabled(true);
                                judulForm.setText("Ubah " + master);
                                peringatan.setText(" ");
                                tampilkan(terpilih);
                            }
                        });
    }

    protected final void akhir(String catatan) {
        JLabel panduan = info(catatan);
        form.add(panduan, "span,wrap");
        peringatan.setEditable(false);
        peringatan.setFocusable(false);
        peringatan.setOpaque(false);
        peringatan.setLineWrap(true);
        peringatan.setWrapStyleWord(true);
        peringatan.setForeground(SALAH);
        peringatan.setFont(BIASA);
        peringatan.setBorder(BorderFactory.createEmptyBorder());
        form.add(peringatan, "span,growx,wmin 0,h 65!,wrap,pushy,aligny top");
        JPanel tombol = panel("[]push[][]");
        hapus.setForeground(SALAH);
        tombol.add(hapus, "h 40!");
        tombol.add(aksi("Batal", this::kosong), "h 40!");
        tombol.add(tombol("Simpan", "arrow-up-right", true, this::simpan), "h 41!");
        form.add(tombol, "span,growx");
        kosong();
    }

    protected abstract Object[] baris(T p);

    protected boolean perluDicek(T item) {
        return false;
    }

    protected abstract void tampilkan(T p);

    protected abstract T baca();

    protected void ubah(T lama, T baru) throws SQLException {
        dao.ubah(baru);
    }

    private void kosong() {
        tabel.clearSelection();
        terpilih = null;
        kode.setEditable(true);
        kode.setText("");
        nama.setText("");
        jenis.setSelectedIndex(0);
        hapus.setEnabled(false);
        peringatan.setText(" ");
        judulForm.setText("Tambah " + namaMaster);
        tampilkan(null);
    }

    void muat() {
        muat(null);
    }

    protected final void muat(String pesanSukses) {
        String teks = cari.getText().strip(), pilihan = (String) filter.getSelectedItem();
        boolean semua = filter.getSelectedIndex() == 0;
        status.setText("Memuat " + namaMaster + "…");
        pemuatan.baca(
                this,
                () -> semua ? dao.cari(teks) : dao.cari(teks, pilihan),
                hasil -> {
                    data = hasil;
                    Object[][] isi = new Object[data.size()][];
                    java.util.Set<Object> rendah = new java.util.HashSet<>();
                    for (int i = 0; i < data.size(); i++) {
                        isi[i] = baris(data.get(i));
                        if (perluDicek(data.get(i))) rendah.add(isi[i][0]);
                    }
                    tabel.putClientProperty("stokRendah", rendah);
                    isi(tabel, isi, kolom);
                    aturKolom();
                    kosong();
                    status.setText(
                            data.isEmpty()
                                    ? "Data tidak ditemukan. Ubah pencarian atau pilih Tambah."
                                    : data.size()
                                            + " "
                                            + namaMaster
                                            + (rendah.isEmpty()
                                                    ? "   /   Pilih baris untuk mengubah data."
                                                    : "   /   " + rendah.size() + " perlu dicek"));
                    status.setIcon(ikon(rendah.isEmpty() ? "notebook-tabs" : "triangle-alert"));
                    if (pesanSukses != null) status.setText(pesanSukses);
                },
                e -> {
                    status.setText("Gagal memuat data. Pilih Cari untuk mencoba lagi.");
                    pesan(this, e);
                });
    }

    private void aturKolom() {
        for (int i = 0; i < kolom.length; i++) {
            var c = tabel.getColumnModel().getColumn(i);
            int lebar =
                    switch (kolom[i]) {
                        case "Kode", "Stok" -> 58;
                        case "Nama produk", "Nama pelanggan" -> 150;
                        case "Status" -> 88;
                        case "Harga" -> 100;
                        case "Minimum" -> 94;
                        case "Satuan" -> 74;
                        default -> 110;
                    };
            c.setPreferredWidth(lebar);
            if (kolom[i].equals("Harga") || kolom[i].equals("Minimum")) c.setMinWidth(94);
        }
    }

    protected final T pilihan() {
        return terpilih;
    }

    protected final void tersimpan(String pesan) {
        cari.setText("");
        aturFilter = true;
        filter.setSelectedIndex(0);
        aturFilter = false;
        muat(pesan);
    }

    protected void simpan() {
        T baru;
        try {
            baru = baca();
        } catch (IllegalArgumentException e) {
            peringatan.setText(e.getMessage());
            if (kode.getText().isBlank()) kode.requestFocusInWindow();
            else if (nama.getText().isBlank()) nama.requestFocusInWindow();
            return;
        }
        T lama = terpilih;
        proses(
                this,
                () -> {
                    if (lama == null) dao.simpan(baru);
                    else ubah(lama, baru);
                    return true;
                },
                ok -> tersimpan("Data " + namaMaster + " tersimpan."));
    }

    private void hapus() {
        String id = kode.getText();
        if (terpilih != null && yakin(this, "Hapus " + namaMaster + " " + id + "?"))
            proses(
                    this,
                    () -> {
                        dao.hapus(id);
                        return true;
                    },
                    ok -> muat());
    }
}
