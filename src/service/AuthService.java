package service;

import model.User;

// Mengelola login dan logout (use case Login / Logout, proses 1.0 di DFD).
public class AuthService {

    private final DataStore data = DataStore.getInstance();
    private User penggunaAktif;

    // Mengembalikan User jika email dan password cocok, atau null jika gagal.
    public User login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        for (User user : data.getDaftarPengguna()) {
            if (user.login(email.trim(), password)) {
                penggunaAktif = user;
                return user;
            }
        }
        return null;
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
