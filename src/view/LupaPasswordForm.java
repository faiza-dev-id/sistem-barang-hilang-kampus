package view;

import exception.ValidasiException;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LupaPasswordForm extends JDialog {

    private final AuthService auth;

    private final JTextField txtEmail = Tema.isian(new JTextField(25));
    private final JTextField txtNoIdentitas = Tema.isian(new JTextField(25));
    private final JPasswordField txtPasswordBaru =
            Tema.isian(new JPasswordField(25));
    private final JPasswordField txtUlangi =
            Tema.isian(new JPasswordField(25));

    private final JLabel pesan = new JLabel(" ");

    private final JPanel panelPassword = new JPanel();

    private String emailTerverifikasi;
    private String identitasTerverifikasi;

    private JButton btnVerifikasi;

    public LupaPasswordForm(JFrame induk, AuthService auth) {
        super(induk, "Lupa Password - " + Tema.NAMA_PENDEK, true);
        this.auth = auth;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel utama = new JPanel();
        utama.setBackground(Color.WHITE);
        utama.setLayout(new BoxLayout(utama, BoxLayout.Y_AXIS));
        utama.setBorder(BorderFactory.createEmptyBorder(28, 35, 28, 35));

        JLabel judul = new JLabel("Lupa Password?");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 25));
        judul.setForeground(Tema.TEAL_GELAP);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subjudul = Tema.subjudul(
                "Verifikasi email dan NIM/NIP/NIK untuk membuat password baru."
        );
        subjudul.setAlignmentX(LEFT_ALIGNMENT);

        utama.add(judul);
        utama.add(Box.createVerticalStrut(6));
        utama.add(subjudul);
        utama.add(Box.createVerticalStrut(22));

        tambahIsian(utama, "Email akun", txtEmail);
        tambahIsian(utama, "NIM / NIP / NIK", txtNoIdentitas);

        btnVerifikasi = Tema.utama(
                "Verifikasi Identitas",
                e -> verifikasi()
        );
        aturTombol(btnVerifikasi);
        utama.add(btnVerifikasi);

        JLabel info = Tema.subjudul(
                "Akun tanpa nomor identitas dapat meminta bantuan reset kepada Admin."
        );
        info.setAlignmentX(LEFT_ALIGNMENT);
        utama.add(Box.createVerticalStrut(8));
        utama.add(info);

        panelPassword.setOpaque(false);
        panelPassword.setLayout(
                new BoxLayout(panelPassword, BoxLayout.Y_AXIS)
        );
        panelPassword.setAlignmentX(LEFT_ALIGNMENT);

        panelPassword.add(Box.createVerticalStrut(18));

        tambahIsian(
                panelPassword,
                "Password baru (minimal 8 karakter)",
                txtPasswordBaru
        );
        tambahIsian(
                panelPassword,
                "Ulangi password baru",
                txtUlangi
        );

        JButton btnSimpan = Tema.utama(
                "Simpan Password Baru",
                e -> simpanPassword()
        );
        aturTombol(btnSimpan);
        panelPassword.add(btnSimpan);

        panelPassword.setVisible(false);
        utama.add(panelPassword);

        utama.add(Box.createVerticalStrut(15));

        pesan.setFont(Tema.HURUF_KECIL);
        pesan.setForeground(Tema.BAHAYA);
        pesan.setAlignmentX(LEFT_ALIGNMENT);
        utama.add(pesan);

        utama.add(Box.createVerticalStrut(12));

        JButton btnKembali = Tema.sekunder(
                "Kembali ke Login",
                e -> dispose()
        );
        aturTombol(btnKembali);
        utama.add(btnKembali);

        JScrollPane scroll = new JScrollPane(utama);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll);
        setSize(510, 620);
        setLocationRelativeTo(induk);
    }

    private void tambahIsian(
            JPanel panel, String teks, JComponent isian) {

        JLabel label = Tema.label(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setAlignmentX(LEFT_ALIGNMENT);

        isian.setAlignmentX(LEFT_ALIGNMENT);
        isian.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(6));
        panel.add(isian);
        panel.add(Box.createVerticalStrut(13));
    }

    private void aturTombol(JButton tombol) {
        tombol.setAlignmentX(LEFT_ALIGNMENT);
        tombol.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );
    }

    private void tampilkanPesan(String teks) {
        pesan.setForeground(Tema.BAHAYA);
        pesan.setText(teks);
    }

    private void segarkanTampilan() {
        revalidate();
        repaint();
    }

    private void verifikasi() {
        String email = txtEmail.getText().trim();
        String identitas = txtNoIdentitas.getText().trim();

        panelPassword.setVisible(false);
        emailTerverifikasi = null;
        identitasTerverifikasi = null;
        txtPasswordBaru.setText("");
        txtUlangi.setText("");

        if (email.isEmpty() || identitas.isEmpty()) {
            tampilkanPesan("Isi email dan nomor identitas terlebih dahulu.");
            segarkanTampilan();
            return;
        }

        boolean[] cocok = new boolean[1];
        String[] galat = new String[1];

        boolean berhasil = UiUtil.jalankan(this, () -> {
            try {
                cocok[0] = auth.verifikasiIdentitas(email, identitas);
            } catch (ValidasiException e) {
                galat[0] = e.getMessage();
            }
        });

        if (!berhasil) {
            return;
        }

        if (galat[0] != null) {
            tampilkanPesan(galat[0]);
            segarkanTampilan();
            return;
        }

        if (!cocok[0]) {
            tampilkanPesan("Email atau nomor identitas tidak sesuai.");
            segarkanTampilan();
            return;
        }

        emailTerverifikasi = email;
        identitasTerverifikasi = identitas;
        btnVerifikasi.setEnabled(false);
        txtEmail.setEditable(false);
        txtNoIdentitas.setEditable(false);

        pesan.setForeground(Tema.BERHASIL);
        pesan.setText("Identitas sesuai. Silakan buat password baru.");

        panelPassword.setVisible(true);
        segarkanTampilan();
    }

    private void simpanPassword() {
        if (emailTerverifikasi == null) {
            tampilkanPesan("Verifikasi identitas terlebih dahulu.");
            return;
        }

        String passwordBaru =
                new String(txtPasswordBaru.getPassword());
        String ulangi = new String(txtUlangi.getPassword());

        String[] galat = new String[1];

        boolean berhasil = UiUtil.jalankan(this, () -> {
            try {
                auth.resetPassword(
                        emailTerverifikasi,
                        identitasTerverifikasi,
                        passwordBaru,
                        ulangi
                );
            } catch (ValidasiException e) {
                galat[0] = e.getMessage();
            }
        });

        if (!berhasil) {
            return;
        }

        if (galat[0] != null) {
            tampilkanPesan(galat[0]);
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Password berhasil diubah!\nSilakan login dengan password baru.",
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
    }
}
