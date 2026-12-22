package id.kopma.model;

import id.kopma.util.Nilai;

import java.math.BigDecimal;

public final class AnggotaKoperasi extends Pelanggan {
    private static final BigDecimal PERSEN = BigDecimal.valueOf(5);

    public AnggotaKoperasi() {}

    public AnggotaKoperasi(String id, String nama, String nomor) {
        super(id, nama, Nilai.kode(Nilai.teks(nomor, "Nomor anggota", 24)));
    }

    public void setNoAnggota(String nomor) {
        setNomor(nomor);
    }

    @Override
    public String getJenis() {
        return "Anggota";
    }

    @Override
    public BigDecimal getDiskonPersen() {
        return PERSEN;
    }

    @Override
    public BigDecimal hitungDiskon(BigDecimal bruto) {
        return Nilai.bulat(bruto.multiply(PERSEN).movePointLeft(2));
    }
}
