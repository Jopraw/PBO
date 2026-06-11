package id.ac.kampus.tiket.dao;

import id.ac.kampus.tiket.entity.Tiket;
import java.util.List;

public interface TiketDAO {
    void tambahTiket(Tiket tiket);
    List<Tiket> lihatSemuaTiket();
    void ubahTiket(Tiket tiket);
    void hapusTiket(String kodeTiket);
// ... (kode atasnya tetap sama)
    Tiket cariBerdasarkanKode(String kodeTiket);
    
    List<Tiket> cariBerdasarkanTujuan(String tujuan);
    
    // [UPDATE] Tambah parameter List untuk manifest penumpang
    boolean beliTiket(String kodeTiket, int jumlahBeli, List<String> daftarPenumpang);
    
    // [BARU] Fungsi export rekap harian
    void exportLaporanHarianCSV();
}