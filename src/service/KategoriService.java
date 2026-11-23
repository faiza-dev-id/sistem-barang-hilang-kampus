package service;

import dao.KategoriDao;
import dao.Sesi;
import exception.AturanBisnisException;
import exception.DataTidakDitemukanException;
import exception.SistemException;
import exception.ValidasiException;
import model.Kategori;
import util.Validasi;

import java.util.List;

// Pengelolaan kategori barang oleh Admin (proses 1.0 di DFD, penyimpanan D5).
public class KategoriService {

    public Kategori tambah(String nama) throws SistemException {
        String bersih = periksaNama(nama);
        try (Sesi sesi = Sesi.transaksi()) {
            KategoriDao dao = new KategoriDao(sesi.koneksi());
            if (dao.namaDipakai(bersih, 0)) throw new ValidasiException("Kategori '" + bersih + "' sudah ada");
            Kategori k = dao.simpan(new Kategori(bersih));
            sesi.commit();
            return k;
        }
    }

    public void ubah(int idKategori, String namaBaru) throws SistemException {
        String bersih = periksaNama(namaBaru);
        try (Sesi sesi = Sesi.transaksi()) {
            KategoriDao dao = new KategoriDao(sesi.koneksi());
            Kategori k = ambil(dao, idKategori);
            if (dao.namaDipakai(bersih, idKategori)) throw new ValidasiException("Kategori '" + bersih + "' sudah ada");
            k.setNamaKategori(bersih);
            dao.perbarui(k);
            sesi.commit();
        }
    }

    public void hapus(int idKategori) throws SistemException {
        try (Sesi sesi = Sesi.transaksi()) {
            KategoriDao dao = new KategoriDao(sesi.koneksi());
            ambil(dao, idKategori);
            if (dao.jumlahDipakaiLaporan(idKategori) > 0) {
                throw new AturanBisnisException("Kategori masih dipakai oleh laporan");
            }
            dao.hapus(idKategori);
            sesi.commit();
        }
    }

    public List<Kategori> getSemua() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KategoriDao(sesi.koneksi()).semua();
        }
    }

    public Kategori cariById(int idKategori) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KategoriDao(sesi.koneksi()).cariById(idKategori);
        }
    }

    private String periksaNama(String nama) throws ValidasiException {
        String bersih = Validasi.wajib(nama, "Nama kategori");
        Validasi.maks(bersih, 100, "Nama kategori");
        return bersih;
    }

    private Kategori ambil(KategoriDao dao, int id) throws SistemException {
        Kategori k = dao.cariById(id);
        if (k == null) throw new DataTidakDitemukanException("Kategori tidak ditemukan");
        return k;
    }
}
