package view;

import javax.swing.JPanel;
import java.awt.BorderLayout;

// Satu halaman pada jendela utama. BaseFrame memanggil refresh() setiap halaman dibuka
// agar data selalu terbaru dari database.
public abstract class Halaman extends JPanel {

    protected Halaman() {
        super(new BorderLayout(12, 12));
        setOpaque(false);
    }

    public abstract String judul();

    public String subjudul() { return ""; }

    public abstract void refresh();
}
