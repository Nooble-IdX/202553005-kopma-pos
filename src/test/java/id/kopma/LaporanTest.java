package id.kopma;

import static org.junit.jupiter.api.Assertions.*;

import id.kopma.service.*;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

class LaporanTest {
    @Test
    void rekapPanjangTetapBisaDibaca() throws Exception {
        var laporan = new Laporan(1, "20 Des 2026", "Pelanggan", "Neto");
        for (int i = 1; i <= 65; i++) laporan.tambah("C" + i, "Pelanggan-" + i, "Rp1.000");
        laporan.catat("Neto Rp65.000");
        try (var doc = Loader.loadPDF(Pdf.buat(laporan, "Rani"))) {
            assertTrue(doc.getNumberOfPages() > 1);
            var baca = new PDFTextStripper();
            for (int i = 1; i <= doc.getNumberOfPages(); i++) {
                baca.setStartPage(i);
                baca.setEndPage(i);
                String halaman = baca.getText(doc);
                assertTrue(halaman.contains("KOPMA POS") && halaman.contains("Hal. " + i));
                assertTrue(
                        halaman.contains("20 Des 2026") && halaman.contains("Dicetak oleh Rani"));
                assertTrue(halaman.contains("Pelanggan Neto"));
                assertEquals(i == doc.getNumberOfPages(), halaman.contains("Rp65.000"));
            }
        }
    }
}
