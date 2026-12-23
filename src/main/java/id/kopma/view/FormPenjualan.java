package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.util.Tema.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.*;
import id.kopma.model.*;
import id.kopma.service.PenjualanService;

import net.miginfocom.swing.MigLayout;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.event.*;

final class FormPenjualan extends JPanel {
    private final Petugas kasir;
    private final Pemuatan pemuatan;
    private final PenjualanService layanan = new PenjualanService();
    private final JComboBox<Pelanggan> pelanggan = new JComboBox<>();
    private final JComboBox<Produk> produk = new JComboBox<>();
    private final JTextField cari = new JTextField(), jumlah = new JTextField("1");
    private final KolomRupiah tunai = new KolomRupiah();
    private final JTable tabel = tabel();
    private final RakProduk rak = new RakProduk(this::pilihProduk);
    private final JPanel cepat = panel("[grow,fill][grow,fill][grow,fill][grow,fill]");
    private final JPanel wadah = new JPanel(new java.awt.CardLayout());
    private final JPanel nominal = Dekorasi.pita("insets 0 16 0 16,fill", "[]push[]");
    private final JLabel stok = info(" "),
            bruto = sub(""),
            diskon = sub(""),
            total = label("Rp0", 32, true, KUNING),
            labelDiskon = info("Diskon"),
            kembali = sub(""),
            labelKembali = info("Kembalian"),
            status = info(" ");
    private final JButton bayar = tombol("Bayar dan buka struk", "banknote", true, this::bayar);
    private final JButton hapus = tombol("Hapus barang", "trash-2", false, this::hapus);
    private final JButton batal = aksi("Batalkan struk", this::batal);
    private List<Produk> katalog = List.of();
    private Penjualan keranjang = new Penjualan();
    private Penjualan tertunda;
    private boolean memuat;

    private record Master(List<Pelanggan> pelanggan, List<Produk> produk) {}

    FormPenjualan(Petugas kasir, Pemuatan pemuatan) {
        super(
                new MigLayout(
                        "insets 0,fill,gap 14 14",
                        "[grow,fill][360:376:410,fill]",
                        "[] [grow,fill]"));
        setOpaque(false);
        this.kasir = kasir;
        this.pemuatan = pemuatan;
        add(judul("Penjualan baru"), "span,wrap");
        JPanel daftar = kertas("[grow,fill][88!,fill][]");
        tabel.setRowHeight(46);
        cari.putClientProperty("JTextField.leadingIcon", ikon("search"));
        cari.putClientProperty(
                "JTextField.placeholderText", "Ketik nama atau kode, misalnya gula atau P05");
        cari.putClientProperty("JTextField.showClearButton", true);
        daftar.add(bidang("Cari produk", cari), "span,wrap");
        daftar.add(rak, "span,growx,h 85!,wmin 0,wrap");
        daftar.add(bidang("Produk", produk), "wmin 170");
        daftar.add(bidang("Jumlah", jumlah));
        daftar.add(tombol("Tambah", "plus", true, this::tambah), "aligny bottom,h 40!,wrap 4");
        daftar.add(stok, "span,wrap 12");
        JLabel kosong = info("Pilih barang di rak atau cari nama atau kode produk.");
        kosong.setHorizontalAlignment(SwingConstants.CENTER);
        kosong.setHorizontalTextPosition(SwingConstants.CENTER);
        kosong.setVerticalTextPosition(SwingConstants.BOTTOM);
        kosong.setIcon(
                new ImageIcon(
                        gambar("keranjang")
                                .getScaledInstance(180, 114, java.awt.Image.SCALE_SMOOTH)));
        wadah.add(kosong, "kosong");
        wadah.add(gulir(tabel), "barang");
        daftar.add(wadah, "span,grow,pushy,hmin 65,wrap");
        daftar.add(status, "wmin 0");
        daftar.add(hapus, "span 2,right,wrap");
        add(daftar, "wmin 0");
        JPanel kas = kaca("[grow,fill][right]");
        kas.setLayout(new MigLayout("insets 16 19 19 19, gap 8 7,fill", "[grow,fill][right]"));
        kas.add(sub("Pembayaran", "receipt-text"), "span,wrap");
        kas.add(Dekorasi.sobekan(), "span,growx,h 4!,wrap");
        kas.add(bidang("Pelanggan", pelanggan), "span,wmin 0,growx,wrap 14");
        kas.add(info("Bruto"));
        kas.add(bruto, "wrap");
        kas.add(labelDiskon);
        kas.add(diskon, "wrap");
        nominal.add(label("Total", 18, true, KERTAS));
        nominal.add(total, "right,gapright 6");
        kas.add(nominal, "span,growx,h 64!,wrap 10");
        tunai.putClientProperty("JTextField.placeholderText", "Contoh: 25000");
        kas.add(bidang("Uang tunai (Rp)", tunai), "span,growx,wrap");
        cepat.setLayout(
                new MigLayout(
                        "insets 0,fillx,gap 3 0", "[grow,fill][grow,fill][grow,fill][grow,fill]"));
        for (int nilai : new int[] {0, 20000, 50000, 100000}) {
            String teks = nilai == 0 ? "Uang pas" : String.format(ID, "%,d", nilai);
            JButton b = aksi(teks, () -> isiTunai(nilai));
            b.setMargin(new java.awt.Insets(4, 3, 4, 3));
            b.setFont(LABEL);
            cepat.add(b, "h 34!");
        }
        kas.add(cepat, "span,growx,wrap 10");
        kas.add(labelKembali);
        kas.add(kembali, "wrap");
        kas.add(Dekorasi.sobekan(), "span,growx,h 4!,wrap");
        kas.add(batal, "span,growx,pushy,aligny bottom,wrap");
        kas.add(bayar, "span,growx,h 46!");
        add(kas);
        produk.addActionListener(
                e -> {
                    Produk pilih = (Produk) produk.getSelectedItem();
                    stok.setText(
                            pilih == null
                                    ? "Produk tidak ditemukan."
                                    : "Tersedia "
                                            + desimal(pilih.getStok())
                                            + " "
                                            + pilih.getSatuan());
                });
        pelanggan.addActionListener(
                e -> {
                    if (!memuat) ringkas();
                });
        tabel.getSelectionModel()
                .addListSelectionListener(e -> hapus.setEnabled(tabel.getSelectedRow() >= 0));
        pantau(cari, this::saring);
        pantau(tunai, this::ringkas);
        cari.addActionListener(
                e -> {
                    if (produk.getSelectedItem() == null) return;
                    jumlah.selectAll();
                    jumlah.requestFocusInWindow();
                });
        jumlah.addActionListener(
                e -> {
                    try {
                        tambah();
                    } catch (IllegalArgumentException ex) {
                        pesan(this, ex);
                    }
                });
        tunai.addActionListener(e -> bayar.doClick());
    }

    private void pilihProduk(Produk p) {
        if (tertunda != null) return;
        cari.setText(p.getNama());
        produk.setSelectedItem(p);
        jumlah.setText("1");
        jumlah.requestFocusInWindow();
        jumlah.selectAll();
    }

    private void isiTunai(int nilai) {
        if (tertunda != null || !terisi() || pelanggan.getSelectedItem() == null) return;
        tunai.setText(
                nilai == 0 ? keranjang.hitungTotal().toPlainString() : Integer.toString(nilai));
    }

    private void aktifkanNominal(boolean aktif) {
        for (var tombol : cepat.getComponents()) tombol.setEnabled(aktif);
    }

    private void pantau(JTextField input, Runnable aksi) {
        input.getDocument()
                .addDocumentListener(
                        new DocumentListener() {
                            public void insertUpdate(DocumentEvent e) {
                                aksi.run();
                            }

                            public void removeUpdate(DocumentEvent e) {
                                aksi.run();
                            }

                            public void changedUpdate(DocumentEvent e) {
                                aksi.run();
                            }
                        });
    }

    boolean terisi() {
        return !keranjang.getDetail().isEmpty();
    }

    void muat() {
        muat(null);
    }

    private void muat(String strukLunas) {
        if (tertunda != null) return;
        pemuatan.baca(
                this,
                () -> new Master(new PelangganDao().cariAktif(), new ProdukDao().cariSemua()),
                data -> {
                    memuat = true;
                    Pelanggan lama = (Pelanggan) pelanggan.getSelectedItem();
                    pelanggan.setModel(
                            new DefaultComboBoxModel<>(data.pelanggan().toArray(Pelanggan[]::new)));
                    pelanggan.setSelectedIndex(-1);
                    for (var p : data.pelanggan())
                        if (lama != null && p.getId().equals(lama.getId()))
                            pelanggan.setSelectedItem(p);
                    katalog = data.produk();
                    saring();
                    memuat = false;
                    if (terisi()) {
                        Penjualan baru = new Penjualan();
                        List<String> gagal = new ArrayList<>();
                        for (var item : keranjang.getDetail()) {
                            Produk awal = item.getProduk();
                            Produk saatIni =
                                    katalog.stream()
                                            .filter(x -> x.getId().equals(awal.getId()))
                                            .findFirst()
                                            .orElse(null);
                            if (saatIni == null
                                    || !saatIni.getSatuan().equals(awal.getSatuan())
                                    || saatIni.getStok().compareTo(item.getJumlah()) < 0)
                                gagal.add(awal.getNama());
                            else baru.tambahDetail(saatIni, item.getJumlah());
                        }
                        keranjang = baru;
                        tunai.setText("");
                        if (!gagal.isEmpty())
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Produk berubah atau stok kurang. Pilih ulang: "
                                            + String.join(", ", gagal));
                    }
                    tampil();
                    cari.requestFocusInWindow();
                    if (strukLunas != null) status.setText("Lunas   /   " + strukLunas);
                });
    }

    private void saring() {
        String q = cari.getText().strip().toLowerCase(ID).replaceAll("\\s+", " ");
        List<Produk> hasil =
                q.isEmpty()
                        ? katalog
                        : katalog.stream()
                                .filter(
                                        p ->
                                                p.getId().toLowerCase(ID).contains(q)
                                                        || p.getNama()
                                                                .toLowerCase(ID)
                                                                .replaceAll("\\s+", " ")
                                                                .contains(q))
                                .sorted(
                                        java.util.Comparator.comparing(
                                                p ->
                                                        !p.getId().equalsIgnoreCase(q)
                                                                && !p.getNama()
                                                                        .equalsIgnoreCase(q)))
                                .toList();
        rak.isi(hasil);
        produk.setModel(new DefaultComboBoxModel<>(hasil.toArray(Produk[]::new)));
        if (hasil.isEmpty()) stok.setText("Produk tidak ditemukan. Periksa kata kunci.");
        else produk.setSelectedIndex(0);
    }

    private void tambah() {
        if (tertunda != null) return;
        Produk pilih = (Produk) produk.getSelectedItem();
        if (pilih == null) throw new IllegalArgumentException("Pilih produk dahulu.");
        BigDecimal n = angka(jumlah.getText());
        Penjualan calon = new Penjualan();
        for (var item : keranjang.getDetail())
            calon.tambahDetail(item.getProduk(), item.getJumlah());
        calon.tambahDetail(pilih, n);
        calon.getBruto();
        keranjang = calon;
        jumlah.setText("1");
        cari.setText("");
        tampil();
        cari.requestFocusInWindow();
    }

    private void hapus() {
        int i = tabel.getSelectedRow();
        if (tertunda == null && i >= 0) {
            keranjang.hapusDetail(i);
            tampil();
        }
    }

    private void batal() {
        if (tertunda == null && yakin(this, "Kosongkan semua barang dan pembayaran?")) reset();
    }

    private void reset() {
        tertunda = null;
        keranjang = new Penjualan();
        pelanggan.setSelectedIndex(-1);
        tunai.setText("");
        cari.setText("");
        jumlah.setText("1");
        tampil();
    }

    private void tampil() {
        var detail = keranjang.getDetail();
        Object[][] rows = new Object[detail.size()][4];
        for (int i = 0; i < rows.length; i++) {
            var d = detail.get(i);
            var p = d.getProduk();
            rows[i] =
                    new Object[] {
                        new Ui.NamaProduk(p),
                        rp(p.getHarga()),
                        desimal(d.getJumlah()) + " " + p.getSatuan(),
                        rp(d.hitungSubtotal())
                    };
        }
        isi(tabel, rows, "Produk", "Harga", "Jumlah", "Subtotal");
        hapus.setEnabled(false);
        ((java.awt.CardLayout) wadah.getLayout()).show(wadah, terisi() ? "barang" : "kosong");
        status.setText(terisi() ? rows.length + " jenis produk" : "Keranjang kosong");
        status.setIcon(ikon("shopping-basket"));
        batal.setEnabled(terisi());
        ringkas();
    }

    private void ringkas() {
        if (tertunda != null) return;
        Pelanggan pilih = (Pelanggan) pelanggan.getSelectedItem();
        aktifkanNominal(terisi() && pilih != null);
        if (pilih != null) keranjang.setPelanggan(pilih);
        BigDecimal potongan = pilih == null ? BigDecimal.ZERO : keranjang.getDiskon();
        BigDecimal neto = pilih == null ? keranjang.getBruto() : keranjang.hitungTotal();
        labelDiskon.setText(
                pilih == null ? "Diskon" : "Diskon " + desimal(pilih.getDiskonPersen()) + "%");
        bruto.setText(rp(keranjang.getBruto()));
        diskon.setText(rp(potongan));
        if (!total.getText().equals(rp(neto))) Efek.kilau(nominal);
        total.setFont(
                TEBAL.deriveFont(
                        rp(neto).length() > 14 ? 18f : rp(neto).length() > 10 ? 25f : 32f));
        total.setText(rp(neto));
        labelKembali.setText("Kembalian");
        kembali.setText("—");
        kembali.setForeground(TINTA);
        bayar.setEnabled(terisi() && pilih != null && !tunai.getText().isBlank());
        if (!tunai.getText().isBlank()) {
            try {
                BigDecimal sisa = tunai.nilai().subtract(neto);
                if (sisa.signum() < 0) {
                    labelKembali.setText("Kurang");
                    kembali.setForeground(SALAH);
                }
                kembali.setText(rp(sisa.abs()));
            } catch (IllegalArgumentException e) {
                kembali.setText("Periksa uang");
                kembali.setForeground(SALAH);
            }
        }
    }

    private void bayar() {
        if (tertunda != null) {
            proses(
                    this,
                    () -> new PenjualanDao().tersimpan(tertunda),
                    ada -> {
                        if (ada) selesai(tertunda.getNo());
                        else if (yakin(
                                this,
                                "Struk belum ditemukan. Coba simpan ulang dengan nomor dan isi yang"
                                        + " sama?")) simpan(tertunda);
                    });
            return;
        }
        Penjualan jual = new Penjualan(keranjang.getPelanggan(), kasir);
        for (var d : keranjang.getDetail()) jual.tambahDetail(d.getProduk(), d.getJumlah());
        jual.setTunai(tunai.nilai());
        jual.getKembali();
        if (yakin(
                this,
                "Terima "
                        + rp(jual.getTunai())
                        + " untuk "
                        + jual.getPelanggan().getNama()
                        + "?\nTotal "
                        + rp(jual.hitungTotal())
                        + "     Kembali "
                        + rp(jual.getKembali()))) simpan(jual);
    }

    private void simpan(Penjualan jual) {
        bayar.setEnabled(false);
        proses(
                this,
                () -> layanan.simpan(jual),
                this::selesai,
                e -> {
                    bayar.setEnabled(true);
                    pesan(this, e);
                    if (e instanceof PenjualanService.StatusBelumPasti) {
                        tertunda = jual;
                        bayar.setText("Periksa " + jual.getNo());
                        pelanggan.setEnabled(false);
                        tunai.setEnabled(false);
                        aktifkanNominal(false);
                    } else if (tertunda == null) muat();
                });
    }

    private void selesai(String no) {
        bayar.setText("Bayar dan buka struk");
        pelanggan.setEnabled(true);
        tunai.setEnabled(true);
        reset();
        status.setText("Lunas   /   " + no);
        Pratinjau.struk(this, no, kasir);
        muat(no);
    }
}
