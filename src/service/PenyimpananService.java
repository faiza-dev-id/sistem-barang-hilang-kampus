package service;

import dao.KlaimDao;
import dao.KonfirmasiPenyerahanDao;
import dao.LaporanDao;
import dao.PenggunaDao;
import dao.PenyimpananDao;
import dao.RiwayatDao;
import dao.Sesi;

import exception.AturanBisnisException;
import exception.DataTidakDitemukanException;
import exception.SistemException;

import model.Klaim;
import model.LaporanBarang;
import model.LaporanTemuan;
import model.PenyimpananBarang;
import model.Peran;
import model.StatusBarang;
import model.StatusKlaim;
import model.StatusLaporan;
import model.User;

import util.Validasi;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

// Penerimaan fisik, penyimpanan, dan pengajuan penyerahan barang oleh Petugas.
public class PenyimpananService {

    // Mengambil laporan temuan yang belum diterima di pos.
    public List<LaporanTemuan> getMenungguPenerimaan()
            throws SistemException {

        List<LaporanTemuan> hasil = new ArrayList<>();

        try (Sesi sesi = Sesi.baca()) {
            for (LaporanBarang l :
                    new LaporanDao(sesi.koneksi()).temuanMenungguPenerimaan()) {
                hasil.add((LaporanTemuan) l);
            }
        }

        return hasil;
    }

    // Petugas mencatat penerimaan fisik dan lokasi penyimpanan.
    public PenyimpananBarang catatPenerimaan(
            int idPetugas,
            int idLaporanTemuan,
            String lokasi) throws SistemException {

        String lokasiBersih = Validasi.wajib(
                lokasi, "Lokasi penyimpanan"
        );

        Validasi.maks(lokasiBersih, 255, "Lokasi penyimpanan");

        try (Sesi sesi = Sesi.transaksi()) {

            Connection c = sesi.koneksi();

            User petugas = new PenggunaDao(c).cariById(idPetugas);

            if (petugas == null || petugas.getPeran() != Peran.PETUGAS) {
                throw new AturanBisnisException(
                        "Hanya Petugas yang dapat mencatat penerimaan"
                );
            }

            LaporanDao laporanDao = new LaporanDao(c);

            LaporanBarang l = laporanDao.cariById(idLaporanTemuan);

            if (!(l instanceof LaporanTemuan)) {
                throw new DataTidakDitemukanException(
                        "Laporan barang temuan tidak ditemukan"
                );
            }

            LaporanTemuan temuan = (LaporanTemuan) l;

            if (temuan.getStatusLaporan() != StatusLaporan.TERVERIFIKASI) {
                throw new AturanBisnisException(
                        "Laporan belum diverifikasi Admin"
                );
            }

            if (temuan.getStatusBarang() != null) {
                throw new AturanBisnisException(
                        "Barang ini sudah diterima sebelumnya"
                );
            }

            PenyimpananBarang simpan = new PenyimpananDao(c).simpan(
                    new PenyimpananBarang(
                            idLaporanTemuan,
                            idPetugas,
                            lokasiBersih
                    )
            );

            temuan.setStatusBarang(StatusBarang.TERSIMPAN);
            laporanDao.perbarui(temuan);

            new RiwayatDao(c).catat(
                    idLaporanTemuan,
                    "Barang diterima Petugas " + petugas.getNama()
                            + ", disimpan di " + lokasiBersih
                            + ", status barang " + StatusBarang.TERSIMPAN
            );

            sesi.commit();

            return simpan;
        }
    }

    // Mengambil semua barang yang tersimpan.
    public List<PenyimpananBarang> getBarangTersimpan()
            throws SistemException {

        try (Sesi sesi = Sesi.baca()) {
            return new PenyimpananDao(sesi.koneksi()).semua();
        }
    }

    // Mencari data penyimpanan berdasarkan laporan.
    // Mengembalikan null jika barang belum diterima.
    public PenyimpananBarang cariByLaporan(int idLaporan)
            throws SistemException {

        try (Sesi sesi = Sesi.baca()) {
            return new PenyimpananDao(sesi.koneksi())
                    .cariByLaporan(idLaporan);
        }
    }

    // Petugas hanya mengajukan penyerahan.
    // Status barang belum berubah menjadi DIKEMBALIKAN.
    // Memeriksa identitas sebelum mengajukan penyerahan.
    public boolean ajukanPenyerahan(
            int idPetugas,
            int idKlaim,
            String noIdentitasPengambil
    ) throws SistemException {

        String identitasBersih = Validasi.wajib(
                noIdentitasPengambil,
                "Nomor identitas pengambil"
        );

        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();

            User petugas = new PenggunaDao(c).cariById(idPetugas);

            if (petugas == null || petugas.getPeran() != Peran.PETUGAS) {
                throw new AturanBisnisException(
                        "Hanya Petugas yang dapat mengajukan penyerahan"
                );
            }

            KlaimDao klaimDao = new KlaimDao(c);
            Klaim klaim = klaimDao.cariById(idKlaim);

            if (klaim == null) {
                throw new DataTidakDitemukanException(
                        "Klaim tidak ditemukan"
                );
            }

            if (klaim.getStatusKlaim() != StatusKlaim.DISETUJUI
                    || klaim.isPerluTinjauUlang()) {
                throw new AturanBisnisException(
                        "Klaim belum dapat diserahkan"
                );
            }

            // Mengambil identitas Pelapor dari database.
            User pelapor = new PenggunaDao(c).cariById(
                    klaim.getIdPelapor()
            );

            if (pelapor == null) {
                throw new DataTidakDitemukanException(
                        "Data Pelapor tidak ditemukan"
                );
            }

            String identitasAkun = pelapor.getNoIdentitas();

            boolean identitasSesuai = identitasAkun != null
                    && identitasAkun.trim().equals(identitasBersih);

            // Jika identitas tidak cocok, batalkan dan laporkan ke Admin.
            if (!identitasSesuai) {
                klaim.tandaiPerluTinjauUlang();
                klaimDao.perbarui(klaim);

                new RiwayatDao(c).catat(
                        klaim.getIdLaporanTemuan(),
                        "Penyerahan dibatalkan oleh Petugas karena "
                                + "identitas pengambil tidak sesuai. "
                                + "Menunggu peninjauan Admin."
                );

                sesi.commit();
                return false;
            }

            // Memastikan barang siap diserahkan.
            LaporanBarang laporan = new LaporanDao(c).cariById(
                    klaim.getIdLaporanTemuan()
            );

            if (!(laporan instanceof LaporanTemuan temuan)
                    || temuan.getStatusBarang() != StatusBarang.DIKLAIM) {
                throw new AturanBisnisException(
                        "Barang belum siap diserahkan"
                );
            }

            KonfirmasiPenyerahanDao konfirmasiDao =
                    new KonfirmasiPenyerahanDao(c);

            if (konfirmasiDao.cariStatus(idKlaim) != null) {
                throw new AturanBisnisException(
                        "Pengajuan penyerahan untuk klaim ini sudah ada"
                );
            }

            konfirmasiDao.buat(idKlaim, idPetugas);

            new RiwayatDao(c).catat(
                    klaim.getIdLaporanTemuan(),
                    "Identitas pengambil sesuai dengan data Pelapor. "
                            + "Petugas mengajukan penyerahan. "
                            + "Menunggu konfirmasi Pelapor."
            );

            sesi.commit();
            return true;
        }
    }
}
