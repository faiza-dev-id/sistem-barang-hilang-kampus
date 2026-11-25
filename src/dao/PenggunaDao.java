package dao;

import exception.DatabaseException;
import model.Admin;
import model.Pelapor;
import model.Peran;
import model.Petugas;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PenggunaDao extends DaoDasar implements Dao<User> {

    public PenggunaDao(Connection koneksi) {
        super(koneksi);
    }

    // no_identitas bersifat unik; nilai kosong disimpan sebagai NULL (NULL boleh lebih dari satu).
    private static String kosongJadiNull(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        return teks.trim();
    }

    // Membuat objek sesuai peran
    private static User peta(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_user");
        String nama = rs.getString("nama");
        String email = rs.getString("email");
        String hash = rs.getString("password_hash");
        String telp = rs.getString("no_telepon");
        String noId = rs.getString("no_identitas");
        if (noId == null) {
            noId = "";
        }

        switch (Peran.valueOf(rs.getString("peran"))) {
            case ADMIN:
                return new Admin(id, nama, email, hash, telp, noId);
            case PETUGAS:
                return new Petugas(id, nama, email, hash, telp, noId);
            default:
                return new Pelapor(id, nama, email, hash, telp, noId);
        }
    }

    @Override
    public User simpan(User u) throws DatabaseException {
        u.setIdUser(sisip(
                "INSERT INTO pengguna (nama, email, password_hash, peran, no_telepon, no_identitas) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                u.getNama(),
                u.getEmail(),
                u.getPasswordHash(),
                u.getPeran(),
                u.getNoTelepon(),
                kosongJadiNull(u.getNoIdentitas())
        ));

        return u;
    }

    @Override
    public void perbarui(User u) throws DatabaseException {
        ubah(
                "UPDATE pengguna SET nama = ?, email = ?, password_hash = ?, no_telepon = ?, no_identitas = ? " +
                        "WHERE id_user = ?",
                u.getNama(),
                u.getEmail(),
                u.getPasswordHash(),
                u.getNoTelepon(),
                kosongJadiNull(u.getNoIdentitas()),
                u.getIdUser()
        );
    }

    @Override
    public void hapus(int id) throws DatabaseException {
        ubah("DELETE FROM pengguna WHERE id_user = ?", id);
    }

    @Override
    public User cariById(int id) throws DatabaseException {
        return satu(
                PenggunaDao::peta,
                "SELECT * FROM pengguna WHERE id_user = ?",
                id
        );
    }

    @Override
    public List<User> semua() throws DatabaseException {
        return daftar(
                PenggunaDao::peta,
                "SELECT * FROM pengguna ORDER BY id_user"
        );
    }

    public User cariByEmail(String email) throws DatabaseException {
        return satu(
                PenggunaDao::peta,
                "SELECT * FROM pengguna WHERE LOWER(email) = LOWER(?)",
                email
        );
    }

    // Mengecek apakah email sudah dipakai pengguna lain
    public boolean emailDipakai(String email, int kecualiId)
            throws DatabaseException {

        return hitung(
                "SELECT COUNT(*) FROM pengguna WHERE LOWER(email) = LOWER(?) AND id_user <> ?",
                email,
                kecualiId
        ) > 0;
    }

    // Mengecek apakah NIM/NIP/NIK sudah dipakai pengguna lain.
    // Nilai kosong dianggap tidak dipakai. Untuk akun baru, isi kecualiId dengan 0.
    public boolean noIdentitasDipakai(String noIdentitas, int kecualiId)
            throws DatabaseException {

        if (noIdentitas == null || noIdentitas.trim().isEmpty()) {
            return false;
        }

        return hitung(
                "SELECT COUNT(*) FROM pengguna WHERE no_identitas = ? AND id_user <> ?",
                noIdentitas.trim(),
                kecualiId
        ) > 0;
    }

    public int hitungByPeran(Peran peran) throws DatabaseException {
        return hitung(
                "SELECT COUNT(*) FROM pengguna WHERE peran = ?",
                peran
        );
    }

    public int jumlah() throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM pengguna");
    }

    // ==================== PERTANYAAN KEAMANAN ====================

    // Menyimpan pertanyaan keamanan dan hash jawaban
    public void simpanKeamanan(int idUser, String pertanyaan, String jawabanHash)
            throws DatabaseException {

        ubah(
                "UPDATE pengguna SET pertanyaan_keamanan = ?, jawaban_keamanan_hash = ? WHERE id_user = ?",
                pertanyaan,
                jawabanHash,
                idUser
        );
    }

    // Mengambil pertanyaan keamanan berdasarkan email
    public String cariPertanyaanKeamanan(String email)
            throws DatabaseException {

        String sql =
                "SELECT pertanyaan_keamanan FROM pengguna WHERE LOWER(email) = LOWER(?)";

        try (PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("pertanyaan_keamanan");
                }
                return null;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Gagal mengambil pertanyaan keamanan: " + e.getMessage(),
                    e
            );
        }
    }

    // Mengambil hash jawaban keamanan berdasarkan email
    public String cariJawabanKeamananHash(String email)
            throws DatabaseException {

        String sql =
                "SELECT jawaban_keamanan_hash FROM pengguna WHERE LOWER(email) = LOWER(?)";

        try (PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("jawaban_keamanan_hash");
                }
                return null;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Gagal mengambil jawaban keamanan: " + e.getMessage(),
                    e
            );
        }
    }
}