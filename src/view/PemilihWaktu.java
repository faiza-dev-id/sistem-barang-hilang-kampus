package view;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;

// Pemilih tanggal dan jam tanpa mengetik: semua dipilih dari daftar.
// Tombol "Sekarang" mengisi waktu saat ini. Jumlah hari menyesuaikan bulan dan tahun
// (misalnya Februari tidak menampilkan tanggal 30).
public class PemilihWaktu extends JPanel {

    private static final String[] BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    // Tahun yang bisa dipilih: tahun ini dan dua tahun sebelumnya.
    private static final int RENTANG_TAHUN = 2;

    private final JComboBox<Integer> cbTanggal = new JComboBox<>();
    private final JComboBox<String> cbBulan = new JComboBox<>(BULAN);
    private final JComboBox<Integer> cbTahun = new JComboBox<>();
    private final JComboBox<String> cbJam = new JComboBox<>();
    private final JComboBox<String> cbMenit = new JComboBox<>();

    // true saat isian diubah lewat kode, supaya listener tidak ikut bereaksi.
    private boolean mengisi;

    public PemilihWaktu() {
        super(new FlowLayout(FlowLayout.LEFT, 6, 0));
        setOpaque(false);

        for (int j = 0; j < 24; j++) {
            cbJam.addItem(String.format("%02d", j));
        }
        for (int m = 0; m < 60; m++) {
            cbMenit.addItem(String.format("%02d", m));
        }

        cbBulan.addActionListener(e -> segarkanTanggal());
        cbTahun.addActionListener(e -> segarkanTanggal());

        add(cbTanggal);
        add(cbBulan);
        add(cbTahun);
        add(new JLabel("   Jam"));
        add(cbJam);
        add(new JLabel(":"));
        add(cbMenit);

        JButton sekarang = Tema.sekunder("Sekarang", e -> setSekarang());
        add(sekarang);

        setSekarang();
    }

    // Waktu yang sedang dipilih.
    public LocalDateTime getWaktu() {
        return LocalDateTime.of(
                (Integer) cbTahun.getSelectedItem(),
                cbBulan.getSelectedIndex() + 1,
                (Integer) cbTanggal.getSelectedItem(),
                cbJam.getSelectedIndex(),
                cbMenit.getSelectedIndex()
        );
    }

    public void setWaktu(LocalDateTime waktu) {
        mengisi = true;
        try {
            cbTahun.setSelectedItem(waktu.getYear());
            cbBulan.setSelectedIndex(waktu.getMonthValue() - 1);
            cbJam.setSelectedIndex(waktu.getHour());
            cbMenit.setSelectedIndex(waktu.getMinute());
        } finally {
            mengisi = false;
        }
        isiTanggal(waktu.getDayOfMonth());
    }

    public void setSekarang() {
        isiTahun();
        setWaktu(LocalDateTime.now());
    }

    private void isiTahun() {
        int tahunIni = Year.now().getValue();

        boolean sebelum = mengisi;
        mengisi = true;
        try {
            cbTahun.removeAllItems();
            for (int t = tahunIni; t >= tahunIni - RENTANG_TAHUN; t--) {
                cbTahun.addItem(t);
            }
        } finally {
            mengisi = sebelum;
        }
    }

    private void segarkanTanggal() {
        if (mengisi) {
            return;
        }

        Object terpilih = cbTanggal.getSelectedItem();
        isiTanggal(terpilih == null ? 1 : (Integer) terpilih);
    }

    // Mengisi daftar tanggal sesuai bulan dan tahun; tanggal yang dipilih disesuaikan jika kelebihan.
    private void isiTanggal(int tanggalPilihan) {
        Integer tahun = (Integer) cbTahun.getSelectedItem();
        int bulan = cbBulan.getSelectedIndex() + 1;

        if (tahun == null || bulan < 1) {
            return;
        }

        int jumlahHari = YearMonth.of(tahun, bulan).lengthOfMonth();

        boolean sebelum = mengisi;
        mengisi = true;
        try {
            cbTanggal.removeAllItems();
            for (int d = 1; d <= jumlahHari; d++) {
                cbTanggal.addItem(d);
            }
            cbTanggal.setSelectedItem(Math.min(tanggalPilihan, jumlahHari));
        } finally {
            mengisi = sebelum;
        }
    }
}