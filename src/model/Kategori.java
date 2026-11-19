package model;

import service.DataStore;

import java.util.ArrayList;

public class Kategori {
    private int idKategori;
    private String namaKategori;

    public Kategori(int idKategori, String namaKategori) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
    }

    public void tambah() {
        periksaNama(namaKategori);
        ArrayList<Kategori> daftar = DataStore.getInstance().getDaftarKategori();
        daftar.add(this);
    }

    public void ubah(String namaBaru) {
        periksaNama(namaBaru);
        this.namaKategori = namaBaru.trim();
    }

    public void hapus() {
        DataStore data = DataStore.getInstance();
        for (LaporanBarang l : data.getDaftarLaporan()) {
            if (l.getIdKategori() == idKategori) {
                throw new IllegalStateException("Kategori masih dipakai oleh laporan");
            }
        }
        data.getDaftarKategori().remove(this);
    }

    private void periksaNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori tidak boleh kosong");
        }
        for (Kategori k : DataStore.getInstance().getDaftarKategori()) {
            if (k != this && k.getNamaKategori().equalsIgnoreCase(nama.trim())) {
                throw new IllegalArgumentException("Kategori '" + nama.trim() + "' sudah ada");
            }
        }
    }

    public int getIdKategori() { return idKategori; }
    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    @Override
    public String toString() {
        return namaKategori;
    }
}
