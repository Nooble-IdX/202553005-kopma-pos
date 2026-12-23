package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.util.Tema.*;

import id.kopma.service.PenjualanService.StatusBelumPasti;

import net.miginfocom.swing.MigLayout;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Date;
import java.util.concurrent.*;
import java.util.function.*;

import javax.swing.*;
import javax.swing.table.*;

final class Ui {
    record NamaProduk(id.kopma.model.Produk produk) {
        @Override
        public String toString() {
            return produk.getNama();
        }
    }

    private static final java.util.Map<String, ImageIcon> IKON = new java.util.HashMap<>();

    private Ui() {}

    static JPanel panel(String kolom) {
        JPanel p = new JPanel(new MigLayout("insets 0, gap 10 10, fillx", kolom));
        p.setOpaque(false);
        return p;
    }

    static JPanel kertas(String kolom) {
        JPanel p =
                new JPanel(new MigLayout("insets 18 20 20 20, gap 10 10, fill", kolom)) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D a = (Graphics2D) g.create();
                        a.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        a.setColor(BAYANG);
                        a.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, 30, 30);
                        a.setColor(getBackground());
                        a.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 6, 30, 30);
                        a.setColor(GARIS);
                        a.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 7, 30, 30);
                        a.dispose();
                    }
                };
        p.setOpaque(false);
        return p;
    }

    static JPanel kaca(String kolom) {
        return new Kaca(kolom);
    }

    static Image gambar(String nama) {
        return new ImageIcon(Ui.class.getResource("/" + nama + ".png")).getImage();
    }

    static ImageIcon ikon(String nama) {
        return IKON.computeIfAbsent(
                nama, k -> new ImageIcon(gambar(k).getScaledInstance(18, 18, Image.SCALE_SMOOTH)));
    }

    static JLabel label(String teks, int ukuran, boolean tebal, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont((tebal ? TEBAL : BIASA).deriveFont((float) ukuran));
        l.setForeground(warna);
        l.putClientProperty("html.disable", true);
        return l;
    }

    static JLabel judul(String teks) {
        JLabel l = label(teks, 27, true, TINTA);
        l.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, JINGGA),
                        BorderFactory.createEmptyBorder(0, 11, 0, 0)));
        return l;
    }

    static JLabel sub(String teks) {
        return label(teks, 19, true, TINTA);
    }

    static JLabel sub(String teks, String ikon) {
        JLabel l = sub(teks);
        l.setIcon(ikon(ikon));
        l.setIconTextGap(9);
        return l;
    }

    static JLabel info(String teks) {
        return label(teks, BIASA.getSize(), false, REDUP);
    }

    static JPanel bidang(String nama, JComponent isi) {
        JPanel p = panel("[grow,fill]");
        JLabel l = label(nama, LABEL.getSize(), true, TINTA);
        l.setLabelFor(isi);
        p.add(l, "wrap 4");
        p.add(Kaca.isian(isi), "h 42!,wmin 0");
        return p;
    }

    static JButton tombol(String teks, String icon, boolean utama, Runnable aksi) {
        JButton b = new JButton(teks);
        b.setFont(TEBAL);
        b.setIconTextGap(8);
        if (icon != null) b.setIcon(ikon(icon + (utama ? "-light" : "")));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (utama) {
            b.setBackground(HIJAU);
            b.setForeground(KERTAS);
            b.putClientProperty("JButton.buttonType", "borderless");
            b.putClientProperty(
                    "FlatLaf.style",
                    "hoverBackground: #007651; pressedBackground: #014832; focusedBackground:"
                            + " #006649");
        }
        Efek.tombol(b, utama);
        b.addActionListener(
                e -> {
                    try {
                        aksi.run();
                    } catch (IllegalArgumentException ex) {
                        pesan(b, ex);
                    }
                });
        return b;
    }

    static JButton aksi(String teks, Runnable aksi) {
        return tombol(teks, null, false, aksi);
    }

    static boolean yakin(Component asal, String pesan) {
        return JOptionPane.showConfirmDialog(
                        asal,
                        pesan,
                        "Konfirmasi",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    static void pesan(Component asal, Throwable e) {
        String s = e.getMessage();
        if (e instanceof SQLException sql && !(e instanceof StatusBelumPasti)) {
            s =
                    switch (sql.getErrorCode()) {
                        case 1062 -> "Kode atau nomor anggota sudah dipakai. Gunakan nilai lain.";
                        case 1451 -> "Data sudah dipakai pada struk dan tidak dapat dihapus.";
                        case 1146, 1049 -> "Tabel belum ditemukan. Impor sql/kopma_pos.sql.";
                        default ->
                                sql.getCause() instanceof IOException && s.startsWith("Salin")
                                        ? s
                                        : "Operasi database gagal. Periksa MySQL, db.properties,"
                                                + " dan data yang diisi. Kode: "
                                                + sql.getSQLState();
                    };
        } else if (e instanceof NumberFormatException)
            s = "Angka tidak valid. Gunakan koma hanya untuk berat.";
        else if (e instanceof IOException)
            s = "Berkas tidak bisa dibaca atau ditulis. Periksa lokasi dan izinnya.";
        JOptionPane.showMessageDialog(asal, s, "Perlu diperiksa", JOptionPane.WARNING_MESSAGE);
    }

    static <T> void proses(Component asal, Callable<T> tugas, Consumer<T> sukses) {
        proses(asal, tugas, sukses, e -> pesan(asal, e));
    }

    static <T> void proses(
            Component asal, Callable<T> tugas, Consumer<T> sukses, Consumer<Throwable> gagal) {
        // Dialog modal memblokir aksi ganda, tetapi event dispatch thread tetap menggambar.
        Window induk = SwingUtilities.getWindowAncestor(asal);
        JDialog tunggu = new JDialog(induk, Dialog.ModalityType.DOCUMENT_MODAL);
        tunggu.setUndecorated(true);
        tunggu.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        JPanel isi = kertas("[grow,fill]");
        isi.add(sub("Memproses…"), "wrap");
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        isi.add(bar, "w 230!");
        tunggu.setContentPane(isi);
        tunggu.pack();
        tunggu.setLocationRelativeTo(asal);
        SwingWorker<T, Void> worker =
                new SwingWorker<>() {
                    @Override
                    protected T doInBackground() throws Exception {
                        return tugas.call();
                    }
                };
        worker.addPropertyChangeListener(
                e -> {
                    if (e.getNewValue() == SwingWorker.StateValue.DONE) tunggu.dispose();
                });
        // Hindari kedipan dialog pada operasi lokal yang selesai dalam beberapa milidetik.
        boolean transparan =
                induk != null
                        && induk.getGraphicsConfiguration()
                                .getDevice()
                                .isWindowTranslucencySupported(
                                        GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        Timer jeda = new Timer(170, ev -> tunggu.setOpacity(1f));
        jeda.setRepeats(false);
        if (transparan) {
            tunggu.setOpacity(0f);
            jeda.start();
        }
        worker.execute();
        tunggu.setVisible(true);
        jeda.stop();
        try {
            sukses.accept(worker.get());
        } catch (ExecutionException e) {
            gagal.accept(e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            gagal.accept(e);
        }
    }

    static JTable tabel(String... nama) {
        JTable t =
                new JTable(
                        new DefaultTableModel(nama, 0) {
                            @Override
                            public boolean isCellEditable(int r, int c) {
                                return false;
                            }
                        });
        t.setRowHeight(39);
        Efek.baris(t);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 34));
        t.getTableHeader().setFont(LABEL);
        t.getTableHeader()
                .setDefaultRenderer(
                        new DefaultTableCellRenderer() {
                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable table,
                                    Object o,
                                    boolean sel,
                                    boolean fokus,
                                    int r,
                                    int c) {
                                super.getTableCellRendererComponent(table, o, sel, fokus, r, c);
                                setFont(LABEL);
                                boolean laporan =
                                        Boolean.TRUE.equals(table.getClientProperty("laporan"));
                                setForeground(laporan ? KERTAS : HUTAN);
                                setBackground(laporan ? HUTAN : LEMBUT);
                                setHorizontalAlignment(rata(table.getColumnName(c)));
                                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                                return this;
                            }
                        });
        t.setDefaultRenderer(
                Object.class,
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table, Object o, boolean sel, boolean fokus, int r, int c) {
                        super.getTableCellRendererComponent(table, o, sel, fokus, r, c);
                        String s = o == null ? "" : o.toString();
                        setHorizontalAlignment(rata(table.getColumnName(c)));
                        boolean hover = Integer.valueOf(r).equals(table.getClientProperty("sorot"));
                        setBackground(sel ? MINT : hover ? MENTEGA : r % 2 == 1 ? SELANG : KERTAS);
                        String nama = table.getColumnName(c);
                        setIcon(null);
                        setIconTextGap(9);
                        if (o instanceof NamaProduk item) {
                            setIcon(Dekorasi.foto(item.produk(), table.getRowHeight() < 42));
                        } else if (nama.equals("Produk") || nama.equals("Nama produk")) {
                            setIcon(Dekorasi.foto(s, table.getRowHeight() < 42));
                        } else if (nama.equals("Nama pelanggan") && !s.isEmpty()) {
                            setIcon(Dekorasi.inisial(s, 31, false));
                        } else if (nama.equals("Nomor") && s.startsWith("PJ-")) {
                            setIcon(ikon("receipt-text"));
                        } else if (nama.equals("Kasir") && !s.isBlank()) {
                            setIcon(Dekorasi.inisial(s, 23, false));
                        } else if (nama.equals("Jenis") && s.equals("Anggota")) {
                            setIcon(ikon("badge-percent"));
                        }
                        setFont(c == 0 || c == table.getColumnCount() - 1 ? TEBAL : BIASA);
                        setForeground(
                                s.equals("Cek stok") || s.startsWith("−") || nama.equals("Sisa")
                                        ? STOK
                                        : c == 0 || s.equals("Anggota") ? HIJAU : TINTA);
                        if (nama.equals("Status") && (s.equals("Aktif") || s.equals("Nonaktif"))) {
                            setForeground(s.equals("Aktif") ? HIJAU : STOK);
                            if (s.equals("Nonaktif") && !sel && !hover) setBackground(PERINGATAN);
                        }
                        if (nama.equals("Sisa")
                                || (nama.equals("Stok")
                                        && table.getClientProperty("stokRendah")
                                                instanceof java.util.Set<?> kode
                                        && kode.contains(table.getValueAt(r, 0)))) {
                            setForeground(STOK);
                            setFont(TEBAL);
                            if (!sel && !hover) setBackground(PERINGATAN);
                        }
                        setToolTipText(s);
                        putClientProperty("html.disable", true);
                        setBorder(
                                sel && c == 0
                                        ? BorderFactory.createCompoundBorder(
                                                BorderFactory.createMatteBorder(0, 3, 0, 0, HIJAU),
                                                BorderFactory.createEmptyBorder(0, 7, 0, 10))
                                        : BorderFactory.createEmptyBorder(0, 10, 0, 10));
                        return this;
                    }
                });
        return t;
    }

    static int rata(String kolom) {
        return id.kopma.service.Laporan.angka(kolom) ? SwingConstants.RIGHT : SwingConstants.LEFT;
    }

    static JScrollPane gulir(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setViewportBorder(null);
        t.setPreferredScrollableViewportSize(new Dimension(120, 90));
        return s;
    }

    static void isi(JTable t, Object[][] data, String... kolom) {
        t.putClientProperty("sorot", null);
        ((DefaultTableModel) t.getModel()).setDataVector(data, kolom);
        if (kolom.length > 0) t.getColumnModel().getColumn(0).setPreferredWidth(112);
    }

    static void bukaBaris(JTable t, IntConsumer aksi) {
        Runnable jalankan =
                () -> {
                    if (t.getSelectedRow() >= 0) aksi.accept(t.getSelectedRow());
                };
        t.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (t.rowAtPoint(e.getPoint()) >= 0 && SwingUtilities.isLeftMouseButton(e))
                            jalankan.run();
                    }
                });
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pintas(t, "ENTER", jalankan);
    }

    static void pintas(JComponent p, String tombol, Runnable aksi) {
        p.getInputMap(
                        p instanceof JTable
                                ? JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
                                : JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tombol), tombol);
        p.getActionMap()
                .put(
                        tombol,
                        new AbstractAction() {
                            public void actionPerformed(ActionEvent e) {
                                aksi.run();
                            }
                        });
    }

    static JSpinner tanggal(LocalDate hari) {
        JSpinner s = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(s, "dd-MM-yyyy");
        editor.getFormat().setLenient(false);
        s.setEditor(editor);
        s.setValue(Date.from(hari.atStartOfDay(WIB).toInstant()));
        return s;
    }

    static LocalDate tanggal(JSpinner s) {
        try {
            s.commitEdit();
        } catch (java.text.ParseException e) {
            throw new IllegalArgumentException("Tanggal tidak sah. Gunakan dd-mm-yyyy.");
        }
        return ((Date) s.getValue()).toInstant().atZone(WIB).toLocalDate();
    }
}
