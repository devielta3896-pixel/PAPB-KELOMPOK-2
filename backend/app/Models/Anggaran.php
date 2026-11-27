<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Anggaran extends Model
{
    protected $fillable = ['kegiatan_id', 'nama_item', 'kategori', 'volume', 'satuan', 'harga_satuan', 'subtotal'];

    public function kegiatan(): BelongsTo { return $this->belongsTo(Kegiatan::class); }
    public function realisasis(): HasMany { return $this->hasMany(Realisasi::class); }

    public function toApi(): array
    {
        $realisasi = (int) ($this->total_realisasi ?? $this->realisasis()->sum('jumlah'));

        return [
            'id' => $this->id,
            'kegiatan_id' => $this->kegiatan_id,
            'nama_item' => $this->nama_item,
            'kategori' => $this->kategori,
            'volume' => $this->volume,
            'satuan' => $this->satuan,
            'harga_satuan' => (int) $this->harga_satuan,
            'subtotal' => (int) $this->subtotal,
            'total_realisasi' => $realisasi,
            'selisih' => (int) $this->subtotal - $realisasi,
            'overbudget' => $realisasi > (int) $this->subtotal,
        ];
    }
}
