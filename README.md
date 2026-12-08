# LostNFound - Sistem Informasi Barang Hilang dan Temuan Kampus

Project Tugas Besar mata kuliah Pemrograman Berorientasi Objek Lanjutan (PBOL) – Kelompok 5.

## Deskripsi

LostNFound (Sistem Informasi Barang Hilang dan Temuan Kampus) merupakan aplikasi desktop berbasis Java yang dibuat untuk membantu proses pelaporan dan pengelolaan barang hilang maupun barang temuan di lingkungan kampus.

Aplikasi ini memiliki tiga peran pengguna, yaitu **Pelapor, Admin, dan Petugas**, yang memiliki tugas dan hak akses berbeda.

## Fitur Berdasarkan Peran

| Peran | Fitur |
|-------|-------|
| **Pelapor** | Membuat laporan barang hilang/temuan, mencari barang temuan yang tersimpan, mengajukan klaim, melihat status laporan, mengonfirmasi penerimaan barang, dan mengelola profil |
| **Admin** | Memverifikasi laporan, mencocokkan barang hilang dengan barang temuan, memverifikasi dan meninjau ulang klaim, mengelola pengguna dan kategori, melihat rekap laporan, serta melihat riwayat perubahan |
| **Petugas** | Mencatat penerimaan barang temuan dan lokasi penyimpanannya, melihat barang yang tersimpan, serta mengajukan penyerahan barang kepada pemilik |

## Alur Program

### 1. Login dan Pendaftaran

Pengguna masuk ke aplikasi menggunakan email dan password. Pengguna yang belum memiliki akun dapat melakukan pendaftaran sebagai Pelapor (nama, email, NIM/NIP/NIK, nomor telepon, dan password).

Aplikasi juga menyediakan fitur lupa password dengan verifikasi email dan NIM/NIP/NIK yang terdaftar. Verifikasi yang salah 5 kali berturut-turut akan mengunci email tersebut selama 5 menit. Akun yang belum memiliki nomor identitas dapat meminta bantuan reset kepada Admin.

### 2. Pelaporan Barang

Pelapor dapat membuat laporan barang hilang atau barang temuan dengan mengisi informasi seperti nama barang, kategori, lokasi, waktu kejadian (tidak boleh di masa depan), deskripsi, dan foto jika tersedia. Foto disimpan sebagai alamat (path) file di komputer, bukan sebagai file yang diunggah ke database.

Laporan yang baru dibuat berstatus **Menunggu Verifikasi** dan dapat dipantau melalui menu status laporan.

### 3. Verifikasi dan Pencocokan Laporan

Admin memeriksa laporan yang masuk. Laporan yang valid menjadi **Terverifikasi**, sedangkan laporan yang tidak valid menjadi **Ditolak**. Hanya laporan yang sudah terverifikasi yang dapat diproses lebih lanjut.

Admin kemudian dapat mencocokkan laporan barang hilang dengan barang temuan. Sistem membantu dengan menampilkan saran barang temuan yang diurutkan dari yang paling mirip (berdasarkan kategori, nama barang, deskripsi, dan lokasi). Hanya barang temuan yang sudah tersimpan yang dapat dicocokkan.

### 4. Penanganan Barang Temuan

Setelah laporan temuan terverifikasi, Petugas menerima barang secara fisik dan mencatat lokasi penyimpanannya. Status barang menjadi **Tersimpan**.

### 5. Pengajuan dan Verifikasi Klaim

Pelapor dapat mencari barang temuan yang berstatus Tersimpan, lalu mengajukan klaim dengan memberikan bukti kepemilikan. Penemu tidak dapat mengklaim barang temuannya sendiri.

**Admin** memeriksa bukti kepemilikan yang diajukan. Jika bukti valid, klaim **Disetujui**, status barang menjadi **Diklaim**, dan klaim lain atas barang yang sama otomatis ditolak. Jika tidak valid, klaim **Ditolak**.

### 6. Penyerahan Barang

**Petugas** mengajukan penyerahan untuk klaim yang sudah disetujui. Pelapor kemudian mengonfirmasi pada menu Status Saya (tab Konfirmasi penyerahan):

- Jika Pelapor memilih **Barang Sudah Diterima**, status barang menjadi **Dikembalikan**. Laporan barang hilang milik pemilik yang cocok dinyatakan selesai.
- Jika Pelapor memilih **Barang Belum Diterima**, klaim masuk ke **peninjauan ulang Admin**. Admin dapat mempertahankan klaim (Petugas dapat mengajukan penyerahan kembali) atau membatalkannya, sehingga klaim menjadi **Dibatalkan** dan barang kembali berstatus Tersimpan.

### 7. Riwayat

Setiap perubahan penting (pembuatan laporan, verifikasi, pencocokan, penerimaan, klaim, dan penyerahan) dicatat sebagai riwayat agar proses penanganan barang dapat ditelusuri.

## Alur Status

```
Laporan    : Menunggu Verifikasi -> Terverifikasi / Ditolak
Barang     : (diterima Petugas) Tersimpan -> Diklaim -> Dikembalikan
Klaim      : Diajukan -> Disetujui / Ditolak / Dibatalkan
Penyerahan : Menunggu (diajukan Petugas) -> Diterima / Belum Diterima (oleh Pelapor)
```

## Teknologi yang Digunakan

- Java 21
- Java Swing
- MySQL / MariaDB
- JDBC (driver `mariadb-java-client-2.7.6.jar` sudah tersedia di folder `lib/`)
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
- **Penerapan:** `Admin`, `Pelapor`, dan `Petugas` mewarisi kelas `User`. Masing-masing memiliki fungsi sesuai tugasnya, seperti `Admin` memverifikasi laporan, `Pelapor` membuat laporan dan mengajukan klaim, serta `Petugas` menerima dan menyerahkan barang.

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
|----------------|---------------|------------|
| Login dan pengelolaan akun | Encapsulation, inheritance, polymorphism | `User.java`, `Admin.java`, `Pelapor.java`, `Petugas.java`, `AuthService.java` |
| Membuat laporan hilang/temuan | Inheritance, abstraction, encapsulation | `LaporanBarang.java`, `LaporanHilang.java`, `LaporanTemuan.java`, `Pelapor.java`, `PelaporFrame.java` |
| Verifikasi dan pencocokan laporan | Inheritance dan pembagian perilaku berdasarkan peran | `Admin.java`, `AdminFrame.java`, `LaporanService.java`, `PencocokanService.java` |
| Pencarian barang dan pengajuan klaim | Encapsulation dan pemisahan tanggung jawab kelas | `Pelapor.java`, `PelaporFrame.java`, `Klaim.java`, `KlaimService.java` |
| Penerimaan dan penyerahan barang | Inheritance dan encapsulation | `Petugas.java`, `PetugasFrame.java`, `PenyimpananBarang.java`, `PenyimpananService.java` |
| Akses data database | Abstraction, interface, polymorphism | `Dao.java`, `DaoDasar.java`, seluruh kelas `*Dao.java` |

## Cara Menjalankan

1. Buka project menggunakan IntelliJ IDEA.
2. Pastikan JDK 21 sudah terpasang.
3. Jalankan MySQL atau MariaDB (jika memakai XAMPP, tekan Start pada MySQL).
4. Sesuaikan konfigurasi koneksi pada `config/database.properties` (host, port, user, password, dan nama database).
5. Pastikan `lib/mariadb-java-client-2.7.6.jar` terdaftar sebagai library project. Jika memakai MySQL dengan `mysql-connector-j`, tambahkan jar-nya ke `lib/`, lalu ubah `db.scheme=mysql` di file konfigurasi.
6. Jalankan `Main.java`.

Database dan tabel akan disiapkan secara otomatis saat aplikasi dijalankan, beserta kategori awal dan tiga akun bawaan di bawah. Struktur database juga tersedia pada `database/schema.sql` untuk impor manual melalui phpMyAdmin atau MySQL Workbench.

### Akun Bawaan

Dibuat otomatis hanya jika tabel pengguna masih kosong.

| Peran | Email | Password |
|-------|-------|----------|
| Admin | `admin@usu.ac.id` | `admin123` |
| Petugas | `petugas@usu.ac.id` | `petugas123` |
| Pelapor | `pelapor@usu.ac.id` | `pelapor123` |
