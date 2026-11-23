package service;

import dao.PenggunaDao;
import dao.Sesi;
import exception.SistemException;
import model.User;

// Mengelola login dan logout (use case Login / Logout, proses 1.0 di DFD).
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

    public void logout() {
        if (penggunaAktif != null) {
            penggunaAktif.logout();
            penggunaAktif = null;
        }
    }

    public boolean sudahLogin() { return penggunaAktif != null; }

    public User getPenggunaAktif() { return penggunaAktif; }
}
