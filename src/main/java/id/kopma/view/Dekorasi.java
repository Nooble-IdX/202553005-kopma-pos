package id.kopma.view;

import static id.kopma.util.Tema.*;

import id.kopma.model.Produk;

import net.miginfocom.swing.MigLayout;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.*;

final class Dekorasi {
    private static final Image WARUNG = Ui.gambar("warung");
    private static final Map<String, Icon> FOTO = new HashMap<>();
    private static final Map<Produk, Map<Integer, Icon>> UNGGAHAN = new java.util.WeakHashMap<>();

    private Dekorasi() {}

    static JComponent sobekan() {
        return new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(BINGKAI);
                int y = getHeight() / 2;
                for (int x = 0; x < getWidth(); x += 9) g.drawLine(x, y, x + 4, y);
            }
        };
    }

    static Graphics2D halus(Graphics g) {
        Graphics2D a = (Graphics2D) g.create();
        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        a.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return a;
    }

    static JPanel pita(String tata, String kolom) {
        JPanel p =
                new JPanel(new MigLayout(tata, kolom)) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D a = halus(g);
                        int w = getWidth(), h = getHeight();
                        a.setColor(PINUS);
                        a.fillRoundRect(0, 0, w, h, 17, 17);
                        if (Boolean.TRUE.equals(getClientProperty("toko"))) {
                            a.setColor(HUTAN);
                            int batas = getComponent(1).getX();
                            a.fillRoundRect(0, 0, batas, h, 17, 17);
                            a.fillRect(10, 0, Math.max(0, batas - 10), h);
                            a.drawImage(WARUNG, w - 180, (h - 80) / 2, 166, 80, this);
                        } else {
                            a.clip(new RoundRectangle2D.Float(0, 0, w, h, 17, 17));
                            a.setColor(LAPIS);
                            for (int i = -h; i < w; i += 9) a.drawLine(i, h, i + h, 0);
                            a.setColor(KUNING);
                            a.fillRect(0, 0, 6, h);
                        }
                        Object posisi = getClientProperty("kilau");
                        if (posisi instanceof Float progres) {
                            int x = Math.round((w + 250) * progres) - 125;
                            a.setPaint(
                                    new LinearGradientPaint(
                                            x - 90,
                                            0,
                                            x + 90,
                                            65,
                                            new float[] {0, .5f, 1},
                                            new Color[] {BENING, KILAU, BENING}));
                            a.fillRect(0, 0, w, h);
                        }
                        a.dispose();
                    }
                };
        p.setOpaque(false);
        return p;
    }

    static JPanel sampul() {
        Image cover = new ImageIcon(Dekorasi.class.getResource("/sampul.jpg")).getImage();
        JPanel p =
                new JPanel(new MigLayout("insets 56 36 0 20,fillx,gap 0 0", "[grow]")) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D a = halus(g);
                        a.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                        a.drawImage(cover, 0, 0, getWidth(), getHeight(), this);
                        a.dispose();
                    }
                };
        p.setOpaque(false);
        return p;
    }

    static Icon foto(Produk p, boolean kecil) {
        int sisi = kecil ? 26 : 37;
        return UNGGAHAN.computeIfAbsent(p, ignored -> new HashMap<>())
                .computeIfAbsent(
                        sisi,
                        n -> {
                            byte[] data = p.getFoto();
                            return data.length == 0 ? foto(p.getNama(), kecil) : pratinjau(data, n);
                        });
    }

    static Icon pratinjau(byte[] data, int sisi) {
        ImageIcon sumber = new ImageIcon(data);
        if (sumber.getIconWidth() < 1) return Ui.ikon("package");
        return new ImageIcon(sumber.getImage().getScaledInstance(sisi, sisi, Image.SCALE_SMOOTH));
    }

    static Icon foto(String nama, boolean kecil) {
        String slug = nama.toLowerCase(Locale.ROOT).replace(' ', '-');
        if (!java.util.Set.of(
                        "buku-tulis",
                        "pulpen",
                        "air-mineral",
                        "roti-isi",
                        "gula-pasir",
                        "kacang",
                        "penggaris")
                .contains(slug)) return Ui.ikon("package");
        return FOTO.computeIfAbsent(
                slug + kecil,
                k ->
                        new ImageIcon(
                                Ui.gambar(slug)
                                        .getScaledInstance(
                                                kecil ? 30 : 43,
                                                kecil ? 26 : 37,
                                                Image.SCALE_SMOOTH)));
    }

    static Icon inisial(String nama, int sisi, boolean merek) {
        String huruf = nama.substring(0, 1).toUpperCase(Locale.ROOT);
        return new Icon() {
            public int getIconWidth() {
                return sisi;
            }

            public int getIconHeight() {
                return sisi;
            }

            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D a = halus(g);
                a.setColor(
                        merek
                                ? KUNING
                                : switch (huruf.charAt(0) % 4) {
                                    case 0 -> MINT;
                                    case 1 -> MENTEGA;
                                    case 2 -> new Color(0xFAD9C1);
                                    default -> new Color(0xD4E6F3);
                                });
                a.fillOval(x, y, sisi, sisi);
                a.setColor(HUTAN);
                a.setFont(TEBAL.deriveFont(sisi * .48f));
                FontMetrics fm = a.getFontMetrics();
                a.drawString(
                        huruf,
                        x + (sisi - fm.stringWidth(huruf)) / 2,
                        y + (sisi + fm.getAscent() - fm.getDescent()) / 2);
                a.dispose();
            }
        };
    }
}
