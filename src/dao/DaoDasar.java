package dao;

import exception.DatabaseException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Kelas induk semua DAO: menyimpan koneksi dan fungsi bantu JDBC (inheritance).
abstract class DaoDasar {

    protected final Connection k;

    protected DaoDasar(Connection koneksi) {
        this.k = koneksi;
    }

    // Mengubah SQLException menjadi DatabaseException agar lapisan atas tidak bergantung pada JDBC.
    protected DatabaseException galat(String aksi, SQLException e) {
        String pesan = e.getMessage();
        if (e.getErrorCode() == 1062) pesan = "data ganda (nilai unik sudah dipakai)";
        else if (e.getErrorCode() == 1451) pesan = "data masih dipakai oleh data lain";
        return new DatabaseException("Gagal " + aksi + ": " + pesan, e);
    }

    // INSERT dan mengembalikan id yang dibuat AUTO_INCREMENT oleh database.
    protected int sisip(String sql, Object... parameter) throws DatabaseException {
        try (PreparedStatement ps = k.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, parameter);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                return kunci.next() ? kunci.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw galat("menyimpan data", e);
        }
    }

    // UPDATE atau DELETE; mengembalikan jumlah baris yang berubah.
    protected int ubah(String sql, Object... parameter) throws DatabaseException {
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            isi(ps, parameter);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw galat("mengubah data", e);
        }
    }

    // Mengubah baris hasil SELECT menjadi objek.
    @FunctionalInterface
    protected interface Pemeta<T> {
        T dari(ResultSet rs) throws SQLException;
    }

    protected <T> List<T> daftar(Pemeta<T> pemeta, String sql, Object... parameter) throws DatabaseException {
        List<T> hasil = new ArrayList<>();
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            isi(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(pemeta.dari(rs));
            }
        } catch (SQLException e) {
            throw galat("membaca data", e);
        }
        return hasil;
    }

    protected <T> T satu(Pemeta<T> pemeta, String sql, Object... parameter) throws DatabaseException {
        List<T> hasil = daftar(pemeta, sql, parameter);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    protected int hitung(String sql, Object... parameter) throws DatabaseException {
        try (PreparedStatement ps = k.prepareStatement(sql)) {
            isi(ps, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw galat("membaca data", e);
        }
    }

    private void isi(PreparedStatement ps, Object[] parameter) throws SQLException {
        for (int i = 0; i < parameter.length; i++) {
            Object p = parameter[i];
            if (p instanceof LocalDateTime) ps.setTimestamp(i + 1, Timestamp.valueOf((LocalDateTime) p));
            else if (p instanceof LocalDate) ps.setDate(i + 1, java.sql.Date.valueOf((LocalDate) p));
            else if (p instanceof Enum) ps.setString(i + 1, ((Enum<?>) p).name());
            else ps.setObject(i + 1, p);
        }
    }
}
