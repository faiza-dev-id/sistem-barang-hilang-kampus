package exception;

// Tindakan melanggar aturan sistem, misalnya mengklaim barang yang belum tersimpan.
public class AturanBisnisException extends SistemException {
    public AturanBisnisException(String pesan) {
        super(pesan);
    }
}
