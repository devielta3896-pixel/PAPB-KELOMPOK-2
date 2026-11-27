<?php

namespace App\Http\Controllers\Api;

use App\Models\Aktivitas;
use App\Models\Kegiatan;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

/**
 * Alur persetujuan:
 * PROPOSAL: draft/ditolak --ajukan--> diajukan --setujui--> disetujui
 *                                          \--tolak--> ditolak
 * LPJ     : disetujui/lpj_ditolak --ajukan-lpj--> lpj_diajukan --validasi-lpj(setuju)--> selesai
 *                                                         \--validasi-lpj(tolak)--> lpj_ditolak --(revisi)--> ajukan-lpj
 * Setiap pengajuan & keputusan dicatat di tabel persetujuans sehingga riwayat revisi tidak hilang.
 */
class AlurController extends ApiController
{
    public function ajukan(Request $request, int $id)
    {
        $this->wajibPengurus($request);
        $k = $this->kegiatanMilikOrg($request, $id);
        abort_unless($k->isEditable(), 422, 'Hanya proposal draft/ditolak yang dapat diajukan.');
        abort_if($k->anggarans()->count() === 0, 422, 'Tambahkan minimal satu item rencana anggaran sebelum mengajukan.');

        $k->update(['status' => 'diajukan', 'catatan_pembina' => null]);
        Aktivitas::catat($request->user(), 'ajukan_proposal', 'Mengajukan proposal ke Pembina', $k);

        return $this->ok($k->toApi(), 'Proposal diajukan');
    }

    public function setujui(Request $request, int $id)
    {
        return $this->putuskan($request, $id, 'proposal', 'setuju');
    }

    public function tolak(Request $request, int $id)
    {
        return $this->putuskan($request, $id, 'proposal', 'tolak');
    }

    public function validasiLpj(Request $request, int $id)
    {
        $request->validate(['keputusan' => ['required', 'in:setuju,tolak']]);

        return $this->putuskan($request, $id, 'lpj', $request->input('keputusan'));
    }

    public function ajukanLpj(Request $request, int $id)
    {
        $this->wajibPengurus($request);
        $k = $this->kegiatanMilikOrg($request, $id);
        abort_unless($k->isBerjalan(), 422, 'LPJ hanya dapat diajukan untuk kegiatan yang sudah disetujui atau LPJ-nya perlu direvisi.');
        $revisi = $k->status === 'lpj_ditolak';

        $lpj = $this->susunLpj($k);
        abort_unless($lpj['siap_diajukan'], 422, 'LPJ belum lengkap: ' . implode('; ', $lpj['kekurangan']));

        DB::transaction(function () use ($k, $request, $revisi) {
            $k->update(['status' => 'lpj_diajukan', 'catatan_pembina' => null]);
            $k->persetujuans()->create([
                'user_id' => $request->user()->id, 'jenis' => 'lpj',
                'keputusan' => $revisi ? 'revisi' : 'ajukan', 'catatan' => null,
            ]);
            Aktivitas::catat($request->user(), $revisi ? 'revisi_lpj' : 'ajukan_lpj',
                $revisi ? 'Mengajukan ulang LPJ setelah revisi' : 'Mengajukan LPJ ke Pembina', $k);
        });

        return $this->ok($k->fresh()->toApi(), $revisi ? 'LPJ revisi diajukan ulang' : 'LPJ diajukan');
    }

    /** GET /api/kegiatan/{id}/lpj - LPJ otomatis dari RAB + realisasi + dokumentasi */
    public function lpj(Request $request, int $id)
    {
        return $this->ok($this->susunLpj($this->kegiatanMilikOrg($request, $id)));
    }

    private function putuskan(Request $request, int $id, string $jenis, string $keputusan)
    {
        $this->wajibPembina($request);
        $k = $this->kegiatanMilikOrg($request, $id);
        $statusAwal = $jenis === 'proposal' ? 'diajukan' : 'lpj_diajukan';
        abort_unless($k->status === $statusAwal, 422, 'Status kegiatan tidak sesuai untuk aksi ini.');

        $catatan = $request->validate(['catatan' => [$keputusan === 'tolak' ? 'required' : 'nullable', 'string', 'max:1000']])['catatan'] ?? null;

        $statusBaru = match (true) {
            $jenis === 'proposal' && $keputusan === 'setuju' => 'disetujui',
            $jenis === 'proposal' => 'ditolak',
            $keputusan === 'setuju' => 'selesai',
            default => 'lpj_ditolak', // LPJ ditolak: pengurus merevisi realisasi/bukti/dokumentasi lalu mengajukan ulang
        };

        $k->update(['status' => $statusBaru, 'catatan_pembina' => $catatan]);
        $k->persetujuans()->create(['user_id' => $request->user()->id, 'jenis' => $jenis, 'keputusan' => $keputusan, 'catatan' => $catatan]);
        Aktivitas::catat($request->user(), "{$jenis}_{$keputusan}", ($keputusan === 'setuju' ? 'Menyetujui ' : 'Menolak ') . strtoupper($jenis), $k);

        return $this->ok($k->toApi(), $keputusan === 'setuju' ? 'Disetujui' : 'Ditolak');
    }

    /** Menyusun LPJ + pemeriksaan kelengkapan (fitur unggulan). */
    private function susunLpj(Kegiatan $k): array
    {
        $k->load(['anggarans' => fn ($q) => $q->withSum('realisasis as total_realisasi', 'jumlah'), 'realisasis', 'dokumentasis']);

        $rencana = (int) $k->anggarans->sum('subtotal');
        $realisasi = (int) $k->realisasis->sum('jumlah');

        $perKategori = $k->anggarans->groupBy('kategori')->map(fn ($items, $kat) => [
            'kategori' => $kat,
            'rencana' => (int) $items->sum('subtotal'),
            'realisasi' => (int) $items->sum('total_realisasi'),
        ])->values();

        $kekurangan = [];
        if ($k->realisasis->isEmpty()) {
            $kekurangan[] = 'belum ada realisasi anggaran';
        }
        if ($k->dokumentasis->isEmpty()) {
            $kekurangan[] = 'belum ada foto dokumentasi';
        }
        $tanpaRealisasi = $k->anggarans->filter(fn ($a) => (int) $a->total_realisasi === 0)->count();
        $overbudget = $k->anggarans->filter(fn ($a) => (int) $a->total_realisasi > (int) $a->subtotal)->pluck('nama_item')->values();

        return [
            'kegiatan' => ['id' => $k->id, 'judul' => $k->judul, 'status' => $k->status,
                'tanggal_mulai' => $k->tanggal_mulai?->format('Y-m-d'), 'tanggal_selesai' => $k->tanggal_selesai?->format('Y-m-d')],
            'total_rencana' => $rencana,
            'total_realisasi' => $realisasi,
            'sisa_anggaran' => $rencana - $realisasi,
            'serapan_persen' => $rencana > 0 ? round($realisasi / $rencana * 100, 1) : 0,
            'per_kategori' => $perKategori,
            'item' => $k->anggarans->map(fn ($a) => $a->toApi())->values(),
            'jumlah_dokumentasi' => $k->dokumentasis->count(),
            'item_tanpa_realisasi' => $tanpaRealisasi,
            'item_overbudget' => $overbudget,
            'kekurangan' => $kekurangan,
            'siap_diajukan' => empty($kekurangan),
        ];
    }
}
