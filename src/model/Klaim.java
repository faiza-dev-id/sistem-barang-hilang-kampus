package model;

import java.time.LocalDate;

public class Klaim {
    private int idKlaim;
    private int idLaporanTemuan;
    private int idPelapor;
    private String buktiKepemilikan;
    private StatusKlaim statusKlaim = StatusKlaim.MENUNGGU;
    private LocalDate tanggalKlaim;

    public Klaim(int idKlaim, int idLaporanTemuan, int idPelapor,
                 String buktiKepemilikan, LocalDate tanggalKlaim) {
        this.idKlaim = idKlaim;
        this.idLaporanTemuan = idLaporanTemuan;
        this.idPelapor = idPelapor;
        this.buktiKepemilikan = buktiKepemilikan;
        this.tanggalKlaim = tanggalKlaim;
    }

    public void setujui() {
        this.statusKlaim = StatusKlaim.DISETUJUI;
        // TODO: KlaimService menolak klaim lain atas barang yang sama
    }

    public void tolak() {
        this.statusKlaim = StatusKlaim.DITOLAK;
    }

    public int getIdKlaim() { return idKlaim; }
    public int getIdLaporanTemuan() { return idLaporanTemuan; }
    public int getIdPelapor() { return idPelapor; }
    public String getBuktiKepemilikan() { return buktiKepemilikan; }
    public StatusKlaim getStatusKlaim() { return statusKlaim; }
    public LocalDate getTanggalKlaim() { return tanggalKlaim; }
}
