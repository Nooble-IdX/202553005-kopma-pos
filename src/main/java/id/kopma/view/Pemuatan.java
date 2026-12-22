package id.kopma.view;

import static id.kopma.util.Tema.*;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.*;
import javax.swing.plaf.LayerUI;

/** Satu permintaan baca aktif. Navigasi tetap bisa dipakai selama JDBC bekerja. */
final class Pemuatan extends LayerUI<JPanel> {
    private final JLayer<JPanel> lapisan;
    private final Timer jeda;
    private final JLabel status = Ui.label("Memuat data…", BIASA.getSize(), true, KERTAS);
    private SwingWorker<?, ?> aktif;

    Pemuatan(JPanel layar) {
        lapisan = new JLayer<>(layar, this);
        status.setBackground(HUTAN);
        status.setOpaque(true);
        status.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        JPanel kaca = lapisan.getGlassPane();
        kaca.setLayout(new GridBagLayout());
        // Tahan klik pada data lama sejak awal; indikator hanya untuk kueri lambat.
        kaca.addMouseListener(new MouseAdapter() {});
        kaca.addMouseWheelListener(e -> e.consume());
        kaca.add(status);
        status.setVisible(false);
        jeda =
                new Timer(
                        180,
                        e -> {
                            kaca.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                            status.setVisible(true);
                        });
        jeda.setRepeats(false);
    }

    JLayer<JPanel> lapisan() {
        return lapisan;
    }

    @Override
    public void eventDispatched(AWTEvent e, JLayer<? extends JPanel> layer) {
        if (aktif != null && e instanceof KeyEvent tombol && !tombol.isAltDown()) tombol.consume();
    }

    void batal() {
        var lama = aktif;
        aktif = null;
        if (lama != null && !lama.isDone()) lama.cancel(true);
        jeda.stop();
        lapisan.getGlassPane().setVisible(false);
        lapisan.getGlassPane().setCursor(null);
        status.setVisible(false);
        lapisan.setLayerEventMask(0);
    }

    <T> void baca(JPanel asal, Callable<T> tugas, Consumer<T> sukses) {
        baca(asal, tugas, sukses, e -> Ui.pesan(asal, e));
    }

    <T> void baca(JPanel asal, Callable<T> tugas, Consumer<T> sukses, Consumer<Throwable> gagal) {
        if (!asal.isShowing()) return;
        batal();
        lapisan.setLayerEventMask(AWTEvent.KEY_EVENT_MASK);
        lapisan.getGlassPane().setVisible(true);
        jeda.restart();
        aktif =
                new SwingWorker<T, Void>() {
                    @Override
                    protected T doInBackground() throws Exception {
                        return tugas.call();
                    }

                    @Override
                    protected void done() {
                        // Hasil halaman lama tidak boleh menimpa halaman yang baru dibuka.
                        if (aktif != this) return;
                        batal();
                        if (!asal.isShowing()) return;
                        try {
                            sukses.accept(get());
                        } catch (ExecutionException e) {
                            gagal.accept(e.getCause());
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            gagal.accept(e);
                        }
                    }
                };
        aktif.execute();
    }
}
