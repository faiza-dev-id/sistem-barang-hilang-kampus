package dao;

import exception.DatabaseException;
import model.Riwayat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// Riwayat adalah catatan audit: hanya boleh ditambah dan dibaca.
public class RiwayatDao extends DaoDasar implements Dao<Riwayat> {

    public RiwayatDao(Connection koneksi) { super(koneksi); }

    private static Riwayat peta(ResultSet rs) throws SQLException {
        return new Riwayat(rs.getInt("id_riwayat"), rs.getInt("id_laporan"),
                rs.getString("deskripsi_perubahan"), rs.getTimestamp("waktu_ubah").toLocalDateTime());
    }

    @Override
    public Riwayat simpan(Riwayat r) throws DatabaseException {
        String teks = r.getDeskripsiPerubahan();
        if (teks.length() > 1000) teks = teks.substring(0, 1000);
        r.setIdRiwayat(sisip("INSERT INTO riwayat (id_laporan, deskripsi_perubahan, waktu_ubah) VALUES (?, ?, ?)",
                r.getIdLaporan(), teks, r.getWaktuUbah()));
        return r;
    }

    // Jalan pintas: mencatat satu baris riwayat.
    public void catat(int idLaporan, String deskripsi) throws DatabaseException {
        simpan(new Riwayat(idLaporan, deskripsi));
    }

    @Override
    public void perbarui(Riwayat r) {
        throw new UnsupportedOperationException("Riwayat tidak dapat diubah");
    }

    @Override
    public void hapus(int id) {
        throw new UnsupportedOperationException("Riwayat tidak dapat dihapus");
    }

    @Override
    public Riwayat cariById(int id) throws DatabaseException {
        return satu(RiwayatDao::peta, "SELECT * FROM riwayat WHERE id_riwayat = ?", id);
    }

    @Override
    public List<Riwayat> semua() throws DatabaseException {
        return daftar(RiwayatDao::peta, "SELECT * FROM riwayat ORDER BY id_riwayat DESC");
    }

    public List<Riwayat> byLaporan(int idLaporan) throws DatabaseException {
        return daftar(RiwayatDao::peta, "SELECT * FROM riwayat WHERE id_laporan = ? ORDER BY id_riwayat", idLaporan);
    }
}
