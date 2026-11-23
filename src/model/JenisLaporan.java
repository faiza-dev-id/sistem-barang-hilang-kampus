package model;

// Jenis laporan.
public enum JenisLaporan {
    HILANG, TEMUAN;

    // Teks yang ditampilkan kepada pengguna (method overriding).
    @Override
    public String toString() {
        switch (this) {
            case HILANG: return "Hilang";
            case TEMUAN: return "Temuan";
            default: return name();
        }
    }
}
