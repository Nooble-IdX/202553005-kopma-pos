package id.kopma.model;

import id.kopma.util.Nilai;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public final class Penjualan {
    private final String no;
    private final LocalDateTime waktu;
    private Pelanggan pelanggan;
    private Petugas petugas;
    private final List<DetailPenjualan> detail = new ArrayList<>();
    private BigDecimal tunai = BigDecimal.ZERO;

    public Penjualan() {
        no = "PJ-" + UUID.randomUUID().toString().substring(0, 13).toUpperCase(Locale.ROOT);
        waktu = LocalDateTime.now(Nilai.WIB).withNano(0);
    }

    public Penjualan(Pelanggan pelanggan, Petugas petugas) {
        this();
        setPelanggan(pelanggan);
        setPetugas(petugas);
    }

    public void tambahDetail(Produk produk, BigDecimal jumlah) {
        produk.cekJumlah(jumlah);
        for (DetailPenjualan item : detail) {
            if (item.getProduk().getId().equals(produk.getId())) {
                item.setJumlah(item.getJumlah().add(jumlah));
                return;
            }
        }
        detail.add(new DetailPenjualan(produk, jumlah));
    }

    public void hapusDetail(int indeks) {
        detail.remove(indeks);
    }

    public BigDecimal getBruto() {
        BigDecimal bruto = BigDecimal.ZERO;
        for (DetailPenjualan item : detail) bruto = bruto.add(item.hitungSubtotal());
        return Nilai.uang(bruto);
    }

    public BigDecimal getDiskon() {
        return pelanggan.hitungDiskon(getBruto());
    }

    public BigDecimal hitungTotal() {
        return getBruto().subtract(getDiskon());
    }

    public BigDecimal getKembali() {
        BigDecimal kembali = tunai.subtract(hitungTotal());
        if (kembali.signum() < 0)
            throw new IllegalArgumentException(
                    "Pembayaran kurang " + Nilai.rp(kembali.abs()) + ".");
        return kembali;
    }

    public String getNo() {
        return no;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public List<DetailPenjualan> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    public BigDecimal getTunai() {
        return tunai;
    }

    public void setTunai(BigDecimal n) {
        tunai = Nilai.uang(n);
    }

    public void setPelanggan(Pelanggan p) {
        pelanggan = Objects.requireNonNull(p);
    }

    public void setPetugas(Petugas p) {
        petugas = Objects.requireNonNull(p);
    }
}
