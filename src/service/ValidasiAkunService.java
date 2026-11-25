package service;

import exception.ValidasiException;
import util.Validasi;

import java.util.regex.Pattern;

// Aturan pengisian data akun saat pendaftaran. Murni pemeriksaan teks, tidak menyentuh database.
// Aturan umum (wajib diisi, email, password) diambil dari util.Validasi supaya hanya ada satu
// sumber; di sini hanya aturan khusus pendaftaran (format nama, NIM/NIP/NIK, dan telepon).
public final class ValidasiAkunService {

    public static final int PASSWORD_MINIMAL = Validasi.PASSWORD_MINIMAL;

    private static final Pattern NAMA = Pattern.compile("^[\\p{L} .,'-]{2,100}$");
    private static final Pattern IDENTITAS = Pattern.compile("^[A-Za-z0-9]{5,20}$");
    private static final Pattern TELEPON = Pattern.compile("^\\+?[0-9]{8,15}$");

    private ValidasiAkunService() { }

    // Melempar ValidasiException pada isian pertama yang tidak valid; tidak melempar apa-apa jika semua benar.
    public static void periksaPendaftaran(String nama, String email, String noIdentitas,
                                          String noTelepon, String password, String ulangiPassword)
            throws ValidasiException {
        String namaBersih = Validasi.wajib(nama, "Nama lengkap");
        if (!NAMA.matcher(namaBersih).matches()) {
            throw new ValidasiException("Nama hanya boleh berisi huruf (minimal 2 karakter)");
        }

        Validasi.email(email);

        String identitas = Validasi.wajib(noIdentitas, "NIM / NIP / NIK");
        if (!IDENTITAS.matcher(identitas).matches()) {
            throw new ValidasiException("NIM / NIP / NIK harus 5-20 karakter huruf atau angka tanpa spasi");
        }

        if (noTelepon != null && !noTelepon.trim().isEmpty()
                && !TELEPON.matcher(bersihkanTelepon(noTelepon)).matches()) {
            throw new ValidasiException("No. telepon harus 8-15 angka (boleh diawali +)");
        }

        Validasi.password(password);
        if (!password.equals(ulangiPassword)) {
            throw new ValidasiException("Ulangi password tidak sama");
        }
    }

    // Menghapus spasi dan tanda hubung dari nomor telepon; null menjadi string kosong.
    public static String bersihkanTelepon(String telepon) {
        return telepon == null ? "" : telepon.replaceAll("[\\s-]", "");
    }
}