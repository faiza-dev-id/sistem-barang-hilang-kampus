package dao;

import exception.DatabaseException;
import model.PenyimpananBarang;
import model.StatusBarang;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PenyimpananDao extends DaoDasar implements Dao<PenyimpananBarang> {

    public PenyimpananDao(Connection koneksi) { super(koneksi); }

    private static PenyimpananBarang peta(ResultSet rs) throws SQLException {
        return new PenyimpananBarang(rs.getInt("id_penyimpanan"), rs.getInt("id_laporan"), rs.getInt("id_petugas"),
                rs.getString("lokasi_penyimpanan"), rs.getDate("tanggal_terima").toLocalDate(),
                StatusBarang.valueOf(rs.getString("status_barang")));
    }

    @Override
    public PenyimpananBarang simpan(PenyimpananBarang p) throws DatabaseException {
        p.setIdPenyimpanan(sisip("INSERT INTO penyimpanan (id_laporan, id_petugas, lokasi_penyimpanan, tanggal_terima, "
                + "status_barang) VALUES (?, ?, ?, ?, ?)", p.getIdLaporan(), p.getIdPetugas(),
                p.getLokasiPenyimpanan(), p.getTanggalTerima(), p.getStatusBarang()));
        return p;
    }

    @Override
    public void perbarui(PenyimpananBarang p) throws DatabaseException {
        ubah("UPDATE penyimpanan SET status_barang = ? WHERE id_penyimpanan = ?", p.getStatusBarang(), p.getIdPenyimpanan());
    }

    @Override
    public void hapus(int id) throws DatabaseException {
        ubah("DELETE FROM penyimpanan WHERE id_penyimpanan = ?", id);
    }

    @Override
    public PenyimpananBarang cariById(int id) throws DatabaseException {
        return satu(PenyimpananDao::peta, "SELECT * FROM penyimpanan WHERE id_penyimpanan = ?", id);
    }

    @Override
    public List<PenyimpananBarang> semua() throws DatabaseException {
        return daftar(PenyimpananDao::peta, "SELECT * FROM penyimpanan ORDER BY id_penyimpanan DESC");
    }

    public PenyimpananBarang cariByLaporan(int idLaporan) throws DatabaseException {
        return satu(PenyimpananDao::peta, "SELECT * FROM penyimpanan WHERE id_laporan = ?", idLaporan);
    }

    public int jumlahByPetugas(int idPetugas) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM penyimpanan WHERE id_petugas = ?", idPetugas);
    }

    public int jumlahStatus(StatusBarang status, LocalDate dari, LocalDate sampai) throws DatabaseException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM penyimpanan WHERE status_barang = ?");
        java.util.ArrayList<Object> p = new java.util.ArrayList<>();
        p.add(status);
        if (dari != null) { sql.append(" AND tanggal_terima >= ?"); p.add(dari); }
        if (sampai != null) { sql.append(" AND tanggal_terima <= ?"); p.add(sampai); }
        return hitung(sql.toString(), p.toArray());
    }
}
