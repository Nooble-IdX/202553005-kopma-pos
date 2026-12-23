package id.kopma.view;

import static id.kopma.util.Nilai.*;
import static id.kopma.util.Tema.*;
import static id.kopma.view.Ui.*;

import id.kopma.dao.PelangganDao;
import id.kopma.model.*;

import javax.swing.*;

final class FormPelanggan extends FormMaster<Pelanggan> {
    private final JTextField nomor = new JTextField();
    private final PelangganDao pelanggan;
    private final JButton daftar =
            tombol("Daftarkan anggota", "badge-percent", false, this::daftar);
    private final JButton ubahStatus = aksi("Nonaktifkan pelanggan", this::ubahStatus);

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
                "No. anggota",
                "Status");
        pelanggan = dao;
        nomor.setEditable(false);
        form.add(bidang("Jenis pelanggan", jenis));
        form.add(bidang("Nomor anggota", nomor), "wrap");
        form.add(daftar, "span,growx,h 41!,wrap");
        form.add(ubahStatus, "span,growx,h 41!,wrap");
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
        daftar.setEnabled(jenis.isEnabled() && tersimpan == null);
        daftar.setText(tersimpan == null ? "Daftarkan anggota" : "Sudah terdaftar");
    }

    private void ubahStatus() {
        Pelanggan p = pilihan();
        if (p == null) return;
        if (!nama.getText().strip().equals(p.getNama())
                || !p.getJenis().equals(jenis.getSelectedItem()))
            throw new IllegalArgumentException(
                    "Simpan atau batalkan perubahan sebelum mengubah status.");
        boolean aktif = !p.isAktif();
        String tindakan = aktif ? "Aktifkan kembali " : "Nonaktifkan ";
        String dampak =
                aktif
                        ? "Pelanggan dapat dipilih lagi saat penjualan."
                        : "Pelanggan tidak dapat dipilih untuk penjualan baru.\n"
                              + "Nomor anggota dan riwayat struk tetap tersimpan.";
        if (!yakin(this, tindakan + p.getNama() + " (" + p.getId() + ")?\n" + dampak)) return;
        proses(
                this,
                () -> {
                    pelanggan.ubahStatus(p.getId(), aktif);
                    return p.getId();
                },
                id ->
                        muat(
                                "Pelanggan "
                                        + id
                                        + (aktif ? " diaktifkan kembali." : " dinonaktifkan.")));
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
            p.getId(),
            p.getNama(),
            p.getJenis(),
            p.getNoAnggota() == null ? "—" : p.getNoAnggota(),
            p.isAktif() ? "Aktif" : "Nonaktif"
        };
    }

    @Override
    protected void tampilkan(Pelanggan p) {
        boolean aktif = p == null || p.isAktif();
        jenis.setEnabled(aktif);
        ubahStatus.setEnabled(p != null);
        ubahStatus.setText(aktif ? "Nonaktifkan pelanggan" : "Aktifkan kembali");
        ubahStatus.setForeground(aktif ? STOK : HIJAU);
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
