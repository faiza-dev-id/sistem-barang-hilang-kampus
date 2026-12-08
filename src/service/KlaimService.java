
package service;

import dao.KlaimDao;
import dao.LaporanDao;
import dao.PencocokanDao;
import dao.PenggunaDao;
import dao.PenyimpananDao;
import dao.RiwayatDao;
import dao.Sesi;
import dao.KonfirmasiPenyerahanDao;

import exception.AturanBisnisException;
import exception.DataTidakDitemukanException;
import exception.SistemException;

import model.Klaim;
import model.LaporanBarang;
import model.LaporanHilang;
import model.LaporanTemuan;
import model.Pencocokan;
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

public class KlaimService {

    // Pelapor mengajukan klaim.
    public Klaim ajukanKlaim(
            int idPelapor,
            int idLaporanTemuan,
            String bukti) throws SistemException {

        String buktiBersih = Validasi.wajib(
                bukti, "Bukti kepemilikan");

        Validasi.maks(
                buktiBersih, 4000, "Bukti kepemilikan");

        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();

            User pelapor = new PenggunaDao(c).cariById(idPelapor);

            if (pelapor == null || pelapor.getPeran() != Peran.PELAPOR) {
                throw new AturanBisnisException(
                        "Hanya Pelapor yang dapat mengajukan klaim");
            }

            LaporanTemuan temuan = ambilTemuan(c, idLaporanTemuan);

            if (!temuan.bisaDiklaim()
                    || temuan.getStatusLaporan() != StatusLaporan.TERVERIFIKASI) {
                throw new AturanBisnisException(
                        "Barang belum tersimpan atau sedang diklaim");
            }

            if (temuan.getIdUser() == idPelapor) {
                throw new AturanBisnisException(
                        "Penemu tidak dapat mengklaim barang temuannya sendiri");
            }

            KlaimDao klaimDao = new KlaimDao(c);

            if (klaimDao.adaKlaimAktif(idLaporanTemuan, idPelapor)) {
                throw new AturanBisnisException(
                        "Anda sudah mengajukan klaim atas barang ini");
            }

            Klaim klaim = klaimDao.simpan(
                    new Klaim(idLaporanTemuan, idPelapor, buktiBersih));

            new RiwayatDao(c).catat(
                    idLaporanTemuan,
                    "Klaim #" + klaim.getIdKlaim()
                            + " diajukan oleh " + pelapor.getNama()
                            + " dengan status " + klaim.getStatusKlaim());

            sesi.commit();
            return klaim;
        }
    }

    // Admin memverifikasi klaim.
    public void verifikasiKlaim(
            int idAdmin,
            int idKlaim,
            boolean valid) throws SistemException {

        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();

            KlaimDao klaimDao = new KlaimDao(c);
            RiwayatDao riwayat = new RiwayatDao(c);

            Klaim klaim = ambilKlaim(klaimDao, idKlaim);

            if (klaim.getStatusKlaim() != StatusKlaim.DIAJUKAN) {
                throw new AturanBisnisException("Klaim sudah diproses");
            }

            int idTemuan = klaim.getIdLaporanTemuan();

            if (!valid) {
                klaim.tolak();
                klaimDao.perbarui(klaim);

                riwayat.catat(
                        idTemuan,
                        "Klaim #" + idKlaim + " ditolak (bukti tidak valid)");

                sesi.commit();
                return;
            }

            LaporanTemuan temuan = ambilTemuan(c, idTemuan);

            if (!temuan.bisaDiklaim()) {
                throw new AturanBisnisException(
                        "Barang sudah memiliki klaim yang disetujui");
            }

            klaim.setujui();
            klaimDao.perbarui(klaim);

            temuan.setStatusBarang(StatusBarang.DIKLAIM);
            new LaporanDao(c).perbarui(temuan);

            ubahStatusPenyimpanan(c, idTemuan, StatusBarang.DIKLAIM);

            riwayat.catat(
                    idTemuan,
                    "Klaim #" + idKlaim
                            + " disetujui, status barang menjadi "
                            + StatusBarang.DIKLAIM);

            for (Klaim lain : klaimDao.byLaporan(idTemuan)) {
                if (lain.getIdKlaim() != idKlaim
                        && lain.getStatusKlaim() == StatusKlaim.DIAJUKAN) {

                    lain.tolak();
                    klaimDao.perbarui(lain);

                    riwayat.catat(
                            idTemuan,
                            "Klaim #" + lain.getIdKlaim()
                                    + " ditolak otomatis karena klaim lain disetujui");
                }
            }

            sesi.commit();
        }
    }

    // Admin meninjau ulang klaim.
    public void tinjauUlang(
            int idAdmin,
            int idKlaim,
            boolean tetapValid) throws SistemException {

        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();

            KlaimDao klaimDao = new KlaimDao(c);
            Klaim klaim = ambilKlaim(klaimDao, idKlaim);

            if (!klaim.isPerluTinjauUlang()) {
                throw new AturanBisnisException(
                        "Klaim ini tidak sedang menunggu peninjauan ulang");
            }

            int idTemuan = klaim.getIdLaporanTemuan();
            RiwayatDao riwayat = new RiwayatDao(c);

            if (tetapValid) {
                klaim.selesaiTinjau();
                klaimDao.perbarui(klaim);

                riwayat.catat(
                        idTemuan,
                        "Peninjauan ulang klaim #" + idKlaim
                                + ": klaim tetap valid, pemilik diminta datang kembali dengan identitas sesuai");
            } else {
                klaim.batalkan();
                klaimDao.perbarui(klaim);

                LaporanTemuan temuan = ambilTemuan(c, idTemuan);
                temuan.setStatusBarang(StatusBarang.TERSIMPAN);

                new LaporanDao(c).perbarui(temuan);

                ubahStatusPenyimpanan(
                        c, idTemuan, StatusBarang.TERSIMPAN);

                riwayat.catat(
                        idTemuan,
                        "Peninjauan ulang klaim #" + idKlaim
                                + ": klaim dibatalkan, status barang kembali "
                                + StatusBarang.TERSIMPAN);
            }

            sesi.commit();
        }
    }

    // Daftar klaim yang masuk untuk Admin.
    public List<Klaim> getKlaimMasuk() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi())
                    .byStatus(StatusKlaim.DIAJUKAN, false);
        }
    }

    // Daftar klaim yang siap diajukan penyerahannya oleh Petugas.
    public List<Klaim> getKlaimSiapSerah() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            Connection c = sesi.koneksi();

            LaporanDao laporanDao = new LaporanDao(c);
            List<Klaim> siap = new ArrayList<>();

            for (Klaim k : new KlaimDao(c)
                    .byStatus(StatusKlaim.DISETUJUI, false)) {

                LaporanBarang laporan =
                        laporanDao.cariById(k.getIdLaporanTemuan());

                if (laporan instanceof LaporanTemuan temuan
                        && temuan.getStatusBarang() == StatusBarang.DIKLAIM) {
                    siap.add(k);
                }
            }

            return siap;
        }
    }

    // Daftar klaim yang perlu ditinjau Admin.
    public List<Klaim> getKlaimPerluTinjau() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi())
                    .byStatus(StatusKlaim.DISETUJUI, true);
        }
    }

    // Semua klaim milik Pelapor.
    public List<Klaim> getKlaimPelapor(int idPelapor)
            throws SistemException {

        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi()).byPelapor(idPelapor);
        }
    }

    // Klaim milik Pelapor yang menunggu konfirmasi.
    public List<Klaim> getKlaimMenungguKonfirmasi(int idPelapor)
            throws SistemException {

        try (Sesi sesi = Sesi.baca()) {
            Connection c = sesi.koneksi();

            List<Klaim> hasil = new ArrayList<>();
            KlaimDao klaimDao = new KlaimDao(c);
            KonfirmasiPenyerahanDao konfirmasiDao =
                    new KonfirmasiPenyerahanDao(c);

            for (Klaim klaim : klaimDao.byPelapor(idPelapor)) {
                String status =
                        konfirmasiDao.cariStatus(klaim.getIdKlaim());

                if ("MENUNGGU".equals(status)) {
                    hasil.add(klaim);
                }
            }

            return hasil;
        }
    }

    // Pelapor mengonfirmasi barang sudah diterima atau belum.
    public void konfirmasiPenyerahan(
            int idPelapor,
            int idKlaim,
            boolean diterima) throws SistemException {

        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();

            User pelapor = new PenggunaDao(c).cariById(idPelapor);

            if (pelapor == null || pelapor.getPeran() != Peran.PELAPOR) {
                throw new AturanBisnisException(
                        "Hanya Pelapor yang dapat mengonfirmasi penyerahan");
            }

            KlaimDao klaimDao = new KlaimDao(c);
            Klaim klaim = ambilKlaim(klaimDao, idKlaim);

            if (klaim.getIdPelapor() != idPelapor) {
                throw new AturanBisnisException("Klaim ini bukan milik Anda");
            }

            if (klaim.getStatusKlaim() != StatusKlaim.DISETUJUI
                    || klaim.isPerluTinjauUlang()) {
                throw new AturanBisnisException(
                        "Klaim tidak sedang dalam proses penyerahan");
            }

            KonfirmasiPenyerahanDao konfirmasiDao =
                    new KonfirmasiPenyerahanDao(c);

            if (!"MENUNGGU".equals(
                    konfirmasiDao.cariStatus(idKlaim))) {
                throw new AturanBisnisException(
                        "Pengajuan penyerahan tidak ditemukan atau sudah diproses");
            }

            int idTemuan = klaim.getIdLaporanTemuan();
            LaporanTemuan temuan = ambilTemuan(c, idTemuan);

            if (temuan.getStatusBarang() != StatusBarang.DIKLAIM) {
                throw new AturanBisnisException(
                        "Status barang tidak sesuai untuk penyerahan");
            }

            RiwayatDao riwayat = new RiwayatDao(c);

            if (diterima) {
                konfirmasiDao.ubahStatus(
                        idKlaim,
                        "DITERIMA",
                        "Pelapor mengonfirmasi barang telah diterima");

                temuan.setStatusBarang(StatusBarang.DIKEMBALIKAN);
                new LaporanDao(c).perbarui(temuan);

                ubahStatusPenyimpanan(
                        c, idTemuan, StatusBarang.DIKEMBALIKAN);

                riwayat.catat(
                        idTemuan,
                        "Pelapor mengonfirmasi barang telah diterima. Status barang menjadi DIKEMBALIKAN.");

                // Laporan barang hilang milik pemilik yang cocok dengan barang ini dinyatakan selesai.
                LaporanDao laporanDao = new LaporanDao(c);

                for (Pencocokan p : new PencocokanDao(c).byTemuan(idTemuan)) {
                    LaporanBarang hilang =
                            laporanDao.cariById(p.getIdLaporanHilang());

                    if (hilang instanceof LaporanHilang
                            && hilang.getIdUser() == klaim.getIdPelapor()) {

                        hilang.setSelesai(true);
                        laporanDao.perbarui(hilang);

                        riwayat.catat(
                                hilang.getIdLaporan(),
                                "Laporan barang hilang dinyatakan selesai (barang dikembalikan)");
                    }
                }
            } else {
                konfirmasiDao.ubahStatus(
                        idKlaim,
                        "BELUM_DITERIMA",
                        "Pelapor melaporkan barang belum diterima");

                klaim.tandaiPerluTinjauUlang();
                klaimDao.perbarui(klaim);

                riwayat.catat(
                        idTemuan,
                        "Pelapor melaporkan barang belum diterima. Menunggu peninjauan ulang Admin.");
            }

            sesi.commit();
        }
    }

    // Mencari klaim berdasarkan ID.
    public Klaim cariById(int idKlaim) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi()).cariById(idKlaim);
        }
    }

    // Mengubah status barang di tabel penyimpanan.
    private void ubahStatusPenyimpanan(
            Connection c,
            int idLaporan,
            StatusBarang status) throws SistemException {

        PenyimpananDao dao = new PenyimpananDao(c);
        PenyimpananBarang penyimpanan =
                dao.cariByLaporan(idLaporan);

        if (penyimpanan != null) {
            penyimpanan.setStatusBarang(status);
            dao.perbarui(penyimpanan);
        }
    }

    // Mengambil klaim berdasarkan ID.
    private Klaim ambilKlaim(
            KlaimDao dao,
            int idKlaim) throws SistemException {

        Klaim klaim = dao.cariById(idKlaim);

        if (klaim == null) {
            throw new DataTidakDitemukanException(
                    "Klaim tidak ditemukan");
        }

        return klaim;
    }

    // Mengambil laporan temuan berdasarkan ID.
    private LaporanTemuan ambilTemuan(
            Connection c,
            int idLaporan) throws SistemException {

        LaporanBarang laporan =
                new LaporanDao(c).cariById(idLaporan);

        if (!(laporan instanceof LaporanTemuan)) {
            throw new DataTidakDitemukanException(
                    "Laporan barang temuan tidak ditemukan");
        }

        return (LaporanTemuan) laporan;
    }
}
