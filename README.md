# LostNFound - Sistem Informasi Barang Hilang dan Temuan Kampus

Project Tugas Besar mata kuliah Pemrograman Berorientasi Objek Lanjutan (PBOL) – Kelompok 5.

## Deskripsi

LostNFound (Sistem Informasi Barang Hilang dan Temuan Kampus) merupakan aplikasi desktop berbasis Java yang dibuat untuk membantu proses pelaporan dan pengelolaan barang hilang maupun barang temuan di lingkungan kampus.

Aplikasi ini memiliki tiga peran pengguna, yaitu **Pelapor, Admin, dan Petugas**, yang memiliki tugas dan hak akses berbeda.

## Alur Program

### 1. Login dan Pendaftaran

Pengguna masuk ke aplikasi menggunakan email dan password. Pengguna yang belum memiliki akun dapat melakukan pendaftaran sebagai Pelapor.

Aplikasi juga menyediakan fitur lupa password dengan verifikasi email dan NIM/NIP/NIK yang terdaftar. Akun yang belum memiliki nomor identitas dapat meminta bantuan reset kepada Admin.

### 2. Pelaporan Barang

Pelapor dapat membuat laporan barang hilang atau barang temuan dengan mengisi informasi seperti nama barang, kategori, lokasi, waktu kejadian, deskripsi, dan foto jika tersedia.

Laporan yang dibuat akan tersimpan di database dan dapat dipantau melalui aplikasi.

### 3. Pengelolaan Laporan

Admin bertugas memantau dan mengelola laporan yang masuk. Admin juga dapat melakukan pencocokan antara laporan barang hilang dan barang temuan berdasarkan informasi barang.

### 4. Penanganan Barang Temuan

Petugas menangani barang yang ditemukan, mencatat lokasi penyimpanan, serta memperbarui informasi penanganan barang.

### 5. Pengajuan Klaim

Pelapor dapat mengajukan klaim terhadap barang temuan dengan memberikan bukti kepemilikan.

Petugas melakukan pemeriksaan terhadap klaim yang diajukan untuk memastikan barang diserahkan kepada pemilik yang sesuai.

### 6. Penyelesaian Laporan

Setelah proses klaim dan verifikasi selesai, status barang dan laporan diperbarui. Riwayat perubahan disimpan agar proses penanganan barang dapat ditelusuri.

## Teknologi yang Digunakan

- Java 21
- Java Swing
- MySQL / MariaDB
- JDBC
- IntelliJ IDEA

## Penerapan Konsep OOP pada Fitur dan File

Konsep Object-Oriented Programming (OOP) diterapkan pada model pengguna, laporan barang, akses database, dan tampilan aplikasi. Berikut penerapannya berdasarkan kode program.

### 1. Encapsulation (Enkapsulasi)

Enkapsulasi digunakan untuk melindungi data objek agar tidak diakses atau diubah secara langsung dari luar kelas.

- **File:** `src/model/User.java`
- **File pendukung:** `src/model/LaporanBarang.java`, `src/model/Klaim.java`, `src/model/PenyimpananBarang.java`
- **Fitur terkait:** pengelolaan akun pengguna, data laporan, pengajuan klaim, dan penyimpanan barang.
- **Penerapan:** atribut seperti `nama`, `email`, dan `passwordHash` pada `User` dibuat `private`. Data diakses melalui getter dan setter yang disediakan. Password juga disimpan dalam bentuk hash melalui `PasswordUtil`.

### 2. Inheritance (Pewarisan)

Inheritance memungkinkan kelas turunan menggunakan atribut dan perilaku dari kelas induk sehingga kode lebih terstruktur.

- **File induk:** `src/model/User.java`
- **File turunan:** `src/model/Admin.java`, `src/model/Pelapor.java`, `src/model/Petugas.java`
- **Fitur terkait:** pembagian hak dan tindakan berdasarkan peran pengguna.
- **Penerapan:** `Admin`, `Pelapor`, dan `Petugas` mewarisi kelas `User`. Masing-masing memiliki fungsi sesuai tugasnya, seperti Admin memverifikasi laporan, Pelapor membuat laporan dan mengajukan klaim, serta Petugas menerima dan menyerahkan barang.

Pewarisan juga diterapkan pada data laporan:
- **File induk:** `src/model/LaporanBarang.java`
- **File turunan:** `src/model/LaporanHilang.java` dan `src/model/LaporanTemuan.java`
- **Fitur terkait:** pembuatan dan pengelolaan laporan barang hilang maupun temuan.

### 3. Polymorphism (Polimorfisme)

Polimorfisme memungkinkan pemanggilan method yang sama menghasilkan perilaku berbeda sesuai objeknya.

- **File:** `src/model/User.java`, `src/model/Admin.java`, `src/model/Pelapor.java`, `src/model/Petugas.java`
- **Fitur terkait:** proses laporan berdasarkan peran pengguna.
- **Penerapan:** kelas `User` memiliki method abstrak `prosesLaporan()`. Method tersebut di-override oleh `Admin`, `Pelapor`, dan `Petugas` dengan isi yang berbeda sesuai tanggung jawab masing-masing.

Polimorfisme juga digunakan pada akses database melalui interface `Dao<T>` yang diimplementasikan oleh DAO seperti `PenggunaDao`, `KategoriDao`, `LaporanDao`, `KlaimDao`, `PencocokanDao`, `PenyimpananDao`, dan `RiwayatDao`.

### 4. Abstraction (Abstraksi)

Abstraksi menyembunyikan detail proses dan menampilkan fungsi utama yang dibutuhkan bagian lain dari program.

- **File:** `src/model/User.java` dan `src/model/LaporanBarang.java`
- **Fitur terkait:** pengelolaan pengguna dan laporan dengan struktur umum yang dapat dikembangkan oleh kelas turunannya.
- **Penerapan:** `User` dan `LaporanBarang` merupakan abstract class. Keduanya menyediakan struktur umum, sedangkan kelas turunan mengisi perilaku yang lebih khusus.
- **File pendukung:** `src/dao/Dao.java`
- **Fitur terkait:** operasi penyimpanan dan pengambilan data.
- **Penerapan:** interface `Dao<T>` mendefinisikan operasi umum seperti `simpan()`, `perbarui()`, `hapus()`, `cariById()`, dan `semua()` tanpa menjelaskan detail query setiap tabel.

### Ringkasan OOP Berdasarkan Fitur

| Fitur aplikasi | Penerapan OOP | File utama |
|---|---|---|
| Login dan pengelolaan akun | Encapsulation, inheritance, polymorphism | `User.java`, `Admin.java`, `Pelapor.java`, `Petugas.java`, `AuthService.java` |
| Membuat laporan hilang/temuan | Inheritance, abstraction, encapsulation | `LaporanBarang.java`, `LaporanHilang.java`, `LaporanTemuan.java`, `Pelapor.java`, `PelaporFrame.java` |
| Verifikasi dan pencocokan laporan | Inheritance dan pembagian perilaku berdasarkan peran | `Admin.java`, `AdminFrame.java`, `LaporanService.java`, `PencocokanService.java` |
| Pencarian barang dan pengajuan klaim | Encapsulation dan pemisahan tanggung jawab kelas | `Pelapor.java`, `PelaporFrame.java`, `Klaim.java`, `KlaimService.java` |
| Penerimaan dan penyerahan barang | Inheritance dan encapsulation | `Petugas.java`, `PetugasFrame.java`, `PenyimpananBarang.java`, `PenyimpananService.java` |
| Akses data database | Abstraction, interface, polymorphism | `Dao.java`, `DaoDasar.java`, seluruh kelas `*Dao.java` |


## Cara Menjalankan

1. Buka project menggunakan IntelliJ IDEA.
2. Pastikan JDK 21 sudah terpasang.
3. Jalankan MySQL atau MariaDB.
4. Sesuaikan konfigurasi koneksi pada `config/database.properties`.
5. Pastikan library JDBC sudah terpasang.
6. Jalankan `Main.java`.

Database dan tabel akan disiapkan secara otomatis saat aplikasi dijalankan. Struktur database juga tersedia pada `database/schema.sql`.