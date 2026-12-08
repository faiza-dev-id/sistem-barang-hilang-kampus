package view;

import model.Klaim;
import model.LaporanTemuan;
import model.PenyimpananBarang;
import model.Petugas;
import model.User;
import service.AuthService;
import service.KlaimService;
import service.PenyimpananService;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Color;
import java.util.ArrayList;
import javax.swing.JOptionPane;

// Jendela Petugas: terima barang, lihat barang tersimpan, dan ajukan penyerahan barang.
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
        tambahMenu("Profil", new ProfilHalaman());

        mulai();
    }

    // ---------------------------------------------------------------- Profil
    private class ProfilHalaman extends Halaman {

        private final JLabel lblRingkasan = new JLabel();
        private final JTextField txtNama = Tema.isian(new JTextField(26));
        private final JTextField txtEmail = Tema.isian(new JTextField(26));
        private final JTextField txtIdentitas = Tema.isian(new JTextField(26));
        private final JTextField txtTelepon = Tema.isian(new JTextField(26));
        private final JPasswordField txtPassword = Tema.isian(new JPasswordField(26));

        ProfilHalaman() {
            Color bgTerkunci = new Color(0xEDF4F3);

            txtEmail.setEditable(false);
            txtIdentitas.setEditable(false);
            txtEmail.setBackground(bgTerkunci);
            txtIdentitas.setBackground(bgTerkunci);

            JPanel kartuAtas = new JPanel(new BorderLayout(12, 0));
            kartuAtas.setBackground(new Color(0xF8FBFB));
            kartuAtas.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, Tema.TEAL),
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Tema.GARIS, 1, true),
                            BorderFactory.createEmptyBorder(12, 16, 12, 16)
                    )
            ));

            lblRingkasan.setFont(Tema.HURUF);
            lblRingkasan.setForeground(Tema.TEAL_GELAP);
            kartuAtas.add(lblRingkasan, BorderLayout.CENTER);

            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            aksi.setOpaque(false);
            aksi.add(Tema.aksen("Simpan profil", e -> simpan()));
            aksi.add(Tema.sekunder("Batalkan perubahan", e -> refresh()));

            UiUtil.FormPanel form = new UiUtil.FormPanel();
            form.tambah("Nama lengkap", txtNama);
            form.tambah("Email", txtEmail);
            form.tambah("No. identitas", txtIdentitas);
            form.tambah("No. telepon", txtTelepon);
            form.tambah("Password baru", txtPassword);
            form.tambahBaris(aksi);
            form.isiSisa();

            JPanel pembungkus = new JPanel(new BorderLayout(0, 14));
            pembungkus.setOpaque(false);
            pembungkus.add(kartuAtas, BorderLayout.NORTH);
            pembungkus.add(
                    new Kartu("Pengaturan data diri").isi(form, BorderLayout.CENTER),
                    BorderLayout.CENTER
            );

            add(pembungkus, BorderLayout.CENTER);
        }

        @Override
        public String judul() {
            return "Profil";
        }

        @Override
        public String subjudul() {
            return "Perbarui nama, nomor telepon, atau password Anda.";
        }

        private void simpan() {
            UiUtil.jalankan(this, () -> {
                petugas.kelolaProfil(
                        txtNama.getText(),
                        txtTelepon.getText(),
                        new String(txtPassword.getPassword())
                );

                txtPassword.setText("");
                refresh();
                UiUtil.info(this, "Profil berhasil disimpan.");
            });
        }

        @Override
        public void refresh() {
            txtNama.setText(petugas.getNama());
            txtEmail.setText(petugas.getEmail());
            txtIdentitas.setText(petugas.getNoIdentitas());
            txtTelepon.setText(petugas.getNoTelepon());
            txtPassword.setText("");

            lblRingkasan.setText(
                    "<html><b>Akun Petugas</b> &middot; " + petugas.getNama()
                            + " <span style='color:#5A6B6A;'>("
                            + petugas.getEmail() + ")</span></html>"
            );
        }
    }

    // ---------------------------------------------------------------- Terima Barang
    private class TerimaHalaman extends Halaman {

        private final JTable tabel = UiUtil.tabel(
                "ID", "Nama Barang", "Kategori", "Penemu",
                "Lokasi Ditemukan", "Waktu"
        );

        private final JTextField txtLokasi = Tema.isian(new JTextField(28));

        TerimaHalaman() {
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);

            bawah.add(Tema.label("Lokasi penyimpanan"));
            bawah.add(txtLokasi);
            bawah.add(Tema.aksen("Catat penerimaan", e -> catat()));

            add(
                    new Kartu("Laporan temuan terverifikasi yang barangnya belum diterima")
                            .isi(UiUtil.gulung(tabel), BorderLayout.CENTER)
                            .isi(bawah, BorderLayout.SOUTH),
                    BorderLayout.CENTER
            );
        }

        @Override
        public String judul() {
            return "Terima Barang";
        }

        @Override
        public String subjudul() {
            return "Pilih laporan, terima barangnya di pos, lalu catat lokasi penyimpanannya.";
        }

        private void catat() {
            int id = UiUtil.pilihId(this, tabel);
            if (id < 0) return;

            UiUtil.jalankan(this, () -> {
                petugas.catatPenerimaan(id, txtLokasi.getText());

                UiUtil.info(
                        this,
                        "Penerimaan dicatat. Status barang menjadi Tersimpan."
                );

                txtLokasi.setText("");
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();

                for (LaporanTemuan t : penyimpananService.getMenungguPenerimaan()) {
                    baris.add(new Object[]{
                            t.getIdLaporan(),
                            t.getNamaBarang(),
                            Referensi.namaKategori(t.getIdKategori()),
                            Referensi.namaUser(t.getIdUser()),
                            t.getLokasi(),
                            t.getWaktuKejadian().format(UiUtil.FORMAT_WAKTU)
                    });
                }

                UiUtil.isi(tabel, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Barang Tersimpan
    private class SimpanHalaman extends Halaman {

        private final JTable tabel = UiUtil.tabel(
                "ID Laporan", "Nama Barang", "Disimpan di",
                "Tanggal Terima", "Status Barang"
        );

        SimpanHalaman() {
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);

            bawah.add(Tema.utama("Lihat riwayat", e -> {
                int id = UiUtil.pilihId(this, tabel);
                if (id > 0) {
                    UiUtil.tampilRiwayat(this, id);
                }
            }));

            bawah.add(Tema.sekunder("Segarkan", e -> refresh()));

            add(
                    new Kartu("Daftar barang temuan yang diterima")
                            .isi(UiUtil.gulung(tabel), BorderLayout.CENTER)
                            .isi(bawah, BorderLayout.SOUTH),
                    BorderLayout.CENTER
            );
        }

        @Override
        public String judul() {
            return "Barang Tersimpan";
        }

        @Override
        public String subjudul() {
            return "Seluruh barang yang pernah diterima beserta statusnya.";
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();

                for (PenyimpananBarang p : petugas.lihatBarangSimpanan()) {
                    baris.add(new Object[]{
                            p.getIdLaporan(),
                            Referensi.laporan(p.getIdLaporan()).getNamaBarang(),
                            p.getLokasiPenyimpanan(),
                            p.getTanggalTerima(),
                            p.getStatusBarang()
                    });
                }

                UiUtil.isi(tabel, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Serah Terima
    private class SerahHalaman extends Halaman {

        private final JTable tSiap = UiUtil.tabel(
                "ID Klaim", "Barang", "Disimpan di",
                "Pemilik (akun)", "No. Identitas Akun", "Telepon"
        );

        private final JTable tTinjau = UiUtil.tabel(
                "ID Klaim", "Barang", "Pemilik (akun)"
        );

        SerahHalaman() {
            JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 12));
            tengah.setOpaque(false);

            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            aksi.setOpaque(false);

            aksi.add(Tema.utama("Ajukan penyerahan", e -> ajukan()));

            tengah.add(
                    new Kartu("Klaim disetujui, siap diajukan penyerahannya")
                            .isi(UiUtil.gulung(tSiap), BorderLayout.CENTER)
                            .isi(aksi, BorderLayout.SOUTH)
            );

            tengah.add(
                    new Kartu("Klaim yang menunggu peninjauan ulang Admin")
                            .isi(UiUtil.gulung(tTinjau), BorderLayout.CENTER)
            );

            add(tengah, BorderLayout.CENTER);
        }

        @Override
        public String judul() {
            return "Serah Terima";
        }

        @Override
        public String subjudul() {
            return "Ajukan penyerahan barang dan tunggu konfirmasi dari Pelapor.";
        }

        private void ajukan() {
            int id = UiUtil.pilihId(this, tSiap);
            if (id < 0) return;

            String noIdentitas = JOptionPane.showInputDialog(
                    this,
                    "Masukkan nomor identitas orang yang mengambil barang:"
            );

            if (noIdentitas == null) return;

            noIdentitas = noIdentitas.trim();

            if (noIdentitas.isEmpty()) {
                UiUtil.info(this, "Nomor identitas wajib diisi.");
                return;
            }

            if (!UiUtil.konfirmasi(
                    this,
                    "Periksa kembali identitas pengambil. Lanjutkan?"
            )) {
                return;
            }

            final String identitas = noIdentitas;

            UiUtil.jalankan(this, () -> {
                boolean sesuai = petugas.ajukanPenyerahan(id, identitas);

                if (sesuai) {
                    UiUtil.info(
                            this,
                            "Identitas sesuai. Pengajuan berhasil dikirim. "
                                    + "Menunggu konfirmasi Pelapor."
                    );
                } else {
                    UiUtil.info(
                            this,
                            "Identitas tidak sesuai. Penyerahan dibatalkan "
                                    + "dan kasus dikirim untuk ditinjau Admin."
                    );
                }

                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();

                for (Klaim k : klaimService.getKlaimSiapSerah()) {
                    User pemilik = Referensi.user(k.getIdPelapor());

                    baris.add(new Object[]{
                            k.getIdKlaim(),
                            Referensi.ringkas(k.getIdLaporanTemuan()),
                            Referensi.lokasiSimpan(k.getIdLaporanTemuan()),
                            pemilik.getNama(),
                            pemilik.getNoIdentitas(),
                            pemilik.getNoTelepon()
                    });
                }

                UiUtil.isi(tSiap, baris);

                baris = new ArrayList<>();

                for (Klaim k : klaimService.getKlaimPerluTinjau()) {
                    baris.add(new Object[]{
                            k.getIdKlaim(),
                            Referensi.ringkas(k.getIdLaporanTemuan()),
                            Referensi.namaUser(k.getIdPelapor())
                    });
                }

                UiUtil.isi(tTinjau, baris);
            });
        }
    }
}
