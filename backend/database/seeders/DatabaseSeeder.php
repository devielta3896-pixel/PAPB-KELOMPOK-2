<?php

namespace Database\Seeders;

use App\Models\Organisasi;
use App\Models\User;
use Illuminate\Database\Seeder;

/**
 * Data awal: HANYA organisasi (untuk dropdown pendaftaran) dan akun Pembina.
 * Tidak ada data kegiatan/proposal/RAB/LPJ, sehingga aplikasi mulai dari kondisi kosong.
 * Aman dijalankan ulang (updateOrCreate), tidak membuat data ganda.
 */
class DatabaseSeeder extends Seeder
{
    /** Nama Pembina (sama untuk semua organisasi); tampil di profil dan riwayat persetujuan. */
    public const NAMA_PEMBINA = 'Dr. Rika Permata Sari, S.kom., M.kom.';

    /** Urutan = urutan dropdown di aplikasi. [singkatan, nama lengkap, kode untuk email pembina] */
    private const ORGANISASI = [
        ['HIMASKA', 'Himpunan Mahasiswa Matematika', 'himaska'],
        ['HIMAFI', 'Himpunan Mahasiswa Fisika', 'himafi'],
        ['HIMAKI', 'Himpunan Mahasiswa Kimia', 'himaki'],
        ['HIMABIO', 'Himpunan Mahasiswa Biologi', 'himabio'],
        ['HIMALKOM', 'Himpunan Mahasiswa Ilmu Komputer', 'himalkom'],
        ['BEM FMIPA UNRI', 'Badan Eksekutif Mahasiswa FMIPA Universitas Riau', 'bem'],
        ['DPM FMIPA UNRI', 'Dewan Perwakilan Mahasiswa FMIPA Universitas Riau', 'dpm'],
        ['EMC²', 'Einstein Mapalindup Ceria Club (Kelompok Pecinta Alam)', 'emc2'],
        ['PK Alkamil', 'Pusat Kegiatan Aliansi Keluarga Mahasiswa Islam', 'pkalkamil'],
    ];

    public function run(): void
    {
        // Password awal akun Pembina; ubah lewat .env: PEMBINA_PASSWORD=...
        $password = env('PEMBINA_PASSWORD', 'password');

        foreach (self::ORGANISASI as [$singkatan, $nama, $kode]) {
            $org = Organisasi::updateOrCreate(['singkatan' => $singkatan], ['nama' => $nama, 'deskripsi' => $nama]);

            // Satu akun Pembina per organisasi (relasi users.organisasi_id)
            User::updateOrCreate(
                ['email' => "pembina.{$kode}@ormawa.test"],
                ['name' => self::NAMA_PEMBINA, 'password' => $password, 'role' => 'pembina', 'organisasi_id' => $org->id, 'jabatan' => 'Dosen Pembina']
            );
        }
    }
}
