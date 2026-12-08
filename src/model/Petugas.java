package model;

import exception.SistemException;
import service.PenyimpananService;
import service.PenggunaService;

import java.util.List;
import exception.SistemException;
import service.PenyimpananService;
import service.PenggunaService;

import java.util.List;
public class Petugas extends User {

    public Petugas(int idUser, String nama, String email, String passwordHash, String noTelepon, String noIdentitas) {
        super(idUser, nama, email, passwordHash, Peran.PETUGAS, noTelepon, noIdentitas);
    }

    public Petugas(String nama, String email, String passwordBiasa, String noTelepon, String noIdentitas) {
        super(nama, email, passwordBiasa, Peran.PETUGAS, noTelepon, noIdentitas);
    }

    public void kelolaProfil(String nama, String noTelepon, String passwordBaru) throws SistemException {
        new PenggunaService().ubah(
                this,
                getIdUser(),
                nama,
                getEmail(),
                passwordBaru,
                noTelepon,
                getNoIdentitas()
        );
        setNama(nama == null ? getNama() : nama.trim());
        setNoTelepon(noTelepon == null ? getNoTelepon() : noTelepon.trim());
    }

    @Override
    public String prosesLaporan() {
        return "Petugas menerima barang temuan secara fisik, menyimpannya, dan menyerahkannya kepada pemilik";
    }

    public List<PenyimpananBarang> lihatBarangSimpanan() throws SistemException {
        return new PenyimpananService().getBarangTersimpan();
    }

    public PenyimpananBarang catatPenerimaan(int idLaporanTemuan, String lokasiPenyimpanan) throws SistemException {
        return new PenyimpananService().catatPenerimaan(getIdUser(), idLaporanTemuan, lokasiPenyimpanan);
    }

    // Identitas pengambil harus diperiksa dulu; hasilnya dikirim sebagai identitasSesuai.
    public boolean ajukanPenyerahan(
            int idKlaim,
            String noIdentitasPengambil
    ) throws SistemException {
        return new PenyimpananService().ajukanPenyerahan(
                getIdUser(),
                idKlaim,
                noIdentitasPengambil
        );
    }
}
