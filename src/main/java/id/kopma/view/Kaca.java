package id.kopma.view;

import static id.kopma.util.Tema.*;

import net.miginfocom.swing.MigLayout;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

import javax.swing.*;
import javax.swing.text.JTextComponent;

/** Kaca ringan: pantulan dan lapisan tembus pandang di atas latar statis. */
final class Kaca extends JPanel {
    private static final Color PUTIH = new Color(255, 255, 255, 225);
    private static final Color TEPI = new Color(26, 91, 72, 64);
    private static final Color EMBUN = new Color(229, 251, 244, 122);
    private static final Color FOKUS = new Color(0, 137, 97, 46);
    private static final Color TERKUNCI = new Color(204, 225, 217, 137);
    private static final Color DASAR = new Color(235, 250, 245, 154);
    private final JComponent isi;

    Kaca(String kolom) {
        super(new MigLayout("insets 18 20 20 20, gap 10 10, fill", kolom));
        isi = null;
        setOpaque(false);
    }

    static Kaca isian(JComponent isi) {
        // Filter laporan dapat dipindah berkali-kali saat jenis laporan berubah.
        return isi.getParent() instanceof Kaca kaca ? kaca : new Kaca(isi);
    }

    private Kaca(JComponent isi) {
        super(new BorderLayout());
        this.isi = isi;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 4, 3, 4));
        isi.setOpaque(false);
        isi.setBackground(new Color(0, 0, 0, 0));
        isi.setFont(BIASA);
        isi.setForeground(TINTA);
        isi.setBorder(
                isi instanceof JTextComponent
                        ? BorderFactory.createEmptyBorder(0, 9, 0, 9)
                        : BorderFactory.createEmptyBorder());
        add(isi);
        JComponent editor =
                isi instanceof JSpinner s && s.getEditor() instanceof JSpinner.DefaultEditor e
                        ? e.getTextField()
                        : isi;
        editor.addFocusListener(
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
        isi.addPropertyChangeListener("JComponent.outline", e -> repaint());
        isi.addPropertyChangeListener("enabled", e -> repaint());
        isi.addPropertyChangeListener("editable", e -> repaint());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D a = Dekorasi.halus(g);
        int w = getWidth(), h = getHeight();
        boolean panel = isi == null;
        boolean terkunci =
                !panel && (!isi.isEnabled() || isi instanceof JTextComponent t && !t.isEditable());
        boolean fokus = !panel && adaFokus() && !terkunci;
        boolean salah = !panel && "error".equals(isi.getClientProperty("JComponent.outline"));
        int sudut = panel ? 30 : 21;
        var bentuk =
                new RoundRectangle2D.Float(2.5f, 2.5f, w - 5, h - (panel ? 7 : 5), sudut, sudut);
        a.setColor(fokus ? FOKUS : BAYANG);
        a.setStroke(new BasicStroke(fokus ? 5f : 2f));
        int turun = fokus ? 0 : panel ? 2 : 1;
        a.translate(0, turun);
        a.draw(bentuk);
        a.translate(0, -turun);
        if (terkunci) a.setColor(TERKUNCI);
        else
            a.setPaint(
                    new GradientPaint(
                            0,
                            0,
                            PUTIH,
                            panel ? w * .6f : 0,
                            h,
                            panel ? EMBUN : fokus ? PUTIH : DASAR));
        a.fill(bentuk);
        a.setStroke(new BasicStroke(1f));
        a.setColor(PUTIH);
        a.drawRoundRect(4, 4, w - 8, h - (panel ? 10 : 8), sudut - 3, sudut - 3);
        a.setStroke(new BasicStroke(fokus || salah ? 1.6f : 1f));
        a.setColor(salah ? SALAH : fokus ? AKTIF : panel || terkunci ? TEPI : BINGKAI);
        a.draw(bentuk);
        a.dispose();
    }

    private boolean adaFokus() {
        Component fokus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        return fokus != null && SwingUtilities.isDescendingFrom(fokus, this);
    }
}
