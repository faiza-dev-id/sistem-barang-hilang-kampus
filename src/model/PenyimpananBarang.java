package model;

import java.time.LocalDate;

public class PenyimpananBarang {
    private int idPenyimpanan;
    private int idLaporan;
    private int idPetugas;
    private String lokasiPenyimpanan;
    private LocalDate tanggalTerima;
    private StatusBarang statusBarang = StatusBarang.TERSIMPAN;

    public PenyimpananBarang(int idPenyimpanan, int idLaporan, int idPetugas,
                             String lokasiPenyimpanan, LocalDate tanggalTerima) {
        this.idPenyimpanan = idPenyimpanan;
        this.idLaporan = idLaporan;
        this.idPetugas = idPetugas;
        this.lokasiPenyimpanan = lokasiPenyimpanan;
        this.tanggalTerima = tanggalTerima;
    }

    public void tandaiDiklaim() { this.statusBarang = StatusBarang.DIKLAIM; }
    public void catatPenyerahan() { this.statusBarang = StatusBarang.DIKEMBALIKAN; }
    // Klaim dibatalkan setelah peninjauan ulang (skenario 5).
    public void kembalikanKeTersimpan() { this.statusBarang = StatusBarang.TERSIMPAN; }

    public int getIdPenyimpanan() { return idPenyimpanan; }
    public int getIdLaporan() { return idLaporan; }
    public int getIdPetugas() { return idPetugas; }
    public String getLokasiPenyimpanan() { return lokasiPenyimpanan; }
    public LocalDate getTanggalTerima() { return tanggalTerima; }
    public StatusBarang getStatusBarang() { return statusBarang; }
}
