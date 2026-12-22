package id.kopma.model;

import id.kopma.util.Nilai;

import java.math.BigDecimal;

public final class ProdukSatuan extends Produk {
    public ProdukSatuan() {}

    public ProdukSatuan(String id, String nama, BigDecimal harga, BigDecimal stok, BigDecimal min) {
        super(id, nama, harga, stok, min);
    }

    @Override
    protected int skala() {
        return 0;
    }

    @Override
    public String getSatuan() {
        return "pcs";
    }

    @Override
    public BigDecimal hitungSubtotal(BigDecimal jumlah) {
        cekJumlah(jumlah);
        return Nilai.uang(getHarga().multiply(jumlah.setScale(0)));
    }
}
