package dao;

import exception.DatabaseException;
import model.Klaim;
import model.StatusKlaim;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class KlaimDao extends DaoDasar implements Dao<Klaim> {

    public KlaimDao(Connection koneksi) { super(koneksi); }

    private static Klaim peta(ResultSet rs) throws SQLException {
        return new Klaim(rs.getInt("id_klaim"), rs.getInt("id_laporan_temuan"), rs.getInt("id_pelapor"),
                rs.getString("bukti_kepemilikan"), StatusKlaim.valueOf(rs.getString("status_klaim")),
                rs.getDate("tanggal_klaim").toLocalDate(), rs.getBoolean("perlu_tinjau_ulang"));
    }

    @Override
    public Klaim simpan(Klaim kl) throws DatabaseException {
        kl.setIdKlaim(sisip("INSERT INTO klaim (id_laporan_temuan, id_pelapor, bukti_kepemilikan, status_klaim, "
                        + "tanggal_klaim, perlu_tinjau_ulang) VALUES (?, ?, ?, ?, ?, ?)", kl.getIdLaporanTemuan(),
                kl.getIdPelapor(), kl.getBuktiKepemilikan(), kl.getStatusKlaim(), kl.getTanggalKlaim(),
                kl.isPerluTinjauUlang()));
        return kl;
    }

    @Override
    public void perbarui(Klaim kl) throws DatabaseException {
        ubah("UPDATE klaim SET status_klaim = ?, perlu_tinjau_ulang = ? WHERE id_klaim = ?",
                kl.getStatusKlaim(), kl.isPerluTinjauUlang(), kl.getIdKlaim());
    }

    @Override
    public void hapus(int id) throws DatabaseException {
        ubah("DELETE FROM klaim WHERE id_klaim = ?", id);
    }

    @Override
    public Klaim cariById(int id) throws DatabaseException {
        return satu(KlaimDao::peta, "SELECT * FROM klaim WHERE id_klaim = ?", id);
    }

    @Override
    public List<Klaim> semua() throws DatabaseException {
        return daftar(KlaimDao::peta, "SELECT * FROM klaim ORDER BY id_klaim");
    }

    public List<Klaim> byPelapor(int idPelapor) throws DatabaseException {
        return daftar(KlaimDao::peta, "SELECT * FROM klaim WHERE id_pelapor = ? ORDER BY id_klaim DESC", idPelapor);
    }

    public List<Klaim> byLaporan(int idLaporanTemuan) throws DatabaseException {
        return daftar(KlaimDao::peta, "SELECT * FROM klaim WHERE id_laporan_temuan = ? ORDER BY id_klaim", idLaporanTemuan);
    }

    public List<Klaim> byStatus(StatusKlaim status, boolean perluTinjauUlang) throws DatabaseException {
        return daftar(KlaimDao::peta, "SELECT * FROM klaim WHERE status_klaim = ? AND perlu_tinjau_ulang = ? "
                + "ORDER BY id_klaim", status, perluTinjauUlang);
    }

    // Klaim yang siap diserahkan Petugas: Disetujui, tidak sedang ditinjau ulang, dan barangnya
    // belum diserahkan (status barang masih Diklaim, bukan Dikembalikan).
    public List<Klaim> siapSerah() throws DatabaseException {
        return daftar(KlaimDao::peta,
                "SELECT k.* FROM klaim k JOIN laporan l ON l.id_laporan = k.id_laporan_temuan "
                        + "WHERE k.status_klaim = 'DISETUJUI' AND k.perlu_tinjau_ulang = FALSE "
                        + "AND l.status_barang = 'DIKLAIM' ORDER BY k.id_klaim");
    }

    // Pelapor sudah punya klaim yang masih berjalan (Diajukan atau Disetujui) atas barang ini?
    public boolean adaKlaimAktif(int idLaporanTemuan, int idPelapor) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM klaim WHERE id_laporan_temuan = ? AND id_pelapor = ? "
                + "AND status_klaim IN ('DIAJUKAN', 'DISETUJUI')", idLaporanTemuan, idPelapor) > 0;
    }

    public int jumlahByPelapor(int idPelapor) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM klaim WHERE id_pelapor = ?", idPelapor);
    }

    public int jumlahStatus(StatusKlaim status, LocalDate dari, LocalDate sampai) throws DatabaseException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM klaim WHERE status_klaim = ?");
        java.util.ArrayList<Object> p = new java.util.ArrayList<>();
        p.add(status);
        if (dari != null) { sql.append(" AND tanggal_klaim >= ?"); p.add(dari); }
        if (sampai != null) { sql.append(" AND tanggal_klaim <= ?"); p.add(sampai); }
        return hitung(sql.toString(), p.toArray());
    }
}