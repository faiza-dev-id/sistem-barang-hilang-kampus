package service;

// Penyimpanan data sementara (di memori) untuk seluruh sistem.
// Memakai pola singleton: seluruh program memakai satu objek DataStore yang sama.
public class DataStore {

    private static DataStore instance;

    // TODO: aktifkan setelah class model dari anggota 2-4 selesai
    // private final ArrayList<User> daftarPengguna = new ArrayList<>();
    // private final ArrayList<LaporanBarang> daftarLaporan = new ArrayList<>();
    // private final ArrayList<Klaim> daftarKlaim = new ArrayList<>();
    // private final ArrayList<Riwayat> daftarRiwayat = new ArrayList<>();
    // private final ArrayList<Kategori> daftarKategori = new ArrayList<>();
    // private final ArrayList<PenyimpananBarang> daftarPenyimpanan = new ArrayList<>();

    private int idLaporanBerikut = 1;
    private int idKlaimBerikut = 1;
    private int idRiwayatBerikut = 1;

    private DataStore() {
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public int buatIdLaporan() {
        return idLaporanBerikut++;
    }

    public int buatIdKlaim() {
        return idKlaimBerikut++;
    }

    public int buatIdRiwayat() {
        return idRiwayatBerikut++;
    }

    // TODO: tambah getter untuk tiap ArrayList di atas setelah diaktifkan
}