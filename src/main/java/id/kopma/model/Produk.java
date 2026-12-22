package id.kopma.model;

import id.kopma.util.Nilai;

import java.math.BigDecimal;

public abstract class Produk {
    private String id, nama;
    private BigDecimal harga, stok, stokMin;
    private byte[] foto = new byte[0];

    protected Produk() {}

    protected Produk(String id, String nama, BigDecimal harga, BigDecimal stok, BigDecimal min) {
        setId(id);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
        setStokMin(min);
    }

    public abstract String getSatuan();

    protected abstract int skala();

    public abstract BigDecimal hitungSubtotal(BigDecimal jumlah);

    public void cekJumlah(BigDecimal jumlah) {
        if (Nilai.jumlah(jumlah, skala()).signum() == 0)
            throw new IllegalArgumentException("Jumlah harus lebih dari nol.");
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public BigDecimal getStok() {
        return stok;
    }

    public BigDecimal getStokMin() {
        return stokMin;
    }

    public byte[] getFoto() {
        return foto.clone();
    }

    public void setFoto(byte[] foto) {
        if (foto == null || foto.length > 256 * 1024)
            throw new IllegalArgumentException("Ukuran foto produk tidak valid.");
        this.foto = foto.clone();
    }

    public void setId(String id) {
        this.id = Nilai.kode(id);
    }

    public void setNama(String nama) {
        this.nama = Nilai.teks(nama, "Nama produk", 100);
    }

    public void setHarga(BigDecimal harga) {
        if (Nilai.uang(harga).signum() == 0)
            throw new IllegalArgumentException("Harga harus lebih dari nol.");
        this.harga = harga;
    }

    public void setStok(BigDecimal stok) {
        this.stok = Nilai.jumlah(stok, skala());
    }

    public void setStokMin(BigDecimal min) {
        stokMin = Nilai.jumlah(min, skala());
    }

    @Override
    public String toString() {
        return id + "   " + nama + "   /   " + Nilai.rp(harga) + " per " + getSatuan();
    }
}
