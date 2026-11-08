package service;

import model.Riwayat;

import java.util.ArrayList;

// Mencatat dan membaca riwayat perubahan status (use case Catat Riwayat, D6 di DFD).
// Dipanggil oleh service lain setiap kali status laporan, klaim, atau barang berubah.
public class RiwayatService {

    private final DataStore data = DataStore.getInstance();

    // Contoh: catat(5, "Laporan diverifikasi menjadi TERVERIFIKASI")
    public Riwayat catat(int idLaporan, String deskripsiPerubahan) {
        Riwayat riwayat = new Riwayat(data.buatIdRiwayat(), idLaporan, deskripsiPerubahan);
        data.getDaftarRiwayat().add(riwayat);
        return riwayat;
    }

    public ArrayList<Riwayat> getRiwayatLaporan(int idLaporan) {
        ArrayList<Riwayat> hasil = new ArrayList<>();
        for (Riwayat r : data.getDaftarRiwayat()) {
            if (r.getIdLaporan() == idLaporan) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    public ArrayList<Riwayat> getSemuaRiwayat() {
        return new ArrayList<>(data.getDaftarRiwayat());
    }
}
