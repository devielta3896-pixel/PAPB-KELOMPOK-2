<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Support\Facades\Storage;

class Kegiatan extends Model
{
    protected $fillable = [
        'organisasi_id', 'user_id', 'judul', 'deskripsi', 'lokasi',
        'tanggal_mulai', 'tanggal_selesai', 'status', 'catatan_pembina',
    ];

    protected function casts(): array
    {
        return ['tanggal_mulai' => 'date:Y-m-d', 'tanggal_selesai' => 'date:Y-m-d'];
    }

    public function organisasi(): BelongsTo { return $this->belongsTo(Organisasi::class); }
    public function pembuat(): BelongsTo { return $this->belongsTo(User::class, 'user_id'); }
    public function anggarans(): HasMany { return $this->hasMany(Anggaran::class); }
    public function realisasis(): HasMany { return $this->hasMany(Realisasi::class); }
    public function dokumentasis(): HasMany { return $this->hasMany(Dokumentasi::class); }
    public function persetujuans(): HasMany { return $this->hasMany(Persetujuan::class); }

    /** Proposal & RAB hanya boleh diubah saat masih draft atau setelah ditolak. */
    public function isEditable(): bool
    {
        return in_array($this->status, ['draft', 'ditolak'], true);
    }

    /**
     * Realisasi & dokumentasi boleh dicatat/diubah setelah proposal disetujui sampai LPJ diajukan,
     * dan kembali terbuka ketika LPJ ditolak pembina (tahap revisi).
     */
    public function isBerjalan(): bool
    {
        return in_array($this->status, ['disetujui', 'lpj_ditolak'], true);
    }

    /** Status PROPOSAL, terpisah dari LPJ: draft | diajukan | ditolak | disetujui. */
    public function statusProposal(): string
    {
        return match ($this->status) {
            'draft', 'diajukan', 'ditolak' => $this->status,
            default => 'disetujui', // disetujui, lpj_*, selesai => proposal sudah lolos
        };
    }

    /** Status LPJ, terpisah dari Proposal: null (belum relevan) | belum | diajukan | ditolak | disetujui. */
    public function statusLpj(): ?string
    {
        return match ($this->status) {
            'disetujui' => 'belum',
            'lpj_diajukan' => 'diajukan',
            'lpj_ditolak' => 'ditolak',
            'selesai' => 'disetujui',
            default => null, // proposal belum disetujui
        };
    }

    public function totalRencana(): int
    {
        return (int) $this->anggarans()->sum('subtotal');
    }

    public function totalRealisasi(): int
    {
        return (int) $this->realisasis()->sum('jumlah');
    }

    /** Ringkasan untuk list/dashboard. Memakai kolom hasil withSum bila tersedia. */
    public function toApi(bool $detail = false): array
    {
        $rencana = (int) ($this->total_rencana ?? $this->totalRencana());
        $realisasi = (int) ($this->total_realisasi ?? $this->totalRealisasi());

        $data = [
            'id' => $this->id,
            'judul' => $this->judul,
            'deskripsi' => $this->deskripsi,
            'lokasi' => $this->lokasi,
            'tanggal_mulai' => $this->tanggal_mulai?->format('Y-m-d'),
            'tanggal_selesai' => $this->tanggal_selesai?->format('Y-m-d'),
            'status' => $this->status,
            'status_proposal' => $this->statusProposal(),
            'status_lpj' => $this->statusLpj(),
            'catatan_pembina' => $this->catatan_pembina,
            'total_rencana' => $rencana,
            'total_realisasi' => $realisasi,
            'serapan_persen' => $rencana > 0 ? round($realisasi / $rencana * 100, 1) : 0,
            'pembuat' => $this->pembuat?->name,
            'created_at' => $this->created_at?->toIso8601String(),
        ];

        if ($detail) {
            $data['anggarans'] = $this->anggarans->map(fn ($a) => $a->toApi())->values();
            $data['realisasis'] = $this->realisasis->map(fn ($r) => $r->toApi())->values();
            $data['dokumentasis'] = $this->dokumentasis->map(fn ($d) => $d->toApi())->values();
            $data['persetujuans'] = $this->persetujuans->map(fn ($p) => $p->toApi())->values();
        }

        return $data;
    }

    /** Hapus berkas fisik (bukti & dokumentasi) sebelum baris dihapus. */
    public function hapusBerkas(): void
    {
        foreach ($this->realisasis as $r) {
            Storage::disk('public')->delete($r->bukti_path);
        }
        foreach ($this->dokumentasis as $d) {
            Storage::disk('public')->delete($d->foto_path);
        }
    }
}
