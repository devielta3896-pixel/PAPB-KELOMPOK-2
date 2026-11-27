<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::create('aktivitas', function (Blueprint $table) {
            $table->id();
            $table->foreignId('organisasi_id')->constrained('organisasis')->cascadeOnDelete();
            $table->foreignId('user_id')->nullable()->constrained('users')->nullOnDelete();
            $table->unsignedBigInteger('kegiatan_id')->nullable(); // tanpa FK agar riwayat tetap ada setelah kegiatan dihapus
            $table->string('kegiatan_judul')->nullable();
            $table->string('aksi', 40);
            $table->string('deskripsi');
            $table->timestamps();
            $table->index(['organisasi_id', 'created_at']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('aktivitas');
    }
};
