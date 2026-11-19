package view;

import service.AuthService;

public class DashboardPelapor extends DashboardBase {

    public DashboardPelapor(AuthService authService) {
        super(authService, "Dashboard Pelapor");

        tambahMenu("Lapor Barang Hilang", () -> tampilkanBelumTersedia("Lapor Barang Hilang"));
        tambahMenu("Lapor Barang Temuan", () -> tampilkanBelumTersedia("Lapor Barang Temuan"));
        tambahMenu("Cari Daftar Barang", () -> tampilkanBelumTersedia("Cari Daftar Barang"));
        tambahMenu("Ajukan Klaim Kepemilikan", () -> tampilkanBelumTersedia("Ajukan Klaim Kepemilikan"));
        tambahMenu("Pantau Status Laporan dan Klaim", () -> tampilkanBelumTersedia("Pantau Status Laporan dan Klaim"));
        tambahMenu("Kelola Profil", () -> tampilkanBelumTersedia("Kelola Profil"));
    }
}