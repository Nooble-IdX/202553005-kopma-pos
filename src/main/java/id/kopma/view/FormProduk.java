package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.ProdukDao;
import id.kopma.model.*;
import id.kopma.service.FotoProduk;

import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

final class FormProduk extends FormMaster<Produk> {
    private final JTextField stok = new JTextField(), batas = new JTextField();
    private final KolomRupiah harga = new KolomRupiah();
    private final ProdukDao produk;
    private byte[] foto = new byte[0];
    private final JLabel contoh = new JLabel("", SwingConstants.CENTER);
    private final JButton unggah = tombol("Pilih foto", "package", false, this::pilihFoto);
    private final JButton buang = aksi("Hapus foto", () -> foto(new byte[0]));

    FormProduk(Pemuatan pemuatan) {
        this(pemuatan, new ProdukDao());
    }

    private FormProduk(Pemuatan pemuatan, ProdukDao dao) {
        super(
                pemuatan,
                "produk",
                dao,
                new String[] {"pcs", "kg"},
                "Kode",
                "Nama produk",
                "Satuan",
                "Harga",
                "Stok",
                "Minimum");
        produk = dao;
        form.add(bidang("Satuan", jenis));
        form.add(bidang("Harga (Rp)", harga), "wrap");
        form.add(bidang("Stok", stok));
        form.add(bidang("Batas minimum", batas), "wrap");
        JPanel gambar = panel("[58!,fill][grow,fill][]");
        contoh.getAccessibleContext().setAccessibleName("Pratinjau foto produk");
        gambar.add(contoh, "spany 2,h 56!");
        gambar.add(unggah, "h 36!");
        gambar.add(buang, "h 36!,wrap 2");
        gambar.add(info("JPG atau PNG, maksimal 5 MB"), "span 2");
        form.add(gambar, "span,growx,wrap");
        akhir("Gunakan koma untuk berat, misalnya 0,75 kg.");
    }

    private void pilihFoto() {
        JFileChooser pilih = new JFileChooser();
        pilih.setDialogTitle("Pilih foto produk");
        pilih.setAcceptAllFileFilterUsed(false);
        pilih.setFileFilter(
                new FileNameExtensionFilter("Gambar JPG atau PNG", "jpg", "jpeg", "png"));
        if (pilih.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        var berkas = pilih.getSelectedFile().toPath();
        proses(
                this,
                () -> FotoProduk.siapkan(berkas),
                this::foto,
                e ->
                        pesan(
                                this,
                                e instanceof java.io.IOException
                                        ? new IllegalArgumentException(
                                                "Foto tidak dapat dibaca. Pilih gambar JPG atau PNG"
                                                    + " lain.")
                                        : e));
    }

    private void foto(byte[] data) {
        foto = data;
        boolean ada = data.length > 0;
        contoh.setIcon(ada ? Dekorasi.pratinjau(data, 54) : Dekorasi.foto(nama.getText(), false));
        buang.setEnabled(ada);
        unggah.setText(ada ? "Ganti foto" : "Pilih foto");
    }

    @Override
    protected boolean perluDicek(Produk p) {
        return p.getStok().compareTo(p.getStokMin()) <= 0;
    }

    @Override
    protected Object[] baris(Produk p) {
        return new Object[] {
            p.getId(),
            new Ui.NamaProduk(p),
            p.getSatuan(),
            rp(p.getHarga()),
            desimal(p.getStok()),
            desimal(p.getStokMin())
        };
    }

    @Override
    protected void tampilkan(Produk p) {
        if (p == null) {
            foto(new byte[0]);
            harga.setText("");
            stok.setText("");
            batas.setText("");
            return;
        }
        kode.setText(p.getId());
        nama.setText(p.getNama());
        foto(p.getFoto());
        jenis.setSelectedItem(p.getSatuan());
        harga.setText(desimal(p.getHarga()));
        stok.setText(desimal(p.getStok()));
        batas.setText(desimal(p.getStokMin()));
    }

    @Override
    protected Produk baca() {
        String id = kode(kode.getText()), n = teks(nama.getText(), "Nama produk", 100);
        BigDecimal h = harga.nilai(), s = angka(stok.getText()), m = angka(batas.getText());
        Produk p =
                jenis.getSelectedIndex() == 0
                        ? new ProdukSatuan(id, n, h, s, m)
                        : new ProdukTimbang(id, n, h, s, m);
        p.setFoto(foto);
        return p;
    }

    @Override
    protected void ubah(Produk lama, Produk baru) throws SQLException {
        produk.ubah(baru, lama.getStok());
    }
}
