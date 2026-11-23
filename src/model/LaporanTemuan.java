package model;

import java.time.LocalDateTime;

public class LaporanTemuan extends LaporanBarang {
    private StatusBarang statusBarang; // null sampai barang diterima Petugas

    public LaporanTemuan(int idLaporan, int idUser, int idKategori, String namaBarang,
                         String deskripsi, String lokasi, LocalDateTime waktuKejadian, String foto) {
        super(idLaporan, idUser, idKategori, namaBarang, deskripsi, lokasi, waktuKejadian, foto);
    }

    public LaporanTemuan(int idUser, int idKategori, String namaBarang,
                         String deskripsi, String lokasi, LocalDateTime waktuKejadian, String foto) {
        super(idUser, idKategori, namaBarang, deskripsi, lokasi, waktuKejadian, foto);
    }

    @Override
    public JenisLaporan getJenisLaporan() { return JenisLaporan.TEMUAN; }

    @Override
    public boolean perluPenerimaanFisik() { return true; }

    @Override
    public String ringkasan() { return "Ditemukan: " + getNamaBarang() + " (di " + getLokasi() + ")"; }

    // Hanya barang berstatus TERSIMPAN yang dapat diklaim.
    public boolean bisaDiklaim() { return statusBarang == StatusBarang.TERSIMPAN; }

    public StatusBarang getStatusBarang() { return statusBarang; }
    public void setStatusBarang(StatusBarang statusBarang) { this.statusBarang = statusBarang; }
}
