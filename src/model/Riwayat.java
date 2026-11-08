package model;

import java.time.LocalDateTime;

public class Riwayat {
    private int idRiwayat;
    private int idLaporan;
    private String deskripsiPerubahan;
    private LocalDateTime waktuUbah;

    public Riwayat(int idRiwayat, int idLaporan, String deskripsiPerubahan) {
        this.idRiwayat = idRiwayat;
        this.idLaporan = idLaporan;
        this.deskripsiPerubahan = deskripsiPerubahan;
        this.waktuUbah = LocalDateTime.now();
    }

    public int getIdRiwayat() { return idRiwayat; }
    public int getIdLaporan() { return idLaporan; }
    public String getDeskripsiPerubahan() { return deskripsiPerubahan; }
    public LocalDateTime getWaktuUbah() { return waktuUbah; }
}
