package dao;

import exception.DatabaseException;
import model.JenisLaporan;
import model.LaporanBarang;
import model.LaporanHilang;
import model.LaporanTemuan;
import model.StatusBarang;
import model.StatusLaporan;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Laporan barang hilang dan temuan disimpan dalam satu tabel; kolom jenis menentukan kelasnya.
public class LaporanDao extends DaoDasar implements Dao<LaporanBarang> {

    public LaporanDao(Connection koneksi) { super(koneksi); }

    private static LaporanBarang peta(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_laporan"), idUser = rs.getInt("id_user"), idKat = rs.getInt("id_kategori");
        String nama = rs.getString("nama_barang"), desk = rs.getString("deskripsi"), lokasi = rs.getString("lokasi");
        String foto = rs.getString("foto");
        java.time.LocalDateTime waktu = rs.getTimestamp("waktu_kejadian").toLocalDateTime();
        LaporanBarang l;
        if (JenisLaporan.HILANG.name().equals(rs.getString("jenis"))) {
            l = new LaporanHilang(id, idUser, idKat, nama, desk, lokasi, waktu, foto);
        } else {
            LaporanTemuan t = new LaporanTemuan(id, idUser, idKat, nama, desk, lokasi, waktu, foto);
            String sb = rs.getString("status_barang");
            if (sb != null) t.setStatusBarang(StatusBarang.valueOf(sb));
            l = t;
        }
        l.setStatusLaporan(StatusLaporan.valueOf(rs.getString("status_laporan")));
        l.setSelesai(rs.getBoolean("selesai"));
        return l;
    }

    private static StatusBarang statusBarangDari(LaporanBarang l) {
        return (l instanceof LaporanTemuan) ? ((LaporanTemuan) l).getStatusBarang() : null;
    }

    @Override
    public LaporanBarang simpan(LaporanBarang l) throws DatabaseException {
        l.setIdLaporan(sisip("INSERT INTO laporan (jenis, id_user, id_kategori, nama_barang, deskripsi, lokasi, "
                + "waktu_kejadian, foto, status_laporan, selesai, status_barang) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                l.getJenisLaporan(), l.getIdUser(), l.getIdKategori(), l.getNamaBarang(), l.getDeskripsi(),
                l.getLokasi(), l.getWaktuKejadian(), l.getFoto(), l.getStatusLaporan(), l.isSelesai(),
                statusBarangDari(l)));
        return l;
    }

    // Yang dapat berubah setelah laporan dibuat hanyalah status laporan, penanda selesai, dan status barang.
    @Override
    public void perbarui(LaporanBarang l) throws DatabaseException {
        ubah("UPDATE laporan SET status_laporan = ?, selesai = ?, status_barang = ? WHERE id_laporan = ?",
                l.getStatusLaporan(), l.isSelesai(), statusBarangDari(l), l.getIdLaporan());
    }

    @Override
    public void hapus(int id) throws DatabaseException {
        ubah("DELETE FROM laporan WHERE id_laporan = ?", id);
    }

    @Override
    public LaporanBarang cariById(int id) throws DatabaseException {
        return satu(LaporanDao::peta, "SELECT * FROM laporan WHERE id_laporan = ?", id);
    }

    @Override
    public List<LaporanBarang> semua() throws DatabaseException {
        return daftar(LaporanDao::peta, "SELECT * FROM laporan ORDER BY id_laporan");
    }

    public List<LaporanBarang> byUser(int idUser) throws DatabaseException {
        return daftar(LaporanDao::peta, "SELECT * FROM laporan WHERE id_user = ? ORDER BY id_laporan DESC", idUser);
    }

    public List<LaporanBarang> byStatus(StatusLaporan status) throws DatabaseException {
        return daftar(LaporanDao::peta, "SELECT * FROM laporan WHERE status_laporan = ? ORDER BY id_laporan", status);
    }

    public int jumlahByUser(int idUser) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM laporan WHERE id_user = ?", idUser);
    }

    // Laporan temuan terverifikasi yang barangnya belum diterima Petugas.
    public List<LaporanBarang> temuanMenungguPenerimaan() throws DatabaseException {
        return daftar(LaporanDao::peta, "SELECT * FROM laporan WHERE jenis = 'TEMUAN' AND status_laporan = 'TERVERIFIKASI' "
                + "AND status_barang IS NULL ORDER BY id_laporan");
    }

    public List<LaporanBarang> hilangUntukDicocokkan() throws DatabaseException {
        return daftar(LaporanDao::peta, "SELECT * FROM laporan WHERE jenis = 'HILANG' AND status_laporan = 'TERVERIFIKASI' "
                + "AND selesai = FALSE ORDER BY id_laporan");
    }

    // Barang temuan berstatus Tersimpan, dengan pencarian kata kunci dan kategori (boleh kosong).
    public List<LaporanBarang> temuanTersimpan(String kataKunci, Integer idKategori) throws DatabaseException {
        StringBuilder sql = new StringBuilder("SELECT * FROM laporan WHERE jenis = 'TEMUAN' "
                + "AND status_laporan = 'TERVERIFIKASI' AND status_barang = 'TERSIMPAN'");
        java.util.ArrayList<Object> p = new java.util.ArrayList<>();
        if (idKategori != null) {
            sql.append(" AND id_kategori = ?");
            p.add(idKategori);
        }
        if (kataKunci != null && !kataKunci.trim().isEmpty()) {
            sql.append(" AND (LOWER(nama_barang) LIKE ? OR LOWER(deskripsi) LIKE ? OR LOWER(lokasi) LIKE ?)");
            String pola = "%" + kataKunci.trim().toLowerCase() + "%";
            p.add(pola);
            p.add(pola);
            p.add(pola);
        }
        sql.append(" ORDER BY id_laporan");
        return daftar(LaporanDao::peta, sql.toString(), p.toArray());
    }

    // Rekap jumlah laporan per jenis dan status. jenis, dari, sampai boleh null (periode memakai waktu kejadian).
    // Kunci hasil berbentuk "JENIS|STATUS".
    public Map<String, Integer> rekapStatus(JenisLaporan jenis, LocalDate dari, LocalDate sampai) throws DatabaseException {
        StringBuilder sql = new StringBuilder("SELECT jenis, status_laporan, COUNT(*) FROM laporan WHERE 1 = 1");
        java.util.ArrayList<Object> p = new java.util.ArrayList<>();
        if (jenis != null) { sql.append(" AND jenis = ?"); p.add(jenis); }
        if (dari != null) { sql.append(" AND DATE(waktu_kejadian) >= ?"); p.add(dari); }
        if (sampai != null) { sql.append(" AND DATE(waktu_kejadian) <= ?"); p.add(sampai); }
        sql.append(" GROUP BY jenis, status_laporan");
        Map<String, Integer> hasil = new LinkedHashMap<>();
        for (Object[] baris : daftar(rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3)},
                sql.toString(), p.toArray())) {
            hasil.put(baris[0] + "|" + baris[1], (Integer) baris[2]);
        }
        return hasil;
    }
}
