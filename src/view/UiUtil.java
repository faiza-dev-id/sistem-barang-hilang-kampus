package view;

import exception.SistemException;
import exception.ValidasiException;
import model.Riwayat;
import service.RiwayatService;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

// Fungsi bantu untuk seluruh tampilan.
public final class UiUtil {

    public static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private UiUtil() { }

    // Pekerjaan yang boleh melempar SistemException; kesalahannya ditampilkan oleh jalankan().
    @FunctionalInterface
    public interface Aksi {
        void jalankan() throws SistemException;
    }

    // Menjalankan aksi dan menampilkan pesan yang ramah jika terjadi SistemException (exception handling).
    // Mengembalikan true jika aksi berhasil.
    public static boolean jalankan(Component induk, Aksi aksi) {
        try {
            aksi.jalankan();
            return true;
        } catch (SistemException e) {
            galat(induk, e);
            return false;
        }
    }

    // ---------------------------------------------------------------- tabel
    // Array String... dipakai untuk nama kolom.
    public static JTable tabel(String... kolom) {
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        t.getTableHeader().setReorderingAllowed(false);
        Tema.gayaTabel(t);
        return t;
    }

    public static void isi(JTable t, List<Object[]> baris) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Object[] b : baris) m.addRow(b);
        sesuaikanKolom(t);
    }

    // Lebar kolom mengikuti judul dan isi (maksimal 420 piksel).
    private static void sesuaikanKolom(JTable t) {
        for (int c = 0; c < t.getColumnCount(); c++) {
            TableColumn kolom = t.getColumnModel().getColumn(c);
            int lebar = t.getFontMetrics(Tema.HURUF_TEBAL).stringWidth(String.valueOf(kolom.getHeaderValue())) + 40;
            for (int r = 0; r < Math.min(t.getRowCount(), 60); r++) {
                Object nilai = t.getValueAt(r, c);
                if (nilai != null) lebar = Math.max(lebar, t.getFontMetrics(Tema.HURUF).stringWidth(nilai.toString()) + 28);
            }
            kolom.setPreferredWidth(Math.min(lebar, 420));
        }
    }

    // Mengembalikan nilai kolom pertama (ID) baris terpilih, atau -1 jika belum ada yang dipilih.
    public static int pilihId(Component induk, JTable t) {
        int r = t.getSelectedRow();
        if (r < 0) {
            info(induk, "Pilih satu baris pada tabel terlebih dahulu.");
            return -1;
        }
        return Integer.parseInt(t.getValueAt(r, 0).toString());
    }

    // Menampilkan foto dari path file dalam jendela kecil.
    public static void lihatFoto(Component induk, String path) {
        if (path == null || path.trim().isEmpty()) { info(induk, "Laporan ini tidak memiliki foto."); return; }
        java.io.File berkas = new java.io.File(path.trim());
        if (!berkas.isFile()) { info(induk, "File foto tidak ditemukan:\n" + path); return; }
        try {
            java.awt.image.BufferedImage gambar = javax.imageio.ImageIO.read(berkas);
            if (gambar == null) { info(induk, "File ini bukan gambar yang bisa dibuka (gunakan JPG atau PNG)."); return; }
            double skala = Math.min(1.0, 600.0 / Math.max(gambar.getWidth(), gambar.getHeight()));
            java.awt.Image kecil = gambar.getScaledInstance(
                    Math.max(1, (int) (gambar.getWidth() * skala)),
                    Math.max(1, (int) (gambar.getHeight() * skala)), java.awt.Image.SCALE_SMOOTH);
            JOptionPane.showMessageDialog(induk, new JLabel(new javax.swing.ImageIcon(kecil)), "Foto barang", JOptionPane.PLAIN_MESSAGE);
        } catch (java.io.IOException e) {
            info(induk, "Foto tidak dapat dibaca: " + e.getMessage());
        }
    }

    public static JScrollPane gulung(JComponent isi) {
        JScrollPane sp = new JScrollPane(isi);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        sp.getViewport().setBackground(java.awt.Color.WHITE);
        return sp;
    }

    // ---------------------------------------------------------------- dialog
    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void galat(Component induk, Exception e) {
        JOptionPane.showMessageDialog(induk, e.getMessage(), "Tidak dapat diproses", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void tampilRiwayat(Component induk, int idLaporan) {
        jalankan(induk, () -> {
            StringBuilder sb = new StringBuilder();
            for (Riwayat r : new RiwayatService().getRiwayatLaporan(idLaporan)) {
                sb.append('[').append(r.getWaktuUbah().format(FORMAT_WAKTU)).append("] ")
                  .append(r.getDeskripsiPerubahan()).append('\n');
            }
            if (sb.length() == 0) sb.append("Belum ada riwayat.");
            JTextArea area = new JTextArea(sb.toString(), 12, 60);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(induk, new JScrollPane(area), "Riwayat laporan #" + idLaporan,
                    JOptionPane.PLAIN_MESSAGE);
        });
    }

    // ---------------------------------------------------------------- tanggal
    public static LocalDateTime parseWaktu(String teks) throws ValidasiException {
        try {
            return LocalDateTime.parse(teks.trim(), FORMAT_WAKTU);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ValidasiException("Format waktu harus yyyy-MM-dd HH:mm, contoh 2026-11-20 09:30");
        }
    }

    // Kosong berarti tidak difilter (null).
    public static LocalDate parseTanggal(String teks) throws ValidasiException {
        if (teks == null || teks.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(teks.trim(), FORMAT_TANGGAL);
        } catch (DateTimeParseException e) {
            throw new ValidasiException("Format tanggal harus yyyy-MM-dd, contoh 2026-11-20");
        }
    }

    // ---------------------------------------------------------------- tata letak
    // Menempelkan komponen di bagian atas agar tidak melebar memenuhi tinggi panel induk.
    public static JPanel rataAtas(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    // Panel formulir sederhana: label di kiri, isian di kanan.
    public static class FormPanel extends JPanel {
        private int baris = 0;

        public FormPanel() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        public void tambah(String label, JComponent isi) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = baris++;
            c.insets = new Insets(5, 4, 5, 10);
            c.anchor = GridBagConstraints.NORTHWEST;
            c.gridx = 0;
            JLabel l = new JLabel(label);
            l.setFont(Tema.HURUF_TEBAL);
            l.setForeground(Tema.TEAL_GELAP);
            add(l, c);
            c.gridx = 1;
            c.weightx = 1;
            c.insets = new Insets(5, 0, 5, 4);
            c.fill = GridBagConstraints.HORIZONTAL;
            add(isi, c);
        }

        public void tambahBaris(JComponent isi) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = baris++;
            c.gridx = 0;
            c.gridwidth = 2;
            c.insets = new Insets(10, 4, 4, 4);
            c.anchor = GridBagConstraints.WEST;
            add(isi, c);
        }

        public void isiSisa() {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = baris;
            c.weighty = 1;
            add(new JLabel(), c);
        }
    }
}
