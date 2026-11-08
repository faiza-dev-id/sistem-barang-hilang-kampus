package model;

import java.time.LocalDateTime;

// Kelas abstrak: induk dari LaporanHilang dan LaporanTemuan.
public abstract class LaporanBarang {
    private int idLaporan;
    private int idUser;
    private int idKategori;
    private String namaBarang;
    private String deskripsi;
    private String lokasi;
    private LocalDateTime waktuKejadian;
    private String foto;
    private StatusLaporan statusLaporan = StatusLaporan.MENUNGGU_VERIFIKASI;

    public LaporanBarang(int idLaporan, int idUser, int idKategori, String namaBarang,
                         String deskripsi, String lokasi, LocalDateTime waktuKejadian,
                         String foto) {
        this.idLaporan = idLaporan;
        this.idUser = idUser;
        this.idKategori = idKategori;
        this.namaBarang = namaBarang;
        this.deskripsi = deskripsi;
        this.lokasi = lokasi;
        this.waktuKejadian = waktuKejadian;
        this.foto = foto;
    }

    // Polymorphism: tiap jenis laporan berperilaku berbeda.
    public abstract JenisLaporan getJenisLaporan();
    public abstract boolean perluPenerimaanFisik();

    public void ubahStatus(StatusLaporan statusBaru) {
        this.statusLaporan = statusBaru;
        // TODO: catat Riwayat (dikerjakan bersama RiwayatService)
    }

    public int getIdLaporan() { return idLaporan; }
    public int getIdUser() { return idUser; }
    public int getIdKategori() { return idKategori; }
    public String getNamaBarang() { return namaBarang; }
    public String getDeskripsi() { return deskripsi; }
    public String getLokasi() { return lokasi; }
    public LocalDateTime getWaktuKejadian() { return waktuKejadian; }
    public String getFoto() { return foto; }
    public StatusLaporan getStatusLaporan() { return statusLaporan; }
}
