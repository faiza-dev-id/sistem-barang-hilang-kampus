package model;

// Peran pengguna sistem.
public enum Peran {
    PELAPOR, ADMIN, PETUGAS;

    // Teks yang ditampilkan kepada pengguna (method overriding).
    @Override
    public String toString() {
        switch (this) {
            case PELAPOR: return "Pelapor";
            case ADMIN: return "Admin";
            case PETUGAS: return "Petugas";
            default: return name();
        }
    }
}
