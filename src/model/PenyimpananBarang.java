package model;

import java.time.LocalDate;

public class PenyimpananBarang {
    private int idPenyimpanan;
    private final int idLaporan;
    private final int idPetugas;
    private final String lokasiPenyimpanan;
    private final LocalDate tanggalTerima;
    private StatusBarang statusBarang = StatusBarang.TERSIMPAN;

    public PenyimpananBarang(int idPenyimpanan, int idLaporan, int idPetugas,
                             String lokasiPenyimpanan, LocalDate tanggalTerima, StatusBarang statusBarang) {
        this.idPenyimpanan = idPenyimpanan;
        this.idLaporan = idLaporan;
        this.idPetugas = idPetugas;
        this.lokasiPenyimpanan = lokasiPenyimpanan;
        this.tanggalTerima = tanggalTerima;
        this.statusBarang = statusBarang;
    }

    // Overloading: penerimaan baru (id dari database, tanggal hari ini, status Tersimpan).
    public PenyimpananBarang(int idLaporan, int idPetugas, String lokasiPenyimpanan) {
        this(0, idLaporan, idPetugas, lokasiPenyimpanan, LocalDate.now(), StatusBarang.TERSIMPAN);
    }

    public int getIdPenyimpanan() { return idPenyimpanan; }
    public void setIdPenyimpanan(int idPenyimpanan) { this.idPenyimpanan = idPenyimpanan; }
    public int getIdLaporan() { return idLaporan; }
    public int getIdPetugas() { return idPetugas; }
    public String getLokasiPenyimpanan() { return lokasiPenyimpanan; }
    public LocalDate getTanggalTerima() { return tanggalTerima; }
    public StatusBarang getStatusBarang() { return statusBarang; }
    public void setStatusBarang(StatusBarang statusBarang) { this.statusBarang = statusBarang; }

    @Override
    public String toString() { return "Penyimpanan #" + idLaporan + " di " + lokasiPenyimpanan; }
}
