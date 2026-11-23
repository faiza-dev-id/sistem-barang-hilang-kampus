package model;

// Status klaim kepemilikan.
public enum StatusKlaim {
    DIAJUKAN, DISETUJUI, DITOLAK, DIBATALKAN;

    // Teks yang ditampilkan kepada pengguna (method overriding).
    @Override
    public String toString() {
        switch (this) {
            case DIAJUKAN: return "Diajukan";
            case DISETUJUI: return "Disetujui";
            case DITOLAK: return "Ditolak";
            case DIBATALKAN: return "Dibatalkan";
            default: return name();
        }
    }
}
