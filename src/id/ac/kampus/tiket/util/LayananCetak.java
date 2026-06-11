package id.ac.kampus.tiket.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LayananCetak {

    // Fitur 1: Generate QR Code ASLI (Format PNG)
    public static void generateRealQR(String kodeTransaksi, String tujuan, int jumlah, double totalBayar) {
        // Ini adalah data yang akan muncul jika QR Code di-scan pakai kamera HP
        String dataPayload = "=== TIKET BOARDING PASS ===\n" +
                             "ID TRX : " + kodeTransaksi + "\n" +
                             "Tujuan : " + tujuan + "\n" +
                             "Kursi  : " + jumlah + " Penumpang\n" +
                             "Status : LUNAS (Rp" + totalBayar + ")";
        
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            // Membuat matriks QR Code ukuran 250x250 pixel
            BitMatrix bitMatrix = qrCodeWriter.encode(dataPayload, BarcodeFormat.QR_CODE, 250, 250);
            
            // Menyimpan gambar ke direktori project
            String namaFile = "QR_" + kodeTransaksi + ".png";
            Path path = FileSystems.getDefault().getPath(namaFile);
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
            
            System.out.println("[-] QR Code Asli berhasil di-generate: " + namaFile);
        } catch (Exception e) {
            System.out.println("[Error] Gagal membuat QR Asli: " + e.getMessage());
        }
    }

    // Fitur 2: Cetak Struk Boarding Pass (Format TXT)
    public static void cetakStruk(String kodeTransaksi, String tujuan, int jumlah, double total) {
        String namaFile = "Struk_" + kodeTransaksi + ".txt";
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");  
        LocalDateTime now = LocalDateTime.now();  

        try (FileWriter writer = new FileWriter(namaFile)) {
            writer.write("====================================\n");
            writer.write("      STRUK TIKET & BOARDING PASS     \n");
            writer.write("====================================\n");
            writer.write("ID Transaksi : " + kodeTransaksi + "\n");
            writer.write("Waktu Cetak  : " + dtf.format(now) + "\n");
            writer.write("------------------------------------\n");
            writer.write("Tujuan       : " + tujuan + "\n");
            writer.write("Jumlah Tiket : " + jumlah + " Kursi\n");
            writer.write("Total Bayar  : Rp " + total + "\n");
            writer.write("------------------------------------\n");
            writer.write(" Harap scan QR Code saat boarding \n");
            writer.write("====================================\n");
            System.out.println("[-] Struk fisik berhasil dicetak: " + namaFile);
        } catch (IOException e) {
            System.out.println("[Error] Gagal mencetak struk: " + e.getMessage());
        }
    }

    // Fitur 3: Export Data ke CSV (Bisa dibuka di Excel)
    public static void buatFileCSV(String namaFile, String header, java.util.List<String> data) {
        try (FileWriter writer = new FileWriter(namaFile)) {
            writer.write(header + "\n");
            for (String baris : data) {
                writer.write(baris + "\n");
            }
            System.out.println("[-] Laporan berhasil di-export ke: " + namaFile);
        } catch (IOException e) {
            System.out.println("[Error] Gagal membuat file CSV: " + e.getMessage());
        }
    }
}