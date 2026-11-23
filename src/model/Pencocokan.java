package model;

import java.time.LocalDateTime;

// Hasil pencocokan yang dilakukan Admin antara laporan barang hilang dan barang temuan.
public class Pencocokan {
    private int idPencocokan;
    private final int idLaporanHilang;
    private final int idLaporanTemuan;
    private final int idAdmin;
    private final LocalDateTime waktu;

    public Pencocokan(int idPencocokan, int idLaporanHilang, int idLaporanTemuan, int idAdmin, LocalDateTime waktu) {
        this.idPencocokan = idPencocokan;
        this.idLaporanHilang = idLaporanHilang;
        this.idLaporanTemuan = idLaporanTemuan;
        this.idAdmin = idAdmin;
        this.waktu = waktu;
    }

    public Pencocokan(int idLaporanHilang, int idLaporanTemuan, int idAdmin) {
        this(0, idLaporanHilang, idLaporanTemuan, idAdmin, LocalDateTime.now().withNano(0));
    }

    public int getIdPencocokan() { return idPencocokan; }
    public void setIdPencocokan(int idPencocokan) { this.idPencocokan = idPencocokan; }
    public int getIdLaporanHilang() { return idLaporanHilang; }
    public int getIdLaporanTemuan() { return idLaporanTemuan; }
    public int getIdAdmin() { return idAdmin; }
    public LocalDateTime getWaktu() { return waktu; }
}
