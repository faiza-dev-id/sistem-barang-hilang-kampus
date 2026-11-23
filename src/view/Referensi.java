package view;

import model.Kategori;
import model.LaporanBarang;
import model.PenyimpananBarang;
import model.User;
import service.KategoriService;
import service.LaporanService;
import service.PenggunaService;
import service.PenyimpananService;

import java.util.HashMap;
import java.util.Map;

// Mencari nama pengguna, kategori, dll. dari id untuk ditampilkan di tabel.
// Hasil disimpan sementara (cache) selama satu kali penyegaran halaman supaya tidak berkali-kali ke database.
final class Referensi {

    private static final Map<Integer, User> USER = new HashMap<>();
    private static final Map<Integer, Kategori> KATEGORI = new HashMap<>();
    private static final Map<Integer, LaporanBarang> LAPORAN = new HashMap<>();
    private static final Map<Integer, PenyimpananBarang> SIMPAN = new HashMap<>();

    private Referensi() { }

    static void bersihkan() {
        USER.clear();
        KATEGORI.clear();
        LAPORAN.clear();
        SIMPAN.clear();
    }

    static User user(int id) {
        if (!USER.containsKey(id)) {
            try { USER.put(id, new PenggunaService().cariById(id)); }
            catch (Exception e) { USER.put(id, null); }
        }
        return USER.get(id);
    }

    static String namaUser(int id) {
        User u = user(id);
        return u == null ? "-" : u.getNama();
    }

    static String namaKategori(int id) {
        if (!KATEGORI.containsKey(id)) {
            try { KATEGORI.put(id, new KategoriService().cariById(id)); }
            catch (Exception e) { KATEGORI.put(id, null); }
        }
        Kategori k = KATEGORI.get(id);
        return k == null ? "-" : k.getNamaKategori();
    }

    static LaporanBarang laporan(int id) {
        if (!LAPORAN.containsKey(id)) {
            try { LAPORAN.put(id, new LaporanService().cariById(id)); }
            catch (Exception e) { LAPORAN.put(id, null); }
        }
        return LAPORAN.get(id);
    }

    static String ringkas(int idLaporan) {
        LaporanBarang l = laporan(idLaporan);
        return l == null ? "#" + idLaporan : l.toString();
    }

    static String lokasiSimpan(int idLaporan) {
        if (!SIMPAN.containsKey(idLaporan)) {
            try { SIMPAN.put(idLaporan, new PenyimpananService().cariByLaporan(idLaporan)); }
            catch (Exception e) { SIMPAN.put(idLaporan, null); }
        }
        PenyimpananBarang p = SIMPAN.get(idLaporan);
        return p == null ? "-" : p.getLokasiPenyimpanan();
    }
}
