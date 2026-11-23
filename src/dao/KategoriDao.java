package dao;

import exception.DatabaseException;
import model.Kategori;

import java.sql.Connection;
import java.util.List;

public class KategoriDao extends DaoDasar implements Dao<Kategori> {

    public KategoriDao(Connection koneksi) { super(koneksi); }

    @Override
    public Kategori simpan(Kategori kat) throws DatabaseException {
        kat.setIdKategori(sisip("INSERT INTO kategori (nama_kategori) VALUES (?)", kat.getNamaKategori()));
        return kat;
    }

    @Override
    public void perbarui(Kategori kat) throws DatabaseException {
        ubah("UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?", kat.getNamaKategori(), kat.getIdKategori());
    }

    @Override
    public void hapus(int id) throws DatabaseException {
        ubah("DELETE FROM kategori WHERE id_kategori = ?", id);
    }

    @Override
    public Kategori cariById(int id) throws DatabaseException {
        return satu(rs -> new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori")),
                "SELECT * FROM kategori WHERE id_kategori = ?", id);
    }

    @Override
    public List<Kategori> semua() throws DatabaseException {
        return daftar(rs -> new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori")),
                "SELECT * FROM kategori ORDER BY nama_kategori");
    }

    public boolean namaDipakai(String nama, int kecualiId) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM kategori WHERE LOWER(nama_kategori) = LOWER(?) AND id_kategori <> ?",
                nama, kecualiId) > 0;
    }

    public int jumlahDipakaiLaporan(int idKategori) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM laporan WHERE id_kategori = ?", idKategori);
    }

    public int jumlah() throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM kategori");
    }
}
