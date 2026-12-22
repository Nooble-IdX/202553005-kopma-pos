package id.kopma.view;

import static id.kopma.util.Tema.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.PetugasDao;
import id.kopma.model.Petugas;

import net.miginfocom.swing.MigLayout;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

import javax.swing.*;

public final class Jendela extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel layar = new JPanel(kartu);
    private final Pemuatan pemuatan = new Pemuatan(layar);
    private Efek.Navigasi bar;
    private final JPanel latar =
            new JPanel(new MigLayout("insets 0,fill", "[grow,center]", "[grow,fill]")) {
                private final Image gambar = Ui.gambar("emerald");
                private BufferedImage alas;

                @Override
                protected void paintComponent(Graphics g) {
                    int w = getWidth(), h = getHeight();
                    if (w <= 0 || h <= 0) return;
                    if (alas == null || alas.getWidth() != w || alas.getHeight() != h) {
                        alas = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                        Graphics2D a = alas.createGraphics();
                        a.drawImage(gambar, 0, 0, w, h, this);
                        a.setColor(KABUT);
                        a.fillRect(0, 0, w, h);
                        a.dispose();
                    }
                    g.drawImage(alas, 0, 0, this);
                }
            };
    private final JButton[] tombolMenu = new JButton[5];
    private final String[] menu = {"Beranda", "Penjualan", "Pelanggan", "Produk", "Laporan"};
    private final String[] simbol = {"house", "shopping-cart", "users", "package", "chart-column"};
    private static final String MENU_BIASA =
            "hoverBackground: #286252; pressedBackground:" + " #296859; focusedBackground: #205849";
    private static final String MENU_AKTIF =
            "hoverBackground: #306a59; pressedBackground:" + " #296859; focusedBackground: #205849";
    private Runnable[] muat;
    private FormPenjualan penjualan;
    private int halaman = -1;

    public Jendela() {
        super("KOPMA POS   /   Kasir koperasi mahasiswa");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setContentPane(latar);
        setMinimumSize(new Dimension(1050, 680));
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1270, area.width), Math.min(825, area.height));
        setLocationRelativeTo(null);
        addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        if (bolehKeluar()) dispose();
                    }

                    @Override
                    public void windowClosed(WindowEvent e) {
                        pemuatan.batal();
                    }
                });
        layar.setOpaque(false);
        login();
    }

    private boolean bolehKeluar() {
        return penjualan == null
                || !penjualan.terisi()
                || yakin(this, "Keluar dan membuang keranjang saat ini?");
    }

    private JPanel merek(boolean gelap) {
        JPanel p = panel("[]9[]4[]push");
        p.add(
                new JLabel(
                        new ImageIcon(
                                gambar("tas").getScaledInstance(35, 35, Image.SCALE_SMOOTH))));
        p.add(label("KOPMA", 19, true, gelap ? KERTAS : HUTAN));
        p.add(label("POS", 19, true, gelap ? KUNING : HIJAU));
        return p;
    }

    private void login() {
        pemuatan.batal();
        latar.removeAll();
        layar.removeAll();
        penjualan = null;
        halaman = -1;
        muat = null;
        JPanel masuk = kaca("[470!][480!]");
        masuk.setLayout(
                new MigLayout(
                        "insets 10 10 14 10,gap 0,fill", "[470!,fill][480!,fill]", "[550!,fill]"));
        JPanel kiri = Dekorasi.sampul();
        kiri.add(label("Koperasi", 49, true, HUTAN), "wrap 0");
        kiri.add(label("Mahasiswa", 49, true, HIJAU), "wrap 9");
        kiri.add(label("Universitas Muria Kudus", 17, true, HUTAN));
        JPanel kanan = panel("[grow,fill]");
        kanan.setLayout(new MigLayout("insets 45 48 32 48, gap 0 16, fillx", "[grow,fill]"));
        JTextField akun = new JTextField();
        JPasswordField sandi = new JPasswordField();
        akun.putClientProperty("JTextField.leadingIcon", ikon("user"));
        sandi.putClientProperty("JTextField.leadingIcon", ikon("lock-keyhole"));
        JLabel pesan = info(" ");
        pesan.setForeground(SALAH);
        JButton masukBtn =
                tombol(
                        "Masuk",
                        "arrow-right",
                        true,
                        () -> {
                            String user = akun.getText();
                            char[] password = sandi.getPassword();
                            if (user.isBlank() || password.length == 0) {
                                pesan.setText("Isi nama pengguna dan kata sandi.");
                                return;
                            }
                            proses(
                                    kanan,
                                    () -> new PetugasDao().login(user, password),
                                    this::utama,
                                    e -> {
                                        sandi.setText("");
                                        sandi.requestFocusInWindow();
                                        if (e instanceof IllegalArgumentException)
                                            pesan.setText(e.getMessage());
                                        else pesan(kanan, e);
                                    });
                        });
        masukBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        kanan.add(merek(false), "w pref!,alignx left,wrap 36");
        kanan.add(label("Masuk ke kasir", 33, true, TINTA), "wrap 6");
        kanan.add(info("Gunakan akun petugas koperasi."), "wrap 27");
        kanan.add(bidang("Nama pengguna", akun), "wrap");
        kanan.add(bidang("Kata sandi", sandi), "wrap 4");
        kanan.add(pesan, "wrap 8");
        kanan.add(masukBtn, "h 48!,wrap 24");
        kanan.add(Dekorasi.sobekan(), "h 6!,wrap 12");
        var tanggal = java.time.LocalDate.now(id.kopma.util.Nilai.WIB);
        JLabel hari =
                info(
                        tanggal.format(
                                java.time.format.DateTimeFormatter.ofPattern(
                                        "EEEE, d MMMM yyyy", id.kopma.util.Nilai.ID)));
        hari.setIcon(ikon("calendar-days"));
        hari.setIconTextGap(9);
        kanan.add(hari);
        masuk.add(kiri);
        masuk.add(kanan, "growx");
        latar.add(masuk, "align center center,grow 0 0");
        getRootPane().setDefaultButton(masukBtn);
        latar.revalidate();
        latar.repaint();
        SwingUtilities.invokeLater(akun::requestFocusInWindow);
    }

    private void utama(Petugas kasir) {
        getRootPane().setDefaultButton(null);
        latar.removeAll();
        JPanel wadah =
                new JPanel(
                        new MigLayout(
                                "insets 0 0 16 0, gap 0 14,fill", "[grow,fill]", "[] [grow,fill]"));
        wadah.setOpaque(false);
        bar = new Efek.Navigasi();
        bar.setBackground(HUTAN);
        bar.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));
        bar.setLayout(
                new MigLayout("insets 10 24 10 24, gap 5 0, fillx", "[]push[][][][][]push[][]"));
        bar.add(merek(true));
        for (int i = 0; i < menu.length; i++) {
            int nomor = i;
            JButton btn = navigasi(menu[i], simbol[i], () -> buka(nomor));
            btn.setToolTipText(menu[i] + "  (Alt+" + (i + 1) + ")");
            tombolMenu[i] = btn;
            bar.add(btn, "h 39!");
            pintas(wadah, "alt " + (i + 1), () -> buka(nomor));
        }
        JLabel user = label(kasir.getNama(), 15, true, KERTAS);
        user.setIcon(Dekorasi.inisial(kasir.getNama(), 30, true));
        user.setIconTextGap(8);
        bar.add(user, "w 78:pref:133,gapright 6");
        bar.add(
                navigasi(
                        "Keluar",
                        "log-out",
                        () -> {
                            if (bolehKeluar()) login();
                        }));
        wadah.add(bar, "wrap");
        wadah.add(pemuatan.lapisan(), "wmin 0,hmin 0,gapleft 22,gapright 22");
        latar.add(wadah, "grow,wmax 1400");
        Beranda beranda = new Beranda(kasir, () -> buka(1), () -> buka(3), pemuatan);
        penjualan = new FormPenjualan(kasir, pemuatan);
        FormPelanggan pelanggan = new FormPelanggan(pemuatan);
        FormProduk produk = new FormProduk(pemuatan);
        FormLaporan laporan = new FormLaporan(kasir, pemuatan);
        JPanel[] isi = {beranda, penjualan, pelanggan, produk, laporan};
        for (int i = 0; i < isi.length; i++) layar.add(isi[i], menu[i]);
        muat =
                new Runnable[] {
                    beranda::muat, penjualan::muat, pelanggan::muat, produk::muat, laporan::muat
                };
        validate();
        latar.repaint();
        buka(0);
    }

    private JButton navigasi(String nama, String ikon, Runnable jalankan) {
        JButton b = new JButton(nama, ikon(ikon + "-light"));
        b.setIconTextGap(8);
        b.setMargin(new Insets(5, 10, 5, 13));
        b.setFont(TEBAL);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("JButton.buttonType", "borderless");
        b.putClientProperty("FlatLaf.style", MENU_BIASA);
        b.setBackground(HUTAN);
        b.setForeground(KERTAS);
        b.addActionListener(e -> jalankan.run());
        return b;
    }

    void buka(int i) {
        if (halaman == i) return;
        pemuatan.batal();
        if (halaman >= 0) tandai(halaman, false);
        halaman = i;
        tandai(i, true);
        bar.pilih(tombolMenu[i]);
        kartu.show(layar, menu[i]);
        muat[i].run();
    }

    private void tandai(int i, boolean aktif) {
        JButton b = tombolMenu[i];
        b.putClientProperty("FlatLaf.style", aktif ? MENU_AKTIF : MENU_BIASA);
        b.setBackground(aktif ? PINUS : HUTAN);
        b.setForeground(aktif ? KUNING : KERTAS);
    }
}
