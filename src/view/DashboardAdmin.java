package view;

import service.AuthService;

public class DashboardAdmin extends DashboardBase {

    public DashboardAdmin(AuthService authService) {
        super(authService, "Dashboard Admin");

        tambahMenu("Verifikasi Laporan Masuk", () -> tampilkanBelumTersedia("Verifikasi Laporan Masuk"));
        tambahMenu("Cocokkan Barang (Matching)", () -> tampilkanBelumTersedia("Cocokkan Barang"));
        tambahMenu("Verifikasi Klaim", () -> tampilkanBelumTersedia("Verifikasi Klaim"));
        tambahMenu("Perbarui Status Penanganan Barang", () -> tampilkanBelumTersedia("Perbarui Status Penanganan Barang"));
        tambahMenu("Kelola Data Pengguna dan Kategori", () -> tampilkanBelumTersedia("Kelola Data Pengguna dan Kategori"));
        tambahMenu("Lihat Rekapitulasi Laporan", () -> tampilkanBelumTersedia("Lihat Rekapitulasi Laporan"));
    }
}