package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.PelangganDao;
import id.kopma.model.*;

import javax.swing.*;

final class FormPelanggan extends FormMaster<Pelanggan> {
    private final JTextField nomor = new JTextField();
    private final PelangganDao pelanggan;
    private final JButton daftar =
            tombol("Daftarkan anggota", "badge-percent", false, this::daftar);

    FormPelanggan(Pemuatan pemuatan) {
        this(pemuatan, new PelangganDao());
    }

    private FormPelanggan(Pemuatan pemuatan, PelangganDao dao) {
        super(
                pemuatan,
                "pelanggan",
                dao,
                new String[] {"Umum", "Anggota"},
                "Kode",
                "Nama pelanggan",
                "Jenis",
                "No. anggota");
        pelanggan = dao;
        nomor.setEditable(false);
        form.add(bidang("Jenis pelanggan", jenis));
        form.add(bidang("Nomor anggota", nomor), "wrap");
        form.add(daftar, "span,growx,h 41!,wrap");
        jenis.addActionListener(e -> statusAnggota());
        akhir(
                "Diskon anggota "
                        + desimal(new AnggotaKoperasi().getDiskonPersen())
                        + "% per struk.");
    }

    private void statusAnggota() {
        String tersimpan = pilihan() == null ? null : pilihan().getNoAnggota();
        boolean anggota = jenis.getSelectedIndex() == 1;
        nomor.setText(anggota ? tersimpan : null);
        nomor.putClientProperty(
                "JTextField.placeholderText", anggota ? "Otomatis saat simpan" : "—");
        daftar.setEnabled(tersimpan == null);
        daftar.setText(tersimpan == null ? "Daftarkan anggota" : "Sudah terdaftar");
    }

    private void daftar() {
        Umum calon = new Umum(kode.getText(), nama.getText());
        boolean baru = pilihan() == null;
        if (!yakin(
                this,
                "Daftarkan "
                        + calon.getNama()
                        + " sebagai anggota koperasi?\n"
                        + "Nomor anggota akan dibuat saat data disimpan.")) return;
        proses(
                this,
                () -> pelanggan.daftar(calon, baru),
                anggota ->
                        tersimpan(
                                "Nomor anggota "
                                        + anggota.getNoAnggota()
                                        + "   /   "
                                        + anggota.getNama()
                                        + " terdaftar."));
    }

    @Override
    protected void simpan() {
        if (jenis.getSelectedIndex() == 1 && nomor.getText().isBlank()) {
            daftar();
            return;
        }
        if (jenis.getSelectedIndex() == 0
                && pilihan() != null
                && pilihan().getNoAnggota() != null
                && !yakin(
                        this,
                        "Ubah menjadi pelanggan umum dan lepaskan nomor "
                                + pilihan().getNoAnggota()
                                + "?")) return;
        super.simpan();
    }

    @Override
    protected void ubah(Pelanggan lama, Pelanggan baru) throws java.sql.SQLException {
        pelanggan.ubah(lama, baru);
    }

    @Override
    protected Object[] baris(Pelanggan p) {
        return new Object[] {
            p.getId(), p.getNama(), p.getJenis(), p.getNoAnggota() == null ? "—" : p.getNoAnggota()
        };
    }

    @Override
    protected void tampilkan(Pelanggan p) {
        if (p != null) {
            kode.setText(p.getId());
            nama.setText(p.getNama());
            jenis.setSelectedItem(p.getJenis());
        }
        statusAnggota();
    }

    @Override
    protected Pelanggan baca() {
        return jenis.getSelectedIndex() == 0
                ? new Umum(kode.getText(), nama.getText())
                : new AnggotaKoperasi(kode.getText(), nama.getText(), nomor.getText());
    }
}
