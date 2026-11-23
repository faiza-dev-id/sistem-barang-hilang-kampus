package dao;

import exception.DatabaseException;

import java.util.List;

// Interface generik untuk akses data (CRUD). Setiap tabel punya implementasi sendiri (polymorphism):
// PenggunaDao, KategoriDao, LaporanDao, dan seterusnya.
public interface Dao<T> {

    // INSERT. Mengembalikan objek yang sama dengan id yang sudah terisi dari database.
    T simpan(T objek) throws DatabaseException;

    // UPDATE berdasarkan id objek.
    void perbarui(T objek) throws DatabaseException;

    // DELETE berdasarkan id.
    void hapus(int id) throws DatabaseException;

    // SELECT satu baris; null jika tidak ada.
    T cariById(int id) throws DatabaseException;

    // SELECT seluruh baris.
    List<T> semua() throws DatabaseException;
}
