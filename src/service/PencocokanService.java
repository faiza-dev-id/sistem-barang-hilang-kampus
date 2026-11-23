package service;

import dao.LaporanDao;
import dao.PencocokanDao;
import dao.PenggunaDao;
import dao.RiwayatDao;
import dao.Sesi;
import exception.AturanBisnisException;
import exception.SistemException;
import model.LaporanBarang;
import model.LaporanHilang;
import model.LaporanTemuan;
import model.Pencocokan;
import model.Peran;
import model.StatusLaporan;
import model.User;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Pencocokan laporan barang hilang dengan barang temuan oleh Admin (use case Cocokkan Barang).
public class PencocokanService {

    // Laporan hilang terverifikasi yang belum selesai.
    public List<LaporanHilang> getHilangUntukDicocokkan() throws SistemException {
        List<LaporanHilang> hasil = new ArrayList<>();
        try (Sesi sesi = Sesi.baca()) {
            for (LaporanBarang l : new LaporanDao(sesi.koneksi()).hilangUntukDicocokkan()) {
                hasil.add((LaporanHilang) l);
            }
        }
        return hasil;
    }

    // Barang temuan yang dapat dicocokkan (terverifikasi dan TERSIMPAN), diurutkan dari yang paling mirip.
    public List<LaporanTemuan> saranKecocokan(int idLaporanHilang) throws SistemException {
        List<LaporanTemuan> hasil = new ArrayList<>();
        try (Sesi sesi = Sesi.baca()) {
            LaporanDao dao = new LaporanDao(sesi.koneksi());
            LaporanBarang hilang = dao.cariById(idLaporanHilang);
            if (hilang == null) return hasil;
            Map<LaporanTemuan, Integer> skor = new HashMap<>();
            for (LaporanBarang l : dao.temuanTersimpan(null, null)) {
                LaporanTemuan t = (LaporanTemuan) l;
                skor.put(t, hitungSkor(hilang, t));
                hasil.add(t);
            }
            hasil.sort((a, b) -> skor.get(b) - skor.get(a));
        }
        return hasil;
    }

    public int hitungSkor(LaporanBarang hilang, LaporanBarang temuan) {
        int nilai = 0;
        if (hilang.getIdKategori() == temuan.getIdKategori()) nilai += 3;
        Set<String> kata = kataKata(hilang.getNamaBarang());
        for (String k : kataKata(temuan.getNamaBarang())) if (kata.contains(k)) nilai += 2;
        Set<String> lain = kataKata(hilang.getDeskripsi() + " " + hilang.getLokasi());
        for (String k : kataKata(temuan.getDeskripsi() + " " + temuan.getLokasi())) if (lain.contains(k)) nilai += 1;
        return nilai;
    }

    public Pencocokan cocokkan(int idAdmin, int idLaporanHilang, int idLaporanTemuan) throws SistemException {
        try (Sesi sesi = Sesi.transaksi()) {
            Connection c = sesi.koneksi();
            User admin = new PenggunaDao(c).cariById(idAdmin);
            if (admin == null || admin.getPeran() != Peran.ADMIN) {
                throw new AturanBisnisException("Hanya Admin yang dapat mencocokkan barang");
            }
            LaporanDao laporanDao = new LaporanDao(c);
            LaporanBarang h = laporanDao.cariById(idLaporanHilang);
            LaporanBarang t = laporanDao.cariById(idLaporanTemuan);
            if (!(h instanceof LaporanHilang) || !(t instanceof LaporanTemuan)) {
                throw new AturanBisnisException("Pilih satu laporan hilang dan satu laporan temuan");
            }
            if (h.getStatusLaporan() != StatusLaporan.TERVERIFIKASI || h.isSelesai()) {
                throw new AturanBisnisException("Laporan hilang tidak dapat dicocokkan");
            }
            if (t.getStatusLaporan() != StatusLaporan.TERVERIFIKASI || !((LaporanTemuan) t).bisaDiklaim()) {
                throw new AturanBisnisException("Barang temuan belum tersimpan atau sedang diklaim");
            }
            PencocokanDao dao = new PencocokanDao(c);
            if (dao.ada(idLaporanHilang, idLaporanTemuan)) {
                throw new AturanBisnisException("Pasangan ini sudah dicocokkan");
            }
            Pencocokan p = dao.simpan(new Pencocokan(idLaporanHilang, idLaporanTemuan, idAdmin));
            RiwayatDao riwayat = new RiwayatDao(c);
            riwayat.catat(idLaporanHilang, "Dicocokkan dengan barang temuan #" + idLaporanTemuan);
            riwayat.catat(idLaporanTemuan, "Dicocokkan dengan laporan barang hilang #" + idLaporanHilang);
            sesi.commit();
            return p;
        }
    }

    // Hasil pencocokan atas laporan hilang milik Pelapor, selama barangnya masih TERSIMPAN.
    public List<Pencocokan> getKecocokanPelapor(int idUser) throws SistemException {
        List<Pencocokan> hasil = new ArrayList<>();
        try (Sesi sesi = Sesi.baca()) {
            LaporanDao laporanDao = new LaporanDao(sesi.koneksi());
            for (Pencocokan p : new PencocokanDao(sesi.koneksi()).byPemilikHilang(idUser)) {
                LaporanBarang h = laporanDao.cariById(p.getIdLaporanHilang());
                LaporanBarang t = laporanDao.cariById(p.getIdLaporanTemuan());
                if (h != null && !h.isSelesai() && t instanceof LaporanTemuan && ((LaporanTemuan) t).bisaDiklaim()) {
                    hasil.add(p);
                }
            }
        }
        return hasil;
    }

    private Set<String> kataKata(String teks) {
        Set<String> hasil = new HashSet<>();
        if (teks == null) return hasil;
        for (String k : teks.toLowerCase().split("[^a-z0-9]+")) {
            if (k.length() >= 3) hasil.add(k);
        }
        return hasil;
    }
}
