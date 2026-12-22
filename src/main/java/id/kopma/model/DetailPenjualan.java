package id.kopma.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class DetailPenjualan {
    private Produk produk;
    private BigDecimal jumlah;

    public DetailPenjualan() {}

    public DetailPenjualan(Produk produk, BigDecimal jumlah) {
        this.produk = Objects.requireNonNull(produk);
        setJumlah(jumlah);
    }

    public void setProduk(Produk p) {
        if (jumlah != null) p.hitungSubtotal(jumlah);
        produk = Objects.requireNonNull(p);
    }

    public void setJumlah(BigDecimal n) {
        if (produk == null) throw new IllegalArgumentException("Pilih produk dahulu.");
        produk.hitungSubtotal(n);
        if (n.compareTo(produk.getStok()) > 0)
            throw new IllegalArgumentException("Stok " + produk.getNama() + " tidak cukup.");
        jumlah = n;
    }

    public Produk getProduk() {
        return produk;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public BigDecimal hitungSubtotal() {
        return produk.hitungSubtotal(jumlah);
    }
}
