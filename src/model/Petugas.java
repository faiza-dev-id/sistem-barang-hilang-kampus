package model;

public class Petugas extends User {

    public Petugas(int idUser, String nama, String email, String password,
                   String noTelepon, String noIdentitas) {
        super(idUser, nama, email, password, Peran.PETUGAS, noTelepon, noIdentitas);
    }

    @Override
    public void prosesLaporan() {
        // Petugas: menerima barang temuan secara fisik dan menyerahkannya.
        // TODO: lengkapi
    }

    public void lihatBarangSimpanan() { /* TODO */ }
    public void catatPenerimaan() { /* TODO */ }
    public void catatPenyerahan() { /* TODO: periksa identitas dulu */ }
}
