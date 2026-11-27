-- phpMyAdmin SQL Dump
-- version 5.2.2
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Nov 27, 2026 at 01:40 PM
-- Server version: 8.0.43
-- PHP Version: 8.3.26

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `ormawasmart`
--

-- --------------------------------------------------------

--
-- Table structure for table `aktivitas`
--

CREATE TABLE `aktivitas` (
  `id` bigint UNSIGNED NOT NULL,
  `organisasi_id` bigint UNSIGNED NOT NULL,
  `user_id` bigint UNSIGNED DEFAULT NULL,
  `kegiatan_id` bigint UNSIGNED DEFAULT NULL,
  `kegiatan_judul` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `aksi` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `deskripsi` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `aktivitas`
--

INSERT INTO `aktivitas` (`id`, `organisasi_id`, `user_id`, `kegiatan_id`, `kegiatan_judul`, `aksi`, `deskripsi`, `created_at`, `updated_at`) VALUES
(1, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'buat_proposal', 'Membuat proposal kegiatan', '2026-11-19 04:39:09', '2026-11-19 04:39:09'),
(2, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'tambah_anggaran', 'Menambah item RAB: Nasi Kotak', '2026-11-19 04:42:48', '2026-11-19 04:42:48'),
(3, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'tambah_anggaran', 'Menambah item RAB: Sewa gedung', '2026-11-19 04:43:35', '2026-11-19 04:43:35'),
(4, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'tambah_anggaran', 'Menambah item RAB: Honor MC', '2026-11-19 04:46:34', '2026-11-19 04:46:34'),
(5, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'ajukan_proposal', 'Mengajukan proposal ke Pembina', '2026-11-19 04:46:53', '2026-11-19 04:46:53'),
(6, 2, 2, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'proposal_setuju', 'Menyetujui PROPOSAL', '2026-11-19 05:09:16', '2026-11-19 05:09:16'),
(7, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'catat_realisasi', 'Mencatat realisasi Rp 3.000.000 untuk Nasi Kotak', '2026-11-19 05:54:16', '2026-11-19 05:54:16'),
(8, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'catat_realisasi', 'Mencatat realisasi Rp 4.000.000 untuk Sewa gedung', '2026-11-19 05:54:53', '2026-11-19 05:54:53'),
(9, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'catat_realisasi', 'Mencatat realisasi Rp 600.000 untuk Honor MC', '2026-11-19 05:55:26', '2026-11-19 05:55:26'),
(10, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'unggah_dokumentasi', 'Mengunggah foto dokumentasi', '2026-11-19 05:55:55', '2026-11-19 05:55:55'),
(11, 2, 10, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'ajukan_lpj', 'Mengajukan LPJ ke Pembina', '2026-11-19 05:56:06', '2026-11-19 05:56:06'),
(12, 2, 2, 1, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'lpj_setuju', 'Menyetujui LPJ', '2026-11-19 05:58:34', '2026-11-19 05:58:34'),
(13, 4, 11, 2, 'Mini workshop', 'buat_proposal', 'Membuat proposal kegiatan', '2026-11-19 06:34:39', '2026-11-19 06:34:39'),
(14, 4, 11, 2, 'Mini workshop', 'tambah_anggaran', 'Menambah item RAB: Nasi kotak', '2026-11-19 06:35:26', '2026-11-19 06:35:26'),
(15, 4, 11, 2, 'Mini workshop', 'ajukan_proposal', 'Mengajukan proposal ke Pembina', '2026-11-19 06:35:30', '2026-11-19 06:35:30'),
(16, 4, 4, 2, 'Mini workshop', 'proposal_setuju', 'Menyetujui PROPOSAL', '2026-11-19 06:36:46', '2026-11-19 06:36:46'),
(17, 4, 11, 2, 'Mini workshop', 'catat_realisasi', 'Mencatat realisasi Rp 2.500.000 untuk Nasi kotak', '2026-11-19 06:38:13', '2026-11-19 06:38:13'),
(18, 4, 11, 2, 'Mini workshop', 'unggah_dokumentasi', 'Mengunggah foto dokumentasi', '2026-11-19 06:38:39', '2026-11-19 06:38:39'),
(19, 4, 11, 2, 'Mini workshop', 'ajukan_lpj', 'Mengajukan LPJ ke Pembina', '2026-11-19 06:38:42', '2026-11-19 06:38:42'),
(20, 4, 4, 2, 'Mini workshop', 'lpj_setuju', 'Menyetujui LPJ', '2026-11-19 06:42:58', '2026-11-19 06:42:58'),
(21, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'buat_proposal', 'Membuat proposal kegiatan', '2026-11-21 06:17:17', '2026-11-21 06:17:17'),
(22, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'tambah_anggaran', 'Menambah item RAB: Spanduk', '2026-11-21 06:20:34', '2026-11-21 06:20:34'),
(23, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'tambah_anggaran', 'Menambah item RAB: Modul & lembar kerja siswa', '2026-11-21 06:22:17', '2026-11-21 06:22:17'),
(24, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'ajukan_proposal', 'Mengajukan proposal ke Pembina', '2026-11-21 06:23:20', '2026-11-21 06:23:20'),
(25, 5, 12, 4, 'Tech Talk: Menavigasi Masa Depan AI dan Machine Learning di Dunia Industri', 'buat_proposal', 'Membuat proposal kegiatan', '2026-11-21 06:26:12', '2026-11-21 06:26:12'),
(26, 5, 12, 4, 'Tech Talk: Menavigasi Masa Depan AI dan Machine Learning di Dunia Industri', 'tambah_anggaran', 'Menambah item RAB: Gudang', '2026-11-21 06:27:35', '2026-11-21 06:27:35'),
(27, 5, 12, 4, 'Tech Talk: Menavigasi Masa Depan AI dan Machine Learning di Dunia Industri', 'tambah_anggaran', 'Menambah item RAB: Snack box', '2026-11-21 06:28:35', '2026-11-21 06:28:35'),
(28, 5, 12, 4, 'Tech Talk: Menavigasi Masa Depan AI dan Machine Learning di Dunia Industri', 'ajukan_proposal', 'Mengajukan proposal ke Pembina', '2026-11-21 06:28:42', '2026-11-21 06:28:42'),
(29, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'buat_proposal', 'Membuat proposal kegiatan', '2026-11-21 06:31:02', '2026-11-21 06:31:02'),
(30, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'tambah_anggaran', 'Menambah item RAB: Gedung', '2026-11-21 06:32:31', '2026-11-21 06:32:31'),
(31, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'tambah_anggaran', 'Menambah item RAB: Banner', '2026-11-21 06:32:57', '2026-11-21 06:32:57'),
(32, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'tambah_anggaran', 'Menambah item RAB: Snack peserta', '2026-11-21 06:33:44', '2026-11-21 06:33:44'),
(33, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'ajukan_proposal', 'Mengajukan proposal ke Pembina', '2026-11-21 06:33:48', '2026-11-21 06:33:48'),
(34, 5, 5, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'proposal_setuju', 'Menyetujui PROPOSAL', '2026-11-21 06:36:58', '2026-11-21 06:36:58'),
(35, 5, 5, 4, 'Tech Talk: Menavigasi Masa Depan AI dan Machine Learning di Dunia Industri', 'proposal_setuju', 'Menyetujui PROPOSAL', '2026-11-21 06:37:15', '2026-11-21 06:37:15'),
(36, 5, 5, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'proposal_setuju', 'Menyetujui PROPOSAL', '2026-11-21 06:37:22', '2026-11-21 06:37:22'),
(37, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'unggah_dokumentasi', 'Mengunggah foto dokumentasi', '2026-11-21 06:41:36', '2026-11-21 06:41:36'),
(38, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'unggah_dokumentasi', 'Mengunggah foto dokumentasi', '2026-11-21 06:41:52', '2026-11-21 06:41:52'),
(39, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'hapus_dokumentasi', 'Menghapus foto dokumentasi', '2026-11-21 06:41:58', '2026-11-21 06:41:58'),
(40, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'catat_realisasi', 'Mencatat realisasi Rp 1.500.000 untuk Gedung', '2026-11-21 06:43:32', '2026-11-21 06:43:32'),
(41, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'catat_realisasi', 'Mencatat realisasi Rp 70.000 untuk Banner', '2026-11-21 06:44:37', '2026-11-21 06:44:37'),
(42, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'catat_realisasi', 'Mencatat realisasi Rp 700.000 untuk Snack peserta', '2026-11-21 06:45:06', '2026-11-21 06:45:06'),
(43, 5, 12, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'ajukan_lpj', 'Mengajukan LPJ ke Pembina', '2026-11-21 06:45:39', '2026-11-21 06:45:39'),
(44, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'unggah_dokumentasi', 'Mengunggah foto dokumentasi', '2026-11-21 06:47:26', '2026-11-21 06:47:26'),
(45, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'catat_realisasi', 'Mencatat realisasi Rp 100.000 untuk Spanduk', '2026-11-21 06:47:52', '2026-11-21 06:47:52'),
(46, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'catat_realisasi', 'Mencatat realisasi Rp 4.500.000 untuk Modul & lembar kerja siswa', '2026-11-21 06:48:19', '2026-11-21 06:48:19'),
(47, 5, 12, 3, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'ajukan_lpj', 'Mengajukan LPJ ke Pembina', '2026-11-21 06:48:27', '2026-11-21 06:48:27'),
(48, 5, 5, 5, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'lpj_setuju', 'Menyetujui LPJ', '2026-11-21 06:50:28', '2026-11-21 06:50:28'),
(49, 5, 12, 6, 'Ilkom Peduli', 'buat_proposal', 'Membuat proposal kegiatan', '2026-11-23 22:28:26', '2026-11-23 22:28:26'),
(50, 5, 12, 6, 'Ilkom Peduli', 'tambah_anggaran', 'Menambah item RAB: nasi kotak', '2026-11-23 22:29:31', '2026-11-23 22:29:31'),
(51, 5, 12, 6, 'Ilkom Peduli', 'ajukan_proposal', 'Mengajukan proposal ke Pembina', '2026-11-23 22:29:35', '2026-11-23 22:29:35'),
(52, 5, 5, 6, 'Ilkom Peduli', 'proposal_setuju', 'Menyetujui PROPOSAL', '2026-11-23 22:31:40', '2026-11-23 22:31:40'),
(53, 5, 12, 6, 'Ilkom Peduli', 'unggah_dokumentasi', 'Mengunggah foto dokumentasi', '2026-11-23 22:32:52', '2026-11-23 22:32:52'),
(54, 5, 12, 6, 'Ilkom Peduli', 'catat_realisasi', 'Mencatat realisasi Rp 1.200.000 untuk nasi kotak', '2026-11-23 22:33:44', '2026-11-23 22:33:44'),
(55, 5, 12, 6, 'Ilkom Peduli', 'ajukan_lpj', 'Mengajukan LPJ ke Pembina', '2026-11-23 22:33:50', '2026-11-23 22:33:50'),
(56, 5, 5, 6, 'Ilkom Peduli', 'lpj_tolak', 'Menolak LPJ', '2026-11-23 22:35:17', '2026-11-23 22:35:17'),
(57, 5, 12, 6, 'Ilkom Peduli', 'revisi_lpj', 'Mengajukan ulang LPJ setelah revisi', '2026-11-23 22:36:58', '2026-11-23 22:36:58');

-- --------------------------------------------------------

--
-- Table structure for table `anggarans`
--

CREATE TABLE `anggarans` (
  `id` bigint UNSIGNED NOT NULL,
  `kegiatan_id` bigint UNSIGNED NOT NULL,
  `nama_item` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `kategori` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Lainnya',
  `volume` int UNSIGNED NOT NULL DEFAULT '1',
  `satuan` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'unit',
  `harga_satuan` bigint UNSIGNED NOT NULL,
  `subtotal` bigint UNSIGNED NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `anggarans`
--

INSERT INTO `anggarans` (`id`, `kegiatan_id`, `nama_item`, `kategori`, `volume`, `satuan`, `harga_satuan`, `subtotal`, `created_at`, `updated_at`) VALUES
(1, 1, 'Nasi Kotak', 'Konsumsi', 150, 'Box', 20000, 3000000, '2026-11-19 04:42:48', '2026-11-19 04:42:48'),
(2, 1, 'Sewa gedung', 'Sewa', 1, 'aula', 5000000, 5000000, '2026-11-19 04:43:35', '2026-11-19 04:43:35'),
(3, 1, 'Honor MC', 'Honor', 2, 'orang', 300000, 600000, '2026-11-19 04:46:34', '2026-11-19 04:46:34'),
(4, 2, 'Nasi kotak', 'Konsumsi', 100, 'kotak', 25000, 2500000, '2026-11-19 06:35:26', '2026-11-19 06:35:26'),
(5, 3, 'Spanduk', 'Publikasi', 1, 'buah', 100000, 100000, '2026-11-21 06:20:34', '2026-11-21 06:20:34'),
(6, 3, 'Modul & lembar kerja siswa', 'Perlengkapan', 150, 'paket', 30000, 4500000, '2026-11-21 06:22:17', '2026-11-21 06:22:17'),
(7, 4, 'Gudang', 'Sewa', 1, 'Ruang', 3000000, 3000000, '2026-11-21 06:27:35', '2026-11-21 06:27:35'),
(8, 4, 'Snack box', 'Konsumsi', 100, 'kotak', 15000, 1500000, '2026-11-21 06:28:35', '2026-11-21 06:28:35'),
(9, 5, 'Gedung', 'Sewa', 3, 'hari', 500000, 1500000, '2026-11-21 06:32:31', '2026-11-21 06:32:31'),
(10, 5, 'Banner', 'Publikasi', 1, 'buah', 75000, 75000, '2026-11-21 06:32:57', '2026-11-21 06:32:57'),
(11, 5, 'Snack peserta', 'Konsumsi', 50, 'kotak', 15000, 750000, '2026-11-21 06:33:44', '2026-11-21 06:33:44'),
(12, 6, 'nasi kotak', 'Konsumsi', 100, 'dus', 12000, 1200000, '2026-11-23 22:29:31', '2026-11-23 22:29:31');

-- --------------------------------------------------------

--
-- Table structure for table `cache`
--

CREATE TABLE `cache` (
  `key` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `value` mediumtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `expiration` bigint NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `cache`
--

INSERT INTO `cache` (`key`, `value`, `expiration`) VALUES
('laravel-cache-5c785c036466adea360111aa28563bfd556b5fba', 'i:1;', 1795332257),
('laravel-cache-5c785c036466adea360111aa28563bfd556b5fba:timer', 'i:1795332257;', 1795332257),
('laravel-cache-88eb6700f32eb4f6a49c4bc850f4022dadaa96b7', 'i:1;', 1795269209),
('laravel-cache-88eb6700f32eb4f6a49c4bc850f4022dadaa96b7:timer', 'i:1795269209;', 1795269209),
('laravel-cache-8c4e17e58970612e0b5734da129146c2c1955e5f', 'i:2;', 1795498638),
('laravel-cache-8c4e17e58970612e0b5734da129146c2c1955e5f:timer', 'i:1795498638;', 1795498638);

-- --------------------------------------------------------

--
-- Table structure for table `cache_locks`
--

CREATE TABLE `cache_locks` (
  `key` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `owner` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `expiration` bigint NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `dokumentasis`
--

CREATE TABLE `dokumentasis` (
  `id` bigint UNSIGNED NOT NULL,
  `kegiatan_id` bigint UNSIGNED NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `keterangan` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `foto_path` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `dokumentasis`
--

INSERT INTO `dokumentasis` (`id`, `kegiatan_id`, `user_id`, `keterangan`, `foto_path`, `created_at`, `updated_at`) VALUES
(1, 1, 10, NULL, 'dokumentasi/1/KDVcLKRmcuvOcj9YpuApI4UB9Rjle2UHwYtCjSA6.jpg', '2026-11-19 05:55:55', '2026-11-19 05:55:55'),
(2, 2, 11, NULL, 'dokumentasi/2/ktlZn0y7f81SgQa52ctToEEoSGio5rehHN12kE1S.jpg', '2026-11-19 06:38:39', '2026-11-19 06:38:39'),
(4, 5, 12, NULL, 'dokumentasi/5/ZwtmofEW191Y2Y9CrGzaUJao8S99hfss3g8G8YOF.jpg', '2026-11-21 06:41:52', '2026-11-21 06:41:52'),
(5, 3, 12, NULL, 'dokumentasi/3/Jw2riL6WgWvRazrDXcVhpUMA8PPQakw5omiIW6VI.jpg', '2026-11-21 06:47:26', '2026-11-21 06:47:26'),
(6, 6, 12, NULL, 'dokumentasi/6/o6Q5DTXcnGX5hvBv1av3fvgal3J2rqPWn4U2Pb0k.jpg', '2026-11-23 22:32:52', '2026-11-23 22:32:52');

-- --------------------------------------------------------

--
-- Table structure for table `failed_jobs`
--

CREATE TABLE `failed_jobs` (
  `id` bigint UNSIGNED NOT NULL,
  `uuid` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `connection` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `queue` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payload` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `exception` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `failed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `jobs`
--

CREATE TABLE `jobs` (
  `id` bigint UNSIGNED NOT NULL,
  `queue` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payload` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `attempts` smallint UNSIGNED NOT NULL,
  `reserved_at` int UNSIGNED DEFAULT NULL,
  `available_at` int UNSIGNED NOT NULL,
  `created_at` int UNSIGNED NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `job_batches`
--

CREATE TABLE `job_batches` (
  `id` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_jobs` int NOT NULL,
  `pending_jobs` int NOT NULL,
  `failed_jobs` int NOT NULL,
  `failed_job_ids` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `options` mediumtext COLLATE utf8mb4_unicode_ci,
  `cancelled_at` int DEFAULT NULL,
  `created_at` int NOT NULL,
  `finished_at` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `kegiatans`
--

CREATE TABLE `kegiatans` (
  `id` bigint UNSIGNED NOT NULL,
  `organisasi_id` bigint UNSIGNED NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `judul` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `deskripsi` text COLLATE utf8mb4_unicode_ci,
  `lokasi` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tanggal_mulai` date NOT NULL,
  `tanggal_selesai` date NOT NULL,
  `status` enum('draft','diajukan','disetujui','ditolak','lpj_diajukan','lpj_ditolak','selesai') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'draft',
  `catatan_pembina` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kegiatans`
--

INSERT INTO `kegiatans` (`id`, `organisasi_id`, `user_id`, `judul`, `deskripsi`, `lokasi`, `tanggal_mulai`, `tanggal_selesai`, `status`, `catatan_pembina`, `created_at`, `updated_at`) VALUES
(1, 2, 10, 'Tech & Career Talk: Data, AI, & System Roles in Industry', 'Acara seminar/talkshow semi-praktikal yang mempertemukan mahasiswa dengan praktisi industri teknologi dan alumni untuk membahas jalur karier, alur kerja tim produk/data, serta ekspektasi dunia kerja.', 'Student Center, Universitas Riau', '2026-11-23', '2026-11-23', 'selesai', NULL, '2026-11-19 04:39:09', '2026-11-19 05:58:34'),
(2, 4, 11, 'Mini workshop', 'Pelatihan intensif berdurasi 1–2 hari (atau beberapa pertemuan) yang berfokus pada praktik langsung—mulai dari perancangan alur proses/antarmuka hingga pembuatan purwarupa aplikasi atau analisis data sederhana.', 'Aula FMIPA', '2026-11-25', '2026-11-26', 'selesai', NULL, '2026-11-19 06:34:39', '2026-11-19 06:42:58'),
(3, 5, 12, 'HIMALKOM Mengabdi: Literasi Digital dan Keamanan Siber untuk Pelajar SMA', 'Program pengabdian masyarakat berupa penyuluhan interaktif ke sekolah-sekolah mengenai etika berinternet, pencegahan penipuan daring (phishing), serta pengenalan dasar logika pemrograman.', 'SMAN 48 Pekanbaru', '2026-11-23', '2026-11-23', 'lpj_diajukan', NULL, '2026-11-21 06:17:17', '2026-11-21 06:48:27'),
(4, 5, 12, 'Tech Talk: Menavigasi Masa Depan AI dan Machine Learning di Dunia Industri', 'Seminar interaktif yang menghadirkan praktisi teknologi untuk membahas penerapan kecerdasan buatan (AI), tren pengembangan machine learning, serta peluang karier bagi mahasiswa di era otomatisasi.', 'Gedung Student Center Unri', '2026-12-13', '2026-12-13', 'disetujui', NULL, '2026-11-21 06:26:12', '2026-11-21 06:37:15'),
(5, 5, 12, 'CodeCamp: Intensive Web & Mobile Development Bootcamp', 'Pelatihan intensif selama tiga hari yang membekali peserta dengan keterampilan membangun aplikasi berbasis web dan mobile menggunakan teknologi terkini dari nol hingga siap deploy.', 'Hotel Grand Hawai', '2027-01-08', '2027-01-10', 'selesai', NULL, '2026-11-21 06:31:02', '2026-11-21 06:50:28'),
(6, 5, 12, 'Ilkom Peduli', 'Memberi makan orang susah', 'Simpang SKA', '2026-11-28', '2026-11-28', 'lpj_diajukan', NULL, '2026-11-23 22:28:26', '2026-11-23 22:36:58');

-- --------------------------------------------------------

--
-- Table structure for table `migrations`
--

CREATE TABLE `migrations` (
  `id` int UNSIGNED NOT NULL,
  `migration` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `batch` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `migrations`
--

INSERT INTO `migrations` (`id`, `migration`, `batch`) VALUES
(1, '0001_01_01_000000_create_users_table', 1),
(2, '0001_01_01_000001_create_cache_table', 1),
(3, '0001_01_01_000002_create_jobs_table', 1),
(4, '2025_01_01_000001_create_organisasis_table', 1),
(5, '2025_01_01_000002_add_ormawa_fields_to_users_table', 1),
(6, '2025_01_01_000003_create_kegiatans_table', 1),
(7, '2025_01_01_000004_create_anggarans_table', 1),
(8, '2025_01_01_000005_create_realisasis_table', 1),
(9, '2025_01_01_000006_create_dokumentasis_table', 1),
(10, '2025_01_01_000007_create_persetujuans_table', 1),
(11, '2025_01_01_000008_create_aktivitas_table', 1),
(12, '2025_01_01_000009_add_lpj_ditolak_status', 1),
(13, '2026_11_19_035606_create_personal_access_tokens_table', 1);

-- --------------------------------------------------------

--
-- Table structure for table `organisasis`
--

CREATE TABLE `organisasis` (
  `id` bigint UNSIGNED NOT NULL,
  `nama` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `singkatan` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `deskripsi` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `organisasis`
--

INSERT INTO `organisasis` (`id`, `nama`, `singkatan`, `deskripsi`, `created_at`, `updated_at`) VALUES
(1, 'Himpunan Mahasiswa Matematika', 'HIMASKA', 'Himpunan Mahasiswa Matematika', '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(2, 'Himpunan Mahasiswa Fisika', 'HIMAFI', 'Himpunan Mahasiswa Fisika', '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(3, 'Himpunan Mahasiswa Kimia', 'HIMAKI', 'Himpunan Mahasiswa Kimia', '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(4, 'Himpunan Mahasiswa Biologi', 'HIMABIO', 'Himpunan Mahasiswa Biologi', '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(5, 'Himpunan Mahasiswa Ilmu Komputer', 'HIMALKOM', 'Himpunan Mahasiswa Ilmu Komputer', '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(6, 'Badan Eksekutif Mahasiswa FMIPA Universitas Riau', 'BEM FMIPA UNRI', 'Badan Eksekutif Mahasiswa FMIPA Universitas Riau', '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(7, 'Dewan Perwakilan Mahasiswa FMIPA Universitas Riau', 'DPM FMIPA UNRI', 'Dewan Perwakilan Mahasiswa FMIPA Universitas Riau', '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(8, 'Einstein Mapalindup Ceria Club (Kelompok Pecinta Alam)', 'EMC²', 'Einstein Mapalindup Ceria Club (Kelompok Pecinta Alam)', '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(9, 'Pusat Kegiatan Aliansi Keluarga Mahasiswa Islam', 'PK Alkamil', 'Pusat Kegiatan Aliansi Keluarga Mahasiswa Islam', '2026-11-19 04:13:55', '2026-11-19 04:13:55');

-- --------------------------------------------------------

--
-- Table structure for table `password_reset_tokens`
--

CREATE TABLE `password_reset_tokens` (
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `token` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `persetujuans`
--

CREATE TABLE `persetujuans` (
  `id` bigint UNSIGNED NOT NULL,
  `kegiatan_id` bigint UNSIGNED NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `jenis` enum('proposal','lpj') COLLATE utf8mb4_unicode_ci NOT NULL,
  `keputusan` enum('setuju','tolak','ajukan','revisi') COLLATE utf8mb4_unicode_ci NOT NULL,
  `catatan` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `persetujuans`
--

INSERT INTO `persetujuans` (`id`, `kegiatan_id`, `user_id`, `jenis`, `keputusan`, `catatan`, `created_at`, `updated_at`) VALUES
(1, 1, 2, 'proposal', 'setuju', NULL, '2026-11-19 05:09:16', '2026-11-19 05:09:16'),
(2, 1, 10, 'lpj', 'ajukan', NULL, '2026-11-19 05:56:06', '2026-11-19 05:56:06'),
(3, 1, 2, 'lpj', 'setuju', NULL, '2026-11-19 05:58:34', '2026-11-19 05:58:34'),
(4, 2, 4, 'proposal', 'setuju', NULL, '2026-11-19 06:36:46', '2026-11-19 06:36:46'),
(5, 2, 11, 'lpj', 'ajukan', NULL, '2026-11-19 06:38:42', '2026-11-19 06:38:42'),
(6, 2, 4, 'lpj', 'setuju', NULL, '2026-11-19 06:42:58', '2026-11-19 06:42:58'),
(7, 5, 5, 'proposal', 'setuju', NULL, '2026-11-21 06:36:58', '2026-11-21 06:36:58'),
(8, 4, 5, 'proposal', 'setuju', NULL, '2026-11-21 06:37:15', '2026-11-21 06:37:15'),
(9, 3, 5, 'proposal', 'setuju', NULL, '2026-11-21 06:37:22', '2026-11-21 06:37:22'),
(10, 5, 12, 'lpj', 'ajukan', NULL, '2026-11-21 06:45:39', '2026-11-21 06:45:39'),
(11, 3, 12, 'lpj', 'ajukan', NULL, '2026-11-21 06:48:27', '2026-11-21 06:48:27'),
(12, 5, 5, 'lpj', 'setuju', NULL, '2026-11-21 06:50:28', '2026-11-21 06:50:28'),
(13, 6, 5, 'proposal', 'setuju', NULL, '2026-11-23 22:31:40', '2026-11-23 22:31:40'),
(14, 6, 12, 'lpj', 'ajukan', NULL, '2026-11-23 22:33:50', '2026-11-23 22:33:50'),
(15, 6, 5, 'lpj', 'tolak', 'realisasi kurang teppat', '2026-11-23 22:35:17', '2026-11-23 22:35:17'),
(16, 6, 12, 'lpj', 'revisi', NULL, '2026-11-23 22:36:58', '2026-11-23 22:36:58');

-- --------------------------------------------------------

--
-- Table structure for table `personal_access_tokens`
--

CREATE TABLE `personal_access_tokens` (
  `id` bigint UNSIGNED NOT NULL,
  `tokenable_type` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tokenable_id` bigint UNSIGNED NOT NULL,
  `name` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `token` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `abilities` text COLLATE utf8mb4_unicode_ci,
  `last_used_at` timestamp NULL DEFAULT NULL,
  `expires_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `personal_access_tokens`
--

INSERT INTO `personal_access_tokens` (`id`, `tokenable_type`, `tokenable_id`, `name`, `token`, `abilities`, `last_used_at`, `expires_at`, `created_at`, `updated_at`) VALUES
(22, 'App\\Models\\User', 12, 'android', '6c112a69f1671393da5bf8abd0ae9c7668b267462dc764f49cb32c37d6baa954', '[\"*\"]', '2026-11-21 06:52:35', NULL, '2026-11-21 06:52:29', '2026-11-21 06:52:35'),
(23, 'App\\Models\\User', 5, 'android', '75954ceebabc979510c217817aa9904b3e5f6a36fae9e400f760541063694995', '[\"*\"]', '2026-11-22 01:14:56', NULL, '2026-11-22 00:23:19', '2026-11-22 01:14:56');

-- --------------------------------------------------------

--
-- Table structure for table `realisasis`
--

CREATE TABLE `realisasis` (
  `id` bigint UNSIGNED NOT NULL,
  `kegiatan_id` bigint UNSIGNED NOT NULL,
  `anggaran_id` bigint UNSIGNED NOT NULL,
  `user_id` bigint UNSIGNED NOT NULL,
  `tanggal` date NOT NULL,
  `jumlah` bigint UNSIGNED NOT NULL,
  `keterangan` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `bukti_path` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `realisasis`
--

INSERT INTO `realisasis` (`id`, `kegiatan_id`, `anggaran_id`, `user_id`, `tanggal`, `jumlah`, `keterangan`, `bukti_path`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 10, '2026-11-19', 3000000, 'lunas', 'bukti/1/s503Yqy9SPX27t0gMo4lCRKh0hINJT3w6JtEAZKK.jpg', '2026-11-19 05:54:16', '2026-11-19 05:54:16'),
(2, 1, 2, 10, '2026-11-19', 4000000, 'lunas', 'bukti/1/hqhzqnVbkt47PQyAZ4m3OK5Yh65NLflNA1mpnNyR.jpg', '2026-11-19 05:54:53', '2026-11-19 05:54:53'),
(3, 1, 3, 10, '2026-11-19', 600000, 'lunas', 'bukti/1/pKuFC496woiFlHNHIBU44rV8XAaETuu6MLNLySTb.jpg', '2026-11-19 05:55:26', '2026-11-19 05:55:26'),
(4, 2, 4, 11, '2026-11-19', 2500000, 'lunas', 'bukti/2/9AFv7UJOVoryTgT2o9o6P4CZN0aI9fkVujRozqax.jpg', '2026-11-19 06:38:13', '2026-11-19 06:38:13'),
(5, 5, 9, 12, '2026-11-21', 1500000, 'lunas', 'bukti/5/ICs7AnCHFEAvkntdWbJxIthEFggbyYeg02q1Q1Xz.jpg', '2026-11-21 06:43:32', '2026-11-21 06:43:32'),
(6, 5, 10, 12, '2026-11-21', 70000, 'lunas', 'bukti/5/FzA9ppB6d3LuYroytvKVYcLComs1l82rT1BwAbHL.jpg', '2026-11-21 06:44:37', '2026-11-21 06:44:37'),
(7, 5, 11, 12, '2026-11-21', 700000, 'lunas', 'bukti/5/Shs1vAMUF22qhCqwvkN1P9hitB9CalV47yQIB5jX.jpg', '2026-11-21 06:45:06', '2026-11-21 06:45:06'),
(8, 3, 5, 12, '2026-11-21', 100000, 'lunas', 'bukti/3/k7aBAKWIjaCbmmZZt93bwHiJGn3L8jMBNh5L3ChD.jpg', '2026-11-21 06:47:52', '2026-11-21 06:47:52'),
(9, 3, 6, 12, '2026-11-21', 4500000, 'lunas', 'bukti/3/A1DooPDhZ95LlezuHdIov4PlQQZ7PtVKtCBc8mOF.jpg', '2026-11-21 06:48:19', '2026-11-21 06:48:19'),
(10, 6, 12, 12, '2026-11-24', 1200000, '120000000', 'bukti/6/HR3M5WgjVGyC7eZ9Pxe94vOeuPAEYSHj3HGHq24d.jpg', '2026-11-23 22:33:44', '2026-11-23 22:33:44');

-- --------------------------------------------------------

--
-- Table structure for table `sessions`
--

CREATE TABLE `sessions` (
  `id` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` bigint UNSIGNED DEFAULT NULL,
  `ip_address` varchar(45) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_agent` text COLLATE utf8mb4_unicode_ci,
  `payload` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `last_activity` int NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint UNSIGNED NOT NULL,
  `name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email_verified_at` timestamp NULL DEFAULT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` enum('pengurus','pembina') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pengurus',
  `organisasi_id` bigint UNSIGNED DEFAULT NULL,
  `jabatan` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `no_hp` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `remember_token` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `name`, `email`, `email_verified_at`, `password`, `role`, `organisasi_id`, `jabatan`, `no_hp`, `remember_token`, `created_at`, `updated_at`) VALUES
(1, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.himaska@ormawa.test', NULL, '$2y$12$6ZArdJ9q9pxrLc7MmS5uReaQCKqiVwca2OG5mswoUuiITHppUd1am', 'pembina', 1, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(2, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.himafi@ormawa.test', NULL, '$2y$12$Q4k5KGXVS2cc5CayS/H4f./qr/j4iIDtuloMtoVIlqv.ZrmjB8EfO', 'pembina', 2, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(3, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.himaki@ormawa.test', NULL, '$2y$12$2aby3tzjwj1.H.blwEj0y.Fta.Ae4JfMkUKAAqWwlYpHMtJZAHl8q', 'pembina', 3, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(4, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.himabio@ormawa.test', NULL, '$2y$12$.xUOOiGvX84kie8J76TXMefLpZ4pXY23SQxU5EvF5HLd7LrG1lOf.', 'pembina', 4, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:54', '2026-11-19 04:13:54'),
(5, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.himalkom@ormawa.test', NULL, '$2y$12$ETDZE48v3JTB3POIjAw9ZO2cAi73NOUR8PwT2asCop.b1Jqy36/ui', 'pembina', 5, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(6, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.bem@ormawa.test', NULL, '$2y$12$kvRrEdWbRnsWweeDn7SqSO7Eh9g7eLOtXAEiWfujs190ELYsIGCWe', 'pembina', 6, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(7, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.dpm@ormawa.test', NULL, '$2y$12$05C/zCps.HzVCevIam42NunfvG4uDJBwNUxRFK2aUNh4fcPegNlxS', 'pembina', 7, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(8, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.emc2@ormawa.test', NULL, '$2y$12$95DS3Oj7HDge/KueRBSgYuvMiPiT3ZSGg8dqWUIMO6jXsc5RzObyS', 'pembina', 8, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(9, 'Rika Permata Sari, S.kom., M.kom.', 'pembina.pkalkamil@ormawa.test', NULL, '$2y$12$b0BWX7Cn0hQTOjA1A98yzuoBNzYaFpSjs9hkVGoYcjUFgiJHwNMbq', 'pembina', 9, 'Dosen Pembina', NULL, NULL, '2026-11-19 04:13:55', '2026-11-19 04:13:55'),
(10, 'arini eka', 'arinieka@pengurus.ormawa', NULL, '$2y$12$ksOMSTAfPnLdm2JWjYXDiubQCTZVfvpWA5KYFIEih6uVvQcKJKDBS', 'pengurus', 2, 'Sekertaris umum', NULL, NULL, '2026-11-19 04:36:49', '2026-11-19 04:36:49'),
(11, 'Nabilah Rifdah', 'nabilahrifdah@pengurus.ormawa', NULL, '$2y$12$QgsXjIGc8m97cX/9JVZvhO7H2uHtz5N7qRGj.wNoRbKGPh6oIRD.u', 'pengurus', 4, 'Sekertaris', NULL, NULL, '2026-11-19 06:33:07', '2026-11-19 06:33:07'),
(12, 'Nabilah Rifdah', 'nabilahrifdah@pengurus.himalkom', NULL, '$2y$12$udn7HLUETpkfautEJT38L.3dj890/0MCifyWAlXDjbUQaEpQWkCgK', 'pengurus', 5, 'Sekertaris umum', NULL, NULL, '2026-11-21 06:12:50', '2026-11-21 06:12:50');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `aktivitas`
--
ALTER TABLE `aktivitas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `aktivitas_user_id_foreign` (`user_id`),
  ADD KEY `aktivitas_organisasi_id_created_at_index` (`organisasi_id`,`created_at`);

--
-- Indexes for table `anggarans`
--
ALTER TABLE `anggarans`
  ADD PRIMARY KEY (`id`),
  ADD KEY `anggarans_kegiatan_id_foreign` (`kegiatan_id`);

--
-- Indexes for table `cache`
--
ALTER TABLE `cache`
  ADD PRIMARY KEY (`key`),
  ADD KEY `cache_expiration_index` (`expiration`);

--
-- Indexes for table `cache_locks`
--
ALTER TABLE `cache_locks`
  ADD PRIMARY KEY (`key`),
  ADD KEY `cache_locks_expiration_index` (`expiration`);

--
-- Indexes for table `dokumentasis`
--
ALTER TABLE `dokumentasis`
  ADD PRIMARY KEY (`id`),
  ADD KEY `dokumentasis_kegiatan_id_foreign` (`kegiatan_id`),
  ADD KEY `dokumentasis_user_id_foreign` (`user_id`);

--
-- Indexes for table `failed_jobs`
--
ALTER TABLE `failed_jobs`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `failed_jobs_uuid_unique` (`uuid`),
  ADD KEY `failed_jobs_connection_queue_failed_at_index` (`connection`,`queue`,`failed_at`);

--
-- Indexes for table `jobs`
--
ALTER TABLE `jobs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `jobs_queue_index` (`queue`);

--
-- Indexes for table `job_batches`
--
ALTER TABLE `job_batches`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `kegiatans`
--
ALTER TABLE `kegiatans`
  ADD PRIMARY KEY (`id`),
  ADD KEY `kegiatans_user_id_foreign` (`user_id`),
  ADD KEY `kegiatans_organisasi_id_status_index` (`organisasi_id`,`status`);

--
-- Indexes for table `migrations`
--
ALTER TABLE `migrations`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `organisasis`
--
ALTER TABLE `organisasis`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `password_reset_tokens`
--
ALTER TABLE `password_reset_tokens`
  ADD PRIMARY KEY (`email`);

--
-- Indexes for table `persetujuans`
--
ALTER TABLE `persetujuans`
  ADD PRIMARY KEY (`id`),
  ADD KEY `persetujuans_kegiatan_id_foreign` (`kegiatan_id`),
  ADD KEY `persetujuans_user_id_foreign` (`user_id`);

--
-- Indexes for table `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `personal_access_tokens_token_unique` (`token`),
  ADD KEY `personal_access_tokens_tokenable_type_tokenable_id_index` (`tokenable_type`,`tokenable_id`),
  ADD KEY `personal_access_tokens_expires_at_index` (`expires_at`);

--
-- Indexes for table `realisasis`
--
ALTER TABLE `realisasis`
  ADD PRIMARY KEY (`id`),
  ADD KEY `realisasis_kegiatan_id_foreign` (`kegiatan_id`),
  ADD KEY `realisasis_anggaran_id_foreign` (`anggaran_id`),
  ADD KEY `realisasis_user_id_foreign` (`user_id`);

--
-- Indexes for table `sessions`
--
ALTER TABLE `sessions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `sessions_user_id_index` (`user_id`),
  ADD KEY `sessions_last_activity_index` (`last_activity`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `users_email_unique` (`email`),
  ADD KEY `users_organisasi_id_foreign` (`organisasi_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `aktivitas`
--
ALTER TABLE `aktivitas`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=58;

--
-- AUTO_INCREMENT for table `anggarans`
--
ALTER TABLE `anggarans`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `dokumentasis`
--
ALTER TABLE `dokumentasis`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `failed_jobs`
--
ALTER TABLE `failed_jobs`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `jobs`
--
ALTER TABLE `jobs`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `kegiatans`
--
ALTER TABLE `kegiatans`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `migrations`
--
ALTER TABLE `migrations`
  MODIFY `id` int UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `organisasis`
--
ALTER TABLE `organisasis`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `persetujuans`
--
ALTER TABLE `persetujuans`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT for table `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=29;

--
-- AUTO_INCREMENT for table `realisasis`
--
ALTER TABLE `realisasis`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `aktivitas`
--
ALTER TABLE `aktivitas`
  ADD CONSTRAINT `aktivitas_organisasi_id_foreign` FOREIGN KEY (`organisasi_id`) REFERENCES `organisasis` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `aktivitas_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `anggarans`
--
ALTER TABLE `anggarans`
  ADD CONSTRAINT `anggarans_kegiatan_id_foreign` FOREIGN KEY (`kegiatan_id`) REFERENCES `kegiatans` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `dokumentasis`
--
ALTER TABLE `dokumentasis`
  ADD CONSTRAINT `dokumentasis_kegiatan_id_foreign` FOREIGN KEY (`kegiatan_id`) REFERENCES `kegiatans` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `dokumentasis_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `kegiatans`
--
ALTER TABLE `kegiatans`
  ADD CONSTRAINT `kegiatans_organisasi_id_foreign` FOREIGN KEY (`organisasi_id`) REFERENCES `organisasis` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `kegiatans_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `persetujuans`
--
ALTER TABLE `persetujuans`
  ADD CONSTRAINT `persetujuans_kegiatan_id_foreign` FOREIGN KEY (`kegiatan_id`) REFERENCES `kegiatans` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `persetujuans_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `realisasis`
--
ALTER TABLE `realisasis`
  ADD CONSTRAINT `realisasis_anggaran_id_foreign` FOREIGN KEY (`anggaran_id`) REFERENCES `anggarans` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `realisasis_kegiatan_id_foreign` FOREIGN KEY (`kegiatan_id`) REFERENCES `kegiatans` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `realisasis_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `users_organisasi_id_foreign` FOREIGN KEY (`organisasi_id`) REFERENCES `organisasis` (`id`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
