package model;

import java.time.LocalDateTime;

public class Riwayat {
    private int idRiwayat;
    private final int idLaporan;
    private final String deskripsiPerubahan;
    private final LocalDateTime waktuUbah;

    public Riwayat(int idRiwayat, int idLaporan, String deskripsiPerubahan, LocalDateTime waktuUbah) {
        this.idRiwayat = idRiwayat;
        this.idLaporan = idLaporan;
        this.deskripsiPerubahan = deskripsiPerubahan;
        this.waktuUbah = waktuUbah;
    }

    public Riwayat(int idLaporan, String deskripsiPerubahan) {
        this(0, idLaporan, deskripsiPerubahan, LocalDateTime.now().withNano(0));
    }

    public int getIdRiwayat() { return idRiwayat; }
    public void setIdRiwayat(int idRiwayat) { this.idRiwayat = idRiwayat; }
    public int getIdLaporan() { return idLaporan; }
    public String getDeskripsiPerubahan() { return deskripsiPerubahan; }
    public LocalDateTime getWaktuUbah() { return waktuUbah; }
}
