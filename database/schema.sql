
-- Skema database LostNFound - Sistem Informasi Barang Hilang dan Temuan Kampus
-- MySQL / MariaDB
-- Program juga menyiapkan tabel otomatis saat pertama dijalankan.
-- File ini digunakan untuk impor manual melalui phpMyAdmin atau MySQL Workbench.

CREATE DATABASE IF NOT EXISTS sistem_barang_hilang
CHARACTER SET utf8mb4;

USE sistem_barang_hilang;

-- =====================================================
-- TABEL KATEGORI
-- =====================================================

CREATE TABLE IF NOT EXISTS kategori (
                                        id_kategori INT AUTO_INCREMENT PRIMARY KEY,
                                        nama_kategori VARCHAR(100) NOT NULL UNIQUE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =====================================================
-- TABEL PENGGUNA
-- =====================================================

CREATE TABLE IF NOT EXISTS pengguna (
                                        id_user INT AUTO_INCREMENT PRIMARY KEY,
                                        nama VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    peran VARCHAR(20) NOT NULL,
    no_telepon VARCHAR(30),
    no_identitas VARCHAR(50) NULL UNIQUE,

    -- no_identitas dipakai untuk verifikasi pada fitur lupa password

    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =====================================================
-- TABEL LAPORAN
-- =====================================================

CREATE TABLE IF NOT EXISTS laporan (
                                       id_laporan INT AUTO_INCREMENT PRIMARY KEY,
                                       jenis VARCHAR(10) NOT NULL,
    id_user INT NOT NULL,
    id_kategori INT NOT NULL,
    nama_barang VARCHAR(255) NOT NULL,
    deskripsi VARCHAR(4000),
    lokasi VARCHAR(255) NOT NULL,
    waktu_kejadian DATETIME NOT NULL,
    foto VARCHAR(500),
    status_laporan VARCHAR(30) NOT NULL,
    selesai BOOLEAN NOT NULL DEFAULT FALSE,
    status_barang VARCHAR(20),

    FOREIGN KEY (id_user)
    REFERENCES pengguna (id_user),

    FOREIGN KEY (id_kategori)
    REFERENCES kategori (id_kategori)

    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =====================================================
-- TABEL PENYIMPANAN
-- =====================================================

CREATE TABLE IF NOT EXISTS penyimpanan (
                                           id_penyimpanan INT AUTO_INCREMENT PRIMARY KEY,
                                           id_laporan INT NOT NULL UNIQUE,
                                           id_petugas INT NOT NULL,
                                           lokasi_penyimpanan VARCHAR(255) NOT NULL,
    tanggal_terima DATE NOT NULL,
    status_barang VARCHAR(20) NOT NULL,

    FOREIGN KEY (id_laporan)
    REFERENCES laporan (id_laporan),

    FOREIGN KEY (id_petugas)
    REFERENCES pengguna (id_user)

    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =====================================================
-- TABEL KLAIM
-- =====================================================

CREATE TABLE IF NOT EXISTS klaim (
                                     id_klaim INT AUTO_INCREMENT PRIMARY KEY,
                                     id_laporan_temuan INT NOT NULL,
                                     id_pelapor INT NOT NULL,
                                     bukti_kepemilikan VARCHAR(4000) NOT NULL,
    status_klaim VARCHAR(20) NOT NULL,
    tanggal_klaim DATE NOT NULL,
    perlu_tinjau_ulang BOOLEAN NOT NULL DEFAULT FALSE,

    FOREIGN KEY (id_laporan_temuan)
    REFERENCES laporan (id_laporan),

    FOREIGN KEY (id_pelapor)
    REFERENCES pengguna (id_user)

    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =====================================================
-- TABEL PENCOCOKAN
-- =====================================================

CREATE TABLE IF NOT EXISTS konfirmasi_penyerahan (
    id_konfirmasi INT AUTO_INCREMENT PRIMARY KEY,
    id_klaim      INT NOT NULL UNIQUE,
    id_petugas    INT NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'MENUNGGU',
    catatan       VARCHAR(500) NULL,
    waktu_ajuan   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    waktu_respon  DATETIME NULL,
    FOREIGN KEY (id_klaim) REFERENCES klaim (id_klaim),
    FOREIGN KEY (id_petugas) REFERENCES pengguna (id_user)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pencocokan (
                                          id_pencocokan INT AUTO_INCREMENT PRIMARY KEY,
                                          id_laporan_hilang INT NOT NULL,
                                          id_laporan_temuan INT NOT NULL,
                                          id_admin INT NOT NULL,
                                          waktu DATETIME NOT NULL,

                                          UNIQUE (id_laporan_hilang, id_laporan_temuan),

    FOREIGN KEY (id_laporan_hilang)
    REFERENCES laporan (id_laporan),

    FOREIGN KEY (id_laporan_temuan)
    REFERENCES laporan (id_laporan),

    FOREIGN KEY (id_admin)
    REFERENCES pengguna (id_user)

    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =====================================================
-- TABEL RIWAYAT
-- =====================================================

CREATE TABLE IF NOT EXISTS riwayat (
                                       id_riwayat INT AUTO_INCREMENT PRIMARY KEY,
                                       id_laporan INT NOT NULL,
                                       deskripsi_perubahan VARCHAR(1000) NOT NULL,
    waktu_ubah DATETIME NOT NULL,

    FOREIGN KEY (id_laporan)
    REFERENCES laporan (id_laporan)

    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
