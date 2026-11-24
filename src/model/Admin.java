package model;

import exception.SistemException;
import service.KategoriService;
import service.KlaimService;
import service.LaporanService;
import service.PencocokanService;
import service.PenggunaService;
import service.RekapService;

import java.time.LocalDate;
import java.util.Map;

public class Admin extends User {

    public Admin(int idUser, String nama, String email, String passwordHash, String noTelepon, String noIdentitas) {
        super(idUser, nama, email, passwordHash, Peran.ADMIN, noTelepon, noIdentitas);
    }

    public Admin(String nama, String email, String passwordBiasa, String noTelepon, String noIdentitas) {
        super(nama, email, passwordBiasa, Peran.ADMIN, noTelepon, noIdentitas);
    }

    @Override
    public String prosesLaporan() {
        return "Admin memverifikasi laporan (Terverifikasi atau Ditolak), mencocokkan barang, dan memverifikasi klaim";
    }

    public void verifikasiLaporan(int idLaporan, boolean valid) throws SistemException {
        new LaporanService().verifikasi(getIdUser(), idLaporan, valid);
    }

    public Pencocokan cocokkanBarang(int idHilang, int idTemuan) throws SistemException {
        return new PencocokanService().cocokkan(getIdUser(), idHilang, idTemuan);
    }

    public void verifikasiKlaim(int idKlaim, boolean valid) throws SistemException {
        new KlaimService().verifikasiKlaim(getIdUser(), idKlaim, valid);
    }

    public void tinjauUlangKlaim(int idKlaim, boolean tetapValid) throws SistemException {
        new KlaimService().tinjauUlang(getIdUser(), idKlaim, tetapValid);
    }

    public User kelolaUser(Peran peran, String nama, String email,
                           String password, String noTelepon,
                           String noIdentitas) throws SistemException {

        return new PenggunaService().tambah(
                this,
                peran,
                nama,
                email,
                password,
                noTelepon,
                noIdentitas
        );
    }

    public Kategori kelolaKategori(String namaBaru) throws SistemException {
        return new KategoriService().tambah(namaBaru);
    }

    public Map<String, Integer> lihatRekap(JenisLaporan jenis, LocalDate dari, LocalDate sampai) throws SistemException {
        return new RekapService().rekap(jenis, dari, sampai);
    }
}
