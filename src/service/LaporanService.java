package service;

import dao.KategoriDao;
import dao.LaporanDao;
import dao.PenggunaDao;
import dao.RiwayatDao;
import dao.Sesi;
import exception.AturanBisnisException;
import exception.DataTidakDitemukanException;
import exception.SistemException;
import exception.ValidasiException;
import model.LaporanBarang;
import model.LaporanHilang;
import model.LaporanTemuan;
import model.StatusLaporan;
import model.User;
import util.Validasi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Pelaporan, verifikasi, dan pencarian laporan (proses 2.0, 3.0, 4.0 di DFD).
public class LaporanService {

    // Pelapor membuat laporan barang hilang.
    public LaporanHilang buatLaporanHilang(int idUser, int idKategori, String namaBarang, String deskripsi,
                                           String lokasi, LocalDateTime waktu, String foto) throws SistemException {
        periksa(namaBarang, deskripsi, lokasi, waktu, foto);
        LaporanHilang laporan = new LaporanHilang(idUser, idKategori, namaBarang.trim(), deskripsi,
                lokasi.trim(), waktu, foto);
        simpanBaru(laporan);
        return laporan;
    }

    // Pelapor (penemu) membuat laporan barang temuan.
    public LaporanTemuan buatLaporanTemuan(int idUser, int idKategori, String namaBarang, String deskripsi,
                                           String lokasi, LocalDateTime waktu, String foto) throws SistemException {
        periksa(namaBarang, deskripsi, lokasi, waktu, foto);
        LaporanTemuan laporan = new LaporanTemuan(idUser, idKategori, namaBarang.trim(), deskripsi,
                lokasi.trim(), waktu, foto);
        simpanBaru(laporan);
        return laporan;
    }

    private void periksa(String nama, String deskripsi, String lokasi, LocalDateTime waktu, String foto)
            throws ValidasiException {
        Validasi.maks(Validasi.wajib(nama, "Nama barang"), 255, "Nama barang");
        Validasi.maks(Validasi.wajib(lokasi, "Lokasi"), 255, "Lokasi");
        Validasi.maks(deskripsi, 4000, "Deskripsi");
        Validasi.maks(foto, 500, "Alamat foto");
        if (waktu == null) throw new ValidasiException("Waktu kejadian wajib diisi");
        if (waktu.isAfter(LocalDateTime.now().plusMinutes(1))) {
            throw new ValidasiException("Waktu kejadian tidak boleh di masa depan");
        }
    }

    private void simpanBaru(LaporanBarang laporan) throws SistemException {
        try (Sesi sesi = Sesi.transaksi()) {
            if (new PenggunaDao(sesi.koneksi()).cariById(laporan.getIdUser()) == null) {
                throw new DataTidakDitemukanException("Pengguna tidak ditemukan");
            }
            if (new KategoriDao(sesi.koneksi()).cariById(laporan.getIdKategori()) == null) {
                throw new ValidasiException("Kategori tidak ditemukan");
            }
            new LaporanDao(sesi.koneksi()).simpan(laporan);
            new RiwayatDao(sesi.koneksi()).catat(laporan.getIdLaporan(),
                    "Laporan barang " + laporan.getJenisLaporan() + " dibuat dengan status " + laporan.getStatusLaporan());
            sesi.commit();
        }
    }

    // Admin memverifikasi laporan: valid menjadi Terverifikasi, tidak valid menjadi Ditolak.
    public void verifikasi(int idAdmin, int idLaporan, boolean valid) throws SistemException {
        try (Sesi sesi = Sesi.transaksi()) {
            LaporanDao dao = new LaporanDao(sesi.koneksi());
            LaporanBarang laporan = dao.cariById(idLaporan);
            if (laporan == null) throw new DataTidakDitemukanException("Laporan tidak ditemukan");
            if (laporan.getStatusLaporan() != StatusLaporan.MENUNGGU_VERIFIKASI) {
                throw new AturanBisnisException("Laporan sudah diverifikasi");
            }
            StatusLaporan lama = laporan.getStatusLaporan();
            laporan.setStatusLaporan(valid ? StatusLaporan.TERVERIFIKASI : StatusLaporan.DITOLAK);
            dao.perbarui(laporan);
            User admin = new PenggunaDao(sesi.koneksi()).cariById(idAdmin);
            new RiwayatDao(sesi.koneksi()).catat(idLaporan, "Status laporan berubah dari " + lama + " menjadi "
                    + laporan.getStatusLaporan() + " (diverifikasi oleh " + (admin == null ? "Admin" : admin.getNama()) + ")");
            sesi.commit();
        }
    }

    public List<LaporanBarang> getMenungguVerifikasi() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new LaporanDao(sesi.koneksi()).byStatus(StatusLaporan.MENUNGGU_VERIFIKASI);
        }
    }

    // Pencarian oleh Pelapor: hanya barang temuan berstatus Tersimpan yang ditampilkan.
    public List<LaporanTemuan> cari(String kataKunci, Integer idKategori) throws SistemException {
        List<LaporanTemuan> hasil = new ArrayList<>();
        try (Sesi sesi = Sesi.baca()) {
            for (LaporanBarang l : new LaporanDao(sesi.koneksi()).temuanTersimpan(kataKunci, idKategori)) {
                hasil.add((LaporanTemuan) l);
            }
        }
        return hasil;
    }

    // Pelapor melihat status laporan miliknya.
    public List<LaporanBarang> getLaporanUser(int idUser) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new LaporanDao(sesi.koneksi()).byUser(idUser);
        }
    }

    // null jika tidak ditemukan.
    public LaporanBarang cariById(int idLaporan) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new LaporanDao(sesi.koneksi()).cariById(idLaporan);
        }
    }
}
