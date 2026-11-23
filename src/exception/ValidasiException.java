package exception;

// Isian pengguna tidak valid (kosong, terlalu panjang, format salah, email ganda, dan sebagainya).
public class ValidasiException extends SistemException {
    public ValidasiException(String pesan) {
        super(pesan);
    }
}
