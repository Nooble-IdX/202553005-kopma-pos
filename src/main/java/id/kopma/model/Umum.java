package id.kopma.model;

import java.math.BigDecimal;

public final class Umum extends Pelanggan {
    public Umum() {}

    public Umum(String id, String nama) {
        super(id, nama, null);
    }

    @Override
    public String getJenis() {
        return "Umum";
    }

    @Override
    public BigDecimal getDiskonPersen() {
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal hitungDiskon(BigDecimal bruto) {
        return BigDecimal.ZERO;
    }
}
