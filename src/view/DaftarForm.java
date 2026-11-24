package view;

import service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

// Dialog pendaftaran akun Pelapor. Peran tidak bisa dipilih: akun baru selalu Pelapor.
public class DaftarForm extends JDialog {

    private final AuthService auth;
    private final JTextField txtNama = Tema.isian(new JTextField(22));
    private final JTextField txtEmail = Tema.isian(new JTextField(22));
    private final JTextField txtNoIdentitas = Tema.isian(new JTextField(22));
    private final JTextField txtNoTelepon = Tema.isian(new JTextField(22));
    private final JPasswordField txtPassword = Tema.isian(new JPasswordField(22));
    private final JPasswordField txtUlangi = Tema.isian(new JPasswordField(22));
    private final JLabel pesan = new JLabel(" ");

    private String emailTerdaftar; // terisi jika pendaftaran berhasil

    public DaftarForm(JFrame induk, AuthService auth) {
        super(induk, "Daftar Akun Pelapor", true);
        this.auth = auth;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(28, 44, 24, 44));

        JLabel judul = new JLabel("Buat Akun");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 26));
        judul.setForeground(Tema.TEAL_GELAP);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = Tema.subjudul("Untuk mahasiswa, dosen, dan tenaga kependidikan");
        sub.setAlignmentX(LEFT_ALIGNMENT);
        p.add(judul);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(18));

        tambah(p, "Nama lengkap", txtNama);
        tambah(p, "Email", txtEmail);
        tambah(p, "NIM / NIP / NIK", txtNoIdentitas);
        tambah(p, "No. telepon (opsional)", txtNoTelepon);
        tambah(p, "Password (minimal 6 karakter)", txtPassword);
        tambah(p, "Ulangi password", txtUlangi);

        pesan.setForeground(Tema.BAHAYA);
        pesan.setFont(Tema.HURUF_KECIL);
        pesan.setAlignmentX(LEFT_ALIGNMENT);
        p.add(pesan);
        p.add(Box.createVerticalStrut(8));

        JButton daftar = Tema.utama("Daftar", e -> daftar());
        daftar.setAlignmentX(LEFT_ALIGNMENT);
        daftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(daftar);
        p.add(Box.createVerticalStrut(8));
        JButton batal = Tema.sekunder("Batal", e -> dispose());
        batal.setAlignmentX(LEFT_ALIGNMENT);
        batal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(batal);
        getRootPane().setDefaultButton(daftar);

        JScrollPane gulir = new JScrollPane(p);
        gulir.setBorder(null);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        add(gulir);
        setSize(480, 700);
        setLocationRelativeTo(induk);
    }

    private void tambah(JPanel p, String teks, JComponent isian) {
        JLabel label = Tema.label(teks);
        label.setAlignmentX(LEFT_ALIGNMENT);
        isian.setAlignmentX(LEFT_ALIGNMENT);
        isian.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        p.add(label);
        p.add(Box.createVerticalStrut(5));
        p.add(isian);
        p.add(Box.createVerticalStrut(12));
    }

    private void daftar() {
        String[] galat = new String[1];
        boolean berjalan = UiUtil.jalankan(this, () -> galat[0] = auth.daftarPelapor(
                txtNama.getText(), txtEmail.getText(), txtNoIdentitas.getText(), txtNoTelepon.getText(),
                new String(txtPassword.getPassword()), new String(txtUlangi.getPassword())));
        if (!berjalan) {
            return; // kesalahan sistem/database sudah ditampilkan oleh UiUtil
        }
        if (galat[0] != null) {
            pesan.setText(galat[0]);
            return;
        }
        emailTerdaftar = txtEmail.getText().trim().toLowerCase();
        JOptionPane.showMessageDialog(this, "Akun berhasil dibuat. Silakan masuk dengan email dan password Anda.",
                "Pendaftaran berhasil", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    // Email akun yang baru dibuat, atau null jika dialog ditutup tanpa mendaftar.
    public String getEmailTerdaftar() { return emailTerdaftar; }
}
