package model;

public class Admin extends User {

    public Admin(int idUser, String nama, String email, String password,
                 String noTelepon, String noIdentitas) {
        super(idUser, nama, email, password, Peran.ADMIN, noTelepon, noIdentitas);
    }

    @Override
    public void prosesLaporan() {
        // Admin: memverifikasi laporan (TERVERIFIKASI atau DITOLAK).
        // TODO: lengkapi
    }

    public void verifikasiLaporan() { /* TODO */ }
    public void cocokkanBarang() { /* TODO */ }
    public void verifikasiKlaim() { /* TODO: setuju atau tolak */ }
    public void kelolaUser() { /* TODO */ }
    public void kelolaKategori() { /* TODO */ }
    public void lihatRekap() { /* TODO */ }
}
