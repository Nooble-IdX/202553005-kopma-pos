package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.util.Tema.*;

import id.kopma.dao.LaporanDao.Kelompok;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.*;

final class PanelGrafikPenjualan extends JPanel {
    private List<Kelompok> data = List.of();
    private int pilihan = -1, fokus, sorotMouse = -1;
    private double skala, progres, maks;
    private final Timer animasi;
    private long mulai;
    private final Consumer<Kelompok> pilih;

    PanelGrafikPenjualan(Consumer<Kelompok> pilih) {
        this.pilih = pilih;
        setOpaque(false);
        setFocusable(true);
        getAccessibleContext()
                .setAccessibleName(
                        "Grafik penjualan. Panah kiri atau kanan dan Enter untuk menyaring.");
        setToolTipText("Pilih batang untuk menyaring struk.");
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseMotionListener(
                new MouseMotionAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent e) {
                        int i = indeks(e.getX());
                        if (sorotMouse != i) {
                            sorotMouse = i;
                            repaint();
                        }
                    }
                });
        animasi =
                new Timer(
                        16,
                        e -> {
                            progres =
                                    Efek.aktif() && isShowing()
                                            ? Math.min(
                                                    1, (System.nanoTime() - mulai) / 260_000_000.0)
                                            : 1;
                            if (progres >= 1) ((Timer) e.getSource()).stop();
                            repaint();
                        });
        addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseExited(MouseEvent e) {
                        sorotMouse = -1;
                        repaint();
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        int i = indeks(e.getX());
                        if (i >= 0) {
                            fokus = i;
                            pilih(i);
                        }
                    }
                });
        addKeyListener(
                new KeyAdapter() {
                    @Override
                    public void keyPressed(KeyEvent e) {
                        if (data.isEmpty()) return;
                        switch (e.getKeyCode()) {
                            case KeyEvent.VK_LEFT -> fokus = Math.max(0, fokus - 1);
                            case KeyEvent.VK_RIGHT -> fokus = Math.min(data.size() - 1, fokus + 1);
                            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> pilih(fokus);
                        }
                        repaint();
                    }
                });
        addFocusListener(
                new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        repaint();
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        repaint();
                    }
                });
    }

    private int indeks(int x) {
        if (x < 55 || x >= getWidth() - 8 || data.isEmpty()) return -1;
        return (x - 55) * data.size() / (getWidth() - 63);
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = indeks(e.getX());
        if (i < 0 || maks == 0) return null;
        Kelompok k = data.get(i);
        return k.label() + "   " + rp(k.neto()) + "   /   " + k.struk() + " struk";
    }

    void pilih(int i) {
        pilihan = pilihan == i ? -1 : i;
        pilih.accept(pilihan < 0 ? null : data.get(pilihan));
        repaint();
    }

    void tampil(List<Kelompok> hasil, boolean gerak) {
        animasi.stop();
        pilihan = -1;
        sorotMouse = -1;
        fokus = 0;
        boolean berubah = !data.equals(hasil);
        data = hasil;
        maks = 0;
        for (Kelompok k : data) maks = Math.max(maks, k.neto().doubleValue());
        double langkah = Math.pow(10, Math.floor(Math.log10(Math.max(1, maks / 4))));
        skala = Math.max(4, 4 * langkah * Math.ceil(maks / 4 / langkah));
        progres = gerak && berubah && maks > 0 ? 0 : 1;
        if (progres == 0) {
            mulai = System.nanoTime();
            animasi.start();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D a = (Graphics2D) g.create();
        try {
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int bawah = getHeight() - 26, h = bawah - 23;
            a.setFont(BIASA.deriveFont(13f));
            a.setColor(REDUP);
            if (maks == 0) {
                a.drawString("Belum ada penjualan", 6, getHeight() / 2);
                return;
            }
            for (int i = 0; i <= 4; i++) {
                int y = bawah - i * h / 4;
                a.setColor(GARIS);
                if (i == 0) a.drawLine(55, y, getWidth() - 8, y);
                else for (int x = 55; x < getWidth() - 8; x += 7) a.drawLine(x, y, x + 3, y);
                double angka = i * skala / 4;
                String label =
                        angka >= 1e6
                                ? String.format(ID, "%.1f jt", angka / 1e6)
                                : angka >= 1000
                                        ? String.format(ID, "%.0f rb", angka / 1000)
                                        : String.format(ID, "%.0f", angka);
                a.setColor(REDUP);
                a.drawString(label, 0, y + 4);
            }
            double jarak = (getWidth() - 63.0) / data.size();
            for (int i = 0; i < data.size(); i++) {
                Kelompok k = data.get(i);
                int x = 55 + (int) ((i + 0.5) * jarak);
                int w = (int) Math.min(65, jarak * 0.55);
                double tinggi = h * k.neto().doubleValue() / skala;
                int y = bawah - (int) (tinggi * (1 - Math.pow(1 - progres, 3)));
                int target = sorotMouse >= 0 ? sorotMouse : pilihan;
                boolean sorot = target < 0 ? k.neto().doubleValue() == maks : i == target;
                if (i == sorotMouse || i == pilihan) {
                    a.setColor(MENTEGA);
                    a.fillRoundRect(x - (int) jarak / 2 + 3, 0, (int) jarak - 6, bawah + 1, 15, 15);
                }
                a.setPaint(
                        new GradientPaint(
                                x, y, sorot ? JERUK : PUDAR, x, bawah + 1, sorot ? JINGGA : HIJAU));
                if (y < bawah) {
                    a.fillRoundRect(x - w / 2, y, w, bawah - y, 9, 9);
                    a.fillRect(x - w / 2, y + (bawah - y) / 2, w, (bawah - y + 1) / 2);
                    if (sorot && bawah - y > 8) {
                        a.setColor(new Color(255, 246, 206, 95));
                        for (int j = y + 6; j < bawah - 2; j += 7)
                            a.drawLine(x - w / 2 + 3, j, x + w / 2 - 4, j);
                    }
                }
                if (hasFocus() && fokus == i) {
                    a.setColor(HIJAU);
                    a.setStroke(new BasicStroke(2));
                    a.drawRoundRect(x - w / 2 - 3, 2, w + 6, bawah, 8, 8);
                }
                a.setColor(sorot ? STOK : TINTA);
                a.setFont(TEBAL.deriveFont(13f));
                String nilai = rp(k.neto());
                if (a.getFontMetrics().stringWidth(nilai) + 3 < jarak) tengah(a, nilai, x, y - 6);
                a.setColor(sorot ? STOK : REDUP);
                a.setFont((sorot ? TEBAL : BIASA).deriveFont(13f));
                if (jarak > 43 || i % 2 == 0) tengah(a, k.label(), x, bawah + 19);
            }
        } finally {
            a.dispose();
        }
    }

    private void tengah(Graphics2D g, String s, int x, int y) {
        g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y);
    }
}
