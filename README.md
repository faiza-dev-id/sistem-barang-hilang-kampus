# Sistem Informasi Barang Hilang dan Temuan Kampus

Tugas Besar Pemrograman Berorientasi Objek Lanjutan, Kelompok 5.
Aplikasi desktop Java (Swing) dengan database **MySQL/MariaDB** lewat **JDBC**.

## Menjalankan

1. **Nyalakan MySQL.** Di XAMPP: buka XAMPP Control Panel, klik **Start** pada baris MySQL.
2. **Buka project di IntelliJ IDEA** (JDK 21): File, Open, pilih folder ini (yang berisi `src`, `lib`, `config`).
3. Pastikan driver terdaftar: File, Project Structure, Modules, Dependencies, harus ada `mariadb-java-client-2.7.6.jar`
   (jika tidak ada: tombol +, JARs or Directories, pilih `lib/mariadb-java-client-2.7.6.jar`).
4. Jalankan `src/Main.java`. Database `sistem_barang_hilang`, semua tabel, dan data awal dibuat otomatis.

Dari terminal (Linux/Mac/Git Bash; di Windows CMD ganti `:` dengan `;`):
```
mkdir out
javac -d out $(find src -name "*.java")
java -cp out:lib/mariadb-java-client-2.7.6.jar Main
```

## Database

- Pengaturan koneksi ada di `config/database.properties` (host, port, nama database, user, password).
  Bawaannya cocok untuk XAMPP: user `root`, password kosong. Jika MySQL Anda memakai password, isi `db.password`.
- Pengaturan juga bisa diganti dari opsi JVM, contoh `-Ddb.password=rahasia`.
- Skema tabel ada di `database/schema.sql` (untuk impor manual lewat phpMyAdmin/MySQL Workbench) dan identik
  dengan yang dibuat program (`dao/SkemaDatabase.java`). Data awal (akun dan kategori) diisi program saat tabel masih kosong.
- Tabel: `kategori`, `pengguna`, `laporan` (hilang dan temuan dalam satu tabel, dibedakan kolom `jenis`),
  `penyimpanan`, `klaim`, `pencocokan`, `riwayat`, dengan kunci asing antar tabel. ID memakai AUTO_INCREMENT.
- **Driver:** `lib/mariadb-java-client` adalah driver JDBC yang bekerja dengan server MySQL maupun MariaDB
  (XAMPP memakai MariaDB). Untuk memakai driver resmi Oracle (`mysql-connector-j`): letakkan jar-nya di `lib/`,
  daftarkan sebagai library, lalu ubah `db.scheme=mysql` di `config/database.properties`
  (untuk MySQL 8 tambahkan `db.params=useSSL=false&allowPublicKeyRetrieval=true`).
- **Mengosongkan data:** hapus database lewat phpMyAdmin (`DROP DATABASE sistem_barang_hilang`), lalu jalankan program lagi.
- Password disimpan sebagai hash PBKDF2, bukan teks biasa.

## Akun awal

| Peran   | Email              | Password    |
|---------|--------------------|-------------|
| Admin   | admin@usu.ac.id    | admin123    |
| Petugas | petugas@usu.ac.id  | petugas123  |
| Pelapor | pelapor@usu.ac.id  | pelapor123  |

Di halaman login ada tombol Admin, Petugas, Pelapor untuk mengisi akun contoh. Akun lain dibuat Admin lewat menu Pengguna.

## Pemetaan materi (OOP with Java)

| Materi | Penerapan di kode | Lokasi |
|---|---|---|
| Class & Object | Tiap entitas adalah class (Klaim, Kategori, Pencocokan, Riwayat, dst.); objek dibuat saat membaca database dan saat pengguna menyimpan data | `model/` |
| Constructor | Dua constructor tiap entitas (overloading): satu untuk data dari database (dengan id), satu untuk data baru (tanpa id); pemanggilan `this(...)` dan `super(...)` | `Klaim`, `Kategori`, `User`, `LaporanBarang`, `Admin` |
| Encapsulation & Access Modifier | Atribut `private` (banyak yang `final`), akses lewat getter/setter, constructor `protected` di kelas abstrak, `DaoDasar` dan `Referensi` khusus package, password hanya tersimpan sebagai hash | `model/`, `dao/DaoDasar.java` |
| Array, String, List | `String[]` untuk DDL, daftar nama kategori awal, dan nama kolom tabel (`String...`); `int[]` untuk jumlah per status; `List`, `ArrayList`, `Map`, `Set` di seluruh service; `trim`, `split`, `toLowerCase`, `StringBuilder` | `SkemaDatabase`, `RekapService`, `UiUtil`, `LaporanDao`, `PencocokanService` |
| Exception & Error Handling | Exception khusus: `SistemException` (induk), `ValidasiException`, `AturanBisnisException`, `DataTidakDitemukanException`, `DatabaseException`; `throw`, `try-catch`, `try-with-resources`; tampilan menangkap dan menampilkan pesan | `exception/`, `Sesi`, `UiUtil.jalankan` |
| Abstract Class, Interface, Polymorphism | `User` dan `LaporanBarang` abstrak; interface generik `Dao<T>` diimplementasikan 7 DAO; `prosesLaporan()` dan `ringkasan()` berbeda tiap subclass; DAO mengembalikan `Admin`/`Petugas`/`Pelapor` sebagai `User` | `model/User.java`, `model/LaporanBarang.java`, `dao/Dao.java` |
| Inheritance & Method Overriding | `Admin`, `Petugas`, `Pelapor` mewarisi `User`; `LaporanHilang`, `LaporanTemuan` mewarisi `LaporanBarang`; semua DAO mewarisi `DaoDasar`; override `toString`, `equals`, `hashCode`; setiap halaman GUI mewarisi `Halaman` | `model/`, `dao/`, `view/` |
| GUI Basic | `JFrame`, `JPanel`, `JTable`, `JComboBox`, `JTextField`, `JOptionPane`; layout `BorderLayout`, `GridLayout`, `FlowLayout`, `GridBagLayout`, `CardLayout`; event `ActionListener`; komponen sendiri (`Kartu`, tombol berwarna) | `view/` |
| JDBC & MySQL | `DriverManager`, `Connection`, `PreparedStatement` (anti SQL injection), `ResultSet`, `executeUpdate`, kunci hasil AUTO_INCREMENT, transaksi `commit`/`rollback` | `dao/` |

## Struktur

- `exception/` : kesalahan khusus sistem.
- `util/` : PasswordUtil (hash), Validasi (pemeriksaan isian).
- `model/` : entitas, enum status, kelas abstrak.
- `dao/` : akses database (JDBC): koneksi, sesi/transaksi, skema, dan satu DAO per tabel.
- `service/` : aturan bisnis (login, laporan, klaim, penerimaan, pencocokan, rekap, pengguna, kategori).
- `view/` : tampilan Swing; tema warna di `Tema.java`.
- `test/` : pengujian alur tanpa tampilan.

Aliran: tampilan memanggil model peran (atau service), service menerapkan aturan dan membuka `Sesi`
(transaksi), DAO menjalankan SQL. Operasi yang mengubah beberapa tabel (misalnya menyetujui klaim) berjalan
dalam satu transaksi: berhasil semua atau dibatalkan semua.

## Aturan yang diterapkan (sesuai Bab II)

- Status laporan: Menunggu Verifikasi, Terverifikasi, Ditolak. Status barang temuan: Tersimpan, Diklaim, Dikembalikan.
  Status klaim: Diajukan, Disetujui, Ditolak, Dibatalkan.
- Hanya barang temuan berstatus Tersimpan yang muncul di pencarian dan dapat diklaim.
- Satu barang hanya punya satu klaim disetujui; klaim lain otomatis ditolak.
- Identitas tidak sesuai: penyerahan dibatalkan, Admin meninjau ulang. Klaim tetap valid (barang tetap Diklaim)
  atau dibatalkan (barang kembali Tersimpan dan dapat diklaim lagi).
- Setelah barang Dikembalikan, laporan barang hilang milik pemilik yang cocok dinyatakan selesai.
- Setiap perubahan status dicatat di riwayat.
- Admin tidak dapat menghapus akunnya sendiri atau Admin terakhir; pengguna yang masih punya laporan, klaim,
  atau catatan penerimaan/pencocokan tidak dapat dihapus; kategori yang masih dipakai tidak dapat dihapus.
- Waktu kejadian tidak boleh di masa depan.

## Pengujian

Pengujian langsung ke database dan **mereset** database yang dipakai, jadi gunakan database khusus uji
(nama harus berakhiran `_uji`; program menolak jalan jika tidak):
```
javac -d out $(find src test -name "*.java")
java -Ddb.name=sistem_barang_hilang_uji -cp out:lib/mariadb-java-client-2.7.6.jar AlurSistemTest
```
Berisi 74 pengecekan: login, pelaporan, verifikasi, penerimaan, pencocokan, klaim, penyerahan, kelola data,
transaksi (rollback), rekap, dan riwayat.

## Tampilan

Palet teal tua dan amber hangat (terinspirasi nuansa hijau-emas kampus, tetapi bukan warna resmi universitas).
Warna, huruf, dan gaya komponen diatur di `view/Tema.java`.
