package service;

import model.Admin;
import model.Klaim;
import model.Kategori;
import model.LaporanBarang;
import model.Pelapor;
import model.PenyimpananBarang;
import model.Petugas;
import model.Riwayat;
import model.User;

import java.util.ArrayList;

// Penyimpanan data sementara (di memori) untuk seluruh sistem.
// Memakai pola singleton: seluruh program memakai satu objek DataStore yang sama.
// Catatan: data hilang saat program ditutup.
public class DataStore {

    private static DataStore instance;

    private final ArrayList<User> daftarPengguna = new ArrayList<>();           // D1 Pengguna
    private final ArrayList<LaporanBarang> daftarLaporan = new ArrayList<>();   // D2 Laporan
    private final ArrayList<PenyimpananBarang> daftarPenyimpanan = new ArrayList<>(); // D3 Barang
    private final ArrayList<Klaim> daftarKlaim = new ArrayList<>();             // D4 Klaim
    private final ArrayList<Kategori> daftarKategori = new ArrayList<>();       // D5 Kategori
    private final ArrayList<Riwayat> daftarRiwayat = new ArrayList<>();         // D6 Riwayat Status

    private int idUserBerikut = 1;
    private int idLaporanBerikut = 1;
    private int idKlaimBerikut = 1;
    private int idRiwayatBerikut = 1;
    private int idKategoriBerikut = 1;
    private int idPenyimpananBerikut = 1;

    private DataStore() {
        isiDataAwal();
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // Data contoh supaya login bisa langsung dicoba. Hapus atau ganti nanti.
    private void isiDataAwal() {
        daftarPengguna.add(new Admin(buatIdUser(), "Admin", "admin@usu.ac.id", "admin123", "0800000001", "ADM001"));
        daftarPengguna.add(new Petugas(buatIdUser(), "Petugas", "petugas@usu.ac.id", "petugas123", "0800000002", "PTG001"));
        daftarPengguna.add(new Pelapor(buatIdUser(), "Pelapor", "pelapor@usu.ac.id", "pelapor123", "0800000003", "251402000"));

        daftarKategori.add(new Kategori(buatIdKategori(), "Dompet"));
        daftarKategori.add(new Kategori(buatIdKategori(), "Telepon genggam"));
        daftarKategori.add(new Kategori(buatIdKategori(), "Kunci"));
        daftarKategori.add(new Kategori(buatIdKategori(), "Kartu identitas"));
        daftarKategori.add(new Kategori(buatIdKategori(), "Peralatan kuliah"));
    }

    public ArrayList<User> getDaftarPengguna() { return daftarPengguna; }
    public ArrayList<LaporanBarang> getDaftarLaporan() { return daftarLaporan; }
    public ArrayList<PenyimpananBarang> getDaftarPenyimpanan() { return daftarPenyimpanan; }
    public ArrayList<Klaim> getDaftarKlaim() { return daftarKlaim; }
    public ArrayList<Kategori> getDaftarKategori() { return daftarKategori; }
    public ArrayList<Riwayat> getDaftarRiwayat() { return daftarRiwayat; }

    public int buatIdUser() { return idUserBerikut++; }
    public int buatIdLaporan() { return idLaporanBerikut++; }
    public int buatIdKlaim() { return idKlaimBerikut++; }
    public int buatIdRiwayat() { return idRiwayatBerikut++; }
    public int buatIdKategori() { return idKategoriBerikut++; }
    public int buatIdPenyimpanan() { return idPenyimpananBerikut++; }
}
