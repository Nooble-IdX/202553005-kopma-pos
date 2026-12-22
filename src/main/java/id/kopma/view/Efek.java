package id.kopma.view;

import static id.kopma.util.Tema.*;

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;

/** Transisi singkat di thread Swing. Timer berhenti saat mencapai keadaan akhir. */
final class Efek {
    private static boolean aktif = !Boolean.getBoolean("kopma.tanpaAnimasi");

    private Efek() {}

    static boolean aktif() {
        return aktif;
    }

    static void atur(boolean nilai) {
        aktif = nilai;
    }

    static void kilau(JPanel panel) {
        if (!aktif || !panel.isShowing()) return;
        if (panel.getClientProperty("timerKilau") instanceof Timer lama) lama.stop();
        long mulai = System.nanoTime();
        Timer timer =
                new Timer(
                        16,
                        e -> {
                            float t = (System.nanoTime() - mulai) / 310_000_000f;
                            if (t >= 1 || !aktif || !panel.isShowing()) {
                                ((Timer) e.getSource()).stop();
                                panel.putClientProperty("kilau", null);
                                panel.putClientProperty("timerKilau", null);
                            } else panel.putClientProperty("kilau", t);
                            panel.repaint();
                        });
        panel.putClientProperty("timerKilau", timer);
        timer.start();
    }

    /** Gerakkan garis menu saja, tanpa menyalin atau menggambar ulang seluruh halaman. */
    static final class Navigasi extends JPanel {
        private final Timer timer = new Timer(16, e -> geser());
        private long mulai;
        private JButton tujuan;
        private int awal, lebarAwal, x, lebar;

        void pilih(JButton tombol) {
            if (tujuan != null && aktif && isShowing()) {
                awal = timer.isRunning() ? x : tujuan.getX();
                lebarAwal = timer.isRunning() ? lebar : tujuan.getWidth();
                x = awal;
                lebar = lebarAwal;
                mulai = System.nanoTime();
                timer.restart();
            } else timer.stop();
            tujuan = tombol;
            repaint(0, getHeight() - 4, getWidth(), 4);
        }

        private void geser() {
            double t = Math.min(1, (System.nanoTime() - mulai) / 145_000_000.0);
            double sisa = Math.pow(1 - t, 3);
            x = tujuan.getX() + (int) Math.round((awal - tujuan.getX()) * sisa);
            lebar = tujuan.getWidth() + (int) Math.round((lebarAwal - tujuan.getWidth()) * sisa);
            if (t >= 1 || !aktif || !isShowing()) timer.stop();
            repaint(0, getHeight() - 4, getWidth(), 4);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (tujuan == null) return;
            g.setColor(KUNING);
            g.fillRoundRect(
                    timer.isRunning() ? x : tujuan.getX(),
                    getHeight() - 4,
                    timer.isRunning() ? lebar : tujuan.getWidth(),
                    4,
                    4,
                    4);
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }
    }

    static void tombol(JButton b, boolean utama) {
        b.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (!b.isEnabled()) return;
                        b.setBackground(utama ? AKTIF : SOROT);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        normal();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (b.isEnabled()) b.setBackground(utama ? TEKAN : MINT);
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        normal();
                    }

                    private void normal() {
                        boolean terpilih = Boolean.TRUE.equals(b.getClientProperty("menuAktif"));
                        b.setBackground(utama ? HIJAU : terpilih ? MINT : KERTAS);
                    }
                });
    }

    static void baris(JTable tabel) {
        MouseAdapter gerak =
                new MouseAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent e) {
                        sorot(tabel.rowAtPoint(e.getPoint()));
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        sorot(-1);
                    }

                    private void sorot(int indeks) {
                        int lama = tabel.getClientProperty("sorot") instanceof Integer n ? n : -1;
                        if (indeks == lama) return;
                        tabel.putClientProperty("sorot", indeks);
                        gambarBaris(lama);
                        gambarBaris(indeks);
                    }

                    private void gambarBaris(int i) {
                        if (i < 0 || i >= tabel.getRowCount()) return;
                        Rectangle r = tabel.getCellRect(i, 0, true);
                        tabel.repaint(0, r.y, tabel.getWidth(), r.height);
                    }
                };
        tabel.addMouseMotionListener(gerak);
        tabel.addMouseListener(gerak);
    }
}
