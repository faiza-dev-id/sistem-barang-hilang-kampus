package dao;

import exception.DatabaseException;
import model.Pencocokan;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PencocokanDao extends DaoDasar implements Dao<Pencocokan> {

    public PencocokanDao(Connection koneksi) { super(koneksi); }

    private static Pencocokan peta(ResultSet rs) throws SQLException {
        return new Pencocokan(rs.getInt("id_pencocokan"), rs.getInt("id_laporan_hilang"),
                rs.getInt("id_laporan_temuan"), rs.getInt("id_admin"), rs.getTimestamp("waktu").toLocalDateTime());
    }

    @Override
    public Pencocokan simpan(Pencocokan p) throws DatabaseException {
        p.setIdPencocokan(sisip("INSERT INTO pencocokan (id_laporan_hilang, id_laporan_temuan, id_admin, waktu) "
                + "VALUES (?, ?, ?, ?)", p.getIdLaporanHilang(), p.getIdLaporanTemuan(), p.getIdAdmin(), p.getWaktu()));
        return p;
    }

    // Hasil pencocokan tidak diubah; jika keliru, hapus lalu cocokkan ulang.
    @Override
    public void perbarui(Pencocokan p) {
        throw new UnsupportedOperationException("Pencocokan tidak dapat diubah");
    }

    @Override
    public void hapus(int id) throws DatabaseException {
        ubah("DELETE FROM pencocokan WHERE id_pencocokan = ?", id);
    }

    @Override
    public Pencocokan cariById(int id) throws DatabaseException {
        return satu(PencocokanDao::peta, "SELECT * FROM pencocokan WHERE id_pencocokan = ?", id);
    }

    @Override
    public List<Pencocokan> semua() throws DatabaseException {
        return daftar(PencocokanDao::peta, "SELECT * FROM pencocokan ORDER BY id_pencocokan");
    }

    public boolean ada(int idHilang, int idTemuan) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM pencocokan WHERE id_laporan_hilang = ? AND id_laporan_temuan = ?",
                idHilang, idTemuan) > 0;
    }

    public List<Pencocokan> byTemuan(int idTemuan) throws DatabaseException {
        return daftar(PencocokanDao::peta, "SELECT * FROM pencocokan WHERE id_laporan_temuan = ?", idTemuan);
    }

    // Pencocokan atas laporan hilang milik pengguna tertentu.
    public List<Pencocokan> byPemilikHilang(int idUser) throws DatabaseException {
        return daftar(PencocokanDao::peta, "SELECT p.* FROM pencocokan p JOIN laporan l ON l.id_laporan = p.id_laporan_hilang "
                + "WHERE l.id_user = ? ORDER BY p.id_pencocokan", idUser);
    }

    public int jumlahByAdmin(int idAdmin) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM pencocokan WHERE id_admin = ?", idAdmin);
    }
}
