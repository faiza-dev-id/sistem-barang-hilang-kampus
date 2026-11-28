import dao.SkemaDatabase;
import exception.SistemException;
import view.LoginForm;
import view.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Tema.terapkan();
        // Siapkan database lebih dulu (membuat database, tabel, dan data awal jika belum ada).
        try {
            SkemaDatabase.siapkan();
        } catch (SistemException e) {
            JOptionPane.showMessageDialog(null, e.getMessage()
                    + "\n\nLangkah memeriksa:\n1. Nyalakan MySQL/MariaDB (di XAMPP: tombol Start pada MySQL).\n"
                    + "2. Periksa user dan password di config/database.properties.\n"
                    + "3. Pastikan driver ada di folder lib dan terdaftar sebagai library project.",
                    Tema.NAMA_PENDEK + " - Database tidak dapat dibuka",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
