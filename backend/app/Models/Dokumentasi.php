<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Dokumentasi extends Model
{
    protected $fillable = ['kegiatan_id', 'user_id', 'keterangan', 'foto_path'];

    public function kegiatan(): BelongsTo { return $this->belongsTo(Kegiatan::class); }

    public function toApi(): array
    {
        return [
            'id' => $this->id,
            'kegiatan_id' => $this->kegiatan_id,
            'keterangan' => $this->keterangan,
            'foto_url' => url('storage/' . $this->foto_path),
            'created_at' => $this->created_at?->toIso8601String(),
        ];
    }
}
