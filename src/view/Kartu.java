package view;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Panel putih bersudut membulat dengan judul berwarna di atasnya. Dipakai untuk mengelompokkan isi halaman.
public class Kartu extends JPanel {

    private final JPanel isi = new JPanel(new BorderLayout(6, 6));

    public Kartu(String judul) {
        super(new BorderLayout(0, 8));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        if (judul != null) {
            JLabel l = new JLabel(judul);
            l.setFont(Tema.HURUF_TEBAL.deriveFont(14f));
            l.setForeground(Tema.TEAL_GELAP);
            add(l, BorderLayout.NORTH);
        }
        isi.setOpaque(false);
        super.add(isi, BorderLayout.CENTER);
    }

    // Menambah komponen ke bagian isi kartu (bukan ke judulnya).
    public Kartu isi(JComponent c, String posisi) {
        isi.add(c, posisi);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0, 0, 0, 14));
        g.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 3, 16, 16);
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 3, 16, 16);
        g.setColor(Tema.GARIS);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 3, 16, 16);
        g.dispose();
    }
}
