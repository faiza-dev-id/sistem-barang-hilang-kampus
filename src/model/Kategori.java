package model;

import java.util.Objects;

public class Kategori {
    private int idKategori;
    private String namaKategori;

    public Kategori(int idKategori, String namaKategori) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
    }

    // Overloading: kategori baru belum punya id (diisi database).
    public Kategori(String namaKategori) {
        this(0, namaKategori);
    }

    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }
    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Kategori && idKategori != 0 && idKategori == ((Kategori) o).idKategori;
    }

    @Override
    public int hashCode() { return Objects.hash(idKategori); }

    @Override
    public String toString() { return namaKategori; }
}
