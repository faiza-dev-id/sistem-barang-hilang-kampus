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

## Konsep OOP yang Diterapkan

- **Encapsulation:** penggunaan atribut private serta getter dan setter.
- **Inheritance:** kelas Admin, Petugas, dan Pelapor merupakan turunan dari kelas User.
- **Polymorphism:** penggunaan objek dan method dengan perilaku berbeda sesuai peran.
- **Abstraction:** penggunaan abstract class User.
- **Interface:** penggunaan interface Dao untuk operasi pengelolaan data.

## Cara Menjalankan

1. Buka project menggunakan IntelliJ IDEA.
2. Pastikan JDK 21 sudah terpasang.
3. Jalankan MySQL atau MariaDB.
4. Sesuaikan konfigurasi koneksi pada `config/database.properties`.
5. Pastikan library JDBC sudah terpasang.
6. Jalankan `Main.java`.

Database dan tabel akan disiapkan secara otomatis saat aplikasi dijalankan. Struktur database juga tersedia pada `database/schema.sql`.