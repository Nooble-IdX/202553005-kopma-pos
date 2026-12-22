package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.util.Tema.*;
import static id.kopma.view.Ui.*;

import id.kopma.model.Produk;

import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.*;

/** Pintasan katalog. Jumlah dan satuan tetap diperiksa oleh keranjang. */
final class RakProduk extends JPanel {
    private static final int KAPASITAS = 7;
    private final JPanel rak = new JPanel(new GridLayout(1, KAPASITAS, 3, 0));
    private final JButton sebelumnya = aksi("‹", () -> geser(-1));
    private final JButton berikutnya = aksi("›", () -> geser(1));
    private final Consumer<Produk> pilih;
    private List<Produk> katalog = List.of();
    private int awal;

    RakProduk(Consumer<Produk> pilih) {
        super(new BorderLayout(3, 0));
        this.pilih = pilih;
        sebelumnya.setToolTipText("Produk sebelumnya");
        berikutnya.setToolTipText("Produk berikutnya");
        for (JButton b : new JButton[] {sebelumnya, berikutnya}) {
            b.setMargin(new Insets(0, 2, 0, 2));
            b.setPreferredSize(new Dimension(25, 80));
        }
        add(sebelumnya, BorderLayout.WEST);
        add(rak, BorderLayout.CENTER);
        add(berikutnya, BorderLayout.EAST);
    }

    void isi(List<Produk> data) {
        if (katalog == data && rak.getComponentCount() > 0) return;
        katalog = data;
        awal = 0;
        geser(0);
    }

    private void geser(int arah) {
        awal += arah * KAPASITAS;
        rak.removeAll();
        boolean banyak = katalog.size() > KAPASITAS;
        sebelumnya.setVisible(banyak);
        berikutnya.setVisible(banyak);
        sebelumnya.setEnabled(awal > 0);
        berikutnya.setEnabled(awal + KAPASITAS < katalog.size());
        if (katalog.isEmpty()) {
            JLabel kosong = info("Tidak ada produk yang cocok. Coba nama atau kode lain.");
            kosong.setHorizontalAlignment(SwingConstants.CENTER);
            rak.add(kosong);
        } else {
            for (int i = awal; i < awal + KAPASITAS; i++) {
                if (i < katalog.size()) rak.add(kartu(katalog.get(i)));
                else rak.add(new JLabel());
            }
        }
        revalidate();
        repaint();
    }

    private JButton kartu(Produk p) {
        JButton b = new JButton(p.getNama(), Dekorasi.foto(p, false));
        b.putClientProperty("html.disable", true);
        b.putClientProperty(
                "FlatLaf.style",
                "background: #fff9e8; hoverBackground: #ffedb7; pressedBackground: #ffcf59;"
                        + " borderColor: #e5d9b6");
        b.setFont(RINGKAS);
        b.setVerticalTextPosition(SwingConstants.BOTTOM);
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setIconTextGap(1);
        b.setLayout(new BorderLayout());
        b.setMargin(new Insets(2, 0, 2, 0));
        b.setVerticalAlignment(SwingConstants.TOP);
        boolean ada = p.getStok().signum() > 0;
        JLabel harga =
                label(
                        ada ? rp(p.getHarga()) : "Habis",
                        RINGKAS.getSize(),
                        true,
                        ada ? HIJAU : SALAH);
        harga.setHorizontalAlignment(SwingConstants.CENTER);
        b.add(harga, BorderLayout.SOUTH);
        b.setToolTipText(p + "   •   Stok " + desimal(p.getStok()) + " " + p.getSatuan());
        b.setEnabled(ada);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> pilih.accept(p));
        return b;
    }
}
