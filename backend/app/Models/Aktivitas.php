<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Aktivitas extends Model
{
    protected $table = 'aktivitas';

    protected $fillable = ['organisasi_id', 'user_id', 'kegiatan_id', 'kegiatan_judul', 'aksi', 'deskripsi'];

    public function user(): BelongsTo { return $this->belongsTo(User::class); }

    /** Catat satu baris riwayat aktivitas. */
    public static function catat(User $user, string $aksi, string $deskripsi, ?Kegiatan $kegiatan = null): self
    {
        return self::create([
            'organisasi_id' => $user->organisasi_id,
            'user_id' => $user->id,
            'kegiatan_id' => $kegiatan?->id,
            'kegiatan_judul' => $kegiatan?->judul,
            'aksi' => $aksi,
            'deskripsi' => $deskripsi,
        ]);
    }

    public function toApi(): array
    {
        return [
            'id' => $this->id,
            'aksi' => $this->aksi,
            'deskripsi' => $this->deskripsi,
            'kegiatan_id' => $this->kegiatan_id,
            'kegiatan_judul' => $this->kegiatan_judul,
            'oleh' => $this->user?->name,
            'created_at' => $this->created_at?->toIso8601String(),
        ];
    }
}
