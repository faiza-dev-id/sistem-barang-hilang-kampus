
package view;

import model.Admin;
import model.Pelapor;
import model.Petugas;
import model.User;
import service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

// Halaman login dan akses ke pendaftaran serta lupa password.
public class LoginForm extends JFrame {

    private final AuthService auth = new AuthService();

    private final JTextField txtEmail =
            Tema.isian(new JTextField(22));

    private final JPasswordField txtPassword =
            Tema.isian(new JPasswordField(22));

    private final JLabel pesan = new JLabel(" ");

    public LoginForm() {
        super("Login - " + Tema.NAMA_APLIKASI);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        add(buatSisiKiri());
        add(buatSisiKanan());

        setSize(880, 530);
        setLocationRelativeTo(null);
    }

    private JPanel buatSisiKiri() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();

                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int w = getWidth();
                int h = getHeight();

                g.setPaint(new GradientPaint(
                        0, 0, Tema.TEAL_GELAP,
                        0, h, Tema.TEAL_TERANG
                ));
                g.fillRect(0, 0, w, h);

                g.setColor(new Color(255, 255, 255, 10));
                g.setStroke(new BasicStroke(0.5f));

                for (int x = -h; x < w; x += 16) {
                    g.drawLine(x, h, x + h, 0);
                }

                int r = 135;
                int gagang = 95;

                double sudut = Math.toRadians(45);
                double cos = Math.cos(sudut);
                double sin = Math.sin(sudut);

                int pangkal = r + 6;
                int ujung = pangkal + gagang;
                int tengahGagang = pangkal + gagang / 2;

                int cx = (int) (w - tengahGagang * cos);
                int cy = (int) (h - 24 - ujung * sin);

                g.setColor(new Color(255, 255, 255, 14));
                g.fillOval(cx - r, cy - r, 2 * r, 2 * r);

                g.setColor(new Color(255, 255, 255, 45));
                g.setStroke(new BasicStroke(14f));
                g.drawOval(cx - r, cy - r, 2 * r, 2 * r);

                g.setStroke(new BasicStroke(
                        28f,
                        BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_ROUND
                ));

                g.drawLine(
                        (int) (cx + pangkal * cos),
                        (int) (cy + pangkal * sin),
                        (int) (cx + ujung * cos),
                        (int) (cy + ujung * sin)
                );

                g.setColor(Tema.AMBER);
                g.fillRect(0, 0, 6, h);
                g.fillRoundRect(48, 124, 145, 6, 6, 6);
                g.fillRoundRect(196, 124, 30, 6, 6, 6);
                g.fillRoundRect(230, 124, 10, 6, 6, 6);

                g.dispose();
            }
        };

        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(
                BorderFactory.createEmptyBorder(48, 48, 48, 40)
        );

        JLabel a = new JLabel(Tema.NAMA_PENDEK);
        a.setFont(new Font("Segoe UI", Font.BOLD, 33));
        a.setForeground(Tema.AMBER_PUDAR);

        JLabel b = new JLabel(
                "<html>Sistem Informasi Barang Hilang<br>dan Temuan Kampus</html>"
        );
        b.setFont(new Font("Segoe UI", Font.BOLD, 17));
        b.setForeground(Color.WHITE);

        JLabel c = new JLabel(
                "<html>Laporkan, cari, dan klaim barang yang hilang"
                        + "<br>atau ditemukan di lingkungan Fasilkom-TI USU"
                        + "<br>dengan proses yang tercatat dan dapat ditelusuri.</html>"
        );

        c.setFont(Tema.HURUF.deriveFont(13f));
        c.setForeground(new Color(0xD5ECEA));

        p.add(Box.createVerticalStrut(30));
        p.add(a);
        p.add(Box.createVerticalStrut(15));
        p.add(b);
        p.add(Box.createVerticalStrut(40));
        p.add(c);

        return p;
    }

    private JPanel buatSisiKanan() {
        JPanel p = new JPanel();

        p.setBackground(Color.WHITE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(
                BorderFactory.createEmptyBorder(52, 52, 30, 52)
        );

        JLabel judul = new JLabel("Masuk");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 28));
        judul.setForeground(Tema.TEAL_GELAP);

        JLabel sub = Tema.subjudul(
                "Masuk dengan akun Anda, atau daftar sebagai Pelapor"
        );

        p.add(judul);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(24));

        p.add(Tema.label("Email"));
        p.add(Box.createVerticalStrut(5));
        p.add(rata(txtEmail));

        p.add(Box.createVerticalStrut(14));
        p.add(Tema.label("Password"));
        p.add(Box.createVerticalStrut(5));
        p.add(rata(txtPassword));

        p.add(Box.createVerticalStrut(6));

        pesan.setForeground(Tema.BAHAYA);
        pesan.setFont(Tema.HURUF_KECIL);
        p.add(pesan);

        p.add(Box.createVerticalStrut(8));

        JButton masuk = Tema.utama("Masuk", e -> login());
        masuk.setAlignmentX(LEFT_ALIGNMENT);
        masuk.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        p.add(masuk);
        getRootPane().setDefaultButton(masuk);

        p.add(Box.createVerticalStrut(10));

        // Tombol lupa password
        JButton lupa = new JButton("Lupa Password?");
        lupa.setFont(Tema.HURUF_KECIL);
        lupa.setForeground(Tema.TEAL_GELAP);
        lupa.setBackground(Color.WHITE);
        lupa.setBorderPainted(false);
        lupa.setContentAreaFilled(false);
        lupa.setFocusPainted(false);
        lupa.setCursor(
                new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
        );
        lupa.setAlignmentX(LEFT_ALIGNMENT);
        lupa.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 30)
        );

        lupa.addActionListener(e -> bukaLupaPassword());
        p.add(lupa);

        p.add(Box.createVerticalStrut(12));

        JPanel barisDaftar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        barisDaftar.setOpaque(false);
        barisDaftar.setAlignmentX(LEFT_ALIGNMENT);
        barisDaftar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 30)
        );

        JLabel belum = new JLabel("Belum punya akun?  ");
        belum.setFont(Tema.HURUF_KECIL);
        belum.setForeground(Tema.TEKS_REDUP);

        barisDaftar.add(belum);
        barisDaftar.add(
                Tema.sekunder(
                        "Daftar sebagai Pelapor",
                        e -> bukaDaftar()
                )
        );

        p.add(barisDaftar);
        p.add(Box.createVerticalGlue());

        return p;
    }

    private javax.swing.JComponent rata(
            javax.swing.JComponent c) {

        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        return c;
    }

    private void bukaLupaPassword() {
        LupaPasswordForm form = new LupaPasswordForm(this, auth);
        form.setVisible(true);

        txtPassword.setText("");
        pesan.setText(" ");
    }

    private void bukaDaftar() {
        DaftarForm form = new DaftarForm(this, auth);
        form.setVisible(true);

        String email = form.getEmailTerdaftar();

        if (email != null) {
            txtEmail.setText(email);
            txtPassword.setText("");

            pesan.setForeground(Tema.TEAL_GELAP);
            pesan.setText("Akun dibuat. Silakan masuk.");

            txtPassword.requestFocusInWindow();
        }
    }

    private void login() {
        User[] hasil = new User[1];

        if (!UiUtil.jalankan(this, () ->
                hasil[0] = auth.login(
                        txtEmail.getText(),
                        new String(txtPassword.getPassword())
                )
        )) {
            return;
        }

        User user = hasil[0];

        if (user == null) {
            pesan.setForeground(Tema.BAHAYA);
            pesan.setText("Email atau password salah.");
            txtPassword.setText("");
            return;
        }

        BaseFrame frame;

        if (user instanceof Admin) {
            frame = new AdminFrame((Admin) user, auth);

        } else if (user instanceof Petugas) {
            frame = new PetugasFrame((Petugas) user, auth);

        } else if (user instanceof Pelapor) {
            frame = new PelaporFrame((Pelapor) user, auth);

        } else {
            pesan.setForeground(Tema.BAHAYA);
            pesan.setText("Jenis akun tidak dikenali.");
            return;
        }

        dispose();
        frame.setVisible(true);
    }
}
