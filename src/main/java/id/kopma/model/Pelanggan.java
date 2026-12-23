package id.kopma.model;

import id.kopma.util.Nilai;

import java.math.BigDecimal;

public abstract class Pelanggan {
    private String id, nama, noAnggota;
    private boolean aktif = true;

    protected Pelanggan() {}

    protected Pelanggan(String id, String nama, String noAnggota) {
        setId(id);
        setNama(nama);
        this.noAnggota = noAnggota;
    }

    public abstract BigDecimal hitungDiskon(BigDecimal bruto);

    public abstract BigDecimal getDiskonPersen();

    public abstract String getJenis();

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getNoAnggota() {
        return noAnggota;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public void setId(String id) {
        this.id = Nilai.kode(id);
    }

    public void setNama(String nama) {
        this.nama = Nilai.teks(nama, "Nama pelanggan", 100);
    }

    protected void setNomor(String nomor) {
        noAnggota = Nilai.kode(nomor);
    }

    @Override
    public String toString() {
        return id + "   " + nama + "   /   " + getJenis();
    }
}
