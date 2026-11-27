<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Support\Facades\DB;

/**
 * Memisahkan status LPJ dari status Proposal:
 *  - kegiatans.status      : + 'lpj_ditolak' (LPJ ditolak pembina, perlu direvisi pengurus)
 *  - persetujuans.keputusan: + 'ajukan' (LPJ diajukan) dan 'revisi' (LPJ diajukan ulang setelah ditolak)
 * Untuk database yang dibuat dengan migrasi lama. Aman dijalankan ulang (MODIFY bersifat idempoten).
 */
return new class extends Migration {
    public function up(): void
    {
        if (! in_array(DB::getDriverName(), ['mysql', 'mariadb'], true)) {
            return; // driver lain sudah memakai enum final dari migrasi pembuatan tabel
        }

        DB::statement("ALTER TABLE kegiatans MODIFY status ENUM('draft','diajukan','disetujui','ditolak','lpj_diajukan','lpj_ditolak','selesai') NOT NULL DEFAULT 'draft'");
        DB::statement("ALTER TABLE persetujuans MODIFY keputusan ENUM('setuju','tolak','ajukan','revisi') NOT NULL");
    }

    public function down(): void
    {
        if (! in_array(DB::getDriverName(), ['mysql', 'mariadb'], true)) {
            return;
        }

        // Kembalikan data baru ke nilai lama agar ALTER tidak gagal
        DB::table('kegiatans')->where('status', 'lpj_ditolak')->update(['status' => 'disetujui']);
        DB::table('persetujuans')->whereIn('keputusan', ['ajukan', 'revisi'])->delete();

        DB::statement("ALTER TABLE kegiatans MODIFY status ENUM('draft','diajukan','disetujui','ditolak','lpj_diajukan','selesai') NOT NULL DEFAULT 'draft'");
        DB::statement("ALTER TABLE persetujuans MODIFY keputusan ENUM('setuju','tolak') NOT NULL");
    }
};
