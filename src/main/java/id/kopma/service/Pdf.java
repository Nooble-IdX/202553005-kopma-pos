package id.kopma.service;

import static id.kopma.util.Tema.*;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;

import java.awt.Color;
import java.io.*;
import java.util.*;

public final class Pdf {
    private final PDType0Font biasa, tebal;
    private final Laporan laporan;
    private final float lebar, tinggi;
    private final PDRectangle kertas;
    private final int margin, ukuran;
    private final boolean struk;
    private final PDImageXObject logo, warung;
    private PDPageContentStream pena;

    private Pdf(PDDocument doc, Laporan laporan) throws IOException {
        this.laporan = laporan;
        biasa = PDType0Font.load(doc, Pdf.class.getResourceAsStream("/Sans450.ttf"));
        tebal = PDType0Font.load(doc, Pdf.class.getResourceAsStream("/Sans670.ttf"));
        logo = gambar(doc, "tas");
        warung = gambar(doc, "warung");
        struk = laporan.jenis() == 0;
        kertas = struk ? PDRectangle.A5 : PDRectangle.A4;
        margin = struk ? 23 : 34;
        ukuran = struk ? 9 : 10;
        lebar = kertas.getWidth() - 2 * margin;
        tinggi = kertas.getHeight();
    }

    private PDImageXObject gambar(PDDocument doc, String nama) throws IOException {
        try (InputStream in = Pdf.class.getResourceAsStream("/" + nama + ".png")) {
            if (in == null) throw new IOException("Aset laporan tidak ditemukan: " + nama);
            return PDImageXObject.createFromByteArray(doc, in.readAllBytes(), nama);
        }
    }

    public static byte[] buat(Laporan l, String pencetak) throws IOException {
        try (PDDocument doc = new PDDocument();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Pdf pdf = new Pdf(doc, l);
            doc.getDocumentInformation().setTitle("KOPMA POS | " + l.judul());
            doc.getDocumentInformation().setAuthor(pencetak);
            pdf.halaman(doc, pencetak);
            doc.save(out);
            return out.toByteArray();
        }
    }

    private void halaman(PDDocument doc, String pencetak) throws IOException {
        float[] kolom = lebarKolom();
        int baris = 0, catatan = 0;
        do {
            PDPage page = new PDPage(kertas);
            doc.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(doc, page)) {
                pena = stream;
                kepala();
                float y = struk ? 118 : 148;
                float batas = tinggi - (struk ? 66 : 84);
                float h = struk ? 24 : 29;
                pita(y, h, HUTAN);
                baris(laporan.kolom(), kolom, y + h / 2 + 3.5f, true);
                y += h;
                float barisInfo = struk ? 23 : 27;
                // Bawa baris terakhir bersama ringkasan pendek agar total tidak terpisah.
                float ruangInfo = 32 + barisInfo * Math.min(4, laporan.catatan().size());
                if (laporan.data().isEmpty()) {
                    teks(
                            laporan.jenis() == 7
                                    ? "Tidak ada selisih yang terdeteksi."
                                    : "Tidak ada data pada filter ini.",
                            7,
                            y + 18,
                            ukuran,
                            REDUP,
                            false,
                            lebar);
                    y += 24;
                }
                while (baris < laporan.data().size() && y + h <= batas) {
                    if (baris + 1 == laporan.data().size()
                            && !laporan.catatan().isEmpty()
                            && y + h + ruangInfo > batas) break;
                    if (baris % 2 == 1) pita(y, h, SELANG);
                    baris(laporan.data().get(baris++).isi(), kolom, y + h / 2 + 3.5f, false);
                    y += h;
                    pita(y - .5f, .5f, GARIS);
                }
                if (baris == laporan.data().size() && catatan < laporan.catatan().size()) {
                    y += 13;
                    if (y + barisInfo + 19 <= batas) {
                        teks(
                                struk ? "RINCIAN PEMBAYARAN" : "RINGKASAN",
                                0,
                                y + 10,
                                8,
                                REDUP,
                                true,
                                lebar);
                        y += 19;
                        while (catatan < laporan.catatan().size() && y + barisInfo <= batas) {
                            ringkasan(laporan.catatan().get(catatan++), y, barisInfo);
                            y += barisInfo;
                        }
                    }
                }
                kaki(pencetak, doc.getNumberOfPages());
            }
        } while (baris < laporan.data().size() || catatan < laporan.catatan().size());
    }

    private void kepala() throws IOException {
        float atas = struk ? 16 : 26;
        float sisi = struk ? 30 : 36;
        kotak(-margin, 0, kertas.getWidth(), atas + sisi + 14, new Color(0xEFF7F2));
        pena.drawImage(logo, margin, tinggi - atas - sisi, sisi, sisi);
        teks("KOPMA POS", sisi + 10, atas + sisi * .48f, struk ? 15 : 18, HUTAN, true, lebar - 145);
        teks(
                "Koperasi Mahasiswa Universitas Muria Kudus",
                sisi + 10,
                atas + sisi * .95f,
                struk ? 8 : 10,
                REDUP,
                false,
                lebar - 145);
        kanan(laporan.kode(), lebar, atas + sisi * .43f, 12, HIJAU, true, 80);
        kanan(
                struk ? "BUKTI LUNAS" : "LAPORAN KASIR",
                lebar,
                atas + sisi * .93f,
                8,
                REDUP,
                true,
                90);
        float garis = atas + sisi + 14;
        pita(garis, 1.5f, HIJAU);
        kotak(0, garis, 48, 1.5f, KUNING);
        teks(laporan.judul(), 0, garis + (struk ? 25 : 35), struk ? 17 : 22, TINTA, true, lebar);
        teks(
                (struk ? "Nomor  " : "Periode  ") + laporan.periode(),
                0,
                garis + (struk ? 42 : 55),
                struk ? 9 : 11,
                REDUP,
                false,
                lebar);
    }

    private void kaki(String pencetak, int halaman) throws IOException {
        float bawah = tinggi - (struk ? 49 : 64);
        float w = struk ? 70 : 95;
        pena.saveGraphicsState();
        var air = new PDExtendedGraphicsState();
        air.setNonStrokingAlphaConstant(.16f);
        pena.setGraphicsStateParameters(air);
        pena.drawImage(warung, margin + lebar - w - 43, tinggi - bawah - w * .48f + 3, w, w * .48f);
        pena.restoreGraphicsState();
        pita(bawah, 1, HIJAU);
        teks(
                "Dicetak oleh " + pencetak + "   /   " + laporan.dibuat(),
                0,
                bawah + 15,
                8,
                TINTA,
                true,
                lebar - w - 50);
        kanan("Hal. " + halaman, lebar, bawah + 15, 8, HIJAU, true, 55);
        teks(
                "KOPMA POS    /    Mata uang: Rupiah (IDR)    /    Waktu: WIB",
                0,
                bawah + 28,
                8,
                REDUP,
                false,
                lebar - w - 50);
    }

    private void ringkasan(String catatan, float y, float h) throws IOException {
        boolean total = catatan.startsWith("Total   ") || catatan.startsWith("Selisih   ");
        boolean peringatan = catatan.startsWith("Selisih   −") || catatan.startsWith("Periksa ");
        pita(y, h - 1, peringatan ? PERINGATAN : total ? HUTAN : LATAR);
        kotak(0, y, 3, h - 1, peringatan ? JINGGA : total ? KUNING : PUDAR);
        Color warna = peringatan ? STOK : total ? KERTAS : HUTAN;
        if (total) {
            int batas = catatan.indexOf(' ');
            teks(catatan.substring(0, batas), 10, y + h / 2 + 4, ukuran + 1, warna, true, 80);
            kanan(
                    catatan.substring(batas).strip(),
                    lebar - 10,
                    y + h / 2 + 4,
                    ukuran + 3,
                    peringatan ? STOK : KUNING,
                    true,
                    lebar - 100);
        } else teks(catatan, 10, y + h / 2 + 3, ukuran, warna, true, lebar - 20);
    }

    private float[] lebarKolom() throws IOException {
        float[] hasil = new float[laporan.kolom().length];
        float total = 0;
        for (int i = 0; i < hasil.length; i++) {
            float w = tebal.getStringWidth(laporan.kolom()[i]);
            for (var b : laporan.data()) w = Math.max(w, tebal.getStringWidth(b.isi()[i]));
            hasil[i] = Math.min(lebar * 0.45f, w * ukuran / 1000 + 22);
            total += hasil[i];
        }
        for (int i = 0; i < hasil.length; i++) hasil[i] = hasil[i] * lebar / total;
        return hasil;
    }

    private void pita(float y, float h, Color warna) throws IOException {
        kotak(0, y, lebar, h, warna);
    }

    private void kotak(float x, float y, float w, float h, Color warna) throws IOException {
        pena.setNonStrokingColor(warna);
        pena.addRect(margin + x, tinggi - y - h, w, h);
        pena.fill();
    }

    private void baris(String[] nilai, float[] kolom, float y, boolean judul) throws IOException {
        float x = 0;
        for (int i = 0; i < nilai.length; i++) {
            float sisa = kolom[i] - 14;
            boolean akhir = i == nilai.length - 1;
            boolean penting = judul || akhir || i == 0;
            boolean minus = nilai[i].startsWith("−") || nilai[i].equals("Cek stok");
            Color warna = judul ? KERTAS : minus ? STOK : akhir ? HIJAU : TINTA;
            if (Laporan.angka(laporan.kolom()[i]))
                kanan(nilai[i], x + kolom[i] - 7, y, ukuran, warna, penting, sisa);
            else teks(nilai[i], x + 7, y, ukuran, warna, penting, sisa);
            x += kolom[i];
        }
    }

    private void kanan(
            String s, float kanan, float y, float size, Color warna, boolean bold, float max)
            throws IOException {
        float w = (bold ? tebal : biasa).getStringWidth(s) * size / 1000;
        teks(s, kanan - Math.min(w, max), y, size, warna, bold, max);
    }

    private void teks(String s, float x, float y, float size, Color warna, boolean bold, float max)
            throws IOException {
        PDType0Font font = bold ? tebal : biasa;
        float panjang = font.getStringWidth(s) * size / 1000;
        pena.beginText();
        pena.setFont(font, size);
        if (panjang > max) pena.setHorizontalScaling(100 * max / panjang);
        pena.setNonStrokingColor(warna);
        pena.newLineAtOffset(margin + x, tinggi - y);
        pena.showText(s);
        pena.setHorizontalScaling(100);
        pena.endText();
    }
}
