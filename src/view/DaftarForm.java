package view;

import exception.ValidasiException;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

// Form pendaftaran akun Pelapor
public class DaftarForm extends JDialog {

    private final AuthService auth;

    private final JTextField txtNama = Tema.isian(new JTextField(22));
    private final JTextField txtEmail = Tema.isian(new JTextField(22));
    private final JTextField txtNoIdentitas = Tema.isian(new JTextField(22));
    private final JTextField txtNoTelepon = Tema.isian(new JTextField(22));

    private final JPasswordField txtPassword = Tema.isian(new JPasswordField(22));
    private final JPasswordField txtUlangi = Tema.isian(new JPasswordField(22));

    private final JComboBox<String> pilihPertanyaan =
            new JComboBox<>(daftarPertanyaan());

    private final JTextField txtJawaban = Tema.isian(new JTextField(22));
    private final JLabel pesan = new JLabel(" ");

    private String emailTerdaftar;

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

        JLabel sub = Tema.subjudul(
                "Untuk mahasiswa, dosen, dan tenaga kependidikan"
        );
        sub.setAlignmentX(LEFT_ALIGNMENT);

        p.add(judul);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(18));

        tambah(p, "Nama lengkap", txtNama);
        tambah(p, "Email", txtEmail);
        tambah(p, "NIM / NIP / NIK", txtNoIdentitas);
        tambah(p, "No. telepon (opsional)", txtNoTelepon);
        tambah(p, "Password (minimal 8 karakter)", txtPassword);
        tambah(p, "Ulangi password", txtUlangi);

        pilihPertanyaan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pilihPertanyaan.setBackground(Color.WHITE);
        pilihPertanyaan.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        tambah(p, "Pertanyaan keamanan", pilihPertanyaan);
        tambah(p, "Jawaban keamanan", txtJawaban);

        JLabel info = new JLabel(
                "<html>Ingat jawaban ini untuk mengatur ulang password.</html>"
        );
        info.setFont(Tema.HURUF_KECIL);
        info.setForeground(Color.GRAY);
        info.setAlignmentX(LEFT_ALIGNMENT);

        p.add(info);
        p.add(Box.createVerticalStrut(12));

        pesan.setForeground(Tema.BAHAYA);
        pesan.setFont(Tema.HURUF_KECIL);
        pesan.setAlignmentX(LEFT_ALIGNMENT);

        p.add(pesan);
        p.add(Box.createVerticalStrut(8));

        JButton daftar = Tema.utama("Daftar", e -> daftar());
        daftar.setAlignmentX(LEFT_ALIGNMENT);
        daftar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        p.add(daftar);
        p.add(Box.createVerticalStrut(8));

        JButton batal = Tema.sekunder("Batal", e -> dispose());
        batal.setAlignmentX(LEFT_ALIGNMENT);
        batal.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        p.add(batal);

        getRootPane().setDefaultButton(daftar);

        JScrollPane gulir = new JScrollPane(p);
        gulir.setBorder(null);
        gulir.getVerticalScrollBar().setUnitIncrement(16);

        add(gulir);

        // Tinggi dialog mengikuti isi form, dibatasi tinggi layar. Scrollbar hanya muncul
        // jika layar memang lebih pendek dari form.
        gulir.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        int tinggiIsi = p.getPreferredSize().height + 40;
        int tinggiLayar = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds().height;

        setSize(480, Math.min(tinggiIsi, tinggiLayar - 20));
        setLocationRelativeTo(induk);
    }

    // Pilihan pertanyaan diambil dari AuthService agar sama dengan yang dipakai di sana.
    private static String[] daftarPertanyaan() {
        String[] sumber = AuthService.PERTANYAAN_KEAMANAN;
        String[] hasil = new String[sumber.length + 1];

        hasil[0] = "Pilih pertanyaan keamanan";
        System.arraycopy(sumber, 0, hasil, 1, sumber.length);

        return hasil;
    }

    private void tambah(JPanel p, String teks, JComponent isian) {
        JLabel label = Tema.label(teks);

        label.setAlignmentX(LEFT_ALIGNMENT);
        isian.setAlignmentX(LEFT_ALIGNMENT);
        isian.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        p.add(label);
        p.add(Box.createVerticalStrut(5));
        p.add(isian);
        p.add(Box.createVerticalStrut(12));
    }

    private void daftar() {

        if (pilihPertanyaan.getSelectedIndex() == 0) {
            pesan.setText("Pilih pertanyaan keamanan terlebih dahulu.");
            return;
        }

        String jawaban = txtJawaban.getText().trim();

        if (jawaban.isEmpty()) {
            pesan.setText("Jawaban keamanan wajib diisi.");
            return;
        }

        String pertanyaan = (String) pilihPertanyaan.getSelectedItem();

        String[] galat = new String[1];

        boolean berjalan = UiUtil.jalankan(this, () -> {
            try {
                auth.daftarPelapor(
                        txtNama.getText(),
                        txtEmail.getText(),
                        txtNoIdentitas.getText(),
                        txtNoTelepon.getText(),
                        new String(txtPassword.getPassword()),
                        new String(txtUlangi.getPassword()),
                        pertanyaan,
                        jawaban
                );
            } catch (ValidasiException e) {
                galat[0] = e.getMessage();
            }
        });

        if (!berjalan) {
            return;
        }

        if (galat[0] != null) {
            pesan.setText(galat[0]);
            return;
        }

        emailTerdaftar = txtEmail.getText().trim().toLowerCase();

        JOptionPane.showMessageDialog(
                this,
                "Akun berhasil dibuat. Silakan masuk dengan email dan password Anda.",
                "Pendaftaran berhasil",
                JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
    }

    public String getEmailTerdaftar() {
        return emailTerdaftar;
    }
}