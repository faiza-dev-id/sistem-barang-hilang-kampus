package service;

import dao.PenggunaDao;
import dao.Sesi;
import exception.SistemException;
import model.Pelapor;
import model.User;
import util.PasswordUtil;

// Mengelola login, logout, dan pendaftaran akun (use case Login / Logout, proses 1.0 di DFD).
public class AuthService {

    private User penggunaAktif;

    // Mengembalikan User jika email dan password cocok, atau null jika gagal.
    public User login(String email, String password) throws SistemException {
        if (email == null || password == null || email.trim().isEmpty()) {
            return null;
        }
        try (Sesi sesi = Sesi.baca()) {
            User user = new PenggunaDao(sesi.koneksi()).cariByEmail(email.trim());
            if (user != null && user.login(email.trim(), password)) {
                penggunaAktif = user;
                return user;
            }
            return null;
        }
    }

    // Mendaftarkan akun Pelapor baru. Peran selalu PELAPOR; akun Admin dan Petugas hanya dibuat Admin.
    // Mengembalikan null jika berhasil, atau pesan kesalahan jika isian tidak valid / email sudah dipakai.
    public String daftarPelapor(String nama, String email, String noIdentitas, String noTelepon,
                                String password, String ulangiPassword) throws SistemException {
        String galat = ValidasiAkunService.periksaPendaftaran(nama, email, noIdentitas, noTelepon, password, ulangiPassword);
        if (galat != null) {
            return galat;
        }
        String emailBersih = email.trim().toLowerCase();
        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            if (dao.emailDipakai(emailBersih, 0)) {
                return "Email sudah terdaftar. Gunakan email lain atau langsung masuk.";
            }
            dao.simpan(new Pelapor(0, nama.trim(), emailBersih, PasswordUtil.hash(password),
                    ValidasiAkunService.bersihkanTelepon(noTelepon), noIdentitas.trim()));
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

    public boolean sudahLogin() { return penggunaAktif != null; }

    public User getPenggunaAktif() { return penggunaAktif; }
}
