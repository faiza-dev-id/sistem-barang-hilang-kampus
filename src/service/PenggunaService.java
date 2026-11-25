package service;

import dao.KlaimDao;
import dao.LaporanDao;
import dao.PencocokanDao;
import dao.PenggunaDao;
import dao.PenyimpananDao;
import dao.Sesi;
import exception.AturanBisnisException;
import exception.DataTidakDitemukanException;
import exception.SistemException;
import exception.ValidasiException;
import model.Admin;
import model.Pelapor;
import model.Peran;
import model.Petugas;
import model.User;
import util.PasswordUtil;
import util.Validasi;

import java.util.List;

// Pengelolaan data pengguna dan profil (proses 1.0 di DFD).
public class PenggunaService {

    public User tambah(User pelaku, Peran peran, String nama, String email,
                       String password, String noTelepon,
                       String noIdentitas) throws SistemException {
        if (pelaku == null || pelaku.getPeran() != Peran.ADMIN) {
            throw new ValidasiException("Akses ditolak. Hanya Admin yang dapat menambahkan pengguna.");
        }
        String namaBersih = periksaIsian(nama, email, noTelepon, noIdentitas);
        Validasi.password(password);
        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            if (dao.emailDipakai(email.trim(), 0)) {
                throw new ValidasiException("Email sudah dipakai pengguna lain");
            }
            if (identitasDipakai(dao, noIdentitas, 0)) {
                throw new ValidasiException("NIM / NIP / NIK sudah terdaftar pada akun lain");
            }
            User baru;
            switch (peran) {
                case ADMIN -> baru = new Admin(namaBersih, email.trim(), password, noTelepon, noIdentitas);
                case PETUGAS -> baru = new Petugas(namaBersih, email.trim(), password, noTelepon, noIdentitas);
                default -> baru = new Pelapor(namaBersih, email.trim(), password, noTelepon, noIdentitas);
            }
            dao.simpan(baru);
            sesi.commit();
            return baru;
        }
    }

    // passwordBaru boleh kosong bila password tidak diganti.
    public void ubah(User pelaku, int idUser, String nama, String email,
                     String passwordBaru, String noTelepon,
                     String noIdentitas) throws SistemException {
        if (pelaku == null || pelaku.getPeran() != Peran.ADMIN) {
            throw new ValidasiException("Akses ditolak. Hanya Admin yang dapat mengubah data pengguna.");
        }
        String namaBersih = periksaIsian(nama, email, noTelepon, noIdentitas);
        boolean gantiPassword = passwordBaru != null && !passwordBaru.isEmpty();
        if (gantiPassword) Validasi.password(passwordBaru);
        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            User u = ambil(dao, idUser);
            if (dao.emailDipakai(email.trim(), idUser)) {
                throw new ValidasiException("Email sudah dipakai pengguna lain");
            }
            if (identitasDipakai(dao, noIdentitas, idUser)) {
                throw new ValidasiException("NIM / NIP / NIK sudah terdaftar pada akun lain");
            }
            u.setNama(namaBersih);
            u.setEmail(email.trim());
            u.setNoTelepon(noTelepon);
            u.setNoIdentitas(noIdentitas);
            if (gantiPassword) u.gantiPassword(passwordBaru);
            dao.perbarui(u);
            sesi.commit();
        }
    }

    public void hapus(User pelaku, int idUser) throws SistemException {
        if (pelaku == null || pelaku.getPeran() != Peran.ADMIN) {
            throw new ValidasiException("Akses ditolak. Hanya Admin yang dapat menghapus pengguna.");
        }

        if (idUser == pelaku.getIdUser()) {
            throw new AturanBisnisException("Anda tidak dapat menghapus akun sendiri");
        }
        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            User u = ambil(dao, idUser);
            if (u.getPeran() == Peran.ADMIN && dao.hitungByPeran(Peran.ADMIN) <= 1) {
                throw new AturanBisnisException("Admin terakhir tidak dapat dihapus");
            }
            if (new LaporanDao(sesi.koneksi()).jumlahByUser(idUser) > 0) {
                throw new AturanBisnisException("Pengguna masih memiliki laporan");
            }
            if (new KlaimDao(sesi.koneksi()).jumlahByPelapor(idUser) > 0) {
                throw new AturanBisnisException("Pengguna masih memiliki klaim");
            }
            if (new PenyimpananDao(sesi.koneksi()).jumlahByPetugas(idUser) > 0
                    || new PencocokanDao(sesi.koneksi()).jumlahByAdmin(idUser) > 0) {
                throw new AturanBisnisException("Pengguna sudah tercatat menangani penerimaan atau pencocokan barang");
            }
            dao.hapus(idUser);
            sesi.commit();
        }
    }

    // Profil milik sendiri (use case Kelola Profil). passwordBaru boleh kosong bila tidak diganti.
    public void ubahProfil(int idUser, String nama, String noTelepon, String passwordBaru) throws SistemException {
        String namaBersih = Validasi.wajib(nama, "Nama");
        Validasi.maks(namaBersih, 100, "Nama");
        Validasi.maks(noTelepon, 30, "No. telepon");
        boolean gantiPassword = passwordBaru != null && !passwordBaru.isEmpty();
        if (gantiPassword) Validasi.password(passwordBaru);
        try (Sesi sesi = Sesi.transaksi()) {
            PenggunaDao dao = new PenggunaDao(sesi.koneksi());
            User u = ambil(dao, idUser);
            u.setNama(namaBersih);
            u.setNoTelepon(noTelepon);
            if (gantiPassword) u.gantiPassword(passwordBaru);
            dao.perbarui(u);
            sesi.commit();
        }
    }

    public List<User> getSemua(User pelaku) throws SistemException {
        if (pelaku == null || pelaku.getPeran() != Peran.ADMIN) {
            throw new ValidasiException("Akses ditolak. Hanya Admin yang dapat melihat seluruh pengguna.");
        }

        try (Sesi sesi = Sesi.baca()) {
            return new PenggunaDao(sesi.koneksi()).semua();
        }
    }

    // null jika tidak ditemukan.
    public User cariById(int idUser) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new PenggunaDao(sesi.koneksi()).cariById(idUser);
        }
    }

    // true jika NIM/NIP/NIK (yang tidak kosong) sudah dipakai pengguna lain selain idKecuali.
    // Dipakai juga oleh AuthService saat pendaftaran (idKecuali = 0).
    static boolean identitasDipakai(PenggunaDao dao, String noIdentitas, int idKecuali) throws SistemException {
        String bersih = noIdentitas == null ? "" : noIdentitas.trim();
        if (bersih.isEmpty()) return false;
        for (User u : dao.semua()) {
            String lain = u.getNoIdentitas() == null ? "" : u.getNoIdentitas().trim();
            if (u.getIdUser() != idKecuali && lain.equalsIgnoreCase(bersih)) return true;
        }
        return false;
    }

    private User ambil(PenggunaDao dao, int idUser) throws SistemException {
        User u = dao.cariById(idUser);
        if (u == null) throw new DataTidakDitemukanException("Pengguna tidak ditemukan");
        return u;
    }

    private String periksaIsian(String nama, String email, String noTelepon, String noIdentitas) throws ValidasiException {
        String namaBersih = Validasi.wajib(nama, "Nama");
        Validasi.maks(namaBersih, 100, "Nama");
        Validasi.email(email);
        Validasi.maks(noTelepon, 30, "No. telepon");
        Validasi.maks(noIdentitas, 50, "No. identitas");
        return namaBersih;
    }
}