package view;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

// Menampilkan foto laporan dari path file di dalam jendela sendiri.
// Jika bukan gambar yang dikenali (misalnya PDF), file dibuka dengan aplikasi bawaan sistem.
public final class FotoViewer {

    private static final int LEBAR_MAKS = 720;
    private static final int TINGGI_MAKS = 520;

    private FotoViewer() { }

    public static void tampilkan(Component induk, String path) {
        if (path == null || path.trim().isEmpty()) {
            JOptionPane.showMessageDialog(induk, "Laporan ini tidak memiliki foto.",
                    "Foto", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        File berkas = new File(path.trim());

        if (!berkas.isFile()) {
            JOptionPane.showMessageDialog(induk,
                    "File foto tidak ditemukan:\n" + berkas.getAbsolutePath()
                            + "\nFile mungkin sudah dipindah atau dihapus.",
                    "Foto", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BufferedImage gambar;
        try {
            gambar = ImageIO.read(berkas);
        } catch (IOException e) {
            gambar = null;
        }

        if (gambar == null) {
            bukaDenganAplikasi(induk, berkas);
            return;
        }

        double skala = Math.min(1.0, Math.min(
                (double) LEBAR_MAKS / gambar.getWidth(),
                (double) TINGGI_MAKS / gambar.getHeight()
        ));
        int lebar = Math.max(1, (int) (gambar.getWidth() * skala));
        int tinggi = Math.max(1, (int) (gambar.getHeight() * skala));
        Image tampil = gambar.getScaledInstance(lebar, tinggi, Image.SCALE_SMOOTH);

        JLabel label = new JLabel(new ImageIcon(tampil));
        label.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        Window pemilik = induk == null ? null : SwingUtilities.getWindowAncestor(induk);
        JDialog dialog = new JDialog(pemilik, "Foto - " + berkas.getName(),
                Dialog.ModalityType.APPLICATION_MODAL);

        JButton buka = new JButton("Buka dengan aplikasi lain");
        buka.addActionListener(e -> bukaDenganAplikasi(dialog, berkas));

        JButton tutup = new JButton("Tutup");
        tutup.addActionListener(e -> dialog.dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        bawah.add(buka);
        bawah.add(tutup);

        dialog.add(new JScrollPane(label), BorderLayout.CENTER);
        dialog.add(bawah, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(induk);
        dialog.setVisible(true);
    }

    private static void bukaDenganAplikasi(Component induk, File berkas) {
        try {
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                throw new UnsupportedOperationException();
            }
            Desktop.getDesktop().open(berkas);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(induk,
                    "File tidak dapat dibuka dari aplikasi ini:\n" + berkas.getAbsolutePath(),
                    "Foto", JOptionPane.WARNING_MESSAGE);
        }
    }
}