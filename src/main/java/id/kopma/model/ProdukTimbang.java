package id.kopma.model;

import id.kopma.util.Nilai;

import java.math.BigDecimal;

public final class ProdukTimbang extends Produk {
    public ProdukTimbang() {}

    public ProdukTimbang(
            String id, String nama, BigDecimal harga, BigDecimal stok, BigDecimal min) {
        super(id, nama, harga, stok, min);
    }

    @Override
    protected int skala() {
        return 3;
    }

    @Override
    public String getSatuan() {
        return "kg";
    }

    @Override
    public BigDecimal hitungSubtotal(BigDecimal jumlah) {
        cekJumlah(jumlah);
        BigDecimal hasil = Nilai.bulat(getHarga().multiply(jumlah));
        if (hasil.signum() == 0)
            throw new IllegalArgumentException(
                    "Subtotal kurang dari satu rupiah setelah pembulatan.");
        return Nilai.uang(hasil);
    }
}
