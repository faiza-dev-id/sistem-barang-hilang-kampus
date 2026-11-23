package exception;

// Induk semua kesalahan yang dapat diperkirakan oleh sistem (checked exception).
// Tampilan cukup menangkap SistemException lalu menampilkan getMessage() kepada pengguna.
public class SistemException extends Exception {

    public SistemException(String pesan) {
        super(pesan);
    }

    public SistemException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
