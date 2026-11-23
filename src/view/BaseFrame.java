package view;

import model.User;
import service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

// Kerangka jendela utama untuk semua peran: bilah judul, menu di sisi kiri, dan area halaman.
public abstract class BaseFrame extends JFrame {

    protected final AuthService auth;
    protected final User user;

    private final CardLayout susunan = new CardLayout();
    private final JPanel area = new JPanel(susunan);
    private final JPanel menu = new JPanel();
    private final List<ItemMenu> daftarMenu = new ArrayList<>();
    private final List<Halaman> daftarHalaman = new ArrayList<>();

    protected BaseFrame(String peran, User user, AuthService auth) {
        super("Sistem Barang Hilang dan Temuan Kampus - " + peran);
        this.user = user;
        this.auth = auth;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);

        getContentPane().setBackground(Tema.LATAR);
        add(buatHeader(peran), BorderLayout.NORTH);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.TEAL_GELAP);
        menu.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBackground(Tema.TEAL_GELAP);
        kiri.setPreferredSize(new Dimension(220, 0));
        kiri.add(menu, BorderLayout.NORTH);
        add(kiri, BorderLayout.WEST);

        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        add(area, BorderLayout.CENTER);
    }

    private JPanel buatHeader(String peran) {
        JPanel h = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setPaint(new GradientPaint(0, 0, Tema.TEAL_GELAP, getWidth(), 0, Tema.TEAL_TERANG));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Tema.AMBER);
                g.fillRect(0, getHeight() - 3, getWidth(), 3);
                g.dispose();
            }
        };
        h.setPreferredSize(new Dimension(0, 66));
        h.setBorder(BorderFactory.createEmptyBorder(0, 18, 3, 18));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.setOpaque(false);
        kiri.add(new Lencana());
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel judul = new JLabel("Barang Hilang dan Temuan Kampus");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Panel " + peran);
        sub.setFont(Tema.HURUF_KECIL);
        sub.setForeground(Tema.AMBER_PUDAR);
        teks.add(Box.createVerticalGlue());
        teks.add(judul);
        teks.add(sub);
        teks.add(Box.createVerticalGlue());
        kiri.add(teks);
        h.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        kanan.setOpaque(false);
        JLabel nama = new JLabel(user.getNama());
        nama.setFont(Tema.HURUF_TEBAL);
        nama.setForeground(Color.WHITE);
        kanan.add(nama);
        JButton logout = Tema.aksen("Logout", e -> logout());
        kanan.add(logout);
        h.add(kanan, BorderLayout.EAST);
        return h;
    }

    // Menambah satu menu beserta halamannya.
    protected void tambahMenu(String label, Halaman halaman) {
        JPanel wadah = new JPanel(new BorderLayout(0, 14));
        wadah.setOpaque(false);
        JPanel kepala = new JPanel();
        kepala.setOpaque(false);
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));
        JLabel j = Tema.judul(halaman.judul());
        j.setAlignmentX(LEFT_ALIGNMENT);
        kepala.add(j);
        if (!halaman.subjudul().isEmpty()) {
            JLabel s = Tema.subjudul(halaman.subjudul());
            s.setAlignmentX(LEFT_ALIGNMENT);
            kepala.add(Box.createVerticalStrut(2));
            kepala.add(s);
        }
        wadah.add(kepala, BorderLayout.NORTH);
        wadah.add(halaman, BorderLayout.CENTER);

        int indeks = daftarHalaman.size();
        daftarHalaman.add(halaman);
        area.add(wadah, "h" + indeks);

        ItemMenu item = new ItemMenu(label);
        item.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { buka(indeks); }
        });
        daftarMenu.add(item);
        menu.add(item);
    }

    public void buka(int indeks) {
        for (int i = 0; i < daftarMenu.size(); i++) daftarMenu.get(i).setAktif(i == indeks);
        Referensi.bersihkan();
        daftarHalaman.get(indeks).refresh();
        susunan.show(area, "h" + indeks);
    }

    // Memilih halaman pertama; dipanggil subclass setelah semua menu ditambahkan.
    public void mulai() {
        if (!daftarHalaman.isEmpty()) buka(0);
    }

    private void logout() {
        auth.logout();
        dispose();
        new LoginForm().setVisible(true);
    }

    // Lencana bulat amber di sudut kiri atas.
    private static final class Lencana extends JPanel {
        Lencana() {
            setOpaque(false);
            setPreferredSize(new Dimension(42, 42));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Tema.AMBER);
            g.fillOval(2, 8, 38, 38 - 4);
            g.setColor(Tema.TEAL_GELAP);
            g.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g.drawString("BH", 11, 31);
            g.dispose();
        }
    }

    // Satu baris menu di sisi kiri.
    private static final class ItemMenu extends JPanel {
        private final JLabel teks;
        private boolean aktif, sorot;

        ItemMenu(String label) {
            super(new BorderLayout());
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(220, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            teks = new JLabel(label);
            teks.setFont(Tema.HURUF_TEBAL.deriveFont(14f));
            teks.setForeground(new Color(0xD5ECEA));
            teks.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 8));
            add(teks, BorderLayout.CENTER);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { sorot = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { sorot = false; repaint(); }
            });
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            teks.setForeground(aktif ? Color.WHITE : new Color(0xD5ECEA));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (aktif) {
                g.setColor(Tema.TEAL);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Tema.AMBER);
                g.fillRect(0, 0, 5, getHeight());
            } else if (sorot) {
                g.setColor(new Color(0x0D5C60));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            super.paintComponent(g);
        }
    }
}
