package util;

import exception.ValidasiException;

import java.util.regex.Pattern;

// Pemeriksaan isian yang dipakai berulang oleh service.
public final class Validasi {

    // Panjang minimal password. Dipakai semua form dan service agar aturannya sama.
    public static final int PASSWORD_MINIMAL = 8;

    // Format email: satu @, bagian lokal tanpa spasi, dan domain berisi minimal satu titik.
    private static final Pattern FORMAT_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");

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
        if (!FORMAT_EMAIL.matcher(e).matches()) {
            throw new ValidasiException("Format email tidak valid");
        }
        maks(e, 150, "Email");
    }

    public static void password(String password) throws ValidasiException {
        if (password == null || password.length() < PASSWORD_MINIMAL) {
            throw new ValidasiException("Password minimal " + PASSWORD_MINIMAL + " karakter");
        }
        if (PasswordUtil.sudahTerhash(password)) {
            throw new ValidasiException("Password tidak valid");
        }
    }
}