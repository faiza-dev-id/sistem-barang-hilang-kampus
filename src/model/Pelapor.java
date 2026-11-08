package model;

public class Pelapor extends User {

    public Pelapor(int idUser, String nama, String email, String password,
                   String noTelepon, String noIdentitas) {
        super(idUser, nama, email, password, Peran.PELAPOR, noTelepon, noIdentitas);
    }

    @Override
    public void prosesLaporan() {
        // Pelapor: membuat dan mengirim laporan (status awal MENUNGGU_VERIFIKASI).
        // TODO: lengkapi
    }

    public void kelolaProfil() { /* TODO */ }
    public void buatLaporan() { /* TODO */ }
    public void cariBarang() { /* TODO: cari berdasarkan kata kunci dan kategori */ }
    public void ajukanKlaim() { /* TODO */ }
    public void lihatStatus() { /* TODO */ }
}
