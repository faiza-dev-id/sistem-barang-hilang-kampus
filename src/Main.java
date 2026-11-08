import service.DataStore;

public class Main {
    public static void main(String[] args) {
        DataStore data = DataStore.getInstance();
        System.out.println("Sistem Barang Hilang dan Temuan Kampus siap dijalankan");
        System.out.println("ID laporan pertama: " + data.buatIdLaporan());
    }
}