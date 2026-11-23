package dao;

import exception.DatabaseException;
import model.Admin;
import model.Pelapor;
import model.Peran;
import model.Petugas;
import model.User;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PenggunaDao extends DaoDasar implements Dao<User> {

    public PenggunaDao(Connection koneksi) { super(koneksi); }

    // Membuat objek sesuai peran (polymorphism: User bisa berupa Admin, Petugas, atau Pelapor).
    private static User peta(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_user");
        String nama = rs.getString("nama"), email = rs.getString("email"), hash = rs.getString("password_hash");
        String telp = rs.getString("no_telepon"), noId = rs.getString("no_identitas");
        switch (Peran.valueOf(rs.getString("peran"))) {
            case ADMIN:   return new Admin(id, nama, email, hash, telp, noId);
            case PETUGAS: return new Petugas(id, nama, email, hash, telp, noId);
            default:      return new Pelapor(id, nama, email, hash, telp, noId);
        }
    }

    @Override
    public User simpan(User u) throws DatabaseException {
        u.setIdUser(sisip("INSERT INTO pengguna (nama, email, password_hash, peran, no_telepon, no_identitas) "
                + "VALUES (?, ?, ?, ?, ?, ?)", u.getNama(), u.getEmail(), u.getPasswordHash(), u.getPeran(),
                u.getNoTelepon(), u.getNoIdentitas()));
        return u;
    }

    @Override
    public void perbarui(User u) throws DatabaseException {
        ubah("UPDATE pengguna SET nama = ?, email = ?, password_hash = ?, no_telepon = ?, no_identitas = ? "
                + "WHERE id_user = ?", u.getNama(), u.getEmail(), u.getPasswordHash(), u.getNoTelepon(),
                u.getNoIdentitas(), u.getIdUser());
    }

    @Override
    public void hapus(int id) throws DatabaseException {
        ubah("DELETE FROM pengguna WHERE id_user = ?", id);
    }

    @Override
    public User cariById(int id) throws DatabaseException {
        return satu(PenggunaDao::peta, "SELECT * FROM pengguna WHERE id_user = ?", id);
    }

    @Override
    public List<User> semua() throws DatabaseException {
        return daftar(PenggunaDao::peta, "SELECT * FROM pengguna ORDER BY id_user");
    }

    public User cariByEmail(String email) throws DatabaseException {
        return satu(PenggunaDao::peta, "SELECT * FROM pengguna WHERE LOWER(email) = LOWER(?)", email);
    }

    // Email sudah dipakai pengguna lain? (kecualiId = id pengguna yang sedang diubah, 0 jika menambah)
    public boolean emailDipakai(String email, int kecualiId) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM pengguna WHERE LOWER(email) = LOWER(?) AND id_user <> ?",
                email, kecualiId) > 0;
    }

    public int hitungByPeran(Peran peran) throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM pengguna WHERE peran = ?", peran);
    }

    public int jumlah() throws DatabaseException {
        return hitung("SELECT COUNT(*) FROM pengguna");
    }
}
