package dao;

import exception.DatabaseException;

import java.sql.Connection;

public class KonfirmasiPenyerahanDao extends DaoDasar {

    public KonfirmasiPenyerahanDao(Connection koneksi) {
        super(koneksi);
    }

    public void buat(int idKlaim, int idPetugas) throws DatabaseException {
        sisip(
                "INSERT INTO konfirmasi_penyerahan " +
                        "(id_klaim, id_petugas, status) VALUES (?, ?, ?)",
                idKlaim, idPetugas, "MENUNGGU"
        );
    }

    public String cariStatus(int idKlaim) throws DatabaseException {
        return satu(
                rs -> rs.getString("status"),
                "SELECT status FROM konfirmasi_penyerahan WHERE id_klaim = ?",
                idKlaim
        );
    }

    public void ubahStatus(int idKlaim, String status, String catatan)
            throws DatabaseException {
        ubah(
                "UPDATE konfirmasi_penyerahan " +
                        "SET status = ?, catatan = ?, waktu_respon = CURRENT_TIMESTAMP " +
                        "WHERE id_klaim = ?",
                status, catatan, idKlaim
        );
    }
}
