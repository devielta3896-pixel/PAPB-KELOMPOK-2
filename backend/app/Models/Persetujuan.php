<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Persetujuan extends Model
{
    protected $fillable = ['kegiatan_id', 'user_id', 'jenis', 'keputusan', 'catatan'];

    public function kegiatan(): BelongsTo { return $this->belongsTo(Kegiatan::class); }
    public function user(): BelongsTo { return $this->belongsTo(User::class); }

    /** Teks riwayat, mis. "LPJ ditolak", "LPJ diajukan ulang (revisi)". */
    public function label(): string
    {
        $obyek = $this->jenis === 'lpj' ? 'LPJ' : 'Proposal';

        return match ($this->keputusan) {
            'setuju' => "{$obyek} disetujui",
            'tolak' => "{$obyek} ditolak",
            'ajukan' => "{$obyek} diajukan",
            'revisi' => "{$obyek} diajukan ulang (revisi)",
            default => "{$obyek} {$this->keputusan}",
        };
    }

    public function toApi(): array
    {
        return [
            'id' => $this->id,
            'jenis' => $this->jenis,
            'keputusan' => $this->keputusan,
            'label' => $this->label(),
            'catatan' => $this->catatan,
            'oleh' => $this->user?->name,
            'created_at' => $this->created_at?->toIso8601String(),
        ];
    }
}
