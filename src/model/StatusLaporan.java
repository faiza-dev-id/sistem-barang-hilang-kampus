package model;

// Status laporan barang hilang maupun barang temuan.
public enum StatusLaporan {
    MENUNGGU_VERIFIKASI, TERVERIFIKASI, DITOLAK;

    // Teks yang ditampilkan kepada pengguna (method overriding).
    @Override
    public String toString() {
        switch (this) {
            case MENUNGGU_VERIFIKASI: return "Menunggu Verifikasi";
            case TERVERIFIKASI: return "Terverifikasi";
            case DITOLAK: return "Ditolak";
            default: return name();
        }
    }
}
