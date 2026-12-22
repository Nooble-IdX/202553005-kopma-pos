package id.kopma;

import static id.kopma.util.Nilai.*;

import static org.junit.jupiter.api.Assertions.*;

import id.kopma.model.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class ModelTest {
    private final Produk buku =
            new ProdukSatuan("P01", "Buku", angka("5000"), angka("12"), angka("3"));
    private final Produk gula =
            new ProdukTimbang("P05", "Gula", angka("16000"), angka("4"), angka("1"));
    private final Pelanggan ayu = new AnggotaKoperasi("C01", "Ayu", "M001");
    private final Penjualan jual = new Penjualan(ayu, new Petugas("K1", "Rani", "rani"));

    @Test
    void keranjangCampuran() {
        jual.tambahDetail(buku, angka("2"));
        jual.tambahDetail(gula, angka("0,75"));
        assertEquals(angka("20900"), jual.hitungTotal());
        jual.setTunai(angka("25000"));
        assertEquals(angka("4100"), jual.getKembali());
        jual.setPelanggan(new Umum("C02", "Bima"));
        assertEquals(angka("22000"), jual.hitungTotal());
    }

    @Test
    void pembulatanSetelahDigabung() {
        gula.setHarga(angka("15"));
        jual.tambahDetail(gula, angka("0,1"));
        jual.tambahDetail(gula, angka("0,1"));
        assertEquals(1, jual.getDetail().size());
        assertEquals(angka("3"), jual.getBruto());
        assertEquals(angka("501"), ayu.hitungDiskon(angka("10010")));
    }

    @Test
    void inputSalah() {
        assertThrows(IllegalArgumentException.class, () -> buku.hitungSubtotal(angka("1,5")));
        assertThrows(
                IllegalArgumentException.class,
                () -> gula.hitungSubtotal(new BigDecimal("0.0005")));
        assertThrows(IllegalArgumentException.class, () -> gula.setStok(BigDecimal.ONE.negate()));
        assertThrows(IllegalArgumentException.class, () -> ayu.setNama(" "));
        assertThrows(IllegalArgumentException.class, () -> angka("5.000"));
        assertThrows(IllegalArgumentException.class, () -> uang(angka("10000000000000000")));
        assertThrows(IllegalArgumentException.class, () -> buku.setHarga(BigDecimal.ZERO));
    }

    @Test
    void kurangBayar() {
        jual.tambahDetail(buku, angka("2"));
        jual.tambahDetail(gula, angka("0,75"));
        jual.setTunai(angka("20899"));
        assertThrows(IllegalArgumentException.class, jual::getKembali);
    }
}
