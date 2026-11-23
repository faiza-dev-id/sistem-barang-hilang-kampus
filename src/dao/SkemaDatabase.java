package dao;

import exception.DatabaseException;
import model.Admin;
import model.Kategori;
import model.Pelapor;
import model.Petugas;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// Menyiapkan database saat program pertama kali dijalankan: membuat database, tabel, dan data awal.
// Isi tabel sama dengan file database/schema.sql (dapat diimpor manual lewat phpMyAdmin/MySQL Workbench).
public final class SkemaDatabase {

    private SkemaDatabase() { }

    // --- DDL (tabel induk lebih dulu agar kunci asing valid) ---
    static final String[] DDL = {
        "CREATE TABLE IF NOT EXISTS kategori (\n" +
        "  id_kategori   INT AUTO_INCREMENT PRIMARY KEY,\n" +
        "  nama_kategori VARCHAR(100) NOT NULL UNIQUE\n" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

        "CREATE TABLE IF NOT EXISTS pengguna (\n" +
        "  id_user       INT AUTO_INCREMENT PRIMARY KEY,\n" +
        "  nama          VARCHAR(100) NOT NULL,\n" +
        "  email         VARCHAR(150) NOT NULL UNIQUE,\n" +
        "  password_hash VARCHAR(200) NOT NULL,\n" +
        "  peran         VARCHAR(20)  NOT NULL,\n" +
        "  no_telepon    VARCHAR(30),\n" +
        "  no_identitas  VARCHAR(50)\n" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

        "CREATE TABLE IF NOT EXISTS laporan (\n" +
        "  id_laporan     INT AUTO_INCREMENT PRIMARY KEY,\n" +
        "  jenis          VARCHAR(10)  NOT NULL,\n" +
        "  id_user        INT          NOT NULL,\n" +
        "  id_kategori    INT          NOT NULL,\n" +
        "  nama_barang    VARCHAR(255) NOT NULL,\n" +
        "  deskripsi      VARCHAR(4000),\n" +
        "  lokasi         VARCHAR(255) NOT NULL,\n" +
        "  waktu_kejadian DATETIME     NOT NULL,\n" +
        "  foto           VARCHAR(500),\n" +
        "  status_laporan VARCHAR(30)  NOT NULL,\n" +
        "  selesai        BOOLEAN      NOT NULL DEFAULT FALSE,\n" +
        "  status_barang  VARCHAR(20),\n" +
        "  FOREIGN KEY (id_user)     REFERENCES pengguna (id_user),\n" +
        "  FOREIGN KEY (id_kategori) REFERENCES kategori (id_kategori)\n" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

        "CREATE TABLE IF NOT EXISTS penyimpanan (\n" +
        "  id_penyimpanan     INT AUTO_INCREMENT PRIMARY KEY,\n" +
        "  id_laporan         INT          NOT NULL UNIQUE,\n" +
        "  id_petugas         INT          NOT NULL,\n" +
        "  lokasi_penyimpanan VARCHAR(255) NOT NULL,\n" +
        "  tanggal_terima     DATE         NOT NULL,\n" +
        "  status_barang      VARCHAR(20)  NOT NULL,\n" +
        "  FOREIGN KEY (id_laporan) REFERENCES laporan (id_laporan),\n" +
        "  FOREIGN KEY (id_petugas) REFERENCES pengguna (id_user)\n" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

        "CREATE TABLE IF NOT EXISTS klaim (\n" +
        "  id_klaim           INT AUTO_INCREMENT PRIMARY KEY,\n" +
        "  id_laporan_temuan  INT           NOT NULL,\n" +
        "  id_pelapor         INT           NOT NULL,\n" +
        "  bukti_kepemilikan  VARCHAR(4000) NOT NULL,\n" +
        "  status_klaim       VARCHAR(20)   NOT NULL,\n" +
        "  tanggal_klaim      DATE          NOT NULL,\n" +
        "  perlu_tinjau_ulang BOOLEAN       NOT NULL DEFAULT FALSE,\n" +
        "  FOREIGN KEY (id_laporan_temuan) REFERENCES laporan (id_laporan),\n" +
        "  FOREIGN KEY (id_pelapor)        REFERENCES pengguna (id_user)\n" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

        "CREATE TABLE IF NOT EXISTS pencocokan (\n" +
        "  id_pencocokan     INT AUTO_INCREMENT PRIMARY KEY,\n" +
        "  id_laporan_hilang INT      NOT NULL,\n" +
        "  id_laporan_temuan INT      NOT NULL,\n" +
        "  id_admin          INT      NOT NULL,\n" +
        "  waktu             DATETIME NOT NULL,\n" +
        "  UNIQUE (id_laporan_hilang, id_laporan_temuan),\n" +
        "  FOREIGN KEY (id_laporan_hilang) REFERENCES laporan (id_laporan),\n" +
        "  FOREIGN KEY (id_laporan_temuan) REFERENCES laporan (id_laporan),\n" +
        "  FOREIGN KEY (id_admin)          REFERENCES pengguna (id_user)\n" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",

        "CREATE TABLE IF NOT EXISTS riwayat (\n" +
        "  id_riwayat          INT AUTO_INCREMENT PRIMARY KEY,\n" +
        "  id_laporan          INT           NOT NULL,\n" +
        "  deskripsi_perubahan VARCHAR(1000) NOT NULL,\n" +
        "  waktu_ubah          DATETIME      NOT NULL,\n" +
        "  FOREIGN KEY (id_laporan) REFERENCES laporan (id_laporan)\n" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
    };

    // Dipanggil sekali saat program mulai. Aman dijalankan berulang kali.
    public static void siapkan() throws DatabaseException {
        buatDatabase();
        try (Sesi sesi = Sesi.baca()) {
            buatTabel(sesi.koneksi());
        }
        try (Sesi sesi = Sesi.transaksi()) {
            isiDataAwal(sesi.koneksi());
            sesi.commit();
        }
    }

    // Menghapus database lalu membuatnya ulang (dipakai pengujian dan untuk mengosongkan data).
    public static void reset() throws DatabaseException {
        try (Connection c = KoneksiDatabase.bukaServer(); Statement st = c.createStatement()) {
            st.execute("DROP DATABASE IF EXISTS `" + KoneksiDatabase.namaDatabase() + "`");
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mereset database: " + e.getMessage(), e);
        }
        siapkan();
    }

    private static void buatDatabase() throws DatabaseException {
        try (Connection c = KoneksiDatabase.bukaServer(); Statement st = c.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS `" + KoneksiDatabase.namaDatabase()
                    + "` CHARACTER SET utf8mb4");
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membuat database: " + e.getMessage(), e);
        }
    }

    private static void buatTabel(Connection c) throws DatabaseException {
        try (Statement st = c.createStatement()) {
            for (String sql : DDL) st.execute(sql);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membuat tabel: " + e.getMessage(), e);
        }
    }

    // Akun dan kategori awal, hanya jika tabelnya masih kosong.
    private static void isiDataAwal(Connection c) throws DatabaseException {
        PenggunaDao pengguna = new PenggunaDao(c);
        if (pengguna.jumlah() == 0) {
            pengguna.simpan(new Admin("Admin", "admin@usu.ac.id", "admin123", "0800000001", "ADM001"));
            pengguna.simpan(new Petugas("Petugas", "petugas@usu.ac.id", "petugas123", "0800000002", "PTG001"));
            pengguna.simpan(new Pelapor("Pelapor", "pelapor@usu.ac.id", "pelapor123", "0800000003", "251402000"));
        }
        KategoriDao kategori = new KategoriDao(c);
        if (kategori.jumlah() == 0) {
            String[] nama = {"Dompet", "Telepon genggam", "Kunci", "Kartu identitas", "Peralatan kuliah",
                    "Tas", "Elektronik", "Pakaian", "Lainnya"};
            for (String n : nama) kategori.simpan(new Kategori(n));
        }
    }
}
