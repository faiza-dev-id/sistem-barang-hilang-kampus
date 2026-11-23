package service;

import dao.RiwayatDao;
import dao.Sesi;
import exception.SistemException;
import model.Riwayat;

import java.util.List;

// Membaca riwayat perubahan status. Pencatatan dilakukan service lain di dalam transaksinya (RiwayatDao.catat).
public class RiwayatService {

    public List<Riwayat> getRiwayatLaporan(int idLaporan) throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new RiwayatDao(sesi.koneksi()).byLaporan(idLaporan);
        }
    }

    public List<Riwayat> getSemuaRiwayat() throws SistemException {
        try (Sesi sesi = Sesi.baca()) {
            return new RiwayatDao(sesi.koneksi()).semua();
        }
    }
}
