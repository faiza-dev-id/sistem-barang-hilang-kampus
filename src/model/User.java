package model;

import util.PasswordUtil;

import java.util.Objects;

// Kelas abstrak: induk dari Pelapor, Admin, dan Petugas (inheritance).
// Semua atribut private; akses lewat getter/setter (encapsulation).
public abstract class User {
    private int idUser;
    private String nama;
    private String email;
    private String passwordHash;
    private final Peran peran;
    private String noTelepon;
    private String noIdentitas;

    // Constructor 1: untuk data yang dibaca dari database (password sudah berupa hash).
    protected User(int idUser, String nama, String email, String passwordHash,
                   Peran peran, String noTelepon, String noIdentitas) {
        this.idUser = idUser;
        this.nama = nama;
        this.email = email;
        this.passwordHash = passwordHash;
        this.peran = peran;
        this.noTelepon = noTelepon;
        this.noIdentitas = noIdentitas;
    }

    // Constructor 2 (overloading): untuk pengguna baru; id diisi database, password biasa di-hash di sini.
    protected User(String nama, String email, String passwordBiasa,
                   Peran peran, String noTelepon, String noIdentitas) {
        this(0, nama, email, PasswordUtil.hash(passwordBiasa), peran, noTelepon, noIdentitas);
    }

    public boolean login(String email, String password) {
        return this.email.equalsIgnoreCase(email) && PasswordUtil.cocok(password, passwordHash);
    }

    public void logout() {
        // Sesi diakhiri oleh AuthService.logout().
    }

    // Polymorphism: tiap peran memproses laporan dengan cara berbeda (method overriding di subclass).
    public abstract String prosesLaporan();

    public void gantiPassword(String passwordBaru) {
        this.passwordHash = PasswordUtil.hash(passwordBaru);
    }

    public int getIdUser() { return idUser; }
    // Dipanggil DAO setelah INSERT untuk mengisi id dari database.
    public void setIdUser(int idUser) { this.idUser = idUser; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public Peran getPeran() { return peran; }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getNoIdentitas() { return noIdentitas; }
    public void setNoIdentitas(String noIdentitas) { this.noIdentitas = noIdentitas; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User lain = (User) o;
        return idUser != 0 && idUser == lain.idUser;
    }

    @Override
    public int hashCode() { return Objects.hash(idUser); }

    @Override
    public String toString() { return nama + " (" + peran + ")"; }
}
