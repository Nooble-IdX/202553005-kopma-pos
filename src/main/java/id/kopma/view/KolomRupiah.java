package id.kopma.view;

import static id.kopma.util.Nilai.*;

import java.math.BigDecimal;

import javax.swing.*;
import javax.swing.text.*;

/** Titik ribuan dibuat tampilan, bukan dibaca sebagai angka desimal. */
final class KolomRupiah extends JTextField {
    KolomRupiah() {
        setHorizontalAlignment(RIGHT);
        ((AbstractDocument) getDocument())
                .setDocumentFilter(
                        new DocumentFilter() {
                            @Override
                            public void insertString(
                                    FilterBypass fb, int pos, String teks, AttributeSet a)
                                    throws BadLocationException {
                                replace(fb, pos, 0, teks, a);
                            }

                            @Override
                            public void remove(FilterBypass fb, int pos, int panjang)
                                    throws BadLocationException {
                                replace(fb, pos, panjang, "", null);
                            }

                            @Override
                            public void replace(
                                    FilterBypass fb,
                                    int pos,
                                    int panjang,
                                    String teks,
                                    AttributeSet a)
                                    throws BadLocationException {
                                if (teks == null) teks = "";
                                String lama = getText();
                                if (panjang == 1
                                        && teks.isEmpty()
                                        && lama.charAt(pos) == '.'
                                        && pos > 0) {
                                    pos--;
                                    panjang++;
                                }
                                String angka =
                                        (lama.substring(0, pos)
                                                        + teks
                                                        + lama.substring(pos + panjang))
                                                .replace(".", "");
                                if (!teks.matches("[0-9]*") || !angka.matches("[0-9]{0,16}")) {
                                    putClientProperty("JComponent.outline", "error");
                                    setToolTipText("Masukkan maksimum 16 digit tanpa tanda baca.");
                                    return;
                                }
                                putClientProperty("JComponent.outline", null);
                                setToolTipText(null);
                                String hasil =
                                        angka.isEmpty()
                                                ? ""
                                                : String.format(ID, "%,d", Long.parseLong(angka));
                                int kanan = lama.substring(pos + panjang).replace(".", "").length();
                                fb.replace(0, lama.length(), hasil, a);
                                setCaretPosition(Math.max(0, hasil.length() - kanan - kanan / 3));
                            }
                        });
    }

    BigDecimal nilai() {
        if (getClientProperty("JComponent.outline") != null)
            throw new IllegalArgumentException(
                    "Perbaiki nominal yang ditandai merah. Ketik angka tanpa tanda baca.");
        return uang(angka(getText().replace(".", "")));
    }
}
