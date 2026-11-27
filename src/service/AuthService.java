package service;

import dao.PenggunaDao;
import dao.Sesi;
import exception.SistemException;
import exception.ValidasiException;
import model.Pelapor;
import model.User;
import util.PasswordUtil;
import util.Validasi;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    // Pilihan pertanyaan keamanan untuk form pendaftaran.
    public static final String[] PERTANYAAN_KEAMANAN = {
            "Apa nama panggilan masa kecilmu?",
            "Apa nama hewan peliharaan pertamamu?",
            "Siapa nama guru favoritmu?",
            "Apa makanan favoritmu saat kecil?",
            "Apa nama permainan favoritmu saat kecil?"
    };

    // Pembatasan percobaan jawaban keamanan: 5 kali salah per email, lalu dikunci 5 menit.
    // Disimpan statis supaya tidak hilang saat dialog ditutup atau objek AuthService dibuat ulang.
    private static final int BATAS_PERCOBAAN = 5;
    private static final long DURASI_KUNCI_MS = 5 * 60 * 1000L;
    private static final String PESAN_EMAIL_TIDAK_TERDAFTAR = "Email belum terdaftar.";
    private static final String PESAN_JAWABAN_SALAH = "Jawaban keamanan tidak sesuai.";

    private static final class Percobaan {
        int gagal;
        long kunciSampai;
    }

    private static final Map<String, Percobaan> PERCOBAAN_RESET = new HashMap<>();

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

    // Pendaftaran tanpa pertanyaan keamanan. Melempar ValidasiException jika data tidak valid.
    public void daftarPelapor(String nama, String email,
                              String noIdentitas, String noTelepon,
                              String password, String ulangiPassword)
            throws SistemException {

        daftarPelapor(nama, email, noIdentitas, noTelepon,
                password, ulangiPassword, null, null);
    }

    // Pendaftaran dengan pertanyaan keamanan. Melempar ValidasiException jika data tidak valid,
    // sama seperti service lain.
    public void daftarPelapor(String nama, String email,
                              String noIdentitas, String noTelepon,
                              String password, String ulangiPassword,
                              String pertanyaan, String jawaban)
            throws SistemException {

        ValidasiAkunService.periksaPendaftaran(
                nama, email, noIdentitas, noTelepon,
                password, ulangiPassword
        );

        if ((pertanyaan == null) != (jawaban == null)) {
            throw new ValidasiException("Pertanyaan dan jawaban keamanan harus diisi.");
        }

        if (pertanyaan != null &&
                (pertanyaan.trim().isEmpty() ||
                        jawaban.trim().isEmpty())) {
            throw new ValidasiException("Pertanyaan dan jawaban keamanan wajib diisi.");
        }

        String emailBersih = email.trim().toLowerCase();

        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());

            if (dao.emailDipakai(emailBersih, 0)) {
                throw new ValidasiException("Email sudah terdaftar. Gunakan email lain atau langsung masuk.");
            }

            if (PenggunaService.identitasDipakai(dao, noIdentitas, 0)) {
                throw new ValidasiException("NIM / NIP / NIK sudah terdaftar. Periksa kembali nomor Anda.");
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
        }
    }

    // Mengambil pertanyaan keamanan dari email. Melempar ValidasiException jika email
    // tidak terdaftar atau belum mengatur pertanyaan keamanan, sehingga alur tidak bisa lanjut.
    public String ambilPertanyaanKeamanan(String email)
            throws SistemException {

        if (kosong(email)) {
            throw new ValidasiException("Email wajib diisi.");
        }

        String emailBersih = email.trim().toLowerCase();

        try (Sesi sesi = Sesi.baca()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            User user = dao.cariByEmail(emailBersih);

            if (user == null) {
                throw new ValidasiException(PESAN_EMAIL_TIDAK_TERDAFTAR);
            }

            String pertanyaan = dao.cariPertanyaanKeamanan(emailBersih);
            if (pertanyaan == null || pertanyaan.trim().isEmpty()) {
                throw new ValidasiException("Akun ini belum memiliki pertanyaan keamanan.");
            }

            return pertanyaan.trim();
        }
    }

    // Memeriksa jawaban keamanan. Menghentikan proses jika email tidak terdaftar,
    // dan mengunci email selama 5 menit setelah 5 kali salah berturut-turut.
    public boolean periksaJawabanKeamanan(String email, String jawaban)
            throws SistemException {

        if (kosong(email) || kosong(jawaban)) {
            return false;
        }

        String kunci = kunciPercobaan(email);
        pastikanTidakDikunci(kunci);

        try (Sesi sesi = Sesi.baca()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            User user = dao.cariByEmail(kunci);

            if (user == null) {
                throw new ValidasiException(PESAN_EMAIL_TIDAK_TERDAFTAR);
            }

            String hash = dao.cariJawabanKeamananHash(kunci);
            boolean cocok = hash != null
                    && PasswordUtil.cocok(jawaban.trim().toLowerCase(), hash);

            if (cocok) {
                bersihkanPercobaan(kunci);
            } else {
                catatGagal(kunci);
            }

            return cocok;
        }
    }

    // Mengganti password setelah jawaban keamanan cocok. Memakai pembatasan percobaan yang sama
    // dengan periksaJawabanKeamanan, sehingga tidak bisa dipakai untuk menebak jawaban.
    public void resetPassword(String email, String jawaban,
                              String passwordBaru, String ulangiPassword)
            throws SistemException {

        if (kosong(email)) {
            throw new ValidasiException("Email wajib diisi.");
        }

        if (kosong(jawaban)) {
            throw new ValidasiException("Jawaban keamanan wajib diisi.");
        }

        Validasi.password(passwordBaru);

        if (!passwordBaru.equals(ulangiPassword)) {
            throw new ValidasiException("Konfirmasi password tidak cocok.");
        }

        String kunci = kunciPercobaan(email);
        pastikanTidakDikunci(kunci);

        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());

            User user = dao.cariByEmail(kunci);
            if (user == null) {
                throw new ValidasiException(PESAN_EMAIL_TIDAK_TERDAFTAR);
            }

            String hash = dao.cariJawabanKeamananHash(kunci);
            boolean cocok = hash != null
                    && PasswordUtil.cocok(jawaban.trim().toLowerCase(), hash);

            if (!cocok) {
                catatGagal(kunci);
                throw new ValidasiException(PESAN_JAWABAN_SALAH);
            }

            user.gantiPassword(passwordBaru);
            dao.perbarui(user);

            sesi.commit();
        }

        bersihkanPercobaan(kunci);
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

    // ------------------------------------------------------------ pembantu

    private static boolean kosong(String teks) {
        return teks == null || teks.trim().isEmpty();
    }

    private static String kunciPercobaan(String email) {
        return email.trim().toLowerCase();
    }

    // Melempar ValidasiException jika email masih dalam masa kunci.
    private static void pastikanTidakDikunci(String kunci)
            throws ValidasiException {

        synchronized (PERCOBAAN_RESET) {
            Percobaan p = PERCOBAAN_RESET.get(kunci);

            if (p == null || p.kunciSampai == 0) {
                return;
            }

            long sisa = p.kunciSampai - System.currentTimeMillis();

            if (sisa > 0) {
                long menit = (sisa + 59_999) / 60_000;
                throw new ValidasiException(
                        "Terlalu banyak percobaan. Coba lagi dalam " + menit + " menit."
                );
            }

            // Masa kunci sudah habis: hitungan mulai dari nol.
            PERCOBAAN_RESET.remove(kunci);
        }
    }

    // Mencatat satu jawaban salah. Pada kesalahan ke-5 email dikunci dan ValidasiException dilempar.
    private static void catatGagal(String kunci) throws ValidasiException {
        synchronized (PERCOBAAN_RESET) {
            Percobaan p = PERCOBAAN_RESET.computeIfAbsent(kunci, k -> new Percobaan());
            p.gagal++;

            if (p.gagal >= BATAS_PERCOBAAN) {
                p.gagal = 0;
                p.kunciSampai = System.currentTimeMillis() + DURASI_KUNCI_MS;
                throw new ValidasiException(
                        "Terlalu banyak percobaan. Coba lagi dalam 5 menit."
                );
            }
        }
    }

    private static void bersihkanPercobaan(String kunci) {
        synchronized (PERCOBAAN_RESET) {
            PERCOBAAN_RESET.remove(kunci);
        }
    }
}