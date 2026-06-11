package id.ac.kampus.tiket.main;

import id.ac.kampus.tiket.dao.TiketDAO;
import id.ac.kampus.tiket.dao.impl.TiketDAOImpl;
import id.ac.kampus.tiket.entity.Tiket;
import id.ac.kampus.tiket.util.LayananCetak;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Application {
    private static final TiketDAO tiketDAO = new TiketDAOImpl();
    private static final Scanner scanner = new Scanner(System.in);
    private static boolean isAdmin = false; // Status Role Login

    public static void main(String[] args) {
        if (!sistemLogin()) {
            System.out.println("Gagal login. Sistem dihentikan.");
            return;
        }

        boolean isRunning = true;
        while (isRunning) {
            tampilkanMenu();
            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine(); 

                switch (pilihan) {
                    case 1: if (isAdmin) menuTambahTiket(); else aksesDitolak(); break;
                    case 2: menuLihatTiket(); break;
                    case 3: if (isAdmin) menuUbahTiket(); else aksesDitolak(); break;
                    case 4: if (isAdmin) menuHapusTiket(); else aksesDitolak(); break;
                    case 5: menuCariTujuan(); break;
                    case 6: menuBeliTiket(); break;
                    case 7: if (isAdmin) menuExportLaporan(); else aksesDitolak(); break;
                    case 8:
                        System.out.println("Menutup sesi shift. Terima kasih!");
                        isRunning = false;
                        break;
                    default:
                        System.out.println("[Peringatan] Pilihan tidak valid.");
                }
            } catch (InputMismatchException e) {
                System.out.println("[Error] Input harus berupa angka!");
                scanner.nextLine(); 
            } catch (Exception e) {
                System.out.println("[Error] Kesalahan sistem: " + e.getMessage());
            }
        }
    }

    private static boolean sistemLogin() {
        System.out.println("=== OTENTIKASI SISTEM LOKET ===");
        System.out.println("1. Login Admin (Akses Penuh)");
        System.out.println("2. Login Petugas Loket (Hanya Transaksi)");
        System.out.print("Pilih role: ");
        int role = scanner.nextInt();
        scanner.nextLine();

        if (role == 1) {
            System.out.print("Masukkan PIN Admin: ");
            String pin = scanner.nextLine();
            if (pin.equals("12345")) { // Hardcode PIN sederhana
                isAdmin = true;
                System.out.println("Login berhasil sebagai Admin.");
                return true;
            } else {
                System.out.println("PIN Salah!");
                return false;
            }
        } else if (role == 2) {
            isAdmin = false;
            System.out.println("Login berhasil sebagai Petugas Loket.");
            return true;
        }
        return false;
    }

    private static void aksesDitolak() {
        System.out.println("[Akses Ditolak] Menu ini hanya bisa diakses oleh Admin Manajer.");
    }

    private static void tampilkanMenu() {
        System.out.println("\n=== SISTEM OPERASIONAL LOKET TIKET ===");
        if (isAdmin) {
            System.out.println("[ Manajemen Data - ADMIN ]");
            System.out.println("1. Tambah Jadwal Tiket");
            System.out.println("3. Ubah Data Tiket");
            System.out.println("4. Hapus Tiket");
            System.out.println("7. Export Laporan Tutup Shift (CSV)");
        }
        System.out.println("[ Layanan Penumpang ]");
        System.out.println("2. Lihat Semua Tiket");
        System.out.println("5. Cari Tiket via Tujuan");
        System.out.println("6. Transaksi Beli Tiket (Input Manifest)");
        System.out.println("8. Logout / Keluar");
        System.out.print("Pilih menu: ");
    }
    private static void menuTambahTiket() {
        System.out.println("\n-- Tambah Tiket Baru --");
        System.out.print("Kode Tiket: ");
        String kode = scanner.nextLine();

        // Validasi Unik
        if (tiketDAO.cariBerdasarkanKode(kode) != null) {
            System.out.println("[Peringatan] Kode tiket '" + kode + "' sudah terdaftar di database! Proses dibatalkan.");
            return;
        }

        System.out.print("Tujuan: ");
        String tujuan = scanner.nextLine();

        double harga = inputDoubleValidasi("Harga (Rp): ");
        if (harga < 0) return; // Kembali ke menu utama jika minus

        int stok = inputIntValidasi("Stok Kursi: ");
        if (stok < 0) return;

        Tiket tiketBaru = new Tiket(kode, tujuan, harga, stok);
        tiketDAO.tambahTiket(tiketBaru);
        System.out.println("[Sukses] Tiket berhasil ditambahkan!");
    }

    private static void menuLihatTiket() {
        System.out.println("\n-- Daftar Tiket Bus --");
        List<Tiket> tiketList = tiketDAO.lihatSemuaTiket();
        
        if (tiketList.isEmpty()) {
            System.out.println("Data tiket masih kosong.");
            return;
        }

        System.out.printf("%-15s %-20s %-15s %-10s\n", "KODE TIKET", "TUJUAN", "HARGA", "STOK KURSI");
        System.out.println("-------------------------------------------------------------------");
        for (Tiket t : tiketList) {
            System.out.printf("%-15s %-20s Rp%-13.2f %-10d\n", 
                    t.getKodeTiket(), t.getTujuan(), t.getHarga(), t.getStokKursi());
        }
    }

    private static void menuUbahTiket() {
        System.out.println("\n-- Ubah Data Tiket --");
        System.out.print("Masukkan Kode Tiket yang akan diubah: ");
        String kode = scanner.nextLine();

        Tiket tiketLama = tiketDAO.cariBerdasarkanKode(kode);
        if (tiketLama == null) {
            System.out.println("[Error] Tiket dengan kode '" + kode + "' tidak ditemukan.");
            return;
        }

        System.out.print("Tujuan Baru (" + tiketLama.getTujuan() + "): ");
        String tujuan = scanner.nextLine();
        if (tujuan.trim().isEmpty()) tujuan = tiketLama.getTujuan();

        double harga = inputDoubleValidasi("Harga Baru (Rp " + tiketLama.getHarga() + "): ");
        if (harga < 0) return;

        int stok = inputIntValidasi("Stok Kursi Baru (" + tiketLama.getStokKursi() + "): ");
        if (stok < 0) return;

        Tiket tiketUpdate = new Tiket(kode, tujuan, harga, stok);
        tiketDAO.ubahTiket(tiketUpdate);
        System.out.println("[Sukses] Data tiket berhasil diperbarui!");
    }

    private static void menuHapusTiket() {
        System.out.println("\n-- Hapus Tiket --");
        System.out.print("Masukkan Kode Tiket yang akan dihapus: ");
        String kode = scanner.nextLine();

        if (tiketDAO.cariBerdasarkanKode(kode) == null) {
            System.out.println("[Error] Tiket dengan kode '" + kode + "' tidak ditemukan.");
            return;
        }

        tiketDAO.hapusTiket(kode);
        System.out.println("[Sukses] Tiket berhasil dihapus!");
    }

    private static void menuCariTujuan() {
        System.out.println("\n-- Cari Keberangkatan --");
        System.out.print("Masukkan kota tujuan (misal: Merak/Jakarta): ");
        String tujuan = scanner.nextLine();
        
        List<Tiket> hasil = tiketDAO.cariBerdasarkanTujuan(tujuan);
        
        if (hasil.isEmpty()) {
            System.out.println("Maaf, tiket dengan tujuan '" + tujuan + "' tidak ditemukan/belum tersedia.");
        } else {
            System.out.println("Ditemukan " + hasil.size() + " jadwal keberangkatan:");
            System.out.printf("%-15s %-20s %-15s %-10s\n", "KODE", "TUJUAN", "HARGA", "SISA KURSI");
            System.out.println("-------------------------------------------------------------------");
            for (Tiket t : hasil) {
                System.out.printf("%-15s %-20s Rp%-13.2f %-10d\n", 
                        t.getKodeTiket(), t.getTujuan(), t.getHarga(), t.getStokKursi());
            }
        }
    }

private static void menuBeliTiket() {
        System.out.println("\n-- Transaksi Penjualan Tiket --");
        System.out.print("Masukkan Kode Tiket yang ingin dibeli: ");
        String kode = scanner.nextLine();
        
        Tiket tiket = tiketDAO.cariBerdasarkanKode(kode);
        if (tiket == null) {
            System.out.println("[Error] Kode tiket tidak valid.");
            return;
        }
        
        System.out.println("Tujuan: " + tiket.getTujuan() + " | Sisa Kursi: " + tiket.getStokKursi() + " | Harga: Rp" + tiket.getHarga());
        
        int jumlah = inputIntValidasi("Jumlah tiket yang dibeli: "); // Pastikan fungsi inputIntValidasi masih ada di bawah
        if (jumlah <= 0 || jumlah > tiket.getStokKursi()) {
            System.out.println("[Error] Transaksi ditolak! Jumlah tidak valid atau sisa kursi kurang.");
            return;
        }
        
        // Input Manifest Penumpang
        List<String> manifes = new ArrayList<>();
        System.out.println("\n[ Form Manifest Penumpang ]");
        for (int i = 1; i <= jumlah; i++) {
            System.out.print("Masukkan Nama Penumpang ke-" + i + ": ");
            String nama = scanner.nextLine();
            manifes.add(nama);
        }
        
        boolean sukses = tiketDAO.beliTiket(kode, jumlah, manifes);
        if (sukses) {
            double totalHarga = tiket.getHarga() * jumlah;
            String kodeTransaksi = "TRX-" + kode + "-" + (int)(Math.random() * 100000);

            System.out.println("\n>>> [TRANSAKSI BERHASIL] <<<");
            System.out.println("Total Bayar: Rp" + totalHarga);
            
            LayananCetak.generateRealQR(kodeTransaksi, tiket.getTujuan(), jumlah, totalHarga);
            LayananCetak.cetakStruk(kodeTransaksi, tiket.getTujuan(), jumlah, totalHarga);
        } else {
            System.out.println("[Error] Transaksi gagal diproses.");
        }
    }

    private static void menuExportLaporan() {
        System.out.println("\n-- Menarik Data Penjualan Hari Ini --");
        tiketDAO.exportLaporanHarianCSV();
    }
    // --- Utility Methods untuk Validasi Input (Mencegah Crash dan Nilai Minus) ---

    private static double inputDoubleValidasi(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double nilai = scanner.nextDouble();
                scanner.nextLine(); // consume newline
                if (nilai < 0) {
                    System.out.println("[Error] Nilai tidak boleh minus (< 0)!");
                    return -1; // Mengembalikan nilai indikator error
                }
                return nilai;
            } catch (InputMismatchException e) {
                System.out.println("[Error] Input harus berupa angka desimal (gunakan koma/titik sesuai locale)!");
                scanner.nextLine();
            }
        }
    }

    private static int inputIntValidasi(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int nilai = scanner.nextInt();
                scanner.nextLine(); // consume newline
                if (nilai < 0) {
                    System.out.println("[Error] Nilai tidak boleh minus (< 0)!");
                    return -1; // Mengembalikan nilai indikator error
                }
                return nilai;
            } catch (InputMismatchException e) {
                System.out.println("[Error] Input harus berupa angka bulat!");
                scanner.nextLine();
            }
        }
    }
}