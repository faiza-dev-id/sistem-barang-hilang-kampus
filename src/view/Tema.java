package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Warna, huruf, dan pembuat komponen bergaya seragam.
// Palet "teal dan amber": terinspirasi nuansa hijau-emas kampus, tetapi memakai warna sendiri
// (teal tua dan amber hangat), bukan warna resmi universitas.
public final class Tema {

    public static final String NAMA_PENDEK = "LostNFound";
    public static final String NAMA_APLIKASI =
            "LostNFound - Sistem Informasi Barang Hilang dan Temuan Kampus";

    public static final Color TEAL_GELAP = new Color(0x0A4A4D);
    public static final Color TEAL = new Color(0x0F6F75);
    public static final Color TEAL_TERANG = new Color(0x1C9A9F);
    public static final Color TEAL_PUDAR = new Color(0xE3F1F0);
    public static final Color AMBER = new Color(0xE8A23A);
    public static final Color AMBER_GELAP = new Color(0xC98621);
    public static final Color AMBER_PUDAR = new Color(0xFCEBC8);
    public static final Color LATAR = new Color(0xF2F6F5);
    public static final Color KARTU = Color.WHITE;
    public static final Color TEKS = new Color(0x1D2B2C);
    public static final Color TEKS_REDUP = new Color(0x62767A);
    public static final Color GARIS = new Color(0xD3E1E0);
    public static final Color BAHAYA = new Color(0xB5402F);
    public static final Color BERHASIL = new Color(0x2C7C58);

    public static final Font HURUF = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font HURUF_TEBAL = HURUF.deriveFont(Font.BOLD);
    public static final Font HURUF_JUDUL = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font HURUF_KECIL = HURUF.deriveFont(12f);

    private Tema() { }

    // Dipanggil sekali di Main sebelum jendela pertama dibuat.
    public static void terapkan() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // memakai tampilan bawaan
        }
        UIManager.put("nimbusBase", TEAL);
        UIManager.put("nimbusBlueGrey", new Color(0x7FA8AA));
        UIManager.put("nimbusFocus", AMBER);
        UIManager.put("nimbusSelectionBackground", TEAL);
        UIManager.put("control", LATAR);
        UIManager.put("text", TEKS);
        UIManager.put("Panel.background", LATAR);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEKS);
        UIManager.put("OptionPane.messageFont", HURUF);
        UIManager.put("OptionPane.buttonFont", HURUF_TEBAL);
        UIManager.put("Label.font", HURUF);
        UIManager.put("TextField.font", HURUF);
        UIManager.put("PasswordField.font", HURUF);
        UIManager.put("TextArea.font", HURUF);
        UIManager.put("ComboBox.font", HURUF);
        UIManager.put("RadioButton.font", HURUF);
        UIManager.put("CheckBox.font", HURUF);
        UIManager.put("Table.font", HURUF);
        UIManager.put("TableHeader.font", HURUF_TEBAL);
        UIManager.put("TitledBorder.font", HURUF_TEBAL);
        UIManager.put("TitledBorder.titleColor", TEAL_GELAP);
        UIManager.put("ToolTip.font", HURUF_KECIL);
    }

    // ---------------------------------------------------------------- tombol
    public enum Gaya { UTAMA, AKSEN, SEKUNDER, BAHAYA }

    public static JButton tombol(String teks, Gaya gaya, ActionListener aksi) {
        TombolWarna b = new TombolWarna(teks, gaya);
        if (aksi != null) b.addActionListener(aksi);
        return b;
    }

    public static JButton utama(String teks, ActionListener aksi) { return tombol(teks, Gaya.UTAMA, aksi); }
    public static JButton aksen(String teks, ActionListener aksi) { return tombol(teks, Gaya.AKSEN, aksi); }
    public static JButton sekunder(String teks, ActionListener aksi) { return tombol(teks, Gaya.SEKUNDER, aksi); }
    public static JButton bahaya(String teks, ActionListener aksi) { return tombol(teks, Gaya.BAHAYA, aksi); }

    // Tombol bersudut membulat dengan efek saat disorot dan ditekan.
    private static final class TombolWarna extends JButton {
        private final Gaya gaya;
        private boolean sorot, tekan;

        TombolWarna(String teks, Gaya gaya) {
            super(teks);
            this.gaya = gaya;
            setFont(HURUF_TEBAL);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sorot = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sorot = false; tekan = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { tekan = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { tekan = false; repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 36));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color isi, huruf, garis = null;
            switch (gaya) {
                case AKSEN:    isi = AMBER;  huruf = TEAL_GELAP; break;
                case BAHAYA:   isi = BAHAYA; huruf = Color.WHITE; break;
                case SEKUNDER: isi = Color.WHITE; huruf = TEAL; garis = TEAL; break;
                default:       isi = TEAL;   huruf = Color.WHITE;
            }
            if (!isEnabled()) {
                isi = new Color(0xDDE6E5); huruf = TEKS_REDUP; garis = null;
            } else if (tekan) {
                isi = isi.darker();
            } else if (sorot) {
                isi = (gaya == Gaya.SEKUNDER) ? TEAL_PUDAR : brighter(isi);
            }
            g.setColor(isi);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (garis != null) {
                g.setColor(garis);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(huruf);
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(getText(), x, y);
            g.dispose();
        }

        private static Color brighter(Color c) {
            return new Color(Math.min(255, c.getRed() + 22), Math.min(255, c.getGreen() + 22), Math.min(255, c.getBlue() + 22));
        }
    }

    // ---------------------------------------------------------------- isian dan label
    public static Border borderIsian() {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(5, 8, 5, 8));
    }

    public static <T extends JComponent> T isian(T komponen) {
        komponen.setBorder(borderIsian());
        komponen.setFont(HURUF);
        return komponen;
    }

    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(HURUF_JUDUL);
        l.setForeground(TEAL_GELAP);
        return l;
    }

    public static JLabel subjudul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(HURUF);
        l.setForeground(TEKS_REDUP);
        return l;
    }

    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(HURUF_TEBAL);
        l.setForeground(TEAL_GELAP);
        return l;
    }

    // ---------------------------------------------------------------- tabel
    public static void gayaTabel(JTable t) {
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(HURUF);
        t.setForeground(TEKS);
        t.setSelectionBackground(AMBER_PUDAR);
        t.setSelectionForeground(TEKS);
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 34));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean pilih, boolean fokus, int baris, int kolom) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tabel, nilai, false, false, baris, kolom);
                l.setBackground(TEAL);
                l.setForeground(Color.WHITE);
                l.setFont(HURUF_TEBAL);
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                l.setOpaque(true);
                return l;
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean pilih, boolean fokus, int baris, int kolom) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tabel, nilai, pilih, false, baris, kolom);
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                l.setOpaque(true);
                l.setBackground(pilih ? AMBER_PUDAR : (baris % 2 == 0 ? Color.WHITE : new Color(0xF0F7F6)));
                l.setForeground(TEKS);
                l.setToolTipText(nilai == null ? null : nilai.toString());
                return l;
            }
        });
    }
}
