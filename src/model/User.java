package model;

// Kelas abstrak: induk dari Pelapor, Admin, dan Petugas (inheritance).
public abstract class User {
    private int idUser;
    private String nama;
    private String email;
    private String password;
    private Peran peran;
    private String noTelepon;
    private String noIdentitas;

    public User(int idUser, String nama, String email, String password,
                Peran peran, String noTelepon, String noIdentitas) {
        this.idUser = idUser;
        this.nama = nama;
        this.email = email;
        this.password = password;
        this.peran = peran;
        this.noTelepon = noTelepon;
        this.noIdentitas = noIdentitas;
    }

    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }

    public void logout() {
        // TODO: akhiri sesi (dikerjakan bersama AuthService)
    }

    // Polymorphism: tiap peran memproses laporan dengan cara berbeda.
    public abstract void prosesLaporan();

    public int getIdUser() { return idUser; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Peran getPeran() { return peran; }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getNoIdentitas() { return noIdentitas; }
    public void setNoIdentitas(String noIdentitas) { this.noIdentitas = noIdentitas; }
}
