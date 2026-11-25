package service;

import dao.KlaimDao;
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

// Pengajuan, verifikasi, dan peninjauan ulang klaim (proses 6.0 di DFD).
// Setiap operasi yang mengubah beberapa tabel berjalan dalam satu transaksi.
public class KlaimService {

    // Pelapor mengajukan klaim atas barang temuan berstatus TERSIMPAN.
    public Klaim ajukanKlaim(int idPelapor, int idLaporanTemuan, String bukti) throws SistemException {
        String buktiBersih = Validasi.wajib(bukti, "Bukti kepemilikan");
        Validasi.maks(buktiBersih, 4000, "Bukti kepemilikan");
        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();
            User pelapor = new PenggunaDao(c).cariById(idPelapor);
            if (pelapor == null || pelapor.getPeran() != Peran.PELAPOR) {
                throw new AturanBisnisException("Hanya Pelapor yang dapat mengajukan klaim");
            }
            LaporanTemuan temuan = ambilTemuan(c, idLaporanTemuan);
            if (!temuan.bisaDiklaim() || temuan.getStatusLaporan() != StatusLaporan.TERVERIFIKASI) {
                throw new AturanBisnisException("Barang belum tersimpan atau sedang diklaim");
            }
            if (temuan.getIdUser() == idPelapor) {
                throw new AturanBisnisException("Penemu tidak dapat mengklaim barang temuannya sendiri");
            }
            KlaimDao klaimDao = new KlaimDao(c);
            if (klaimDao.adaKlaimAktif(idLaporanTemuan, idPelapor)) {
                throw new AturanBisnisException("Anda sudah mengajukan klaim atas barang ini");
            }
            Klaim klaim = klaimDao.simpan(new Klaim(idLaporanTemuan, idPelapor, buktiBersih));
            new RiwayatDao(c).catat(idLaporanTemuan, "Klaim #" + klaim.getIdKlaim() + " diajukan oleh "
                    + pelapor.getNama() + " dengan status " + klaim.getStatusKlaim());
            sesi.commit();
            return klaim;
        }
    }

    // Admin memeriksa bukti. Jika valid: klaim disetujui, barang DIKLAIM, klaim lain otomatis ditolak.
    public void verifikasiKlaim(int idAdmin, int idKlaim, boolean valid) throws SistemException {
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
                riwayat.catat(idTemuan, "Klaim #" + idKlaim + " ditolak (bukti tidak valid)");
                sesi.commit();
                return;
            }
            LaporanTemuan temuan = ambilTemuan(c, idTemuan);
            if (!temuan.bisaDiklaim()) {
                throw new AturanBisnisException("Barang sudah memiliki klaim yang disetujui");
            }
            klaim.setujui();
            klaimDao.perbarui(klaim);
            temuan.setStatusBarang(StatusBarang.DIKLAIM);
            new LaporanDao(c).perbarui(temuan);
            ubahStatusPenyimpanan(c, idTemuan, StatusBarang.DIKLAIM);
            riwayat.catat(idTemuan, "Klaim #" + idKlaim + " disetujui, status barang menjadi " + StatusBarang.DIKLAIM);
            for (Klaim lain : klaimDao.byLaporan(idTemuan)) {
                if (lain.getIdKlaim() != idKlaim && lain.getStatusKlaim() == StatusKlaim.DIAJUKAN) {
                    lain.tolak();
                    klaimDao.perbarui(lain);
                    riwayat.catat(idTemuan, "Klaim #" + lain.getIdKlaim() + " ditolak otomatis karena klaim lain disetujui");
                }
            }
            sesi.commit();
        }
    }

    // Admin meninjau ulang klaim setelah Petugas membatalkan penyerahan.
    // tetapValid = true: klaim tetap berlaku. false: klaim dibatalkan dan barang kembali TERSIMPAN.
    public void tinjauUlang(int idAdmin, int idKlaim, boolean tetapValid) throws SistemException {
        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();
            KlaimDao klaimDao = new KlaimDao(c);
            Klaim klaim = ambilKlaim(klaimDao, idKlaim);
            if (!klaim.isPerluTinjauUlang()) {
                throw new AturanBisnisException("Klaim ini tidak sedang menunggu peninjauan ulang");
            }
            int idTemuan = klaim.getIdLaporanTemuan();
            RiwayatDao riwayat = new RiwayatDao(c);
            if (tetapValid) {
                klaim.selesaiTinjau();
                klaimDao.perbarui(klaim);
                riwayat.catat(idTemuan, "Peninjauan ulang klaim #" + idKlaim
                        + ": klaim tetap valid, pemilik diminta datang kembali dengan identitas sesuai");
            } else {
                klaim.batalkan();
                klaimDao.perbarui(klaim);
                LaporanTemuan temuan = ambilTemuan(c, idTemuan);
                temuan.setStatusBarang(StatusBarang.TERSIMPAN);
                new LaporanDao(c).perbarui(temuan);
                ubahStatusPenyimpanan(c, idTemuan, StatusBarang.TERSIMPAN);
                riwayat.catat(idTemuan, "Peninjauan ulang klaim #" + idKlaim
                        + ": klaim dibatalkan, status barang kembali " + StatusBarang.TERSIMPAN);
            }
            sesi.commit();
        }
    }

    public List<Klaim> getKlaimMasuk() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi()).byStatus(StatusKlaim.DIAJUKAN, false);
        }
    }

    // Klaim disetujui yang siap diserahkan oleh Petugas.
    // Klaim yang barangnya sudah Dikembalikan tidak ditampilkan lagi.
    public List<Klaim> getKlaimSiapSerah() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            Connection c = sesi.koneksi();
            LaporanDao laporanDao = new LaporanDao(c);
            List<Klaim> siap = new ArrayList<>();
            for (Klaim k : new KlaimDao(c).byStatus(StatusKlaim.DISETUJUI, false)) {
                LaporanBarang l = laporanDao.cariById(k.getIdLaporanTemuan());
                if (l instanceof LaporanTemuan t && t.getStatusBarang() == StatusBarang.DIKLAIM) {
                    siap.add(k);
                }
            }
            return siap;
        }
    }

    public List<Klaim> getKlaimPerluTinjau() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi()).byStatus(StatusKlaim.DISETUJUI, true);
        }
    }

    public List<Klaim> getKlaimPelapor(int idPelapor) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi()).byPelapor(idPelapor);
        }
    }

    public Klaim cariById(int idKlaim) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new KlaimDao(sesi.koneksi()).cariById(idKlaim);
        }
    }

    private void ubahStatusPenyimpanan(Connection c, int idLaporan, StatusBarang status) throws SistemException {
        PenyimpananDao dao = new PenyimpananDao(c);
        PenyimpananBarang p = dao.cariByLaporan(idLaporan);
        if (p != null) {
            p.setStatusBarang(status);
            dao.perbarui(p);
        }
    }

    private Klaim ambilKlaim(KlaimDao dao, int idKlaim) throws SistemException {
        Klaim k = dao.cariById(idKlaim);
        if (k == null) throw new DataTidakDitemukanException("Klaim tidak ditemukan");
        return k;
    }

    private LaporanTemuan ambilTemuan(Connection c, int idLaporan) throws SistemException {
        LaporanBarang l = new LaporanDao(c).cariById(idLaporan);
        if (!(l instanceof LaporanTemuan)) throw new DataTidakDitemukanException("Laporan barang temuan tidak ditemukan");
        return (LaporanTemuan) l;
    }
}