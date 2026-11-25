
package service;

import dao.PenggunaDao;
import dao.Sesi;
import exception.SistemException;
import model.Pelapor;
import model.User;
import util.PasswordUtil;

public class AuthService {

    private User penggunaAktif;

    // Login pengguna
    public User login(String email, String password) throws SistemException {
        if (email == null || password == null || email.trim().isEmpty()) {
            return null;
        }

        try (Sesi sesi = Sesi.baca()) {
            User user = new PenggunaDao(sesi.koneksi())
                    .cariByEmail(email.trim());

            if (user != null && user.login(email.trim(), password)) {
                penggunaAktif = user;
                return user;
            }

            return null;
        }
    }

    // Pendaftaran lama tetap bisa digunakan
    public String daftarPelapor(String nama, String email,
                                String noIdentitas, String noTelepon,
                                String password, String ulangiPassword)
            throws SistemException {

        return daftarPelapor(nama, email, noIdentitas, noTelepon,
                password, ulangiPassword, null, null);
    }

    // Pendaftaran dengan pertanyaan keamanan
    public String daftarPelapor(String nama, String email,
                                String noIdentitas, String noTelepon,
                                String password, String ulangiPassword,
                                String pertanyaan, String jawaban)
            throws SistemException {

        String galat = ValidasiAkunService.periksaPendaftaran(
                nama, email, noIdentitas, noTelepon,
                password, ulangiPassword
        );

        if (galat != null) {
            return galat;
        }

        if ((pertanyaan == null) != (jawaban == null)) {
            return "Pertanyaan dan jawaban keamanan harus diisi.";
        }

        if (pertanyaan != null &&
                (pertanyaan.trim().isEmpty() ||
                        jawaban.trim().isEmpty())) {
            return "Pertanyaan dan jawaban keamanan wajib diisi.";
        }

        String emailBersih = email.trim().toLowerCase();

        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());

            if (dao.emailDipakai(emailBersih, 0)) {
                return "Email sudah terdaftar. Gunakan email lain atau langsung masuk.";
            }

            Pelapor pelapor = new Pelapor(
                    0,
                    nama.trim(),
                    emailBersih,
                    PasswordUtil.hash(password),
                    ValidasiAkunService.bersihkanTelepon(noTelepon),
                    noIdentitas.trim()
            );

            dao.simpan(pelapor);

            if (pertanyaan != null) {
                dao.simpanKeamanan(
                        pelapor.getIdUser(),
                        pertanyaan.trim(),
                        PasswordUtil.hash(jawaban.trim().toLowerCase())
                );
            }

            sesi.commit();
            return null;
        }
    }

    // Mengambil pertanyaan keamanan dari email
    public String ambilPertanyaanKeamanan(String email)
            throws SistemException {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        try (Sesi sesi = Sesi.baca()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());

            return dao.cariPertanyaanKeamanan(email.trim());
        }
    }

    // Memeriksa jawaban keamanan
    public boolean periksaJawabanKeamanan(String email, String jawaban)
            throws SistemException {

        if (email == null || jawaban == null ||
                email.trim().isEmpty() || jawaban.trim().isEmpty()) {
            return false;
        }

        try (Sesi sesi = Sesi.baca()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());

            String hash = dao.cariJawabanKeamananHash(email.trim());

            return hash != null && PasswordUtil.cocok(
                    jawaban.trim().toLowerCase(), hash
            );
        }
    }

    // Mengganti password setelah jawaban keamanan cocok
    public String resetPassword(String email, String jawaban,
                                String passwordBaru, String ulangiPassword)
            throws SistemException {

        if (email == null || email.trim().isEmpty()) {
            return "Email wajib diisi.";
        }

        if (jawaban == null || jawaban.trim().isEmpty()) {
            return "Jawaban keamanan wajib diisi.";
        }

        if (passwordBaru == null || passwordBaru.length() < 8) {
            return "Password baru minimal 8 karakter.";
        }

        if (!passwordBaru.equals(ulangiPassword)) {
            return "Konfirmasi password tidak cocok.";
        }

        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());

            User user = dao.cariByEmail(email.trim());

            if (user == null) {
                return "Data akun tidak ditemukan atau jawaban salah.";
            }

            String hash = dao.cariJawabanKeamananHash(email.trim());

            if (hash == null || !PasswordUtil.cocok(
                    jawaban.trim().toLowerCase(), hash)) {
                return "Data akun tidak ditemukan atau jawaban salah.";
            }

            user.gantiPassword(passwordBaru);
            dao.perbarui(user);

            sesi.commit();
            return null;
        }
    }

    public void logout() {
        if (penggunaAktif != null) {
            penggunaAktif.logout();
            penggunaAktif = null;
        }
    }

    public boolean sudahLogin() {
        return penggunaAktif != null;
    }

    public User getPenggunaAktif() {
        return penggunaAktif;
    }
}
