<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration {
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->enum('role', ['pengurus', 'pembina'])->default('pengurus')->after('password');
            $table->foreignId('organisasi_id')->nullable()->after('role')->constrained('organisasis')->nullOnDelete();
            $table->string('jabatan', 60)->nullable()->after('organisasi_id');
            $table->string('no_hp', 20)->nullable()->after('jabatan');
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->dropConstrainedForeignId('organisasi_id');
            $table->dropColumn(['role', 'jabatan', 'no_hp']);
        });
    }
};
