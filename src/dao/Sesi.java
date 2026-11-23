package dao;

import exception.DatabaseException;

import java.sql.Connection;
import java.sql.SQLException;

// Satu sesi kerja dengan database. Dipakai dengan try-with-resources:
//
//   try (Sesi sesi = Sesi.transaksi()) {      // atau Sesi.baca() untuk SELECT saja
//       ... pakai sesi.koneksi() ...
//       sesi.commit();
//   }                                          // ditutup otomatis; jika belum commit, di-rollback
//
// Transaksi memastikan beberapa perintah SQL berhasil semuanya atau dibatalkan semuanya.
public final class Sesi implements AutoCloseable {

    private final Connection koneksi;
    private final boolean transaksi;
    private boolean selesai = false;

    private Sesi(Connection koneksi, boolean transaksi) {
        this.koneksi = koneksi;
        this.transaksi = transaksi;
    }

    public static Sesi baca() throws DatabaseException {
        return new Sesi(KoneksiDatabase.buka(), false);
    }

    public static Sesi transaksi() throws DatabaseException {
        Connection k = KoneksiDatabase.buka();
        try {
            k.setAutoCommit(false);
        } catch (SQLException e) {
            tutupDiam(k);
            throw new DatabaseException("Gagal memulai transaksi: " + e.getMessage(), e);
        }
        return new Sesi(k, true);
    }

    public Connection koneksi() { return koneksi; }

    public void commit() throws DatabaseException {
        if (!transaksi) return;
        try {
            koneksi.commit();
            selesai = true;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public void close() {
        if (transaksi && !selesai) {
            try {
                koneksi.rollback();
            } catch (SQLException ignored) {
                // koneksi akan ditutup
            }
        }
        tutupDiam(koneksi);
    }

    private static void tutupDiam(Connection k) {
        try {
            k.close();
        } catch (SQLException ignored) {
            // sudah tertutup
        }
    }
}
