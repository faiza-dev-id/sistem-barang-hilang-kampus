package view;

import model.User;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

// Kerangka bersama semua dashboard (inheritance): header, daftar menu, dan tombol logout.
public abstract class DashboardBase extends JFrame {

    protected final AuthService authService;
    private final JPanel pnlMenu = new JPanel(new GridLayout(0, 1, 0, 10));

    protected DashboardBase(AuthService authService, String judul) {
        this.authService = authService;

        setTitle(judul);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 560);
        setLocationRelativeTo(null);

        User pengguna = authService.getPenggunaAktif();
        String namaPengguna = (pengguna != null) ? pengguna.getNama() : "-";

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 20f));
        JLabel lblSapaan = new JLabel("Selamat datang, " + namaPengguna);

        JPanel pnlHeader = new JPanel(new GridLayout(2, 1, 0, 4));
        pnlHeader.add(lblJudul);
        pnlHeader.add(lblSapaan);

        JPanel pnlTengah = new JPanel(new BorderLayout());
        pnlTengah.add(pnlMenu, BorderLayout.NORTH);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> prosesLogout());

        JPanel pnlUtama = new JPanel(new BorderLayout(0, 15));
        pnlUtama.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        pnlUtama.add(pnlHeader, BorderLayout.NORTH);
        pnlUtama.add(pnlTengah, BorderLayout.CENTER);
        pnlUtama.add(btnLogout, BorderLayout.SOUTH);
        setContentPane(pnlUtama);
    }

    // Menambah satu tombol menu. 'aksi' dijalankan saat tombol diklik.
    protected void tambahMenu(String teks, Runnable aksi) {
        JButton btnMenu = new JButton(teks);
        btnMenu.addActionListener(e -> aksi.run());
        pnlMenu.add(btnMenu);
    }

    // Sementara, sampai form fiturnya dibuat.
    protected void tampilkanBelumTersedia(String namaFitur) {
        JOptionPane.showMessageDialog(this,
                "Fitur \"" + namaFitur + "\" belum dihubungkan.",
                "Belum tersedia", JOptionPane.INFORMATION_MESSAGE);
    }

    private void prosesLogout() {
        authService.logout();
        dispose();
        new LoginForm(authService).setVisible(true);
    }
}