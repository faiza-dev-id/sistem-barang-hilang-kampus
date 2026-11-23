package util;

import exception.ValidasiException;

// Pemeriksaan isian yang dipakai berulang oleh service.
public final class Validasi {

    private Validasi() { }

    // Isian wajib: tidak boleh null atau hanya spasi. Mengembalikan teks yang sudah di-trim.
    public static String wajib(String teks, String namaIsian) throws ValidasiException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new ValidasiException(namaIsian + " wajib diisi");
        }
        return teks.trim();
    }

    public static void maks(String teks, int batas, String namaIsian) throws ValidasiException {
        if (teks != null && teks.length() > batas) {
            throw new ValidasiException(namaIsian + " terlalu panjang (maksimal " + batas + " karakter)");
        }
    }

    public static void email(String email) throws ValidasiException {
        String e = wajib(email, "Email");
        int at = e.indexOf('@');
        if (at < 1 || at == e.length() - 1 || e.indexOf('@', at + 1) >= 0 || e.contains(" ")) {
            throw new ValidasiException("Format email tidak valid");
        }
        maks(e, 150, "Email");
    }

    public static void password(String password) throws ValidasiException {
        if (password == null || password.length() < 6) {
            throw new ValidasiException("Password minimal 6 karakter");
        }
        if (PasswordUtil.sudahTerhash(password)) {
            throw new ValidasiException("Password tidak valid");
        }
    }
}
