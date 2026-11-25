package view;

import exception.ValidasiException;
import model.JenisLaporan;
import model.Kategori;
import model.Klaim;
import model.LaporanBarang;
import model.LaporanTemuan;
import model.Pelapor;
import model.Pencocokan;
import model.StatusKlaim;
import service.AuthService;
import service.KategoriService;
import service.KlaimService;
import service.PencocokanService;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Jendela Pelapor: buat laporan, cari barang dan klaim, pantau status, kelola profil.
public class PelaporFrame extends BaseFrame {

    private final Pelapor pelapor;

    public PelaporFrame(Pelapor pelapor, AuthService auth) {
        super("Pelapor", pelapor, auth);
        this.pelapor = pelapor;
        tambahMenu("Buat Laporan", new BuatLaporanHalaman());
        tambahMenu("Cari Barang", new CariHalaman());
        tambahMenu("Status Saya", new StatusHalaman());
        tambahMenu("Profil", new ProfilHalaman());
        mulai();
    }


    // ---------------------------------------------------------------- Buat Laporan
    private class BuatLaporanHalaman extends Halaman {
        private final JRadioButton rbHilang = new JRadioButton("Barang hilang", true);
        private final JRadioButton rbTemuan = new JRadioButton("Barang temuan");
        private final JComboBox<Kategori> cbKategori = new JComboBox<>();
        private final JTextField txtNama = Tema.isian(new JTextField(30));
        private final JTextArea txtDeskripsi = Tema.isian(new JTextArea(4, 30));
        private final JTextField txtLokasi = Tema.isian(new JTextField(30));
        private final PemilihWaktu pemilihWaktu = new PemilihWaktu();
        private final JTextField txtFoto = Tema.isian(new JTextField(24));

        BuatLaporanHalaman() {
            rbHilang.setOpaque(false);
            rbTemuan.setOpaque(false);
            ButtonGroup grup = new ButtonGroup();
            grup.add(rbHilang);
            grup.add(rbTemuan);
            JPanel jenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            jenis.setOpaque(false);
            jenis.add(rbHilang);
            jenis.add(rbTemuan);

            txtDeskripsi.setLineWrap(true);
            txtDeskripsi.setWrapStyleWord(true);
            txtFoto.setEditable(false);
            JPanel foto = new JPanel(new BorderLayout(8, 0));
            foto.setOpaque(false);
            foto.add(txtFoto, BorderLayout.CENTER);
            foto.add(Tema.sekunder("Pilih foto...", e -> pilihFoto()), BorderLayout.EAST);

            UiUtil.FormPanel form = new UiUtil.FormPanel();
            form.tambah("Jenis laporan", jenis);
            form.tambah("Kategori", cbKategori);
            form.tambah("Nama barang", txtNama);
            form.tambah("Deskripsi", new JScrollPane(txtDeskripsi));
            form.tambah("Lokasi", txtLokasi);
            form.tambah("Waktu kejadian", pemilihWaktu);
            form.tambah("Foto (jika ada)", foto);
            form.tambahBaris(Tema.aksen("Kirim laporan", e -> kirim()));
            form.isiSisa();
            add(new Kartu("Formulir laporan").isi(form, BorderLayout.CENTER), BorderLayout.CENTER);
        }

        @Override public String judul() { return "Buat Laporan"; }
        @Override public String subjudul() { return "Laporkan barang yang hilang atau yang Anda temukan."; }

        private void pilihFoto() {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                txtFoto.setText(fc.getSelectedFile().getAbsolutePath());
            }
        }

        private void kirim() {
            UiUtil.jalankan(this, () -> {
                Kategori k = (Kategori) cbKategori.getSelectedItem();
                if (k == null) throw new ValidasiException("Belum ada kategori. Hubungi Admin.");
                LocalDateTime waktu = pemilihWaktu.getWaktu().withSecond(0).withNano(0);
                JenisLaporan jenis = rbHilang.isSelected() ? JenisLaporan.HILANG : JenisLaporan.TEMUAN;
                String foto = txtFoto.getText().trim().isEmpty() ? null : txtFoto.getText().trim();
                LaporanBarang l = pelapor.buatLaporan(jenis, k.getIdKategori(), txtNama.getText(),
                        txtDeskripsi.getText(), txtLokasi.getText(), waktu, foto);
                String tambahan = jenis == JenisLaporan.TEMUAN
                        ? "\nSetelah laporan terverifikasi, bawa barang ke pos penerimaan." : "";
                UiUtil.info(this, "Laporan #" + l.getIdLaporan() + " terkirim dengan status "
                        + l.getStatusLaporan() + "." + tambahan);
                txtNama.setText("");
                txtDeskripsi.setText("");
                txtLokasi.setText("");
                txtFoto.setText("");
                pemilihWaktu.setSekarang();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                Object terpilih = cbKategori.getSelectedItem();
                List<Kategori> daftarKategori = new ArrayList<>(new KategoriService().getSemua());

                Kategori lainnya = null;
                for (Kategori k : daftarKategori) {
                    if ("lainnya".equalsIgnoreCase(k.toString().trim())) {
                        lainnya = k;
                        break;
                    }
                }
                if (lainnya != null) {
                    daftarKategori.remove(lainnya);
                    daftarKategori.add(lainnya);
                }

                cbKategori.removeAllItems();
                for (Kategori k : daftarKategori) cbKategori.addItem(k);
                if (terpilih != null) cbKategori.setSelectedItem(terpilih);
            });
            pemilihWaktu.setSekarang();
        }
    }

    // ---------------------------------------------------------------- Cari Barang
    private class CariHalaman extends Halaman {
        private final JTextField txtKunci = Tema.isian(new JTextField(20));
        private final JComboBox<Object> cbKategori = new JComboBox<>();
        private final JTable tabel = UiUtil.tabel("ID", "Nama Barang", "Kategori", "Lokasi Ditemukan", "Waktu", "Disimpan di");
        private final JTextArea detail = Tema.isian(new JTextArea(4, 40));
        private List<LaporanTemuan> hasil = new ArrayList<>();

        CariHalaman() {
            JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            atas.setOpaque(false);
            atas.add(Tema.label("Kata kunci"));
            atas.add(txtKunci);
            atas.add(Tema.label("Kategori"));
            atas.add(cbKategori);
            atas.add(Tema.utama("Cari", e -> cari()));

            detail.setEditable(false);
            detail.setLineWrap(true);
            detail.setWrapStyleWord(true);
            JPanel bawah = new JPanel(new BorderLayout(10, 0));
            bawah.setOpaque(false);
            bawah.add(new JScrollPane(detail), BorderLayout.CENTER);
            JPanel tombol = new JPanel(new java.awt.GridLayout(2, 1, 0, 8));
            tombol.setOpaque(false);
            tombol.add(Tema.sekunder("Lihat foto", e -> {
                LaporanTemuan t = terpilih();
                if (t == null) UiUtil.info(this, "Pilih barang terlebih dahulu.");
                else UiUtil.lihatFoto(this, t.getFoto());
            }));
            tombol.add(Tema.aksen("Ajukan klaim", e -> klaim()));
            bawah.add(UiUtil.rataAtas(tombol), BorderLayout.EAST);

            Kartu kartu = new Kartu("Barang temuan yang tersimpan dan dapat diklaim");
            kartu.isi(atas, BorderLayout.NORTH).isi(UiUtil.gulung(tabel), BorderLayout.CENTER).isi(bawah, BorderLayout.SOUTH);
            add(kartu, BorderLayout.CENTER);
            tabel.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) tampilDetail();
            });
        }

        @Override public String judul() { return "Cari Barang"; }
        @Override public String subjudul() { return "Hanya barang temuan yang sudah diterima Petugas yang tampil di sini."; }

        private void cari() {
            UiUtil.jalankan(this, () -> {
                Object pilihan = cbKategori.getSelectedItem();
                Integer idKategori = (pilihan instanceof Kategori) ? ((Kategori) pilihan).getIdKategori() : null;
                hasil = pelapor.cariBarang(txtKunci.getText(), idKategori);
                ArrayList<Object[]> baris = new ArrayList<>();
                for (LaporanTemuan t : hasil) {
                    baris.add(new Object[]{t.getIdLaporan(), t.getNamaBarang(), Referensi.namaKategori(t.getIdKategori()),
                            t.getLokasi(), t.getWaktuKejadian().format(UiUtil.FORMAT_WAKTU),
                            Referensi.lokasiSimpan(t.getIdLaporan())});
                }
                UiUtil.isi(tabel, baris);
                detail.setText("");
            });
        }

        private LaporanTemuan terpilih() {
            int r = tabel.getSelectedRow();
            if (r < 0) return null;
            int id = Integer.parseInt(tabel.getValueAt(r, 0).toString());
            for (LaporanTemuan t : hasil) if (t.getIdLaporan() == id) return t;
            return null;
        }

        private void tampilDetail() {
            LaporanTemuan t = terpilih();
            if (t == null) { detail.setText(""); return; }
            detail.setText(t.ringkasan() + "\n" + (t.getDeskripsi() == null ? "" : t.getDeskripsi())
                    + "\nFoto: " + (t.getFoto() == null ? "-" : t.getFoto()));
        }

        private void klaim() {
            LaporanTemuan t = terpilih();
            if (t == null) { UiUtil.info(this, "Pilih barang yang ingin diklaim."); return; }
            JTextArea bukti = Tema.isian(new JTextArea(5, 36));
            bukti.setLineWrap(true);
            bukti.setWrapStyleWord(true);
            JButton lampir = Tema.sekunder("Lampirkan berkas...", e -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    bukti.append("\n[lampiran: " + fc.getSelectedFile().getAbsolutePath() + "]");
                }
            });
            JPanel panel = new JPanel(new BorderLayout(6, 6));
            panel.setBackground(java.awt.Color.WHITE);
            panel.add(new JLabel("<html>Jelaskan ciri khusus atau isi barang yang hanya diketahui pemilik.<br>"
                    + "Barang: " + t.getNamaBarang() + "</html>"), BorderLayout.NORTH);
            panel.add(new JScrollPane(bukti), BorderLayout.CENTER);
            panel.add(lampir, BorderLayout.SOUTH);
            if (JOptionPane.showConfirmDialog(this, panel, "Bukti kepemilikan",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            UiUtil.jalankan(this, () -> {
                Klaim k = pelapor.ajukanKlaim(t.getIdLaporan(), bukti.getText());
                UiUtil.info(this, "Klaim #" + k.getIdKlaim() + " diajukan. Pantau statusnya di menu Status Saya.");
                cari();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                Object terpilihKategori = cbKategori.getSelectedItem();
                cbKategori.removeAllItems();
                cbKategori.addItem("Semua kategori");
                for (Kategori k : new KategoriService().getSemua()) cbKategori.addItem(k);
                if (terpilihKategori != null) cbKategori.setSelectedItem(terpilihKategori);
            });
            cari();
        }
    }

    // ---------------------------------------------------------------- Status Saya
    private class StatusHalaman extends Halaman {
        private final JTable tLaporan = UiUtil.tabel("ID", "Jenis", "Nama Barang", "Status Laporan", "Keterangan");
        private final JTable tCocok = UiUtil.tabel("Laporan Hilang Saya", "ID Temuan", "Barang Temuan", "Disimpan di");
        private final JTable tKlaim = UiUtil.tabel("ID Klaim", "Barang", "Tanggal", "Status Klaim", "Keterangan");

        StatusHalaman() {
            JPanel tengah = new JPanel(new GridLayout(3, 1, 0, 12));
            tengah.setOpaque(false);
            tengah.add(new Kartu("Laporan saya").isi(UiUtil.gulung(tLaporan), BorderLayout.CENTER));
            tengah.add(new Kartu("Barang temuan yang cocok dengan laporan hilang saya").isi(UiUtil.gulung(tCocok), BorderLayout.CENTER));
            tengah.add(new Kartu("Klaim saya").isi(UiUtil.gulung(tKlaim), BorderLayout.CENTER));
            add(tengah, BorderLayout.CENTER);

            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);
            bawah.add(Tema.utama("Lihat riwayat laporan terpilih", e -> {
                int id = UiUtil.pilihId(this, tLaporan);
                if (id > 0) UiUtil.tampilRiwayat(this, id);
            }));
            bawah.add(Tema.sekunder("Segarkan", e -> refresh()));
            add(bawah, BorderLayout.SOUTH);
        }

        @Override public String judul() { return "Status Saya"; }
        @Override public String subjudul() { return "Pantau laporan, hasil pencocokan, dan klaim Anda."; }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (LaporanBarang l : pelapor.lihatStatus()) {
                    String ket = "-";
                    if (l instanceof LaporanTemuan) {
                        LaporanTemuan t = (LaporanTemuan) l;
                        ket = t.getStatusBarang() == null ? "Belum diterima di pos" : "Barang " + t.getStatusBarang();
                    } else if (l.isSelesai()) {
                        ket = "Selesai (barang dikembalikan)";
                    }
                    baris.add(new Object[]{l.getIdLaporan(), l.getJenisLaporan(), l.getNamaBarang(), l.getStatusLaporan(), ket});
                }
                UiUtil.isi(tLaporan, baris);

                baris = new ArrayList<>();
                for (Pencocokan p : new PencocokanService().getKecocokanPelapor(pelapor.getIdUser())) {
                    LaporanBarang t = Referensi.laporan(p.getIdLaporanTemuan());
                    baris.add(new Object[]{Referensi.ringkas(p.getIdLaporanHilang()), p.getIdLaporanTemuan(),
                            t == null ? "-" : t.getNamaBarang(), Referensi.lokasiSimpan(p.getIdLaporanTemuan())});
                }
                UiUtil.isi(tCocok, baris);

                baris = new ArrayList<>();
                for (Klaim k : new KlaimService().getKlaimPelapor(pelapor.getIdUser())) {
                    String ket = "";
                    if (k.getStatusKlaim() == StatusKlaim.DISETUJUI) {
                        ket = k.isPerluTinjauUlang() ? "Menunggu peninjauan ulang Admin" : "Datang ke pos dengan membawa identitas";
                    } else if (k.getStatusKlaim() == StatusKlaim.DIBATALKAN) {
                        ket = "Dibatalkan Admin setelah peninjauan ulang";
                    }
                    baris.add(new Object[]{k.getIdKlaim(), Referensi.ringkas(k.getIdLaporanTemuan()),
                            k.getTanggalKlaim(), k.getStatusKlaim(), ket});
                }
                UiUtil.isi(tKlaim, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Profil
    private class ProfilHalaman extends Halaman {
        private final JTextField txtNama = Tema.isian(new JTextField(24));
        private final JTextField txtEmail = Tema.isian(new JTextField(24));
        private final JTextField txtIdentitas = Tema.isian(new JTextField(24));
        private final JTextField txtTelepon = Tema.isian(new JTextField(24));
        private final JPasswordField txtPassword = Tema.isian(new JPasswordField(24));

        ProfilHalaman() {
            txtEmail.setEditable(false);
            txtIdentitas.setEditable(false);
            UiUtil.FormPanel form = new UiUtil.FormPanel();
            form.tambah("Nama", txtNama);
            form.tambah("Email", txtEmail);
            form.tambah("No. identitas", txtIdentitas);
            form.tambah("No. telepon", txtTelepon);
            form.tambah("Password baru", txtPassword);
            form.tambahBaris(Tema.aksen("Simpan profil", e -> simpan()));
            form.isiSisa();
            add(new Kartu("Data diri (kosongkan password jika tidak diganti)").isi(form, BorderLayout.CENTER), BorderLayout.CENTER);
        }

        @Override public String judul() { return "Profil"; }
        @Override public String subjudul() { return "Perbarui nama, nomor telepon, atau password Anda."; }

        private void simpan() {
            UiUtil.jalankan(this, () -> {
                pelapor.kelolaProfil(txtNama.getText(), txtTelepon.getText(), new String(txtPassword.getPassword()));
                txtPassword.setText("");
                UiUtil.info(this, "Profil berhasil disimpan.");
            });
        }

        @Override
        public void refresh() {
            txtNama.setText(pelapor.getNama());
            txtEmail.setText(pelapor.getEmail());
            txtIdentitas.setText(pelapor.getNoIdentitas());
            txtTelepon.setText(pelapor.getNoTelepon());
        }
    }
}
