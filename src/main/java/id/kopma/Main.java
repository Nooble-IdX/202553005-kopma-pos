package id.kopma;

import static id.kopma.util.Nilai.rp;

import id.kopma.model.*;

import java.math.BigDecimal;

public final class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--contoh")) {
            contoh();
            return;
        }
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(id.kopma.util.Nilai.WIB));
        javax.swing.SwingUtilities.invokeLater(
                () -> {
                    id.kopma.util.Tema.pasang();
                    new id.kopma.view.Jendela().setVisible(true);
                });
    }

    private static void contoh() {
        Penjualan jual =
                new Penjualan(
                        new AnggotaKoperasi("C01", "Ayu", "M001"),
                        new Petugas("K1", "Rani", "rani"));
        Produk buku =
                new ProdukSatuan(
                        "P01",
                        "Buku tulis",
                        new BigDecimal("5000"),
                        new BigDecimal("12"),
                        new BigDecimal("3"));
        Produk gula =
                new ProdukTimbang(
                        "P05",
                        "Gula pasir",
                        new BigDecimal("16000"),
                        new BigDecimal("4"),
                        BigDecimal.ONE);
        jual.tambahDetail(buku, new BigDecimal("2"));
        jual.tambahDetail(gula, new BigDecimal("0.75"));
        jual.setTunai(new BigDecimal("25000"));
        System.out.println(
                "Contoh PJ-001: "
                        + rp(jual.getBruto())
                        + " - "
                        + rp(jual.getDiskon())
                        + " = "
                        + rp(jual.hitungTotal())
                        + ", kembali "
                        + rp(jual.getKembali()));
        jual.setPelanggan(new Umum("C02", "Bima"));
        System.out.println("Umum: " + rp(jual.hitungTotal()));
    }
}
