<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::create('anggarans', function (Blueprint $table) {
            $table->id();
            $table->foreignId('kegiatan_id')->constrained('kegiatans')->cascadeOnDelete();
            $table->string('nama_item');
            $table->string('kategori', 50)->default('Lainnya');
            $table->unsignedInteger('volume')->default(1);
            $table->string('satuan', 30)->default('unit');
            $table->unsignedBigInteger('harga_satuan');
            $table->unsignedBigInteger('subtotal'); // volume * harga_satuan
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('anggarans');
    }
};
