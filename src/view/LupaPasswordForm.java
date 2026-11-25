
package view;

import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LupaPasswordForm extends JDialog {

    private final AuthService auth;

    private final JTextField txtEmail = Tema.isian(new JTextField(25));
    private final JTextField txtJawaban = Tema.isian(new JTextField(25));
    private final JPasswordField txtPasswordBaru =
            Tema.isian(new JPasswordField(25));
    private final JPasswordField txtUlangi =
            Tema.isian(new JPasswordField(25));

    private final JLabel lblPertanyaan = new JLabel(" ");
    private final JLabel pesan = new JLabel(" ");

    private final JPanel panelJawaban = new JPanel();
    private final JPanel panelPassword = new JPanel();

    private int percobaan = 0;
    private long batasWaktu = 0;
    private String emailDiperiksa;

    public LupaPasswordForm(JFrame induk, AuthService auth) {
        super(induk, "Lupa Password", true);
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
                "Pulihkan akun dengan pertanyaan keamanan."
        );
        subjudul.setAlignmentX(LEFT_ALIGNMENT);

        utama.add(judul);
        utama.add(Box.createVerticalStrut(6));
        utama.add(subjudul);
        utama.add(Box.createVerticalStrut(22));

        tambahIsian(utama, "Email akun", txtEmail);

        JButton btnCari = Tema.utama(
                "Cari Pertanyaan Keamanan",
                e -> cariPertanyaan()
        );
        aturTombol(btnCari);
        utama.add(btnCari);

        utama.add(Box.createVerticalStrut(15));

        panelJawaban.setOpaque(false);
        panelJawaban.setLayout(
                new BoxLayout(panelJawaban, BoxLayout.Y_AXIS)
        );
        panelJawaban.setAlignmentX(LEFT_ALIGNMENT);

        JLabel labelPertanyaan = Tema.label("Pertanyaan keamanan");
        labelPertanyaan.setAlignmentX(LEFT_ALIGNMENT);

        lblPertanyaan.setFont(Tema.HURUF);
        lblPertanyaan.setForeground(Tema.TEAL_GELAP);
        lblPertanyaan.setAlignmentX(LEFT_ALIGNMENT);

        panelJawaban.add(labelPertanyaan);
        panelJawaban.add(Box.createVerticalStrut(6));
        panelJawaban.add(lblPertanyaan);
        panelJawaban.add(Box.createVerticalStrut(14));

        tambahIsian(panelJawaban, "Jawaban keamanan", txtJawaban);

        JButton btnPeriksa = Tema.sekunder(
                "Periksa Jawaban",
                e -> periksaJawaban()
        );
        aturTombol(btnPeriksa);
        panelJawaban.add(btnPeriksa);

        panelJawaban.setVisible(false);
        utama.add(panelJawaban);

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
        setSize(510, 650);
        setLocationRelativeTo(induk);
    }

    private void tambahIsian(
            JPanel panel, String teks, JComponent isian) {

        JLabel label = Tema.label(teks);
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

    private boolean sedangDibatasi() {
        if (System.currentTimeMillis() < batasWaktu) {
            tampilkanPesan(
                    "Terlalu banyak percobaan. Coba lagi dalam 5 menit."
            );
            return true;
        }
        return false;
    }

    private void catatKesalahan() {
        percobaan++;

        if (percobaan >= 5) {
            batasWaktu = System.currentTimeMillis() + 300000;
            percobaan = 0;
            tampilkanPesan(
                    "Terlalu banyak percobaan. Tunggu 5 menit."
            );
        } else {
            tampilkanPesan("Jawaban keamanan tidak sesuai.");
        }
    }

    private void cariPertanyaan() {
        String email = txtEmail.getText().trim();

        panelJawaban.setVisible(false);
        panelPassword.setVisible(false);
        emailDiperiksa = null;
        txtJawaban.setText("");
        txtPasswordBaru.setText("");
        txtUlangi.setText("");

        if (email.isEmpty()) {
            tampilkanPesan("Masukkan email terlebih dahulu.");
            segarkanTampilan();
            return;
        }

        if (sedangDibatasi()) {
            return;
        }

        String[] pertanyaan = new String[1];

        boolean berhasil = UiUtil.jalankan(
                this,
                () -> pertanyaan[0] =
                        auth.ambilPertanyaanKeamanan(email)
        );

        if (!berhasil) {
            return;
        }

        if (pertanyaan[0] == null ||
                pertanyaan[0].trim().isEmpty()) {
            tampilkanPesan(
                    "Email tidak ditemukan atau belum memiliki pertanyaan keamanan."
            );
            segarkanTampilan();
            return;
        }

        emailDiperiksa = email;
        lblPertanyaan.setText(
                "<html>" + pertanyaan[0] + "</html>"
        );

        pesan.setText(" ");
        panelJawaban.setVisible(true);
        segarkanTampilan();
    }

    private void periksaJawaban() {
        if (sedangDibatasi()) {
            return;
        }

        String jawaban = txtJawaban.getText().trim();

        if (emailDiperiksa == null || jawaban.isEmpty()) {
            tampilkanPesan("Isi jawaban keamanan terlebih dahulu.");
            return;
        }

        boolean[] cocok = new boolean[1];

        boolean berhasil = UiUtil.jalankan(
                this,
                () -> cocok[0] = auth.periksaJawabanKeamanan(
                        emailDiperiksa, jawaban
                )
        );

        if (!berhasil) {
            return;
        }

        if (!cocok[0]) {
            catatKesalahan();
            return;
        }

        pesan.setForeground(Tema.TEAL_GELAP);
        pesan.setText("Jawaban benar. Silakan buat password baru.");

        panelPassword.setVisible(true);
        segarkanTampilan();
    }

    private void simpanPassword() {
        if (sedangDibatasi()) {
            return;
        }

        if (emailDiperiksa == null) {
            tampilkanPesan("Cari pertanyaan keamanan terlebih dahulu.");
            return;
        }

        String jawaban = txtJawaban.getText().trim();
        String passwordBaru =
                new String(txtPasswordBaru.getPassword());
        String ulangi = new String(txtUlangi.getPassword());

        String[] hasil = new String[1];

        boolean berhasil = UiUtil.jalankan(
                this,
                () -> hasil[0] = auth.resetPassword(
                        emailDiperiksa,
                        jawaban,
                        passwordBaru,
                        ulangi
                )
        );

        if (!berhasil) {
            return;
        }

        if (hasil[0] != null) {
            if (hasil[0].contains("jawaban salah")) {
                catatKesalahan();
            } else {
                tampilkanPesan(hasil[0]);
            }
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
