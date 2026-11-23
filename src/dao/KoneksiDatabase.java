package dao;

import exception.DatabaseException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Membuka koneksi JDBC ke MySQL/MariaDB.
// Pengaturan dibaca dari: (1) opsi JVM -Ddb.xxx, (2) file config/database.properties, (3) nilai bawaan.
public final class KoneksiDatabase {

    private static final Properties PENGATURAN = muat();

    private KoneksiDatabase() { }

    private static Properties muat() {
        Properties p = new Properties();
        p.setProperty("db.scheme", "mariadb");   // mariadb atau mysql (sesuai driver di folder lib)
        p.setProperty("db.host", "localhost");
        p.setProperty("db.port", "3306");
        p.setProperty("db.name", "sistem_barang_hilang");
        p.setProperty("db.user", "root");
        p.setProperty("db.password", "");
        p.setProperty("db.params", "");
        String lokasi = System.getProperty("db.config", "config/database.properties");
        try (InputStream in = new FileInputStream(lokasi)) {
            p.load(in);
        } catch (IOException e) {
            // file tidak ada: pakai nilai bawaan
        }
        for (String kunci : p.stringPropertyNames()) {
            String dariJvm = System.getProperty(kunci);
            if (dariJvm != null) p.setProperty(kunci, dariJvm);
        }
        return p;
    }

    public static String namaDatabase() {
        return PENGATURAN.getProperty("db.name");
    }

    private static String urlServer() {
        return "jdbc:" + PENGATURAN.getProperty("db.scheme") + "://" + PENGATURAN.getProperty("db.host")
                + ":" + PENGATURAN.getProperty("db.port") + "/";
    }

    private static String urlDatabase() {
        String params = PENGATURAN.getProperty("db.params").trim();
        return urlServer() + namaDatabase() + (params.isEmpty() ? "" : "?" + params);
    }

    // Koneksi ke server tanpa memilih database (dipakai untuk CREATE DATABASE).
    static Connection bukaServer() throws DatabaseException {
        return sambung(urlServer());
    }

    // Koneksi ke database aplikasi.
    public static Connection buka() throws DatabaseException {
        return sambung(urlDatabase());
    }

    private static Connection sambung(String url) throws DatabaseException {
        try {
            return DriverManager.getConnection(url, PENGATURAN.getProperty("db.user"),
                    PENGATURAN.getProperty("db.password"));
        } catch (SQLException e) {
            throw new DatabaseException("Tidak dapat terhubung ke database (" + url + "): " + e.getMessage()
                    + ". Pastikan MySQL/MariaDB menyala dan pengaturan di config/database.properties benar.", e);
        }
    }
}
