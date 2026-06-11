# Sistem Manajemen Operasional Loket Tiket (CLI)
**Project Akhir Semester (UAS) - Pemrograman Berorientasi Objek**

Oleh: **Jojo Prawinata Situmeang** (NIM: 3337240060)
Program Studi: Informatika, Semester 4 - Universitas Sultan Ageng Tirtayasa

---

## 📌 Deskripsi Proyek
Aplikasi berbasis Command Line Interface (CLI) menggunakan Java murni dan MySQL untuk mendigitalisasi operasional loket tiket armada darat dan kapal. Sistem ini dibangun dengan menerapkan **Clean Architecture (DAO Pattern)** secara penuh, memastikan pemisahan yang disiplin antara antarmuka pengguna, logika bisnis, dan akses *database*.

## 🚀 Fitur Unggulan
1. **Otentikasi Multi-Role:** Pemisahan hak akses antara Admin (Manajemen Data & Laporan) dan Kasir (Layanan Transaksi).
2. **ACID Transaction:** Memastikan integritas data saat transaksi pembelian tiket dan pencatatan stok.
3. **Pencatatan Manifest:** Perekaman nama setiap penumpang sesuai standar regulasi keselamatan.
4. **Cetak Boarding Pass & QR Code:** Terintegrasi dengan *library* Google ZXing untuk menghasilkan QR Code asli yang dapat di-scan.
5. **Export Laporan:** Pembuatan laporan rekap shift harian otomatis dalam format CSV.

## 🛠️ Persyaratan Sistem (Prerequisites)
Pastikan environment berikut telah terpasang:
- Java Development Kit (JDK) 11 atau lebih baru
- MySQL Database Server (XAMPP/Laragon)
- Library Eksternal (terlampir di folder `/lib`):
  - `mysql-connector-j-9.7.0.jar`
  - `zxing-core-3.5.3.jar`
  - `zxing-javase-3.5.3.jar`

## ⚙️ Cara Menjalankan Aplikasi
1. Buka MySQL dan buat database baru bernama `db_tiket_bus`.
2. Import file `db_tiket_bus.sql` yang telah disediakan ke dalam database tersebut.
3. Buka proyek ini di IDE/Text Editor (disarankan VS Code dengan Java Extension Pack).
4. Pastikan folder `/lib` sudah masuk ke dalam *Referenced Libraries* (Classpath).
5. Jalankan file `Application.java` yang berada di package `id.ac.kampus.tiket.main`.

## 🔐 Kredensial Default
Untuk menguji fitur manajemen penuh, gunakan akses Admin:
- **Role:** 1 (Admin)
- **PIN:** `12345`"# PBO" 
