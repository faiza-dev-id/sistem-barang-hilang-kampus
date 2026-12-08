
package model;

import exception.SistemException;
import service.KlaimService;
import service.LaporanService;
import service.PenggunaService;

import java.time.LocalDateTime;
import java.util.List;

public class Pelapor extends User {

    public Pelapor(
            int idUser,
            String nama,
            String email,
            String passwordHash,
            String noTelepon,
            String noIdentitas) {

        super(
                idUser,
                nama,
                email,
                passwordHash,
                Peran.PELAPOR,
                noTelepon,
                noIdentitas);
    }

    public Pelapor(
            String nama,
            String email,
            String passwordBiasa,
            String noTelepon,
            String noIdentitas) {

        super(
                nama,
                email,
                passwordBiasa,
                Peran.PELAPOR,
                noTelepon,
                noIdentitas);
    }

    @Override
    public String prosesLaporan() {
        return "Pelapor membuat dan mengirim laporan "
                + "(status awal Menunggu Verifikasi) "
                + "serta mengajukan klaim";
    }

    public void kelolaProfil(
            String nama,
            String noTelepon,
            String passwordBaru) throws SistemException {

        new PenggunaService().ubahProfil(
                getIdUser(), nama, noTelepon, passwordBaru);

        setNama(nama.trim());
        setNoTelepon(noTelepon);
    }

    public LaporanBarang buatLaporan(
            JenisLaporan jenis,
            int idKategori,
            String namaBarang,
            String deskripsi,
            String lokasi,
            LocalDateTime waktu,
            String foto) throws SistemException {

        LaporanService service = new LaporanService();

        if (jenis == JenisLaporan.HILANG) {
            return service.buatLaporanHilang(
                    getIdUser(),
                    idKategori,
                    namaBarang,
                    deskripsi,
                    lokasi,
                    waktu,
                    foto);
        }

        return service.buatLaporanTemuan(
                getIdUser(),
                idKategori,
                namaBarang,
                deskripsi,
                lokasi,
                waktu,
                foto);
    }

    public List<LaporanTemuan> cariBarang(
            String kataKunci,
            Integer idKategori) throws SistemException {

        return new LaporanService().cari(
                kataKunci, idKategori);
    }

    public Klaim ajukanKlaim(
            int idLaporanTemuan,
            String bukti) throws SistemException {

        return new KlaimService().ajukanKlaim(
                getIdUser(), idLaporanTemuan, bukti);
    }

    public List<LaporanBarang> lihatStatus()
            throws SistemException {

        return new LaporanService().getLaporanUser(
                getIdUser());
    }

    // Mengambil klaim yang menunggu konfirmasi penyerahan.
    public List<Klaim> lihatKonfirmasiPenyerahan()
            throws SistemException {

        return new KlaimService()
                .getKlaimMenungguKonfirmasi(getIdUser());
    }

    // Pelapor mengonfirmasi bahwa barang sudah diterima.
    public void konfirmasiBarangDiterima(int idKlaim)
            throws SistemException {

        new KlaimService().konfirmasiPenyerahan(
                getIdUser(), idKlaim, true);
    }

    // Pelapor melaporkan bahwa barang belum diterima.
    public void laporkanBarangBelumDiterima(int idKlaim)
            throws SistemException {

        new KlaimService().konfirmasiPenyerahan(
                getIdUser(), idKlaim, false);
    }
}
