package service;

import dao.KlaimDao;
import dao.LaporanDao;
import dao.PenyimpananDao;
import dao.Sesi;
import exception.SistemException;
import model.JenisLaporan;
import model.StatusBarang;
import model.StatusKlaim;
import model.StatusLaporan;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

// Rekapitulasi laporan untuk Admin (use case Lihat Rekapitulasi Laporan).
public class RekapService {

    // jenis, dari, sampai boleh null (tidak difilter). Periode laporan memakai waktu kejadian.
    public Map<String, Integer> rekap(JenisLaporan jenis, LocalDate dari, LocalDate sampai) throws SistemException {
        Map<String, Integer> hasil = new LinkedHashMap<>();
        try (Sesi sesi = Sesi.baca()) {
            Map<String, Integer> perStatus = new LaporanDao(sesi.koneksi()).rekapStatus(jenis, dari, sampai);

            int hilang = 0, temuan = 0;
            int[] jumlahStatus = new int[StatusLaporan.values().length];   // array: jumlah per status
            for (Map.Entry<String, Integer> e : perStatus.entrySet()) {
                String[] kunci = e.getKey().split("\\|");                  // "JENIS|STATUS"
                if (JenisLaporan.valueOf(kunci[0]) == JenisLaporan.HILANG) hilang += e.getValue();
                else temuan += e.getValue();
                jumlahStatus[StatusLaporan.valueOf(kunci[1]).ordinal()] += e.getValue();
            }
            hasil.put("Total laporan", hilang + temuan);
            hasil.put("Laporan barang hilang", hilang);
            hasil.put("Laporan barang temuan", temuan);
            for (StatusLaporan s : StatusLaporan.values()) {
                hasil.put("Laporan " + s, jumlahStatus[s.ordinal()]);
            }
            KlaimDao klaimDao = new KlaimDao(sesi.koneksi());
            for (StatusKlaim s : StatusKlaim.values()) {
                hasil.put("Klaim " + s, klaimDao.jumlahStatus(s, dari, sampai));
            }
            PenyimpananDao penyimpananDao = new PenyimpananDao(sesi.koneksi());
            for (StatusBarang s : StatusBarang.values()) {
                hasil.put("Barang " + s, penyimpananDao.jumlahStatus(s, dari, sampai));
            }
        }
        return hasil;
    }
}
