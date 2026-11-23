package exception;

// Kesalahan saat berhubungan dengan database (koneksi gagal, perintah SQL gagal).
// Membungkus SQLException supaya lapisan atas tidak perlu mengenal JDBC.
public class DatabaseException extends SistemException {
    public DatabaseException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
