package id.ac.kampus.tiket.dao.impl;

import id.ac.kampus.tiket.dao.TiketDAO;
import id.ac.kampus.tiket.entity.Tiket;
import id.ac.kampus.tiket.util.DatabaseConfig;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TiketDAOImpl implements TiketDAO {

    @Override
    public void tambahTiket(Tiket tiket) {
        String sql = "INSERT INTO tiket (kode_tiket, tujuan, harga, stok_kursi) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tiket.getKodeTiket());
            stmt.setString(2, tiket.getTujuan());
            stmt.setDouble(3, tiket.getHarga());
            stmt.setInt(4, tiket.getStokKursi());
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Gagal menambah tiket: " + e.getMessage());
        }
    }

    @Override
    public List<Tiket> lihatSemuaTiket() {
        List<Tiket> listTiket = new ArrayList<>();
        String sql = "SELECT * FROM tiket";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Tiket t = new Tiket(
                    rs.getString("kode_tiket"),
                    rs.getString("tujuan"),
                    rs.getDouble("harga"),
                    rs.getInt("stok_kursi")
                );
                listTiket.add(t);
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil data tiket: " + e.getMessage());
        }
        return listTiket;
    }

    @Override
    public void ubahTiket(Tiket tiket) {
        String sql = "UPDATE tiket SET tujuan = ?, harga = ?, stok_kursi = ? WHERE kode_tiket = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tiket.getTujuan());
            stmt.setDouble(2, tiket.getHarga());
            stmt.setInt(3, tiket.getStokKursi());
            stmt.setString(4, tiket.getKodeTiket());
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Gagal mengubah tiket: " + e.getMessage());
        }
    }

    @Override
    public void hapusTiket(String kodeTiket) {
        String sql = "DELETE FROM tiket WHERE kode_tiket = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, kodeTiket);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            System.out.println("Gagal menghapus tiket: " + e.getMessage());
        }
    }

    @Override
    public Tiket cariBerdasarkanKode(String kodeTiket) {
        String sql = "SELECT * FROM tiket WHERE kode_tiket = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, kodeTiket);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Tiket(
                        rs.getString("kode_tiket"),
                        rs.getString("tujuan"),
                        rs.getDouble("harga"),
                        rs.getInt("stok_kursi")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan saat mencari tiket: " + e.getMessage());
        }
        return null;
    }

    // --- IMPLEMENTASI FITUR BARU ---

    @Override
    public List<Tiket> cariBerdasarkanTujuan(String tujuan) {
        List<Tiket> listTiket = new ArrayList<>();
        // Menggunakan LIKE agar pencarian lebih fleksibel (tidak harus sama persis)
        String sql = "SELECT * FROM tiket WHERE tujuan LIKE ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + tujuan + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Tiket t = new Tiket(
                        rs.getString("kode_tiket"),
                        rs.getString("tujuan"),
                        rs.getDouble("harga"),
                        rs.getInt("stok_kursi")
                    );
                    listTiket.add(t);
                }
            }
        } catch (SQLException e) {
            System.out.println("[Error] Gagal mencari tiket: " + e.getMessage());
        }
        return listTiket;
    }

@Override
    public boolean beliTiket(String kodeTiket, int jumlahBeli, List<String> daftarPenumpang) {
        String updateStokSql = "UPDATE tiket SET stok_kursi = stok_kursi - ? WHERE kode_tiket = ? AND stok_kursi >= ?";
        String insertRiwayatSql = "INSERT INTO riwayat_transaksi (kode_tiket, jumlah_beli, total_bayar) VALUES (?, ?, (SELECT harga * ? FROM tiket WHERE kode_tiket = ?))";
        String insertManifestSql = "INSERT INTO manifest_penumpang (id_transaksi, nama_penumpang) VALUES (?, ?)";
        
        Connection conn = null;
        PreparedStatement stmtUpdate = null;
        PreparedStatement stmtInsert = null;
        PreparedStatement stmtManifest = null;

        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // Mulai Transaksi
            
            // 1. Kurangi Stok
            stmtUpdate = conn.prepareStatement(updateStokSql);
            stmtUpdate.setInt(1, jumlahBeli);
            stmtUpdate.setString(2, kodeTiket);
            stmtUpdate.setInt(3, jumlahBeli);
            if (stmtUpdate.executeUpdate() == 0) {
                conn.rollback();
                return false; 
            }

            // 2. Catat Riwayat & Ambil ID Transaksi yang ter-generate
            stmtInsert = conn.prepareStatement(insertRiwayatSql, Statement.RETURN_GENERATED_KEYS);
            stmtInsert.setString(1, kodeTiket);
            stmtInsert.setInt(2, jumlahBeli);
            stmtInsert.setInt(3, jumlahBeli);
            stmtInsert.setString(4, kodeTiket);
            stmtInsert.executeUpdate();

            ResultSet generatedKeys = stmtInsert.getGeneratedKeys();
            int idTransaksi = -1;
            if (generatedKeys.next()) {
                idTransaksi = generatedKeys.getInt(1);
            }

            // 3. Catat Manifest Penumpang (Batch Insert)
            stmtManifest = conn.prepareStatement(insertManifestSql);
            for (String nama : daftarPenumpang) {
                stmtManifest.setInt(1, idTransaksi);
                stmtManifest.setString(2, nama);
                stmtManifest.addBatch(); // Kumpulkan antrean query
            }
            stmtManifest.executeBatch(); // Eksekusi sekaligus

            conn.commit(); // Simpan permanen
            return true;
            
        } catch (SQLException e) {
            System.out.println("[Error] Transaksi gagal: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            return false;
        } finally {
            try {
                if (stmtUpdate != null) stmtUpdate.close();
                if (stmtInsert != null) stmtInsert.close();
                if (stmtManifest != null) stmtManifest.close();
                if (conn != null) { conn.setAutoCommit(true); conn.close(); }
            } catch (SQLException e) {}
        }
    }  

    @Override
    public void exportLaporanHarianCSV() {
        String sql = "SELECT r.id_transaksi, r.kode_tiket, r.jumlah_beli, r.total_bayar, r.waktu_transaksi, m.nama_penumpang " +
                     "FROM riwayat_transaksi r " +
                     "JOIN manifest_penumpang m ON r.id_transaksi = m.id_transaksi " +
                     "WHERE DATE(r.waktu_transaksi) = CURDATE() " +
                     "ORDER BY r.id_transaksi";
                     
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
             
            List<String> barisData = new ArrayList<>();
            while (rs.next()) {
                String baris = String.format("%d,%s,%d,%.2f,\"%s\",\"%s\"",
                        rs.getInt("id_transaksi"),
                        rs.getString("kode_tiket"),
                        rs.getInt("jumlah_beli"),
                        rs.getDouble("total_bayar"),
                        rs.getString("waktu_transaksi"),
                        rs.getString("nama_penumpang")
                );
                barisData.add(baris);
            }
            
            // Lempar ke utilitas cetak
            id.ac.kampus.tiket.util.LayananCetak.buatFileCSV("Laporan_Shift_Hari_Ini.csv", 
                    "ID_Transaksi,Kode_Tiket,Jumlah_Beli,Total_Bayar,Waktu_Transaksi,Nama_Penumpang", 
                    barisData);
                    
        } catch (SQLException e) {
            System.out.println("[Error] Gagal menarik data laporan: " + e.getMessage());
        }
    }
}