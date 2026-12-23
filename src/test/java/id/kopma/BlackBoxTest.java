package id.kopma;

import static id.kopma.util.Nilai.angka;

import static org.junit.jupiter.api.Assertions.*;

import id.kopma.model.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class BlackBoxTest {
    private final Penjualan jual =
            new Penjualan(new Umum("C02", "Bima"), new Petugas("K1", "Rani", "rani"));
    private final Produk gula =
            new ProdukTimbang("P05", "Gula", angka("16000"), angka("0,750"), angka("1"));

    @ParameterizedTest(name = "{0} kg menghasilkan tagihan Rp{1}")
    @CsvSource(
            delimiter = ';',
            value = {"0,001;16", "0,749;11984", "0,750;12000"})
    void beratDalamBatasStok(String berat, String tagihan) {
        jual.tambahDetail(gula, angka(berat));
        assertEquals(angka(tagihan), jual.hitungTotal());
    }

    @ParameterizedTest(name = "Tolak {0} kg tanpa menambah tagihan")
    @ValueSource(strings = {"0", "0,751", "0,0001"})
    void beratTidakValid(String berat) {
        assertThrows(IllegalArgumentException.class, () -> jual.tambahDetail(gula, angka(berat)));
        assertEquals(angka("0"), jual.hitungTotal());
    }

    @ParameterizedTest(name = "Tunai Rp{0}, kembali Rp{1}")
    @CsvSource({"11400, 0", "11401, 1"})
    void uangPasAtauLebihSetelahDiskon(String tunai, String kembali) {
        jual.setPelanggan(new AnggotaKoperasi("C01", "Ayu", "M001"));
        jual.tambahDetail(gula, angka("0,750"));
        jual.setTunai(angka(tunai));
        assertEquals(angka(kembali), jual.getKembali());
    }

    @Test
    void kurangSatuRupiahBisaDikoreksiTanpaMengulangPesanan() {
        jual.setPelanggan(new AnggotaKoperasi("C01", "Ayu", "M001"));
        jual.tambahDetail(gula, angka("0,750"));
        jual.setTunai(angka("11399"));
        var gagal = assertThrows(IllegalArgumentException.class, jual::getKembali);
        assertEquals("Pembayaran kurang Rp1.", gagal.getMessage());

        jual.setTunai(angka("15000"));
        assertEquals(angka("3600"), jual.getKembali());
    }
}
