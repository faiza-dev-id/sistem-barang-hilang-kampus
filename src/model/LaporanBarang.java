package model;

import java.time.LocalDateTime;
import java.util.Objects;

// Kelas abstrak: induk dari LaporanHilang dan LaporanTemuan.
public abstract class LaporanBarang {
    private int idLaporan;
    private final int idUser;
    private final int idKategori;
    private final String namaBarang;
    private final String deskripsi;
    private final String lokasi;
    private final LocalDateTime waktuKejadian;
    private final String foto;
    private StatusLaporan statusLaporan = StatusLaporan.MENUNGGU_VERIFIKASI;
    // Laporan barang hilang dinyatakan selesai setelah barangnya dikembalikan kepada pemilik.
    private boolean selesai = false;

    // Constructor 1: data dari database.
    protected LaporanBarang(int idLaporan, int idUser, int idKategori, String namaBarang,
                            String deskripsi, String lokasi, LocalDateTime waktuKejadian, String foto) {
        this.idLaporan = idLaporan;
        this.idUser = idUser;
        this.idKategori = idKategori;
        this.namaBarang = namaBarang;
        this.deskripsi = deskripsi;
        this.lokasi = lokasi;
        this.waktuKejadian = waktuKejadian;
        this.foto = foto;
    }

    // Constructor 2 (overloading): laporan baru tanpa id.
    protected LaporanBarang(int idUser, int idKategori, String namaBarang,
                            String deskripsi, String lokasi, LocalDateTime waktuKejadian, String foto) {
        this(0, idUser, idKategori, namaBarang, deskripsi, lokasi, waktuKejadian, foto);
    }

    // Polymorphism: tiap jenis laporan berperilaku berbeda.
    public abstract JenisLaporan getJenisLaporan();
    public abstract boolean perluPenerimaanFisik();
    public abstract String ringkasan();

    public int getIdLaporan() { return idLaporan; }
    public void setIdLaporan(int idLaporan) { this.idLaporan = idLaporan; }
    public int getIdUser() { return idUser; }
    public int getIdKategori() { return idKategori; }
    public String getNamaBarang() { return namaBarang; }
    public String getDeskripsi() { return deskripsi; }
    public String getLokasi() { return lokasi; }
    public LocalDateTime getWaktuKejadian() { return waktuKejadian; }
    public String getFoto() { return foto; }
    public StatusLaporan getStatusLaporan() { return statusLaporan; }
    public void setStatusLaporan(StatusLaporan statusLaporan) { this.statusLaporan = statusLaporan; }
    public boolean isSelesai() { return selesai; }
    public void setSelesai(boolean selesai) { this.selesai = selesai; }

    @Override
    public boolean equals(Object o) {
        return o instanceof LaporanBarang && idLaporan != 0 && idLaporan == ((LaporanBarang) o).idLaporan;
    }

    @Override
    public int hashCode() { return Objects.hash(idLaporan); }

    @Override
    public String toString() { return "#" + idLaporan + " " + namaBarang; }
}
