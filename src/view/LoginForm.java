package view;

import model.Admin;
import model.Pelapor;
import model.Petugas;
import model.User;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private final AuthService authService;

    private final JTextField txtEmail = new JTextField(20);
    private final JPasswordField pfPassword = new JPasswordField(20);
    private final JButton btnLogin = new JButton("Login");
    private final JLabel lblPesan = new JLabel(" ");

    public LoginForm() {
        this(new AuthService());
    }

    // Semua form memakai satu AuthService yang sama agar data pengguna aktif tidak hilang.
    public LoginForm(AuthService authService) {
        this.authService = authService;
        siapkanTampilan();
    }

    private void siapkanTampilan() {
        setTitle("Login - Sistem Barang Hilang dan Temuan Kampus");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel lblJudul = new JLabel("Login");
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 22f));
        lblPesan.setForeground(Color.RED);

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        pnlForm.add(lblJudul, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        pnlForm.add(new JLabel("Email"), gbc);
        gbc.gridx = 1;
        pnlForm.add(txtEmail, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        pnlForm.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        pnlForm.add(pfPassword, gbc);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        pnlForm.add(lblPesan, gbc);

        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        pnlForm.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin); // tekan Enter = klik Login

        setContentPane(pnlForm);
        pack();
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        String email = txtEmail.getText().trim();
        String password = new String(pfPassword.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            tampilkanPesan("Email dan password wajib diisi.");
            return;
        }

        User pengguna = authService.login(email, password);
        if (pengguna == null) {
            tampilkanPesan("Email atau password salah.");
            pfPassword.setText("");
            return;
        }
        bukaDashboard(pengguna);
    }

    // Dashboard dipilih sesuai jenis pengguna (Admin, Petugas, atau Pelapor).
    private void bukaDashboard(User pengguna) {
        if (pengguna instanceof Admin) {
            new DashboardAdmin(authService).setVisible(true);
        } else if (pengguna instanceof Petugas) {
            new DashboardPetugas(authService).setVisible(true);
        } else if (pengguna instanceof Pelapor) {
            new DashboardPelapor(authService).setVisible(true);
        } else {
            authService.logout();
            tampilkanPesan("Peran pengguna tidak dikenali.");
            return;
        }
        dispose();
    }

    private void tampilkanPesan(String pesan) {
        lblPesan.setText(pesan);
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}