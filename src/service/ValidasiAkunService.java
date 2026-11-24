package service;

import java.util.regex.Pattern;

// Aturan pengisian data akun. Murni pemeriksaan teks, tidak menyentuh database.
public final class ValidasiAkunService {

    public static final int PASSWORD_MINIMAL = 6;

    private static final Pattern NAMA = Pattern.compile("^[\\p{L} .,'-]{2,100}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");
    private static final Pattern IDENTITAS = Pattern.compile("^[A-Za-z0-9]{5,20}$");
    private static final Pattern TELEPON = Pattern.compile("^\\+?[0-9]{8,15}$");

    private ValidasiAkunService() { }

    // Mengembalikan pesan kesalahan pertama yang ditemukan, atau null jika semua isian benar.
    public static String periksaPendaftaran(String nama, String email, String noIdentitas,
                                            String noTelepon, String password, String ulangiPassword) {
        if (kosong(nama)) return "Nama lengkap wajib diisi.";
        if (!NAMA.matcher(nama.trim()).matches()) return "Nama hanya boleh berisi huruf (minimal 2 karakter).";

        if (kosong(email)) return "Email wajib diisi.";
        if (!EMAIL.matcher(email.trim()).matches()) return "Format email tidak valid.";

        if (kosong(noIdentitas)) return "NIM / NIP / NIK wajib diisi.";
        if (!IDENTITAS.matcher(noIdentitas.trim()).matches()) {
            return "NIM / NIP / NIK harus 5-20 karakter huruf atau angka tanpa spasi.";
        }

        if (!kosong(noTelepon) && !TELEPON.matcher(bersihkanTelepon(noTelepon)).matches()) {
            return "No. telepon harus 8-15 angka (boleh diawali +).";
        }

        if (password == null || password.length() < PASSWORD_MINIMAL) {
            return "Password minimal " + PASSWORD_MINIMAL + " karakter.";
        }
        if (!password.equals(ulangiPassword)) return "Ulangi password tidak sama.";
        return null;
    }

    // Menghapus spasi dan tanda hubung dari nomor telepon; null menjadi string kosong.
    public static String bersihkanTelepon(String telepon) {
        return telepon == null ? "" : telepon.replaceAll("[\\s-]", "");
    }

    private static boolean kosong(String s) {
        return s == null || s.trim().isEmpty();
    }
}
