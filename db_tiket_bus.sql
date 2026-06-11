-- phpMyAdmin SQL Dump
-- version 6.0.0-dev+20251028.950e2c6e37
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Jun 02, 2026 at 10:44 AM
-- Server version: 8.4.3
-- PHP Version: 8.3.26

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_tiket_bus`
--

-- --------------------------------------------------------

--
-- Table structure for table `manifest_penumpang`
--

CREATE TABLE `manifest_penumpang` (
  `id_manifest` int NOT NULL,
  `id_transaksi` int NOT NULL,
  `nama_penumpang` varchar(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `manifest_penumpang`
--

INSERT INTO `manifest_penumpang` (`id_manifest`, `id_transaksi`, `nama_penumpang`) VALUES
(1, 6, 'jo'),
(2, 6, 'joa'),
(3, 6, 'ja'),
(4, 6, 'ca'),
(5, 6, 'cax'),
(6, 6, 'xa'),
(7, 6, 'fa'),
(8, 6, 'fas'),
(9, 6, 'caw'),
(10, 6, 'er'),
(11, 6, 'ea'),
(12, 6, 'ew'),
(13, 7, '1a'),
(14, 8, 'ii');

-- --------------------------------------------------------

--
-- Table structure for table `riwayat_transaksi`
--

CREATE TABLE `riwayat_transaksi` (
  `id_transaksi` int NOT NULL,
  `kode_tiket` varchar(50) DEFAULT NULL,
  `jumlah_beli` int DEFAULT NULL,
  `total_bayar` double DEFAULT NULL,
  `waktu_transaksi` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `riwayat_transaksi`
--

INSERT INTO `riwayat_transaksi` (`id_transaksi`, `kode_tiket`, `jumlah_beli`, `total_bayar`, `waktu_transaksi`) VALUES
(1, '2', 3, 135000, '2026-06-02 09:23:05'),
(2, '2', 1, 45000, '2026-06-02 09:29:31'),
(3, '2', 1, 45000, '2026-06-02 09:32:52'),
(4, '2', 1, 45000, '2026-06-02 09:34:15'),
(5, '2', 1, 45000, '2026-06-02 10:20:13'),
(6, '2', 12, 540000, '2026-06-02 10:38:50'),
(7, '2', 1, 45000, '2026-06-02 10:39:26'),
(8, '2', 1, 45000, '2026-06-02 10:41:58');

-- --------------------------------------------------------

--
-- Table structure for table `tiket`
--

CREATE TABLE `tiket` (
  `kode_tiket` varchar(50) NOT NULL,
  `tujuan` varchar(100) NOT NULL,
  `harga` double NOT NULL,
  `stok_kursi` int NOT NULL
) ;

--
-- Dumping data for table `tiket`
--

INSERT INTO `tiket` (`kode_tiket`, `tujuan`, `harga`, `stok_kursi`) VALUES
('2', 'Cilegon', 45000, 12);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `manifest_penumpang`
--
ALTER TABLE `manifest_penumpang`
  ADD PRIMARY KEY (`id_manifest`),
  ADD KEY `id_transaksi` (`id_transaksi`);

--
-- Indexes for table `riwayat_transaksi`
--
ALTER TABLE `riwayat_transaksi`
  ADD PRIMARY KEY (`id_transaksi`),
  ADD KEY `kode_tiket` (`kode_tiket`);

--
-- Indexes for table `tiket`
--
ALTER TABLE `tiket`
  ADD PRIMARY KEY (`kode_tiket`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `manifest_penumpang`
--
ALTER TABLE `manifest_penumpang`
  MODIFY `id_manifest` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `riwayat_transaksi`
--
ALTER TABLE `riwayat_transaksi`
  MODIFY `id_transaksi` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `manifest_penumpang`
--
ALTER TABLE `manifest_penumpang`
  ADD CONSTRAINT `manifest_penumpang_ibfk_1` FOREIGN KEY (`id_transaksi`) REFERENCES `riwayat_transaksi` (`id_transaksi`) ON DELETE CASCADE;

--
-- Constraints for table `riwayat_transaksi`
--
ALTER TABLE `riwayat_transaksi`
  ADD CONSTRAINT `riwayat_transaksi_ibfk_1` FOREIGN KEY (`kode_tiket`) REFERENCES `tiket` (`kode_tiket`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
