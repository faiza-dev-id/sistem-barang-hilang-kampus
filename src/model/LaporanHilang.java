package model;

import java.time.LocalDateTime;

public class LaporanHilang extends LaporanBarang {

    public LaporanHilang(int idLaporan, int idUser, int idKategori, String namaBarang,
                         String deskripsi, String lokasi, LocalDateTime waktuKejadian, String foto) {
        super(idLaporan, idUser, idKategori, namaBarang, deskripsi, lokasi, waktuKejadian, foto);
    }

    public LaporanHilang(int idUser, int idKategori, String namaBarang,
                         String deskripsi, String lokasi, LocalDateTime waktuKejadian, String foto) {
        super(idUser, idKategori, namaBarang, deskripsi, lokasi, waktuKejadian, foto);
    }

    @Override
    public JenisLaporan getJenisLaporan() { return JenisLaporan.HILANG; }

    @Override
    public boolean perluPenerimaanFisik() { return false; } // hanya dipakai untuk pencocokan

    @Override
    public String ringkasan() { return "Dicari: " + getNamaBarang() + " (hilang di " + getLokasi() + ")"; }
}
