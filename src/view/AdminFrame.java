package view;

import model.Admin;
import model.JenisLaporan;
import model.Kategori;
import model.Klaim;
import model.LaporanBarang;
import model.LaporanHilang;
import model.LaporanTemuan;
import model.Peran;
import model.Riwayat;
import model.User;
import service.AuthService;
import service.KategoriService;
import service.KlaimService;
import service.LaporanService;
import service.PencocokanService;
import service.PenggunaService;
import service.RiwayatService;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Window;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Map;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Jendela Admin: verifikasi, pencocokan, klaim, pengguna, kategori, rekap, dan riwayat.
public class AdminFrame extends BaseFrame {

    private final Admin admin;
    private final LaporanService laporanService = new LaporanService();
    private final KlaimService klaimService = new KlaimService();
    private final PencocokanService pencocokanService = new PencocokanService();
    private final PenggunaService penggunaService = new PenggunaService();
    private final KategoriService kategoriService = new KategoriService();

    public AdminFrame(Admin admin, AuthService auth) {
        super("Admin", admin, auth);
        this.admin = admin;
        tambahMenu("Verifikasi Laporan", new VerifikasiHalaman());
        tambahMenu("Pencocokan", new PencocokanHalaman());
        tambahMenu("Klaim", new KlaimHalaman());
        tambahMenu("Pengguna", new PenggunaHalaman());
        tambahMenu("Kategori", new KategoriHalaman());
        tambahMenu("Rekap", new RekapHalaman());
        tambahMenu("Riwayat", new RiwayatHalaman());
        mulai();
    }

    // ---------------------------------------------------------------- Verifikasi Laporan
    private class VerifikasiHalaman extends Halaman {
        private final JTable tabel = UiUtil.tabel("ID", "Jenis", "Nama Barang", "Kategori", "Pelapor", "Lokasi", "Waktu");
        private final JTextArea detail = Tema.isian(new JTextArea(5, 40));

        VerifikasiHalaman() {
            detail.setEditable(false);
            detail.setLineWrap(true);
            detail.setWrapStyleWord(true);
            JPanel tombol = new JPanel(new GridLayout(3, 1, 0, 8));
            tombol.setOpaque(false);
            tombol.add(Tema.sekunder("Lihat foto", e -> {
                int id = UiUtil.pilihId(this, tabel);
                if (id < 0) return;
                LaporanBarang l = Referensi.laporan(id);
                UiUtil.lihatFoto(this, l == null ? null : l.getFoto());
            }));
            tombol.add(Tema.utama("Laporan valid", e -> verifikasi(true)));
            tombol.add(Tema.bahaya("Tolak laporan", e -> verifikasi(false)));
            JPanel bawah = new JPanel(new BorderLayout(10, 0));
            bawah.setOpaque(false);
            bawah.add(new JScrollPane(detail), BorderLayout.CENTER);
            bawah.add(UiUtil.rataAtas(tombol), BorderLayout.EAST);
            add(new Kartu("Laporan menunggu verifikasi").isi(UiUtil.gulung(tabel), BorderLayout.CENTER)
                    .isi(bawah, BorderLayout.SOUTH), BorderLayout.CENTER);
            tabel.getSelectionModel().addListSelectionListener(e -> {
                if (e.getValueIsAdjusting()) return;
                int r = tabel.getSelectedRow();
                if (r < 0) { detail.setText(""); return; }
                LaporanBarang l = Referensi.laporan(Integer.parseInt(tabel.getValueAt(r, 0).toString()));
                if (l != null) detail.setText(l.ringkasan() + "\nDeskripsi: " + (l.getDeskripsi() == null ? "-" : l.getDeskripsi())
                        + "\nFoto: " + (l.getFoto() == null ? "-" : l.getFoto()));
            });
        }

        @Override public String judul() { return "Verifikasi Laporan"; }
        @Override public String subjudul() { return "Periksa kelengkapan dan kewajaran laporan yang baru masuk."; }

        private void verifikasi(boolean valid) {
            int id = UiUtil.pilihId(this, tabel);
            if (id < 0) return;
            UiUtil.jalankan(this, () -> {
                admin.verifikasiLaporan(id, valid);
                UiUtil.info(this, valid ? "Laporan Terverifikasi." : "Laporan Ditolak.");
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (LaporanBarang l : laporanService.getMenungguVerifikasi()) {
                    baris.add(new Object[]{l.getIdLaporan(), l.getJenisLaporan(), l.getNamaBarang(),
                            Referensi.namaKategori(l.getIdKategori()), Referensi.namaUser(l.getIdUser()), l.getLokasi(),
                            l.getWaktuKejadian().format(UiUtil.FORMAT_WAKTU)});
                }
                UiUtil.isi(tabel, baris);
                detail.setText("");
            });
        }
    }

    // ---------------------------------------------------------------- Pencocokan
    private class PencocokanHalaman extends Halaman {
        private final JTable tHilang = UiUtil.tabel("ID", "Nama Barang", "Kategori", "Pelapor", "Lokasi", "Waktu");
        private final JTable tSaran = UiUtil.tabel("ID", "Nama Barang", "Kategori", "Lokasi Ditemukan", "Disimpan di", "Kemiripan");

        PencocokanHalaman() {
            JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 12));
            tengah.setOpaque(false);
            tengah.add(new Kartu("1. Pilih laporan barang hilang (terverifikasi)").isi(UiUtil.gulung(tHilang), BorderLayout.CENTER));
            tengah.add(new Kartu("2. Pilih barang temuan yang tersimpan (diurutkan dari yang paling mirip)")
                    .isi(UiUtil.gulung(tSaran), BorderLayout.CENTER));
            add(tengah, BorderLayout.CENTER);
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);
            bawah.add(Tema.aksen("Cocokkan", e -> cocokkan()));
            bawah.add(Tema.sekunder("Segarkan", e -> refresh()));
            add(bawah, BorderLayout.SOUTH);
            tHilang.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) isiSaran();
            });
        }

        @Override public String judul() { return "Pencocokan"; }
        @Override public String subjudul() { return "Pasangkan laporan barang hilang dengan barang temuan yang sudah tersimpan."; }

        private void isiSaran() {
            int r = tHilang.getSelectedRow();
            if (r < 0) { UiUtil.isi(tSaran, new ArrayList<>()); return; }
            int idHilang = Integer.parseInt(tHilang.getValueAt(r, 0).toString());
            UiUtil.jalankan(this, () -> {
                LaporanBarang hilang = Referensi.laporan(idHilang);
                ArrayList<Object[]> baris = new ArrayList<>();
                for (LaporanTemuan t : pencocokanService.saranKecocokan(idHilang)) {
                    baris.add(new Object[]{t.getIdLaporan(), t.getNamaBarang(), Referensi.namaKategori(t.getIdKategori()),
                            t.getLokasi(), Referensi.lokasiSimpan(t.getIdLaporan()), pencocokanService.hitungSkor(hilang, t)});
                }
                UiUtil.isi(tSaran, baris);
            });
        }

        private void cocokkan() {
            int idHilang = UiUtil.pilihId(this, tHilang);
            if (idHilang < 0) return;
            int idTemuan = UiUtil.pilihId(this, tSaran);
            if (idTemuan < 0) return;
            UiUtil.jalankan(this, () -> {
                admin.cocokkanBarang(idHilang, idTemuan);
                UiUtil.info(this, "Pencocokan tercatat. Pelapor dapat melihatnya pada menu Status Saya.");
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (LaporanHilang l : pencocokanService.getHilangUntukDicocokkan()) {
                    baris.add(new Object[]{l.getIdLaporan(), l.getNamaBarang(), Referensi.namaKategori(l.getIdKategori()),
                            Referensi.namaUser(l.getIdUser()), l.getLokasi(), l.getWaktuKejadian().format(UiUtil.FORMAT_WAKTU)});
                }
                UiUtil.isi(tHilang, baris);
                UiUtil.isi(tSaran, new ArrayList<>());
            });
        }
    }

    // ---------------------------------------------------------------- Klaim
    private class KlaimHalaman extends Halaman {
        private final JTable tMasuk = UiUtil.tabel("ID Klaim", "Barang", "Pelapor", "Tanggal", "Bukti Kepemilikan");
        private final JTable tTinjau = UiUtil.tabel("ID Klaim", "Barang", "Pemilik (akun)", "No. Identitas Akun");

        KlaimHalaman() {
            JPanel t1 = new JPanel(new GridLayout(3, 1, 0, 8));
            t1.setOpaque(false);
            t1.add(Tema.sekunder("Lihat bukti", e -> lihatBukti()));
            t1.add(Tema.utama("Bukti valid: setujui", e -> verifikasi(true)));
            t1.add(Tema.bahaya("Bukti tidak valid: tolak", e -> verifikasi(false)));
            JPanel t2 = new JPanel(new GridLayout(2, 1, 0, 8));
            t2.setOpaque(false);
            t2.add(Tema.utama("Klaim tetap valid", e -> tinjau(true)));
            t2.add(Tema.bahaya("Batalkan klaim", e -> tinjau(false)));
            JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 12));
            tengah.setOpaque(false);
            tengah.add(new Kartu("Klaim masuk").isi(UiUtil.gulung(tMasuk), BorderLayout.CENTER).isi(UiUtil.rataAtas(t1), BorderLayout.EAST));
            tengah.add(new Kartu("Peninjauan ulang: Petugas membatalkan penyerahan karena identitas tidak sesuai")
                    .isi(UiUtil.gulung(tTinjau), BorderLayout.CENTER).isi(UiUtil.rataAtas(t2), BorderLayout.EAST));
            add(tengah, BorderLayout.CENTER);
        }

        @Override public String judul() { return "Klaim"; }
        @Override public String subjudul() { return "Periksa bukti kepemilikan dan tinjau ulang klaim bila penyerahan dibatalkan."; }

        // Menampilkan keterangan dan foto bukti kepemilikan dalam jendela preview.
        private void lihatBukti() {
            int r = tMasuk.getSelectedRow();
            if (r < 0) {
                UiUtil.info(this, "Pilih satu klaim terlebih dahulu.");
                return;
            }

            String bukti = String.valueOf(tMasuk.getValueAt(r, 4));
            String pathFoto = ambilPathLampiran(bukti);
            String keterangan = ambilKeteranganBukti(bukti);

            JDialog dialog = new JDialog(
                    (Window) SwingUtilities.getWindowAncestor(this),
                    "Preview Bukti Kepemilikan",
                    Dialog.ModalityType.APPLICATION_MODAL
            );
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

            JPanel isi = new JPanel(new BorderLayout(12, 12));
            isi.setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 18));
            isi.setBackground(Color.WHITE);

            JLabel judul = new JLabel("Bukti Kepemilikan");
            judul.setFont(Tema.HURUF.deriveFont(java.awt.Font.BOLD, 20f));
            judul.setForeground(Tema.TEAL_GELAP);

            JLabel subjudul = new JLabel(
                    "Periksa keterangan dan foto yang dilampirkan oleh Pelapor."
            );
            subjudul.setFont(Tema.HURUF_KECIL);
            subjudul.setForeground(Tema.TEKS_REDUP);

            JPanel header = new JPanel(new BorderLayout(0, 5));
            header.setOpaque(false);
            header.add(judul, BorderLayout.NORTH);
            header.add(subjudul, BorderLayout.SOUTH);

            JTextArea areaKeterangan = new JTextArea(
                    keterangan.isEmpty() ? "Tidak ada keterangan tambahan." : keterangan,
                    3, 40
            );
            areaKeterangan.setEditable(false);
            areaKeterangan.setLineWrap(true);
            areaKeterangan.setWrapStyleWord(true);
            areaKeterangan.setFont(Tema.HURUF);
            areaKeterangan.setBackground(new Color(247, 250, 250));
            areaKeterangan.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 10));

            JPanel panelKeterangan = new JPanel(new BorderLayout(0, 6));
            panelKeterangan.setOpaque(false);
            JLabel labelKeterangan = new JLabel("Keterangan Pelapor");
            labelKeterangan.setFont(Tema.HURUF.deriveFont(java.awt.Font.BOLD, 12f));
            labelKeterangan.setForeground(Tema.TEAL_GELAP);
            panelKeterangan.add(labelKeterangan, BorderLayout.NORTH);
            panelKeterangan.add(new JScrollPane(areaKeterangan), BorderLayout.CENTER);

            JPanel panelFoto = new JPanel(new BorderLayout());
            panelFoto.setBackground(new Color(242, 247, 247));
            panelFoto.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(211, 225, 225)),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
            panelFoto.setPreferredSize(new Dimension(760, 410));

            final BufferedImage gambar;
            if (pathFoto == null || pathFoto.trim().isEmpty()) {
                gambar = null;
                tampilkanPesanFoto(panelFoto,
                        "Belum ada foto yang dilampirkan.",
                        "Pelapor hanya mengisi keterangan bukti kepemilikan.");
            } else {
                File fileFoto = new File(pathFoto);
                if (!fileFoto.isFile()) {
                    gambar = null;
                    tampilkanPesanFoto(panelFoto,
                            "Foto bukti tidak ditemukan.",
                            "Periksa kembali lokasi file: " + pathFoto);
                } else {
                    BufferedImage hasilBaca = null;
                    try {
                        hasilBaca = ImageIO.read(fileFoto);
                    } catch (IOException ex) {
                        tampilkanPesanFoto(panelFoto,
                                "Foto tidak dapat dibuka.",
                                "File mungkin rusak atau formatnya tidak didukung.");
                    }

                    gambar = hasilBaca;
                    if (gambar != null) {
                        JLabel labelFoto = new JLabel(buatIconSkala(gambar, 720, 390));
                        labelFoto.setHorizontalAlignment(JLabel.CENTER);
                        panelFoto.add(labelFoto, BorderLayout.CENTER);
                    } else if (panelFoto.getComponentCount() == 0) {
                        tampilkanPesanFoto(panelFoto,
                                "File lampiran bukan gambar yang dapat ditampilkan.",
                                "Gunakan file JPG, JPEG, PNG, atau format gambar yang didukung.");
                    }
                }
            }

            JLabel namaFile = new JLabel(
                    pathFoto == null ? "Lampiran: tidak ada"
                            : "Lampiran: " + new File(pathFoto).getName()
            );
            namaFile.setFont(Tema.HURUF_KECIL);
            namaFile.setForeground(Tema.TEKS_REDUP);

            JPanel areaFoto = new JPanel(new BorderLayout(0, 6));
            areaFoto.setOpaque(false);
            areaFoto.add(panelFoto, BorderLayout.CENTER);
            areaFoto.add(namaFile, BorderLayout.SOUTH);

            JButton tutup = Tema.sekunder("Tutup", e -> dialog.dispose());
            JButton ukuranPenuh = Tema.utama("Lihat ukuran penuh", e -> {
                if (gambar != null) {
                    tampilkanFotoUkuranPenuh(dialog, gambar);
                }
            });
            ukuranPenuh.setEnabled(gambar != null);

            JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            tombol.setOpaque(false);
            tombol.add(tutup);
            tombol.add(ukuranPenuh);

            JPanel tengah = new JPanel(new BorderLayout(0, 10));
            tengah.setOpaque(false);
            tengah.add(panelKeterangan, BorderLayout.NORTH);
            tengah.add(areaFoto, BorderLayout.CENTER);

            isi.add(header, BorderLayout.NORTH);
            isi.add(tengah, BorderLayout.CENTER);
            isi.add(tombol, BorderLayout.SOUTH);

            dialog.setContentPane(isi);
            dialog.setSize(850, 700);
            dialog.setMinimumSize(new Dimension(760, 620));
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        }

        // Mengambil alamat foto dari format keterangan: [lampiran: alamat_file].
        private String ambilPathLampiran(String bukti) {
            if (bukti == null || bukti.trim().isEmpty()) return null;

            Matcher matcher = Pattern.compile(
                    "(?i)\\[lampiran:\\s*(.*?)\\s*\\]"
            ).matcher(bukti);

            if (matcher.find()) {
                return matcher.group(1).trim();
            }
            return null;
        }

        // Memisahkan keterangan agar alamat file tidak ikut memenuhi tampilan.
        private String ambilKeteranganBukti(String bukti) {
            if (bukti == null) return "";
            return bukti.replaceAll(
                    "(?i)\\s*\\[lampiran:\\s*.*?\\]\\s*",
                    " "
            ).trim();
        }

        // Menyesuaikan ukuran foto tanpa mengubah perbandingan panjang dan lebarnya.
        private ImageIcon buatIconSkala(BufferedImage gambar, int batasLebar, int batasTinggi) {
            double skala = Math.min(
                    (double) batasLebar / gambar.getWidth(),
                    (double) batasTinggi / gambar.getHeight()
            );
            skala = Math.min(skala, 1.0);

            int lebar = Math.max(1, (int) (gambar.getWidth() * skala));
            int tinggi = Math.max(1, (int) (gambar.getHeight() * skala));

            Image hasil = gambar.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);
            return new ImageIcon(hasil);
        }

        // Menampilkan pesan ketika lampiran tidak tersedia atau tidak dapat dibaca.
        private void tampilkanPesanFoto(JPanel panel, String judul, String keterangan) {
            JPanel pesan = new JPanel(new GridLayout(2, 1, 0, 8));
            pesan.setOpaque(false);

            JLabel teksJudul = new JLabel(judul, JLabel.CENTER);
            teksJudul.setFont(Tema.HURUF.deriveFont(java.awt.Font.BOLD, 15f));
            teksJudul.setForeground(Tema.TEAL_GELAP);

            JLabel teksKeterangan = new JLabel(
                    "<html><div style='text-align:center;'>" + keterangan + "</div></html>",
                    JLabel.CENTER
            );
            teksKeterangan.setFont(Tema.HURUF_KECIL);
            teksKeterangan.setForeground(Tema.TEKS_REDUP);

            pesan.add(teksJudul);
            pesan.add(teksKeterangan);
            panel.add(pesan, BorderLayout.CENTER);
        }

        // Membuka foto dalam jendela lebih besar agar detail bukti mudah diperiksa.
        private void tampilkanFotoUkuranPenuh(JDialog pemilik, BufferedImage gambar) {
            JDialog zoom = new JDialog(
                    pemilik,
                    "Foto Bukti - Ukuran Besar",
                    Dialog.ModalityType.APPLICATION_MODAL
            );

            JLabel foto = new JLabel(buatIconSkala(gambar, 1100, 760));
            foto.setHorizontalAlignment(JLabel.CENTER);
            foto.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            zoom.setContentPane(new JScrollPane(foto));
            zoom.setSize(1160, 850);
            zoom.setLocationRelativeTo(pemilik);
            zoom.setVisible(true);
        }

        private void verifikasi(boolean valid) {
            int id = UiUtil.pilihId(this, tMasuk);
            if (id < 0) return;
            UiUtil.jalankan(this, () -> {
                admin.verifikasiKlaim(id, valid);
                UiUtil.info(this, valid ? "Klaim disetujui. Status barang menjadi Diklaim dan klaim lain ditolak otomatis."
                        : "Klaim ditolak.");
                refresh();
            });
        }

        private void tinjau(boolean tetapValid) {
            int id = UiUtil.pilihId(this, tTinjau);
            if (id < 0) return;
            if (!tetapValid && !UiUtil.konfirmasi(this, "Batalkan klaim dan kembalikan barang ke status Tersimpan?")) return;
            UiUtil.jalankan(this, () -> {
                admin.tinjauUlangKlaim(id, tetapValid);
                UiUtil.info(this, tetapValid ? "Klaim tetap valid. Pemilik diminta datang kembali dengan identitas sesuai."
                        : "Klaim dibatalkan. Barang kembali Tersimpan.");
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (Klaim k : klaimService.getKlaimMasuk()) {
                    baris.add(new Object[]{k.getIdKlaim(), Referensi.ringkas(k.getIdLaporanTemuan()),
                            Referensi.namaUser(k.getIdPelapor()), k.getTanggalKlaim(), k.getBuktiKepemilikan()});
                }
                UiUtil.isi(tMasuk, baris);
                baris = new ArrayList<>();
                for (Klaim k : klaimService.getKlaimPerluTinjau()) {
                    User u = Referensi.user(k.getIdPelapor());
                    baris.add(new Object[]{k.getIdKlaim(), Referensi.ringkas(k.getIdLaporanTemuan()), u.getNama(), u.getNoIdentitas()});
                }
                UiUtil.isi(tTinjau, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Pengguna
    private class PenggunaHalaman extends Halaman {
        private final JTable tabel = UiUtil.tabel("ID", "Nama", "Email", "Peran", "Telepon", "No. Identitas");

        PenggunaHalaman() {
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);
            bawah.add(Tema.aksen("Tambah", e -> form(null)));
            bawah.add(Tema.utama("Ubah", e -> {
                int id = UiUtil.pilihId(this, tabel);
                if (id > 0) UiUtil.jalankan(this, () -> form(penggunaService.cariById(id)));
            }));
            bawah.add(Tema.bahaya("Hapus", e -> hapus()));
            add(new Kartu("Data pengguna").isi(UiUtil.gulung(tabel), BorderLayout.CENTER).isi(bawah, BorderLayout.SOUTH), BorderLayout.CENTER);
        }

        @Override public String judul() { return "Pengguna"; }
        @Override public String subjudul() { return "Buat dan kelola akun Pelapor."; }

        // user == null berarti menambah pengguna baru.
        private void form(User user) {
            JTextField nama = Tema.isian(new JTextField(user == null ? "" : user.getNama(), 22));
            JTextField email = Tema.isian(new JTextField(user == null ? "" : user.getEmail(), 22));
            JPasswordField password = Tema.isian(new JPasswordField(22));
            JTextField telp = Tema.isian(new JTextField(user == null ? "" : user.getNoTelepon(), 22));
            JTextField noId = Tema.isian(new JTextField(user == null ? "" : user.getNoIdentitas(), 22));
            Peran peranDipilih = (user == null) ? Peran.PELAPOR : user.getPeran();
            JLabel lblPeran = new JLabel(peranDipilih.name());
            lblPeran.setFont(Tema.HURUF_TEBAL);
            lblPeran.setForeground(Tema.TEAL_GELAP);

            UiUtil.FormPanel f = new UiUtil.FormPanel();
            f.tambah("Peran", lblPeran);
            f.tambah("Nama", nama);
            f.tambah("Email", email);
            f.tambah(user == null ? "Password (min. 6 karakter)" : "Password baru (kosong = tetap)", password);
            f.tambah("No. telepon", telp);
            f.tambah("No. identitas (NIM/NIP)", noId);
            if (JOptionPane.showConfirmDialog(this, f, user == null ? "Tambah akun Pelapor" : "Ubah pengguna",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

            UiUtil.jalankan(this, () -> {
                String pw = new String(password.getPassword());
                if (user == null) {
                    admin.kelolaUser(Peran.PELAPOR, nama.getText(), email.getText(), pw,
                            telp.getText(), noId.getText());
                } else {
                    penggunaService.ubah(admin, user.getIdUser(), nama.getText(),
                            email.getText(), pw, telp.getText(), noId.getText());
                }
                refresh();
            });
        }

        private void hapus() {
            int r = tabel.getSelectedRow();
            if (r < 0) {
                UiUtil.info(this, "Pilih satu pengguna terlebih dahulu.");
                return;
            }
            String peran = String.valueOf(tabel.getValueAt(r, 3));
            if ("ADMIN".equalsIgnoreCase(peran) || "PETUGAS".equalsIgnoreCase(peran)) {
                UiUtil.info(this, "Akun " + peran + " tidak dapat dihapus.");
                return;
            }

            int id = Integer.parseInt(tabel.getValueAt(r, 0).toString());
            if (!UiUtil.konfirmasi(this, "Hapus pengguna ini?")) return;
            UiUtil.jalankan(this, () -> {
                penggunaService.hapus(admin, id);
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (User u : penggunaService.getSemua(admin)) {
                    baris.add(new Object[]{u.getIdUser(), u.getNama(), u.getEmail(), u.getPeran(), u.getNoTelepon(), u.getNoIdentitas()});
                }
                UiUtil.isi(tabel, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Kategori
    private class KategoriHalaman extends Halaman {
        private final JTable tabel = UiUtil.tabel("ID", "Nama Kategori");
        private final JTextField txtNama = Tema.isian(new JTextField(24));

        KategoriHalaman() {
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);
            bawah.add(Tema.label("Nama kategori"));
            bawah.add(txtNama);
            bawah.add(Tema.aksen("Tambah", e -> aksi(0)));
            bawah.add(Tema.utama("Ubah terpilih", e -> aksi(1)));
            bawah.add(Tema.bahaya("Hapus terpilih", e -> aksi(2)));
            add(new Kartu("Data kategori barang").isi(UiUtil.gulung(tabel), BorderLayout.CENTER).isi(bawah, BorderLayout.SOUTH), BorderLayout.CENTER);
            tabel.getSelectionModel().addListSelectionListener(e -> {
                int r = tabel.getSelectedRow();
                if (!e.getValueIsAdjusting() && r >= 0) txtNama.setText(tabel.getValueAt(r, 1).toString());
            });
        }

        @Override public String judul() { return "Kategori"; }
        @Override public String subjudul() { return "Kategori dipakai Pelapor saat membuat laporan dan mencari barang."; }

        // 0 = tambah, 1 = ubah, 2 = hapus
        private void aksi(int jenis) {
            UiUtil.jalankan(this, () -> {
                if (jenis == 0) {
                    admin.kelolaKategori(txtNama.getText());
                } else {
                    int id = UiUtil.pilihId(this, tabel);
                    if (id < 0) return;
                    if (jenis == 1) kategoriService.ubah(id, txtNama.getText());
                    else if (UiUtil.konfirmasi(this, "Hapus kategori ini?")) kategoriService.hapus(id);
                }
                txtNama.setText("");
                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (Kategori k : kategoriService.getSemua()) baris.add(new Object[]{k.getIdKategori(), k.getNamaKategori()});
                UiUtil.isi(tabel, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Rekap
    private class RekapHalaman extends Halaman {
        private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"Semua jenis", "Barang hilang", "Barang temuan"});
        private final JTextField txtDari = Tema.isian(new JTextField(9));
        private final JTextField txtSampai = Tema.isian(new JTextField(9));
        private final JTable tabel = UiUtil.tabel("Keterangan", "Jumlah");

        RekapHalaman() {
            JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            atas.setOpaque(false);
            atas.add(Tema.label("Jenis"));
            atas.add(cbJenis);
            atas.add(Tema.label("Dari (yyyy-MM-dd)"));
            atas.add(txtDari);
            atas.add(Tema.label("Sampai"));
            atas.add(txtSampai);
            atas.add(Tema.utama("Tampilkan", e -> refresh()));
            add(new Kartu("Rekapitulasi").isi(atas, BorderLayout.NORTH).isi(UiUtil.gulung(tabel), BorderLayout.CENTER), BorderLayout.CENTER);
        }

        @Override public String judul() { return "Rekapitulasi"; }
        @Override public String subjudul() { return "Jumlah laporan, klaim, dan barang. Periode laporan memakai waktu kejadian."; }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                JenisLaporan jenis = cbJenis.getSelectedIndex() == 1 ? JenisLaporan.HILANG
                        : cbJenis.getSelectedIndex() == 2 ? JenisLaporan.TEMUAN : null;
                Map<String, Integer> rekap = admin.lihatRekap(jenis, UiUtil.parseTanggal(txtDari.getText()),
                        UiUtil.parseTanggal(txtSampai.getText()));
                ArrayList<Object[]> baris = new ArrayList<>();
                for (Map.Entry<String, Integer> e : rekap.entrySet()) baris.add(new Object[]{e.getKey(), e.getValue()});
                UiUtil.isi(tabel, baris);
            });
        }
    }

    // ---------------------------------------------------------------- Riwayat
    private class RiwayatHalaman extends Halaman {
        private final JTable tabel = UiUtil.tabel("No", "ID Laporan", "Waktu", "Perubahan");

        RiwayatHalaman() {
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            bawah.setOpaque(false);
            bawah.add(Tema.sekunder("Segarkan", e -> refresh()));
            add(new Kartu("Seluruh riwayat perubahan status (terbaru di atas)").isi(UiUtil.gulung(tabel), BorderLayout.CENTER)
                    .isi(bawah, BorderLayout.SOUTH), BorderLayout.CENTER);
        }

        @Override public String judul() { return "Riwayat"; }
        @Override public String subjudul() { return "Catatan setiap perubahan status laporan, klaim, dan barang."; }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();
                for (Riwayat r : new RiwayatService().getSemuaRiwayat()) {
                    baris.add(new Object[]{r.getIdRiwayat(), r.getIdLaporan(),
                            r.getWaktuUbah().format(UiUtil.FORMAT_WAKTU), r.getDeskripsiPerubahan()});
                }
                UiUtil.isi(tabel, baris);
            });
        }
    }
}
