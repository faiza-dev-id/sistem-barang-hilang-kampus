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

    // Pembatasan percobaan verifikasi identitas: 5 kali salah per email, lalu dikunci 5 menit.
    // Disimpan statis supaya tidak hilang saat dialog ditutup atau objek AuthService dibuat ulang.
    private static final int BATAS_PERCOBAAN = 5;
    private static final long DURASI_KUNCI_MS = 5 * 60 * 1000L;
    private static final String PESAN_IDENTITAS_SALAH =
            "Email atau nomor identitas tidak sesuai.";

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

    // Pendaftaran Pelapor. Melempar ValidasiException jika data tidak valid.
    public void daftarPelapor(String nama, String email,
                              String noIdentitas, String noTelepon,
                              String password, String ulangiPassword)
            throws SistemException {

        ValidasiAkunService.periksaPendaftaran(
                nama, email, noIdentitas, noTelepon,
                password, ulangiPassword
        );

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

            sesi.commit();
        }
    }

    // Memeriksa pasangan email dan NIM/NIP/NIK sebelum reset password. Salah 5 kali
    // berturut-turut mengunci email itu selama 5 menit (ValidasiException).
    public boolean verifikasiIdentitas(String email, String noIdentitas)
            throws SistemException {

        if (kosong(email) || kosong(noIdentitas)) {
            return false;
        }

        String kunci = kunciPercobaan(email);
        pastikanTidakDikunci(kunci);

        boolean cocok = identitasCocok(email, noIdentitas);

        if (cocok) {
            bersihkanPercobaan(kunci);
        } else {
            catatGagal(kunci);
        }

        return cocok;
    }

    // Mengganti password setelah email dan nomor identitas cocok. Memakai pembatasan
    // percobaan yang sama dengan verifikasiIdentitas, sehingga tidak bisa dipakai untuk
    // menebak identitas pengguna.
    public void resetPassword(String email, String noIdentitas,
                              String passwordBaru, String ulangiPassword)
            throws SistemException {

        if (kosong(email)) {
            throw new ValidasiException("Email wajib diisi.");
        }

        if (kosong(noIdentitas)) {
            throw new ValidasiException("Nomor identitas wajib diisi.");
        }

        Validasi.password(passwordBaru);

        if (!passwordBaru.equals(ulangiPassword)) {
            throw new ValidasiException("Konfirmasi password tidak cocok.");
        }

        String kunci = kunciPercobaan(email);
        pastikanTidakDikunci(kunci);

        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            User user = dao.cariByEmail(email.trim());

            if (user == null || !identitasSama(user.getNoIdentitas(), noIdentitas)) {
                catatGagal(kunci);
                throw new ValidasiException(PESAN_IDENTITAS_SALAH);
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

    private boolean identitasCocok(String email, String noIdentitas)
            throws SistemException {

        try (Sesi sesi = Sesi.baca()) {
            User user = new PenggunaDao(sesi.koneksi())
                    .cariByEmail(email.trim());

            return user != null
                    && identitasSama(user.getNoIdentitas(), noIdentitas);
        }
    }

    private static boolean identitasSama(
            String tersimpan, String masukan) {

        return tersimpan != null && !tersimpan.trim().isEmpty()
                && tersimpan.trim().equalsIgnoreCase(masukan.trim());
    }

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

    // Mencatat satu verifikasi gagal. Pada kegagalan ke-5 email dikunci dan
    // ValidasiException dilempar.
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
