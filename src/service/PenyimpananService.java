package service;

import dao.KlaimDao;
import dao.LaporanDao;
import dao.PencocokanDao;
import dao.PenggunaDao;
import dao.PenyimpananDao;
import dao.RiwayatDao;
import dao.Sesi;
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

// Penerimaan fisik, penyimpanan, dan penyerahan barang oleh Petugas (proses 5.0 dan 6.0 di DFD).
public class PenyimpananService {

    // Laporan temuan terverifikasi yang barangnya belum diterima di pos.
    public List<LaporanTemuan> getMenungguPenerimaan() throws SistemException {
        List<LaporanTemuan> hasil = new ArrayList<>();
        try (Sesi sesi = Sesi.baca()) {
            for (LaporanBarang l : new LaporanDao(sesi.koneksi()).temuanMenungguPenerimaan()) {
                hasil.add((LaporanTemuan) l);
            }
        }
        return hasil;
    }

    // Petugas mencatat penerimaan fisik dan lokasi penyimpanan. Status barang menjadi TERSIMPAN.
    public PenyimpananBarang catatPenerimaan(int idPetugas, int idLaporanTemuan, String lokasi) throws SistemException {
        String lokasiBersih = Validasi.wajib(lokasi, "Lokasi penyimpanan");
        Validasi.maks(lokasiBersih, 255, "Lokasi penyimpanan");
        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();
            User petugas = new PenggunaDao(c).cariById(idPetugas);
            if (petugas == null || petugas.getPeran() != Peran.PETUGAS) {
                throw new AturanBisnisException("Hanya Petugas yang dapat mencatat penerimaan");
            }
            LaporanDao laporanDao = new LaporanDao(c);
            LaporanBarang l = laporanDao.cariById(idLaporanTemuan);
            if (!(l instanceof LaporanTemuan)) throw new DataTidakDitemukanException("Laporan barang temuan tidak ditemukan");
            LaporanTemuan temuan = (LaporanTemuan) l;
            if (temuan.getStatusLaporan() != StatusLaporan.TERVERIFIKASI) {
                throw new AturanBisnisException("Laporan belum diverifikasi Admin");
            }
            if (temuan.getStatusBarang() != null) {
                throw new AturanBisnisException("Barang ini sudah diterima sebelumnya");
            }
            PenyimpananBarang simpan = new PenyimpananDao(c).simpan(
                    new PenyimpananBarang(idLaporanTemuan, idPetugas, lokasiBersih));
            temuan.setStatusBarang(StatusBarang.TERSIMPAN);
            laporanDao.perbarui(temuan);
            new RiwayatDao(c).catat(idLaporanTemuan, "Barang diterima Petugas " + petugas.getNama()
                    + ", disimpan di " + lokasiBersih + ", status barang " + StatusBarang.TERSIMPAN);
            sesi.commit();
            return simpan;
        }
    }

    public List<PenyimpananBarang> getBarangTersimpan() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new PenyimpananDao(sesi.koneksi()).semua();
        }
    }

    // null jika barang belum diterima.
    public PenyimpananBarang cariByLaporan(int idLaporan) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new PenyimpananDao(sesi.koneksi()).cariByLaporan(idLaporan);
        }
    }

    // Petugas memeriksa identitas lalu mencatat hasilnya.
    // identitasSesuai = true: barang diserahkan (DIKEMBALIKAN) dan laporan hilang milik pemilik selesai.
    // identitasSesuai = false: penyerahan dibatalkan dan klaim menunggu peninjauan ulang Admin.
    // Mengembalikan true jika barang diserahkan.
    public boolean catatPenyerahan(int idPetugas, int idKlaim, boolean identitasSesuai) throws SistemException {
        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();
            User petugas = new PenggunaDao(c).cariById(idPetugas);
            if (petugas == null || petugas.getPeran() != Peran.PETUGAS) {
                throw new AturanBisnisException("Hanya Petugas yang dapat mencatat penyerahan");
            }
            KlaimDao klaimDao = new KlaimDao(c);
            Klaim klaim = klaimDao.cariById(idKlaim);
            if (klaim == null) throw new DataTidakDitemukanException("Klaim tidak ditemukan");
            if (klaim.getStatusKlaim() != StatusKlaim.DISETUJUI || klaim.isPerluTinjauUlang()) {
                throw new AturanBisnisException("Klaim belum dapat diserahkan");
            }
            int idTemuan = klaim.getIdLaporanTemuan();
            LaporanDao laporanDao = new LaporanDao(c);
            LaporanTemuan temuan = (LaporanTemuan) laporanDao.cariById(idTemuan);
            if (temuan.getStatusBarang() != StatusBarang.DIKLAIM) {
                throw new AturanBisnisException("Barang tidak berstatus " + StatusBarang.DIKLAIM);
            }
            RiwayatDao riwayat = new RiwayatDao(c);

            if (!identitasSesuai) {
                klaim.tandaiPerluTinjauUlang();
                klaimDao.perbarui(klaim);
                riwayat.catat(idTemuan, "Penyerahan dibatalkan oleh Petugas " + petugas.getNama()
                        + ": identitas tidak sesuai, dilaporkan ke Admin untuk peninjauan ulang klaim #" + idKlaim);
                sesi.commit();
                return false;
            }

            PenyimpananDao penyimpananDao = new PenyimpananDao(c);
            PenyimpananBarang simpan = penyimpananDao.cariByLaporan(idTemuan);
            if (simpan != null) {
                simpan.setStatusBarang(StatusBarang.DIKEMBALIKAN);
                penyimpananDao.perbarui(simpan);
            }
            temuan.setStatusBarang(StatusBarang.DIKEMBALIKAN);
            laporanDao.perbarui(temuan);
            riwayat.catat(idTemuan, "Barang diserahkan oleh Petugas " + petugas.getNama()
                    + " kepada pemilik (klaim #" + idKlaim + "), status barang " + StatusBarang.DIKEMBALIKAN);
            // Laporan barang hilang milik pemilik yang cocok dengan barang ini dinyatakan selesai.
            for (Pencocokan p : new PencocokanDao(c).byTemuan(idTemuan)) {
                LaporanBarang hilang = laporanDao.cariById(p.getIdLaporanHilang());
                if (hilang instanceof LaporanHilang && hilang.getIdUser() == klaim.getIdPelapor()) {
                    hilang.setSelesai(true);
                    laporanDao.perbarui(hilang);
                    riwayat.catat(hilang.getIdLaporan(), "Laporan barang hilang dinyatakan selesai (barang dikembalikan)");
                }
            }
            sesi.commit();
            return true;
        }
    }
}
