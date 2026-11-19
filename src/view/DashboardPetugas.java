package view;

import service.AuthService;

public class DashboardPetugas extends DashboardBase {

    public DashboardPetugas(AuthService authService) {
        super(authService, "Dashboard Petugas");

        tambahMenu("Lihat Daftar Barang Temuan Disimpan", () -> tampilkanBelumTersedia("Lihat Daftar Barang Temuan Disimpan"));
        tambahMenu("Catat Penerimaan Barang dan Lokasi", () -> tampilkanBelumTersedia("Catat Penerimaan Barang"));
        tambahMenu("Catat Penyerahan Barang", () -> tampilkanBelumTersedia("Catat Penyerahan Barang"));
    }
}

