import dao.KategoriDao;
import dao.Sesi;
import dao.SkemaDatabase;
import exception.*;
import model.*;
import service.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// Pengujian alur utama tanpa tampilan, langsung ke database MySQL/MariaDB.
// PERINGATAN: database yang dipakai di-reset. Jalankan dengan database khusus uji, misalnya:
//   java -Ddb.name=sistem_barang_hilang_uji -cp out:lib/mariadb-java-client-2.7.6.jar AlurSistemTest
public class AlurSistemTest {
    static int lulus = 0, gagal = 0;

    static void cek(String nama, boolean kondisi) {
        if (kondisi) { lulus++; System.out.println("  OK    " + nama); }
        else { gagal++; System.out.println("  GAGAL " + nama); }
    }

    interface Aksi { void jalankan() throws Exception; }

    // Mengecek bahwa aksi melempar jenis exception tertentu.
    static boolean melempar(Class<? extends SistemException> jenis, Aksi aksi) {
        try { aksi.jalankan(); return false; }
        catch (Exception e) { return jenis.isInstance(e); }
    }

    public static void main(String[] args) throws Exception {
        if (!KoneksiNama.aman()) {
            System.out.println("Tolak: nama database harus berakhiran _uji (pakai -Ddb.name=sistem_barang_hilang_uji)");
            System.exit(2);
        }
        SkemaDatabase.reset();

        AuthService auth = new AuthService();
        LaporanService lap = new LaporanService();
        PenyimpananService pen = new PenyimpananService();
        KlaimService klaimSvc = new KlaimService();
        PencocokanService cocok = new PencocokanService();
        PenggunaService pengguna = new PenggunaService();
        KategoriService kategori = new KategoriService();
        RekapService rekap = new RekapService();
        RiwayatService riw = new RiwayatService();

        System.out.println("Login");
        cek("login admin", auth.login("admin@usu.ac.id", "admin123") instanceof Admin);
        cek("login salah ditolak", auth.login("admin@usu.ac.id", "salah") == null);
        cek("email tidak terdaftar ditolak", auth.login("tidak@ada.id", "x") == null);
        auth.logout();
        cek("logout mengakhiri sesi", !auth.sudahLogin());

        Admin admin = (Admin) auth.login("admin@usu.ac.id", "admin123");
        Petugas petugas = (Petugas) auth.login("petugas@usu.ac.id", "petugas123");
        Pelapor pemilik = (Pelapor) auth.login("pelapor@usu.ac.id", "pelapor123");
        Pelapor penemu = (Pelapor) pengguna.tambah(admin, Peran.PELAPOR, "Penemu", "penemu@usu.ac.id", "penemu123", "08", "251402111");
        Pelapor pesaing = (Pelapor) pengguna.tambah(admin, Peran.PELAPOR, "Pesaing", "pesaing@usu.ac.id", "pesaing1", "08", "251402222");
        cek("id dibuat AUTO_INCREMENT oleh database", penemu.getIdUser() > 3 && pesaing.getIdUser() == penemu.getIdUser() + 1);

        System.out.println("Pelaporan dan verifikasi");
        LocalDateTime kini = LocalDateTime.now().withNano(0);
        LaporanHilang hilang = (LaporanHilang) pemilik.buatLaporan(JenisLaporan.HILANG, 1, "Dompet kulit hitam", "Berisi KTM", "Perpustakaan", kini, null);
        LaporanTemuan temuan = (LaporanTemuan) penemu.buatLaporan(JenisLaporan.TEMUAN, 1, "Dompet hitam", "Dompet kulit ada KTM", "Perpustakaan", kini, null);
        cek("status awal Menunggu Verifikasi", hilang.getStatusLaporan() == StatusLaporan.MENUNGGU_VERIFIKASI);
        cek("laporan tanpa nama -> ValidasiException", melempar(ValidasiException.class, () -> pemilik.buatLaporan(JenisLaporan.HILANG, 1, " ", "x", "y", kini, null)));
        cek("waktu di masa depan ditolak", melempar(ValidasiException.class, () -> pemilik.buatLaporan(JenisLaporan.HILANG, 1, "x", "x", "y", kini.plusDays(2), null)));
        cek("kategori tak dikenal ditolak", melempar(ValidasiException.class, () -> pemilik.buatLaporan(JenisLaporan.HILANG, 9999, "x", "x", "y", kini, null)));
        cek("nama terlalu panjang ditolak", melempar(ValidasiException.class, () -> pemilik.buatLaporan(JenisLaporan.HILANG, 1, "x".repeat(300), "d", "l", kini, null)));
        cek("laporan gagal tidak meninggalkan data", lap.getLaporanUser(pemilik.getIdUser()).size() == 1);
        cek("temuan belum muncul di pencarian", pemilik.cariBarang("dompet", null).isEmpty());
        admin.verifikasiLaporan(hilang.getIdLaporan(), true);
        admin.verifikasiLaporan(temuan.getIdLaporan(), true);
        LaporanBarang t0 = lap.cariById(temuan.getIdLaporan());
        cek("laporan Terverifikasi (dibaca ulang dari database)", t0.getStatusLaporan() == StatusLaporan.TERVERIFIKASI);
        cek("jenis laporan dikenali sebagai kelas yang tepat", t0 instanceof LaporanTemuan && lap.cariById(hilang.getIdLaporan()) instanceof LaporanHilang);
        cek("verifikasi dua kali -> AturanBisnisException", melempar(AturanBisnisException.class, () -> admin.verifikasiLaporan(temuan.getIdLaporan(), false)));
        cek("laporan tidak ada -> DataTidakDitemukanException", melempar(DataTidakDitemukanException.class, () -> admin.verifikasiLaporan(99999, true)));
        cek("temuan belum Tersimpan belum bisa dicari", pemilik.cariBarang("dompet", null).isEmpty());
        cek("riwayat tercatat saat verifikasi", riw.getRiwayatLaporan(temuan.getIdLaporan()).size() >= 2);

        System.out.println("Penerimaan oleh Petugas");
        cek("klaim sebelum Tersimpan ditolak", melempar(AturanBisnisException.class, () -> pemilik.ajukanKlaim(temuan.getIdLaporan(), "bukti")));
        cek("menunggu penerimaan berisi temuan", pen.getMenungguPenerimaan().size() == 1);
        petugas.catatPenerimaan(temuan.getIdLaporan(), "Lemari A rak 2");
        cek("status barang Tersimpan", ((LaporanTemuan) lap.cariById(temuan.getIdLaporan())).getStatusBarang() == StatusBarang.TERSIMPAN);
        cek("terima dua kali ditolak", melempar(AturanBisnisException.class, () -> petugas.catatPenerimaan(temuan.getIdLaporan(), "x")));
        cek("lokasi kosong ditolak", melempar(ValidasiException.class, () -> pen.catatPenerimaan(petugas.getIdUser(), temuan.getIdLaporan(), " ")));
        cek("hanya Petugas yang boleh mencatat penerimaan", melempar(AturanBisnisException.class, () -> pen.catatPenerimaan(pemilik.getIdUser(), temuan.getIdLaporan(), "x")));
        cek("barang muncul di pencarian (kata kunci)", pemilik.cariBarang("dompet", null).size() == 1);
        cek("pencarian per kategori", pemilik.cariBarang("", 1).size() == 1 && pemilik.cariBarang("", 2).isEmpty());
        cek("pencarian tidak peka huruf besar", pemilik.cariBarang("DOMPET", null).size() == 1);

        System.out.println("Pencocokan");
        cek("saran kecocokan memuat temuan", cocok.saranKecocokan(hilang.getIdLaporan()).contains(temuan));
        admin.cocokkanBarang(hilang.getIdLaporan(), temuan.getIdLaporan());
        cek("Pelapor melihat hasil kecocokan", cocok.getKecocokanPelapor(pemilik.getIdUser()).size() == 1);
        cek("pasangan sama dua kali ditolak", melempar(AturanBisnisException.class, () -> admin.cocokkanBarang(hilang.getIdLaporan(), temuan.getIdLaporan())));

        System.out.println("Klaim");
        cek("penemu tak boleh klaim miliknya", melempar(AturanBisnisException.class, () -> penemu.ajukanKlaim(temuan.getIdLaporan(), "bukti")));
        cek("bukti kosong ditolak", melempar(ValidasiException.class, () -> pemilik.ajukanKlaim(temuan.getIdLaporan(), "  ")));
        Klaim k1 = pemilik.ajukanKlaim(temuan.getIdLaporan(), "Foto KTM dan isi dompet");
        Klaim k2 = pesaing.ajukanKlaim(temuan.getIdLaporan(), "Mengaku pemilik");
        cek("status klaim Diajukan", klaimSvc.cariById(k1.getIdKlaim()).getStatusKlaim() == StatusKlaim.DIAJUKAN);
        cek("klaim ganda oleh orang yang sama ditolak", melempar(AturanBisnisException.class, () -> pemilik.ajukanKlaim(temuan.getIdLaporan(), "lagi")));
        admin.verifikasiKlaim(k1.getIdKlaim(), true);
        cek("klaim Disetujui", klaimSvc.cariById(k1.getIdKlaim()).getStatusKlaim() == StatusKlaim.DISETUJUI);
        cek("klaim lain otomatis Ditolak", klaimSvc.cariById(k2.getIdKlaim()).getStatusKlaim() == StatusKlaim.DITOLAK);
        cek("barang Diklaim", ((LaporanTemuan) lap.cariById(temuan.getIdLaporan())).getStatusBarang() == StatusBarang.DIKLAIM);
        cek("barang Diklaim hilang dari pencarian", pemilik.cariBarang("dompet", null).isEmpty());
        cek("klaim yang sudah diproses tidak bisa diproses lagi", melempar(AturanBisnisException.class, () -> admin.verifikasiKlaim(k2.getIdKlaim(), true)));

        System.out.println("Penyerahan: Pelapor belum menerima barang, klaim tetap valid");
        petugas.ajukanPenyerahan(k1.getIdKlaim());
        cek("Pelapor melihat pengajuan menunggu konfirmasi", pemilik.lihatKonfirmasiPenyerahan().size() == 1);
        cek("pengajuan ganda ditolak", melempar(AturanBisnisException.class, () -> petugas.ajukanPenyerahan(k1.getIdKlaim())));
        pemilik.laporkanBarangBelumDiterima(k1.getIdKlaim());
        cek("klaim menunggu tinjau ulang", klaimSvc.getKlaimPerluTinjau().size() == 1 && klaimSvc.getKlaimSiapSerah().isEmpty());
        cek("tidak bisa diajukan saat ditinjau", melempar(AturanBisnisException.class, () -> petugas.ajukanPenyerahan(k1.getIdKlaim())));
        admin.tinjauUlangKlaim(k1.getIdKlaim(), true);
        cek("klaim tetap Disetujui, barang tetap Diklaim", klaimSvc.cariById(k1.getIdKlaim()).getStatusKlaim() == StatusKlaim.DISETUJUI
                && ((LaporanTemuan) lap.cariById(temuan.getIdLaporan())).getStatusBarang() == StatusBarang.DIKLAIM);
        cek("tinjau ulang tanpa laporan Pelapor ditolak", melempar(AturanBisnisException.class, () -> admin.tinjauUlangKlaim(k1.getIdKlaim(), true)));

        System.out.println("Penyerahan: belum diterima, klaim dibatalkan");
        petugas.ajukanPenyerahan(k1.getIdKlaim());
        cek("pengajuan ulang setelah tinjau ulang berhasil", pemilik.lihatKonfirmasiPenyerahan().size() == 1);
        pemilik.laporkanBarangBelumDiterima(k1.getIdKlaim());
        admin.tinjauUlangKlaim(k1.getIdKlaim(), false);
        cek("klaim Dibatalkan", klaimSvc.cariById(k1.getIdKlaim()).getStatusKlaim() == StatusKlaim.DIBATALKAN);
        cek("barang kembali Tersimpan dan bisa dicari", ((LaporanTemuan) lap.cariById(temuan.getIdLaporan())).getStatusBarang() == StatusBarang.TERSIMPAN
                && pemilik.cariBarang("dompet", null).size() == 1);

        System.out.println("Penyerahan berhasil");
        Klaim k3 = pemilik.ajukanKlaim(temuan.getIdLaporan(), "Bukti baru lengkap");
        admin.verifikasiKlaim(k3.getIdKlaim(), true);
        cek("hanya Pelapor pemilik klaim yang bisa mengonfirmasi", melempar(AturanBisnisException.class, () -> pesaing.konfirmasiBarangDiterima(k3.getIdKlaim())));
        petugas.ajukanPenyerahan(k3.getIdKlaim());
        pemilik.konfirmasiBarangDiterima(k3.getIdKlaim());
        cek("barang Dikembalikan", ((LaporanTemuan) lap.cariById(temuan.getIdLaporan())).getStatusBarang() == StatusBarang.DIKEMBALIKAN);
        cek("klaim yang barangnya sudah diserahkan tidak muncul di daftar siap serah", klaimSvc.getKlaimSiapSerah().isEmpty());
        cek("laporan hilang pemilik selesai", lap.cariById(hilang.getIdLaporan()).isSelesai());
        cek("kecocokan tidak tampil lagi", cocok.getKecocokanPelapor(pemilik.getIdUser()).isEmpty());
        cek("laporan hilang selesai tidak dicocokkan lagi", cocok.getHilangUntukDicocokkan().isEmpty());

        System.out.println("Kelola data");
        cek("email ganda ditolak", melempar(ValidasiException.class, () -> pengguna.tambah(admin, Peran.PELAPOR, "X", "ADMIN@usu.ac.id", "abcdef12", "", "")));
        cek("format email salah ditolak", melempar(ValidasiException.class, () -> pengguna.tambah(admin, Peran.PELAPOR, "X", "bukan-email", "abcdef12", "", "")));
        cek("email tanpa titik pada domain ditolak, aturannya sama untuk Admin dan pendaftaran",
                melempar(ValidasiException.class, () -> pengguna.tambah(admin, Peran.PELAPOR, "X", "x@x", "abcdef12", "", ""))
                        && melempar(ValidasiException.class, () -> auth.daftarPelapor("Nama Uji", "x@x", "251402999", "", "abcdef12", "abcdef12")));
        cek("pendaftaran: nama berisi angka ditolak", melempar(ValidasiException.class, () -> auth.daftarPelapor("Nama123", "ok@usu.ac.id", "251402998", "", "abcdef12", "abcdef12")));
        cek("password pendek ditolak", melempar(ValidasiException.class, () -> pengguna.tambah(admin, Peran.PELAPOR, "X", "x@x.id", "123", "", "")));
        cek("password 7 karakter ditolak (minimal 8)", melempar(ValidasiException.class, () -> pengguna.tambah(admin, Peran.PELAPOR, "X", "x@x.id", "1234567", "", "")));
        cek("hanya Admin yang boleh menambah pengguna", melempar(ValidasiException.class, () -> pengguna.tambah(pemilik, Peran.PELAPOR, "X", "y@y.id", "abcdef12", "", "")));
        cek("NIM ganda ditolak saat Admin menambah pengguna", melempar(ValidasiException.class, () -> pengguna.tambah(admin, Peran.PELAPOR, "Kembar", "kembar@usu.ac.id", "kembar123", "08", "251402111")));
        cek("NIM ganda ditolak saat mendaftar sendiri", melempar(ValidasiException.class, () -> auth.daftarPelapor("Kembar Dua", "kembar2@usu.ac.id", "251402111", "081234567890", "kembar123", "kembar123")));
        cek("ubah ke NIM milik pengguna lain ditolak", melempar(ValidasiException.class, () -> pengguna.ubah(admin, penemu.getIdUser(), "Penemu", "penemu@usu.ac.id", "", "08", "251402222")));
        pengguna.ubah(admin, penemu.getIdUser(), "Penemu", "penemu@usu.ac.id", "", "08", "251402111");
        cek("ubah data dengan NIM sendiri tetap diizinkan", pengguna.cariById(penemu.getIdUser()).getNoIdentitas().equals("251402111"));
        // Aturan "Admin terakhir tidak dapat dihapus" tidak bisa dipicu dari sini: pelaku pasti Admin,
        // sehingga menghapus satu-satunya Admin sama dengan menghapus akun sendiri (diuji di bawah).
        cek("hapus akun sendiri ditolak", melempar(AturanBisnisException.class, () -> pengguna.hapus(admin, admin.getIdUser())));
        cek("hapus pengguna ber-laporan ditolak", melempar(AturanBisnisException.class, () -> pengguna.hapus(admin, pemilik.getIdUser())));
        cek("hapus petugas yang pernah menerima barang ditolak", melempar(AturanBisnisException.class, () -> pengguna.hapus(admin, petugas.getIdUser())));
        User sementara = pengguna.tambah(admin, Peran.PELAPOR, "Sementara", "sementara@usu.ac.id", "sementara1", "", "");
        pengguna.hapus(admin, sementara.getIdUser());
        cek("pengguna tanpa catatan dapat dihapus", pengguna.cariById(sementara.getIdUser()) == null);
        Kategori baru = kategori.tambah("Payung");
        cek("kategori ganda ditolak", melempar(ValidasiException.class, () -> kategori.tambah("payung")));
        kategori.ubah(baru.getIdKategori(), "Payung lipat");
        cek("kategori diubah", kategori.cariById(baru.getIdKategori()).getNamaKategori().equals("Payung lipat"));
        kategori.hapus(baru.getIdKategori());
        cek("kategori dihapus", kategori.cariById(baru.getIdKategori()) == null);
        cek("kategori terpakai tidak bisa dihapus", melempar(AturanBisnisException.class, () -> kategori.hapus(1)));
        pemilik.kelolaProfil("Pelapor Baru", "0811", "passbaru1");
        cek("profil dan password berubah", auth.login("pelapor@usu.ac.id", "passbaru1") != null && auth.login("pelapor@usu.ac.id", "pelapor123") == null);
        cek("password tersimpan sebagai hash", pengguna.cariById(pemilik.getIdUser()).getPasswordHash().startsWith("pbkdf2$"));

        System.out.println("Lupa password");
        auth.daftarPelapor("Lupa Satu", "lupa1@usu.ac.id", "251402333", "081234567891", "lupa12345", "lupa12345");
        auth.daftarPelapor("Lupa Dua", "lupa2@usu.ac.id", "251402444", "081234567892", "lupa12345", "lupa12345");
        auth.daftarPelapor("Lupa Tiga", "lupa3@usu.ac.id", "251402555", "081234567893", "lupa12345", "lupa12345");
        cek("identitas benar diterima (spasi diabaikan)", auth.verifikasiIdentitas("lupa1@usu.ac.id", "  251402333 "));
        cek("identitas salah ditolak", !auth.verifikasiIdentitas("lupa1@usu.ac.id", "251402999"));
        boolean empatSalahDitolak = true;
        for (int i = 0; i < 3; i++) empatSalahDitolak &= !auth.verifikasiIdentitas("lupa1@usu.ac.id", "salah");
        cek("4 verifikasi salah (1 di atas + 3 di sini) ditolak tanpa mengunci", empatSalahDitolak);
        cek("verifikasi salah ke-5 mengunci email", melempar(ValidasiException.class, () -> auth.verifikasiIdentitas("lupa1@usu.ac.id", "salah")));
        cek("identitas benar tetap ditolak selama dikunci", melempar(ValidasiException.class, () -> auth.verifikasiIdentitas("lupa1@usu.ac.id", "251402333")));
        cek("reset password ditolak selama dikunci", melempar(ValidasiException.class, () -> auth.resetPassword("lupa1@usu.ac.id", "251402333", "baru12345", "baru12345")));
        for (int i = 0; i < 12; i++) melempar(ValidasiException.class, () -> auth.resetPassword("lupa2@usu.ac.id", "salah", "baru12345", "baru12345"));
        cek("12 percobaan lewat resetPassword tidak menembus batas",
                melempar(ValidasiException.class, () -> auth.resetPassword("lupa2@usu.ac.id", "251402444", "baru12345", "baru12345"))
                        && auth.login("lupa2@usu.ac.id", "lupa12345") != null && auth.login("lupa2@usu.ac.id", "baru12345") == null);
        cek("email tak terdaftar ditolak", melempar(ValidasiException.class, () -> auth.resetPassword("tidak@ada.id", "251402333", "baru12345", "baru12345")));
        cek("password baru kurang dari 8 karakter ditolak", melempar(ValidasiException.class, () -> auth.resetPassword("lupa3@usu.ac.id", "251402555", "1234567", "1234567")));
        auth.resetPassword("lupa3@usu.ac.id", "251402555", "baru12345", "baru12345");
        cek("reset password berhasil dengan identitas benar", auth.login("lupa3@usu.ac.id", "baru12345") != null && auth.login("lupa3@usu.ac.id", "lupa12345") == null);

        System.out.println("Transaksi");
        try (Sesi s = Sesi.transaksi()) {
            new KategoriDao(s.koneksi()).simpan(new Kategori("Tidak jadi"));
            // sengaja tidak commit: harus dibatalkan otomatis saat sesi ditutup
        }
        cek("transaksi tanpa commit dibatalkan (rollback)", kategori.getSemua().stream().noneMatch(k -> k.getNamaKategori().equals("Tidak jadi")));

        System.out.println("Rekap dan riwayat");
        Map<String, Integer> r = rekap.rekap(null, null, null);
        cek("rekap total laporan = 2", r.get("Total laporan") == 2);
        cek("rekap klaim: 1 Dibatalkan, 1 Ditolak, 1 Disetujui", r.get("Klaim Dibatalkan") == 1 && r.get("Klaim Ditolak") == 1 && r.get("Klaim Disetujui") == 1);
        cek("rekap barang: 1 Dikembalikan", r.get("Barang Dikembalikan") == 1);
        cek("rekap filter jenis HILANG", rekap.rekap(JenisLaporan.HILANG, null, null).get("Total laporan") == 1);
        cek("rekap filter periode kosong", rekap.rekap(null, kini.toLocalDate().plusDays(5), null).get("Total laporan") == 0);
        List<Riwayat> rt = riw.getRiwayatLaporan(temuan.getIdLaporan());
        cek("riwayat temuan lengkap dan berurutan", rt.size() >= 10 && rt.get(0).getIdRiwayat() < rt.get(1).getIdRiwayat());
        cek("prosesLaporan polimorfik", admin.prosesLaporan().startsWith("Admin") && petugas.prosesLaporan().startsWith("Petugas") && pemilik.prosesLaporan().startsWith("Pelapor"));
        cek("ringkasan laporan polimorfik", hilang.ringkasan().startsWith("Dicari") && temuan.ringkasan().startsWith("Ditemukan"));

        System.out.println("\nHasil: " + lulus + " lulus, " + gagal + " gagal");
        System.exit(gagal == 0 ? 0 : 1);
    }

    // Pengaman agar uji tidak menghapus database asli.
    static class KoneksiNama {
        static boolean aman() { return dao.KoneksiDatabase.namaDatabase().endsWith("_uji"); }
    }
}