package model;

import java.time.LocalDate;

public class Klaim {
    private int idKlaim;
    private final int idLaporanTemuan;
    private final int idPelapor;
    private final String buktiKepemilikan;
    private StatusKlaim statusKlaim;
    private final LocalDate tanggalKlaim;
    // true jika Petugas membatalkan penyerahan (identitas tidak sesuai) dan Admin belum meninjau ulang.
    private boolean perluTinjauUlang;

    public Klaim(int idKlaim, int idLaporanTemuan, int idPelapor, String buktiKepemilikan,
                 StatusKlaim statusKlaim, LocalDate tanggalKlaim, boolean perluTinjauUlang) {
        this.idKlaim = idKlaim;
        this.idLaporanTemuan = idLaporanTemuan;
        this.idPelapor = idPelapor;
        this.buktiKepemilikan = buktiKepemilikan;
        this.statusKlaim = statusKlaim;
        this.tanggalKlaim = tanggalKlaim;
        this.perluTinjauUlang = perluTinjauUlang;
    }

    // Overloading: klaim baru berstatus Diajukan.
    public Klaim(int idLaporanTemuan, int idPelapor, String buktiKepemilikan) {
        this(0, idLaporanTemuan, idPelapor, buktiKepemilikan, StatusKlaim.DIAJUKAN, LocalDate.now(), false);
    }

    // Perubahan status barang dan penolakan klaim lain dilakukan oleh KlaimService.
    public void setujui() { this.statusKlaim = StatusKlaim.DISETUJUI; }
    public void tolak() { this.statusKlaim = StatusKlaim.DITOLAK; }

    // Klaim dibatalkan Admin setelah peninjauan ulang (identitas tidak sesuai dan klaim tidak sah).
    public void batalkan() {
        this.statusKlaim = StatusKlaim.DIBATALKAN;
        this.perluTinjauUlang = false;
    }

    public void tandaiPerluTinjauUlang() { this.perluTinjauUlang = true; }
    public void selesaiTinjau() { this.perluTinjauUlang = false; }

    public int getIdKlaim() { return idKlaim; }
    public void setIdKlaim(int idKlaim) { this.idKlaim = idKlaim; }
    public int getIdLaporanTemuan() { return idLaporanTemuan; }
    public int getIdPelapor() { return idPelapor; }
    public String getBuktiKepemilikan() { return buktiKepemilikan; }
    public StatusKlaim getStatusKlaim() { return statusKlaim; }
    public LocalDate getTanggalKlaim() { return tanggalKlaim; }
    public boolean isPerluTinjauUlang() { return perluTinjauUlang; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Klaim && idKlaim != 0 && idKlaim == ((Klaim) o).idKlaim;
    }

    @Override
    public int hashCode() { return Integer.hashCode(idKlaim); }

    @Override
    public String toString() { return "Klaim #" + idKlaim + " (" + statusKlaim + ")"; }
}
