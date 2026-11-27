<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Realisasi extends Model
{
    protected $fillable = ['kegiatan_id', 'anggaran_id', 'user_id', 'tanggal', 'jumlah', 'keterangan', 'bukti_path'];

    protected function casts(): array
    {
        return ['tanggal' => 'date:Y-m-d'];
    }

    public function kegiatan(): BelongsTo { return $this->belongsTo(Kegiatan::class); }
    public function anggaran(): BelongsTo { return $this->belongsTo(Anggaran::class); }
    public function user(): BelongsTo { return $this->belongsTo(User::class); }

    public function toApi(): array
    {
        return [
            'id' => $this->id,
            'kegiatan_id' => $this->kegiatan_id,
            'anggaran_id' => $this->anggaran_id,
            'nama_item' => $this->anggaran?->nama_item,
            'tanggal' => $this->tanggal?->format('Y-m-d'),
            'jumlah' => (int) $this->jumlah,
            'keterangan' => $this->keterangan,
            'bukti_url' => url('storage/' . $this->bukti_path),
        ];
    }
}
