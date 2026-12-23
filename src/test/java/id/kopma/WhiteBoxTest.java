package id.kopma;

import static id.kopma.util.Nilai.angka;

import static org.junit.jupiter.api.Assertions.*;

import id.kopma.model.*;

import org.junit.jupiter.api.Test;

class WhiteBoxTest {
    private final Penjualan jual = new Penjualan();
    private final Produk buku =
            new ProdukSatuan("P01", "Buku", angka("5000"), angka("3"), angka("1"));

    @Test
    void kodeBerbedaMelewatiLoopMeskiNamaSama() {
        jual.tambahDetail(buku, angka("1"));
        Produk lain = new ProdukSatuan("P02", "Buku", angka("7000"), angka("2"), angka("1"));
        jual.tambahDetail(lain, angka("2"));

        assertEquals(2, jual.getDetail().size());
        assertEquals(angka("19000"), jual.getBruto());
    }

    @Test
    void cocokDiBarisKeduaMenggabungkanBerdasarkanKode() {
        jual.tambahDetail(
                new ProdukSatuan("P02", "Pena", angka("3000"), angka("4"), angka("1")), angka("1"));
        jual.tambahDetail(buku, angka("1"));
        Produk dibacaUlang = new ProdukSatuan("P01", "Buku", angka("5000"), angka("3"), angka("1"));
        jual.tambahDetail(dibacaUlang, angka("2"));

        assertEquals(2, jual.getDetail().size());
        assertEquals(angka("1"), jual.getDetail().get(0).getJumlah());
        assertEquals(angka("3"), jual.getDetail().get(1).getJumlah());
        assertEquals(angka("18000"), jual.getBruto());
    }

    @Test
    void jumlahNolDitolakSebelumDigabungDenganBarisValid() {
        jual.tambahDetail(buku, angka("1"));
        assertThrows(IllegalArgumentException.class, () -> jual.tambahDetail(buku, angka("0")));
        assertEquals(angka("5000"), jual.getBruto());
    }

    @Test
    void gagalSaatMenggabungkanTidakMengubahKeranjang() {
        jual.tambahDetail(buku, angka("2"));
        assertThrows(IllegalArgumentException.class, () -> jual.tambahDetail(buku, angka("2")));
        assertEquals(1, jual.getDetail().size());
        assertEquals(angka("2"), jual.getDetail().get(0).getJumlah());

        jual.tambahDetail(buku, angka("1"));
        assertEquals(angka("15000"), jual.getBruto());
    }
}
