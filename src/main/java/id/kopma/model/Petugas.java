package id.kopma.model;

import id.kopma.util.Nilai;

public final class Petugas {
    private String id, nama, username;

    public Petugas() {}

    public Petugas(String id, String nama, String username) {
        setId(id);
        setNama(nama);
        setUsername(username);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public void setId(String id) {
        this.id = Nilai.kode(id);
    }

    public void setNama(String nama) {
        this.nama = Nilai.teks(nama, "Nama petugas", 100);
    }

    public void setUsername(String username) {
        this.username = Nilai.teks(username, "Nama pengguna", 60);
    }

    @Override
    public String toString() {
        return id + "   " + nama;
    }
}
