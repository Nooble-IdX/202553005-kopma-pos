package id.kopma.view;

import static id.kopma.view.Ui.*;

import id.kopma.dao.LaporanDao;
import id.kopma.model.Petugas;
import id.kopma.service.*;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.printing.PDFPageable;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.*;
import java.awt.print.*;
import java.io.*;
import java.nio.file.*;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

final class Pratinjau {
    private Pratinjau() {}

    static void struk(Component asal, String nomor, Petugas kasir) {
        proses(asal, () -> new LaporanDao().struk(nomor), l -> buka(asal, l, kasir));
    }

    static void buka(Component asal, Laporan l, Petugas kasir) {
        proses(asal, () -> Pdf.buat(l, kasir.getNama()), pdf -> dialog(asal, pdf, l.judul()));
    }

    private static void dialog(Component asal, byte[] pdf, String judul) {
        JDialog d =
                new JDialog(
                        SwingUtilities.getWindowAncestor(asal),
                        judul,
                        Dialog.ModalityType.DOCUMENT_MODAL);
        d.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel isi = kertas("[grow,fill][][]");
        JLabel gambar = new JLabel("", SwingConstants.CENTER);
        try (var doc = Loader.loadPDF(pdf)) {
            PDFRenderer render = new PDFRenderer(doc);
            int jumlah = doc.getNumberOfPages();
            JSpinner halaman = new JSpinner(new SpinnerNumberModel(1, 1, jumlah, 1));
            JPanel atas = panel("[][][]");
            atas.add(info("Halaman"));
            atas.add(halaman, "w 75!");
            atas.add(info("dari " + jumlah));
            isi.add(atas);
            isi.add(tombol("Cetak", "printer", false, () -> cetak(isi, pdf)));
            isi.add(tombol("Ekspor PDF", "file-down", true, () -> ekspor(isi, pdf, judul)), "wrap");
            JScrollPane scroll = new JScrollPane(gambar);
            scroll.getVerticalScrollBar().setUnitIncrement(24);
            isi.add(scroll, "span,grow,pushy,wmin 0,hmin 0");
            Runnable tampil =
                    () -> {
                        int nomor = (int) halaman.getValue() - 1;
                        try {
                            float skala =
                                    Math.min(
                                            1.5f,
                                            700 / doc.getPage(nomor).getMediaBox().getWidth());
                            gambar.setIcon(new ImageIcon(render.renderImage(nomor, skala)));
                            scroll.getViewport().setViewPosition(new Point());
                        } catch (IOException e) {
                            pesan(asal, e);
                        }
                    };
            halaman.addChangeListener(e -> tampil.run());
            tampil.run();
            pintas(isi, "ESCAPE", d::dispose);
            d.setContentPane(isi);
            d.setSize(
                    790,
                    Math.min(
                            870,
                            GraphicsEnvironment.getLocalGraphicsEnvironment()
                                            .getMaximumWindowBounds()
                                            .height
                                    - 32));
            d.setLocationRelativeTo(asal);
            d.setVisible(true);
        } catch (IOException e) {
            pesan(asal, e);
        }
    }

    static void cetak(Component asal, byte[] pdf) {
        try (var doc = Loader.loadPDF(pdf)) {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPageable(new PDFPageable(doc));
            if (job.printDialog()) job.print();
        } catch (IOException | PrinterException e) {
            pesan(asal, e);
        }
    }

    static void ekspor(Component asal, byte[] pdf, String judul) {
        JFileChooser pilih = new JFileChooser();
        pilih.setSelectedFile(new File(judul + ".pdf"));
        pilih.setFileFilter(new FileNameExtensionFilter("PDF", "pdf"));
        if (pilih.showSaveDialog(asal) != JFileChooser.APPROVE_OPTION) return;
        Path path = pilih.getSelectedFile().toPath();
        if (!path.toString().toLowerCase().endsWith(".pdf")) path = Path.of(path + ".pdf");
        if (Files.exists(path) && !yakin(asal, "Ganti PDF yang sudah ada?")) return;
        try {
            Files.write(path, pdf);
            JOptionPane.showMessageDialog(asal, "PDF tersimpan di " + path);
        } catch (IOException e) {
            pesan(asal, e);
        }
    }
}
