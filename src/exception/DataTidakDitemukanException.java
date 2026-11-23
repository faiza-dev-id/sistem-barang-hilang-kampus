package exception;

// Data yang dicari tidak ada di database.
public class DataTidakDitemukanException extends SistemException {
    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
