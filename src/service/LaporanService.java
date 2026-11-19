package service;

import model.JenisLaporan;
import model.LaporanBarang;
import model.LaporanHilang;
import model.LaporanTemuan;
import model.StatusLaporan;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class LaporanService {

    private final DataStore data = DataStore.getInstance();

    // Pelapor buat laporan
    public LaporanHilang buatLaporanHilang(int idUser, int idKategori, String namaBarang,
                                           String deskripsi, String lokasi,
                                           LocalDateTime waktu, String foto) {
        LaporanHilang laporan = new LaporanHilang(data.buatIdLaporan(), idUser, idKategori,
                namaBarang, deskripsi, lokasi, waktu, foto);
        laporan.simpanLaporan();
        return laporan;
    }

    public LaporanTemuan buatLaporanTemuan(int idUser, int idKategori, String namaBarang,
                                           String deskripsi, String lokasi,
                                           LocalDateTime waktu, String foto) {
        LaporanTemuan laporan = new LaporanTemuan(data.buatIdLaporan(), idUser, idKategori,
                namaBarang, deskripsi, lokasi, waktu, foto);
        laporan.simpanLaporan();
        return laporan;
    }

    // Admin verif laporan
    public void verifikasi(int idLaporan, boolean valid) {
        LaporanBarang laporan = cariById(idLaporan);
        if (laporan == null) {
            throw new IllegalArgumentException("Laporan tidak ditemukan");
        }
        laporan.ubahStatus(valid ? StatusLaporan.TERVERIFIKASI : StatusLaporan.DITOLAK);
    }

    public ArrayList<LaporanBarang> getMenungguVerifikasi() {
        return filterStatus(StatusLaporan.MENUNGGU_VERIFIKASI);
    }

    // searching
    public ArrayList<LaporanBarang> cari(String kataKunci, Integer idKategori, JenisLaporan jenis) {
        String kunci = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        ArrayList<LaporanBarang> hasil = new ArrayList<>();
        for (LaporanBarang l : data.getDaftarLaporan()) {
            if (l.getStatusLaporan() != StatusLaporan.TERVERIFIKASI) continue;
            if (jenis != null && l.getJenisLaporan() != jenis) continue;
            if (idKategori != null && l.getIdKategori() != idKategori) continue;
            if (!kunci.isEmpty() && !cocokKataKunci(l, kunci)) continue;
            hasil.add(l);
        }
        return hasil;
    }

    // Pelapor ihat status laporan
    public ArrayList<LaporanBarang> getLaporanUser(int idUser) {
        ArrayList<LaporanBarang> hasil = new ArrayList<>();
        for (LaporanBarang l : data.getDaftarLaporan()) {
            if (l.getIdUser() == idUser) hasil.add(l);
        }
        return hasil;
    }

    public LaporanBarang cariById(int idLaporan) {
        for (LaporanBarang l : data.getDaftarLaporan()) {
            if (l.getIdLaporan() == idLaporan) return l;
        }
        return null;
    }

    private ArrayList<LaporanBarang> filterStatus(StatusLaporan status) {
        ArrayList<LaporanBarang> hasil = new ArrayList<>();
        for (LaporanBarang l : data.getDaftarLaporan()) {
            if (l.getStatusLaporan() == status) hasil.add(l);
        }
        return hasil;
    }

    private boolean cocokKataKunci(LaporanBarang l, String kunci) {
        return contains(l.getNamaBarang(), kunci)
                || contains(l.getDeskripsi(), kunci)
                || contains(l.getLokasi(), kunci);
    }

    private boolean contains(String teks, String kunci) {
        return teks != null && teks.toLowerCase().contains(kunci);
    }
}
