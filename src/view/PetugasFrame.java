package view;

import model.Klaim;
import model.LaporanTemuan;
import model.PenyimpananBarang;
import model.Petugas;
import model.User;
import service.AuthService;
import service.KlaimService;
import service.PenyimpananService;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

// Jendela Petugas: terima barang, lihat barang tersimpan, serahkan barang kepada pemilik.
public class PetugasFrame extends BaseFrame {

    private final Petugas petugas;
    private final PenyimpananService penyimpananService = new PenyimpananService();
    private final KlaimService klaimService = new KlaimService();

    public PetugasFrame(Petugas petugas, AuthService auth) {
        super("Petugas", petugas, auth);
        this.petugas = petugas;
        tambahMenu("Terima Barang", new TerimaHalaman());
        tambahMenu("Barang Tersimpan", new SimpanHalaman());
        tambahMenu("Serah Terima", new SerahHalaman());
        mulai();
    }

    // ---------------------------------------------------------------- Terima Barang
    private class TerimaHalaman extends Halaman {
        private final JTable tabel = UiUtil.tabel("ID", "Nama Barang", "Kategori", "Penemu", "Lokasi Ditemukan", "Waktu");
        private final JTextField txtLokasi = Tema.isian(new JTextField(28));

        TerimaHalaman() {
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);
            bawah.add(Tema.label("Lokasi penyimpanan"));
            bawah.add(txtLokasi);
            bawah.add(Tema.aksen("Catat penerimaan", e -> catat()));
            add(new Kartu("Laporan temuan terverifikasi yang barangnya belum diterima")
                    .isi(UiUtil.gulung(tabel), BorderLayout.CENTER).isi(bawah, BorderLayout.SOUTH), BorderLayout.CENTER);
        }

        @Override public String judul() { return "Terima Barang"; }
        @Override public String subjudul() { return "Pilih laporan, terima barangnya di pos, lalu catat lokasi penyimpanannya."; }

        private void catat() {
            int id = UiUtil.pilihId(this, tabel);
            if (id < 0) return;
            UiUtil.jalankan(this, () -> {
                petugas.catatPenerimaan(id, txtLokasi.getText());
                UiUtil.info(this, "Penerimaan dicatat. Status barang menjadi Tersimpan.");
                txtLokasi.setText("");
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (LaporanTemuan t : penyimpananService.getMenungguPenerimaan()) {
                    baris.add(new Object[]{t.getIdLaporan(), t.getNamaBarang(), Referensi.namaKategori(t.getIdKategori()),
                            Referensi.namaUser(t.getIdUser()), t.getLokasi(), t.getWaktuKejadian().format(UiUtil.FORMAT_WAKTU)});
                }
                UiUtil.isi(tabel, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Barang Tersimpan
    private class SimpanHalaman extends Halaman {
        private final JTable tabel = UiUtil.tabel("ID Laporan", "Nama Barang", "Disimpan di", "Tanggal Terima", "Status Barang");

        SimpanHalaman() {
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);
            bawah.add(Tema.utama("Lihat riwayat", e -> {
                int id = UiUtil.pilihId(this, tabel);
                if (id > 0) UiUtil.tampilRiwayat(this, id);
            }));
            bawah.add(Tema.sekunder("Segarkan", e -> refresh()));
            add(new Kartu("Daftar barang temuan yang diterima").isi(UiUtil.gulung(tabel), BorderLayout.CENTER)
                    .isi(bawah, BorderLayout.SOUTH), BorderLayout.CENTER);
        }

        @Override public String judul() { return "Barang Tersimpan"; }
        @Override public String subjudul() { return "Seluruh barang yang pernah diterima beserta statusnya."; }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (PenyimpananBarang p : petugas.lihatBarangSimpanan()) {
                    baris.add(new Object[]{p.getIdLaporan(), Referensi.laporan(p.getIdLaporan()).getNamaBarang(),
                            p.getLokasiPenyimpanan(), p.getTanggalTerima(), p.getStatusBarang()});
                }
                UiUtil.isi(tabel, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Serah Terima
    private class SerahHalaman extends Halaman {
        private final JTable tSiap = UiUtil.tabel("ID Klaim", "Barang", "Disimpan di", "Pemilik (akun)", "No. Identitas Akun", "Telepon");
        private final JTable tTinjau = UiUtil.tabel("ID Klaim", "Barang", "Pemilik (akun)");

        SerahHalaman() {
            JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 12));
            tengah.setOpaque(false);
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            aksi.setOpaque(false);
            aksi.add(Tema.utama("Identitas sesuai: serahkan", e -> serahkan(true)));
            aksi.add(Tema.bahaya("Identitas tidak sesuai", e -> serahkan(false)));
            tengah.add(new Kartu("Klaim disetujui, siap diserahkan (cocokkan dokumen identitas dengan data akun)").isi(UiUtil.gulung(tSiap), BorderLayout.CENTER).isi(aksi, BorderLayout.SOUTH));
            tengah.add(new Kartu("Penyerahan dibatalkan, menunggu peninjauan ulang Admin").isi(UiUtil.gulung(tTinjau), BorderLayout.CENTER));
            add(tengah, BorderLayout.CENTER);
        }

        @Override public String judul() { return "Serah Terima"; }
        @Override public String subjudul() { return "Periksa identitas pemilik sebelum barang diserahkan."; }

        private void serahkan(boolean sesuai) {
            int id = UiUtil.pilihId(this, tSiap);
            if (id < 0) return;
            String pesan = sesuai ? "Serahkan barang kepada pemilik?"
                    : "Batalkan penyerahan dan laporkan identitas tidak sesuai kepada Admin?";
            if (!UiUtil.konfirmasi(this, pesan)) return;
            UiUtil.jalankan(this, () -> {
                boolean diserahkan = petugas.catatPenyerahan(id, sesuai);
                UiUtil.info(this, diserahkan ? "Penyerahan dicatat. Status barang menjadi Dikembalikan."
                        : "Penyerahan dibatalkan dan dilaporkan kepada Admin.");
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (Klaim k : klaimService.getKlaimSiapSerah()) {
                    User pemilik = Referensi.user(k.getIdPelapor());
                    baris.add(new Object[]{k.getIdKlaim(), Referensi.ringkas(k.getIdLaporanTemuan()),
                            Referensi.lokasiSimpan(k.getIdLaporanTemuan()), pemilik.getNama(),
                            pemilik.getNoIdentitas(), pemilik.getNoTelepon()});
                }
                UiUtil.isi(tSiap, baris);
                baris = new ArrayList<>();
                for (Klaim k : klaimService.getKlaimPerluTinjau()) {
                    baris.add(new Object[]{k.getIdKlaim(), Referensi.ringkas(k.getIdLaporanTemuan()),
                            Referensi.namaUser(k.getIdPelapor())});
                }
                UiUtil.isi(tTinjau, baris);
            });
        }
    }
}
