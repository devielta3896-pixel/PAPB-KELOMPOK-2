<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::create('kegiatans', function (Blueprint $table) {
            $table->id();
            $table->foreignId('organisasi_id')->constrained('organisasis')->cascadeOnDelete();
            $table->foreignId('user_id')->constrained('users')->cascadeOnDelete(); // pembuat proposal
            $table->string('judul');
            $table->text('deskripsi')->nullable();
            $table->string('lokasi')->nullable();
            $table->date('tanggal_mulai');
            $table->date('tanggal_selesai');
            $table->enum('status', ['draft', 'diajukan', 'disetujui', 'ditolak', 'lpj_diajukan', 'lpj_ditolak', 'selesai'])->default('draft');
            $table->text('catatan_pembina')->nullable();
            $table->timestamps();
            $table->index(['organisasi_id', 'status']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('kegiatans');
    }
};
