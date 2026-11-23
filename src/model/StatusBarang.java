package model;

// Status fisik barang temuan setelah diterima Petugas.
public enum StatusBarang {
    TERSIMPAN, DIKLAIM, DIKEMBALIKAN;

    // Teks yang ditampilkan kepada pengguna (method overriding).
    @Override
    public String toString() {
        switch (this) {
            case TERSIMPAN: return "Tersimpan";
            case DIKLAIM: return "Diklaim";
            case DIKEMBALIKAN: return "Dikembalikan";
            default: return name();
        }
    }
}
