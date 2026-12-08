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

import javax.swing.BorderFactory;
import javax.swing.Box;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Jendela Pelapor: buat laporan, cari barang dan klaim, pantau status, kelola profil.
public class PelaporFrame extends BaseFrame {

    private static final Color BG_SOFT = new Color(0xF8FBFB);
    private static final Color BG_PILL = new Color(0xEDF4F3);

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

    private Border borderKartu(Color garis, int padV, int padH) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(garis, 1, true),
                BorderFactory.createEmptyBorder(padV, padH, padV, padH)
        );
    }

    private JScrollPane gulungBersih(Component comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    private JPanel buatStat(String judul, JLabel nilai, Color aksen) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, aksen),
                borderKartu(Tema.GARIS, 10, 14)
        ));
        JLabel lbl = new JLabel(judul.toUpperCase());
        lbl.setFont(Tema.HURUF_KECIL.deriveFont(Font.BOLD, 10.5f));
        lbl.setForeground(Tema.TEKS_REDUP);

        nilai.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nilai.setForeground(Tema.TEAL_GELAP);

        box.add(lbl, BorderLayout.NORTH);
        box.add(nilai, BorderLayout.CENTER);
        return box;
    }

    // ---------------------------------------------------------------- Buat Laporan
    private class BuatLaporanHalaman extends Halaman {
        private final JRadioButton rbHilang = new JRadioButton("Barang hilang", true);
        private final JRadioButton rbTemuan = new JRadioButton("Barang temuan");
        private final JPanel pilHilang = buatPilihan("Barang Hilang", "Kehilangan barang di kampus");
        private final JPanel pilTemuan = buatPilihan("Barang Temuan", "Menemukan barang milik orang lain");

        private final JComboBox<Kategori> cbKategori = new JComboBox<>();
        private final JTextField txtNama = Tema.isian(new JTextField(30));
        private final JTextArea txtDeskripsi = Tema.isian(new JTextArea(4, 30));
        private final JTextField txtLokasi = Tema.isian(new JTextField(30));
        private final PemilihWaktu pemilihWaktu = new PemilihWaktu();
        private final JTextField txtFoto = Tema.isian(new JTextField(24));

        BuatLaporanHalaman() {
            ButtonGroup grup = new ButtonGroup();
            grup.add(rbHilang);
            grup.add(rbTemuan);

            JPanel jenis = new JPanel(new GridLayout(1, 2, 12, 0));
            jenis.setOpaque(false);
            jenis.add(pilHilang);
            jenis.add(pilTemuan);

            pilHilang.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { rbHilang.setSelected(true); sinkronPilihan(); }
            });
            pilTemuan.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { rbTemuan.setSelected(true); sinkronPilihan(); }
            });
            sinkronPilihan();

            txtDeskripsi.setLineWrap(true);
            txtDeskripsi.setWrapStyleWord(true);
            txtFoto.setEditable(false);
            txtFoto.setBackground(BG_SOFT);

            JPanel foto = new JPanel(new BorderLayout(8, 0));
            foto.setOpaque(false);
            foto.add(txtFoto, BorderLayout.CENTER);
            foto.add(Tema.sekunder("Pilih foto...", e -> pilihFoto()), BorderLayout.EAST);

            UiUtil.FormPanel form = new UiUtil.FormPanel();
            form.tambah("Jenis laporan", jenis);
            form.tambah("Kategori", cbKategori);
            form.tambah("Nama barang", txtNama);
            form.tambah("Deskripsi", gulungBersih(txtDeskripsi));
            form.tambah("Lokasi", txtLokasi);
            form.tambah("Waktu kejadian", pemilihWaktu);
            form.tambah("Foto (jika ada)", foto);
            form.tambahBaris(Tema.aksen("Kirim laporan", e -> kirim()));
            form.isiSisa();
            add(new Kartu("Formulir laporan").isi(form, BorderLayout.CENTER), BorderLayout.CENTER);
        }

        private JPanel buatPilihan(String judul, String sub) {
            JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
            p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JLabel j = new JLabel(judul);
            j.setFont(Tema.HURUF_TEBAL);
            JLabel s = new JLabel(sub);
            s.setFont(Tema.HURUF_KECIL);
            s.setForeground(Tema.TEKS_REDUP);
            p.add(j);
            p.add(s);
            return p;
        }

        private void sinkronPilihan() {
            boolean hilang = rbHilang.isSelected();
            pilHilang.setBackground(hilang ? Tema.TEAL_PUDAR : BG_SOFT);
            pilTemuan.setBackground(!hilang ? Tema.TEAL_PUDAR : BG_SOFT);
            pilHilang.setBorder(borderKartu(hilang ? Tema.TEAL : Tema.GARIS, 9, 12));
            pilTemuan.setBorder(borderKartu(!hilang ? Tema.TEAL : Tema.GARIS, 9, 12));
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
                rbHilang.setSelected(true);
                sinkronPilihan();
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
        private final JTextField txtKunci = Tema.isian(new JTextField(22));
        private final JComboBox<Object> cbKategori = new JComboBox<>();
        private final JPanel gridHasil = new JPanel(new GridLayout(0, 2, 14, 14));
        private final JPanel wadahHasil = new JPanel(new BorderLayout());
        private final JLabel lblJumlah = new JLabel("0 barang ditemukan");
        private List<LaporanTemuan> hasil = new ArrayList<>();

        CariHalaman() {
            JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
            filter.setBackground(BG_SOFT);
            filter.setBorder(borderKartu(Tema.GARIS, 6, 12));
            filter.add(Tema.label("Kata kunci"));
            filter.add(txtKunci);
            filter.add(Box.createHorizontalStrut(4));
            filter.add(Tema.label("Kategori"));
            filter.add(cbKategori);
            filter.add(Box.createHorizontalStrut(4));
            filter.add(Tema.utama("Cari", e -> cari()));
            txtKunci.addActionListener(e -> cari());

            gridHasil.setOpaque(false);
            gridHasil.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            wadahHasil.setOpaque(false);
            wadahHasil.add(gridHasil, BorderLayout.NORTH);

            lblJumlah.setFont(Tema.HURUF_TEBAL);
            lblJumlah.setForeground(Tema.TEKS_REDUP);
            lblJumlah.setBorder(BorderFactory.createEmptyBorder(8, 2, 2, 2));

            JPanel isi = new JPanel(new BorderLayout(0, 8));
            isi.setOpaque(false);
            isi.add(lblJumlah, BorderLayout.NORTH);
            isi.add(gulungBersih(wadahHasil), BorderLayout.CENTER);

            Kartu kartu = new Kartu("Barang temuan yang tersimpan dan dapat diklaim");
            kartu.isi(filter, BorderLayout.NORTH).isi(isi, BorderLayout.CENTER);
            add(kartu, BorderLayout.CENTER);
        }

        @Override public String judul() { return "Cari Barang"; }
        @Override public String subjudul() { return "Hanya barang temuan yang sudah diterima Petugas yang tampil di sini."; }

        private void cari() {
            UiUtil.jalankan(this, () -> {
                Object pilihan = cbKategori.getSelectedItem();
                Integer idKategori = (pilihan instanceof Kategori)
                        ? ((Kategori) pilihan).getIdKategori() : null;
                hasil = pelapor.cariBarang(txtKunci.getText(), idKategori);
                tampilkanKartu();
            });
        }

        private void tampilkanKartu() {
            gridHasil.removeAll();
            lblJumlah.setText(hasil.size() + " barang ditemukan");

            if (hasil.isEmpty()) {
                gridHasil.setLayout(new BorderLayout());
                JLabel kosong = new JLabel("Tidak ada barang yang cocok. Coba kata kunci atau kategori lain.");
                kosong.setForeground(Tema.TEKS_REDUP);
                kosong.setHorizontalAlignment(JLabel.CENTER);
                kosong.setBorder(BorderFactory.createEmptyBorder(32, 16, 32, 16));
                gridHasil.add(kosong, BorderLayout.CENTER);
            } else {
                gridHasil.setLayout(new GridLayout(0, 2, 14, 14));
                for (LaporanTemuan t : hasil) {
                    JPanel card = new JPanel(new BorderLayout(0, 10));
                    card.setBackground(BG_SOFT);
                    card.setBorder(borderKartu(Tema.GARIS, 14, 16));

                    JLabel nama = new JLabel(t.getNamaBarang());
                    nama.setFont(new Font("Segoe UI", Font.BOLD, 15));

                    JLabel kat = new JLabel(Referensi.namaKategori(t.getIdKategori()));
                    kat.setFont(Tema.HURUF_KECIL.deriveFont(Font.BOLD));
                    kat.setForeground(Tema.TEAL_GELAP);
                    kat.setBackground(Tema.TEAL_PUDAR);
                    kat.setOpaque(true);
                    kat.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));

                    JPanel atas = new JPanel(new BorderLayout(8, 0));
                    atas.setOpaque(false);
                    atas.add(nama, BorderLayout.CENTER);
                    atas.add(kat, BorderLayout.EAST);

                    JPanel info = new JPanel(new GridLayout(3, 1, 0, 4));
                    info.setOpaque(false);
                    info.add(new JLabel("Lokasi: " + t.getLokasi()));
                    info.add(new JLabel("Waktu: " + t.getWaktuKejadian().format(UiUtil.FORMAT_WAKTU)));
                    info.add(new JLabel("Disimpan di: " + Referensi.lokasiSimpan(t.getIdLaporan())));

                    JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                    aksi.setOpaque(false);
                    aksi.add(Tema.sekunder("Lihat foto", e -> UiUtil.lihatFoto(this, t.getFoto())));
                    aksi.add(Tema.aksen("Ajukan klaim", e -> klaim(t)));

                    card.add(atas, BorderLayout.NORTH);
                    card.add(info, BorderLayout.CENTER);
                    card.add(aksi, BorderLayout.SOUTH);
                    gridHasil.add(card);
                }
            }

            gridHasil.revalidate();
            gridHasil.repaint();
        }

        private void klaim(LaporanTemuan t) {
            JTextArea bukti = Tema.isian(new JTextArea(5, 36));
            bukti.setLineWrap(true);
            bukti.setWrapStyleWord(true);
            JButton lampir = Tema.sekunder("Lampirkan berkas...", e -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    bukti.append("\n[lampiran: " + fc.getSelectedFile().getAbsolutePath() + "]");
                }
            });

            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBackground(Color.WHITE);
            panel.add(new JLabel("<html>Jelaskan ciri khusus atau isi barang yang hanya diketahui pemilik.<br>"
                    + "<b>Barang:</b> " + t.getNamaBarang() + "</html>"), BorderLayout.NORTH);
            panel.add(gulungBersih(bukti), BorderLayout.CENTER);
            panel.add(lampir, BorderLayout.SOUTH);

            if (JOptionPane.showConfirmDialog(this, panel, "Bukti kepemilikan",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

            UiUtil.jalankan(this, () -> {
                Klaim k = pelapor.ajukanKlaim(t.getIdLaporan(), bukti.getText());
                UiUtil.info(this, "Klaim #" + k.getIdKlaim()
                        + " diajukan. Pantau statusnya di menu Status Saya.");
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
        private final JLabel statLaporan = new JLabel("0");
        private final JLabel statCocok = new JLabel("0");
        private final JLabel statKlaim = new JLabel("0");

        private final JTable tLaporan = UiUtil.tabel(
                "ID", "Jenis", "Nama Barang", "Status Laporan", "Keterangan");
        private final JTable tCocok = UiUtil.tabel(
                "Laporan Hilang Saya", "ID Temuan", "Barang Temuan", "Disimpan di");
        private final JTable tKlaim = UiUtil.tabel(
                "ID Klaim", "Barang", "Tanggal", "Status Klaim", "Keterangan");
        private final JTable tKonfirmasi = UiUtil.tabel(
                "ID Klaim", "Barang", "Tanggal", "Status");

        StatusHalaman() {
            JPanel ringkasan = new JPanel(new GridLayout(1, 3, 14, 0));
            ringkasan.setOpaque(false);
            ringkasan.add(buatStat("Laporan Saya", statLaporan, Tema.TEAL));
            ringkasan.add(buatStat("Kecocokan", statCocok, Tema.AMBER));
            ringkasan.add(buatStat("Klaim Saya", statKlaim, Tema.BERHASIL));

            JTabbedPane tabs = new JTabbedPane();
            tabs.setFocusable(false);
            tabs.addTab("Laporan saya", gulungBersih(tLaporan));
            tabs.addTab("Kecocokan barang", gulungBersih(tCocok));
            tabs.addTab("Klaim saya", gulungBersih(tKlaim));
            tabs.addTab("Konfirmasi penyerahan", gulungBersih(tKonfirmasi));

            Kartu kartu = new Kartu("Aktivitas dan perkembangan laporan");
            kartu.isi(tabs, BorderLayout.CENTER);

            JPanel tengah = new JPanel(new BorderLayout(0, 14));
            tengah.setOpaque(false);
            tengah.add(ringkasan, BorderLayout.NORTH);
            tengah.add(kartu, BorderLayout.CENTER);
            add(tengah, BorderLayout.CENTER);

            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            bawah.setOpaque(false);

            bawah.add(Tema.utama("Lihat riwayat laporan terpilih", e -> {
                int id = UiUtil.pilihId(this, tLaporan);
                if (id > 0) UiUtil.tampilRiwayat(this, id);
            }));

            bawah.add(Tema.aksen("Barang Sudah Diterima", e -> konfirmasi(true)));
            bawah.add(Tema.sekunder("Barang Belum Diterima", e -> konfirmasi(false)));
            bawah.add(Tema.sekunder("Segarkan", e -> refresh()));

            add(bawah, BorderLayout.SOUTH);
        }

        @Override
        public String judul() {
            return "Status Saya";
        }

        @Override
        public String subjudul() {
            return "Pantau laporan, hasil pencocokan, klaim, dan konfirmasi penyerahan barang.";
        }

        private void konfirmasi(boolean diterima) {
            int id = UiUtil.pilihId(this, tKonfirmasi);

            if (id <= 0) {
                UiUtil.info(this, "Pilih klaim pada tab Konfirmasi penyerahan terlebih dahulu.");
                return;
            }

            String pesan = diterima
                    ? "Apakah barang benar-benar sudah Anda terima?"
                    : "Laporkan bahwa barang belum Anda terima?";

            int pilihan = JOptionPane.showConfirmDialog(
                    this, pesan, "Konfirmasi penyerahan",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (pilihan != JOptionPane.YES_OPTION) return;

            UiUtil.jalankan(this, () -> {
                if (diterima) {
                    pelapor.konfirmasiBarangDiterima(id);
                    UiUtil.info(this, "Penerimaan barang berhasil dikonfirmasi.");
                } else {
                    pelapor.laporkanBarangBelumDiterima(id);
                    UiUtil.info(this, "Laporan belum diterima berhasil dikirim ke Admin untuk ditinjau.");
                }

                refresh();
            });
        }

        @Override
        public void refresh() {
            UiUtil.jalankan(this, () -> {
                ArrayList<Object[]> baris = new ArrayList<>();

                for (LaporanBarang l : pelapor.lihatStatus()) {
                    String ket = "-";

                    if (l instanceof LaporanTemuan) {
                        LaporanTemuan t = (LaporanTemuan) l;
                        ket = t.getStatusBarang() == null
                                ? "Belum diterima di pos"
                                : "Barang " + t.getStatusBarang();
                    } else if (l.isSelesai()) {
                        ket = "Selesai (barang dikembalikan)";
                    }

                    baris.add(new Object[]{
                            l.getIdLaporan(), l.getJenisLaporan(),
                            l.getNamaBarang(), l.getStatusLaporan(), ket
                    });
                }

                UiUtil.isi(tLaporan, baris);
                statLaporan.setText(String.valueOf(baris.size()));

                baris = new ArrayList<>();

                for (Pencocokan p :
                        new PencocokanService().getKecocokanPelapor(pelapor.getIdUser())) {
                    LaporanBarang t = Referensi.laporan(p.getIdLaporanTemuan());

                    baris.add(new Object[]{
                            Referensi.ringkas(p.getIdLaporanHilang()),
                            p.getIdLaporanTemuan(),
                            t == null ? "-" : t.getNamaBarang(),
                            Referensi.lokasiSimpan(p.getIdLaporanTemuan())
                    });
                }

                UiUtil.isi(tCocok, baris);
                statCocok.setText(String.valueOf(baris.size()));

                baris = new ArrayList<>();

                for (Klaim k :
                        new KlaimService().getKlaimPelapor(pelapor.getIdUser())) {
                    String ket = "";

                    if (k.getStatusKlaim() == StatusKlaim.DISETUJUI) {
                        ket = k.isPerluTinjauUlang()
                                ? "Menunggu peninjauan ulang Admin"
                                : "Datang ke pos dengan membawa identitas";
                    } else if (k.getStatusKlaim() == StatusKlaim.DIBATALKAN) {
                        ket = "Dibatalkan Admin setelah peninjauan ulang";
                    }

                    baris.add(new Object[]{
                            k.getIdKlaim(),
                            Referensi.ringkas(k.getIdLaporanTemuan()),
                            k.getTanggalKlaim(),
                            k.getStatusKlaim(),
                            ket
                    });
                }

                UiUtil.isi(tKlaim, baris);
                statKlaim.setText(String.valueOf(baris.size()));

                // Daftar klaim yang menunggu konfirmasi Pelapor
                baris = new ArrayList<>();

                for (Klaim k : pelapor.lihatKonfirmasiPenyerahan()) {
                    baris.add(new Object[]{
                            k.getIdKlaim(),
                            Referensi.ringkas(k.getIdLaporanTemuan()),
                            k.getTanggalKlaim(),
                            "MENUNGGU"
                    });
                }

                UiUtil.isi(tKonfirmasi, baris);
            });
        }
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
            txtEmail.setEditable(false);
            txtIdentitas.setEditable(false);
            txtEmail.setBackground(BG_PILL);
            txtIdentitas.setBackground(BG_PILL);

            JPanel kartuAtas = new JPanel(new BorderLayout(12, 0));
            kartuAtas.setBackground(BG_SOFT);
            kartuAtas.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, Tema.TEAL),
                    borderKartu(Tema.GARIS, 12, 16)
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
            pembungkus.add(new Kartu("Pengaturan data diri").isi(form, BorderLayout.CENTER), BorderLayout.CENTER);
            add(pembungkus, BorderLayout.CENTER);
        }

        @Override public String judul() { return "Profil"; }
        @Override public String subjudul() { return "Perbarui nama, nomor telepon, atau password Anda."; }

        private void simpan() {
            UiUtil.jalankan(this, () -> {
                pelapor.kelolaProfil(txtNama.getText(), txtTelepon.getText(), new String(txtPassword.getPassword()));
                txtPassword.setText("");
                refresh();
                UiUtil.info(this, "Profil berhasil disimpan.");
            });
        }

        @Override
        public void refresh() {
            txtNama.setText(pelapor.getNama());
            txtEmail.setText(pelapor.getEmail());
            txtIdentitas.setText(pelapor.getNoIdentitas());
            txtTelepon.setText(pelapor.getNoTelepon());
            txtPassword.setText("");
            lblRingkasan.setText("<html><b>Akun Pelapor</b> &middot; " + pelapor.getNama()
                    + " <span style='color:#5A6B6A;'>(" + pelapor.getEmail() + ")</span></html>");
        }
    }
}