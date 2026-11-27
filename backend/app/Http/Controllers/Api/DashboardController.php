<?php

namespace App\Http\Controllers\Api;

use App\Models\Kegiatan;
use Illuminate\Http\Request;

class DashboardController extends ApiController
{
    public function index(Request $request)
    {
        $user = $request->user();
        $base = fn () => Kegiatan::where('organisasi_id', $user->organisasi_id);

        $perStatus = $base()->selectRaw('status, count(*) as total')->groupBy('status')->pluck('total', 'status');
        $statuses = ['draft', 'diajukan', 'disetujui', 'ditolak', 'lpj_diajukan', 'lpj_ditolak', 'selesai'];
        $ringkasan = ['total_kegiatan' => (int) $perStatus->sum()];
        foreach ($statuses as $s) {
            $ringkasan[$s] = (int) ($perStatus[$s] ?? 0);
        }

        $withTotals = fn () => $base()->with('pembuat')
            ->withSum('anggarans as total_rencana', 'subtotal')
            ->withSum('realisasis as total_realisasi', 'jumlah');

        $rencana = (int) \App\Models\Anggaran::whereHas('kegiatan', fn ($q) => $q->where('organisasi_id', $user->organisasi_id)
            ->whereIn('status', ['disetujui', 'lpj_diajukan', 'lpj_ditolak', 'selesai']))->sum('subtotal');
        $realisasi = (int) \App\Models\Realisasi::whereHas('kegiatan', fn ($q) => $q->where('organisasi_id', $user->organisasi_id))->sum('jumlah');

        // "Perlu tindakan": Pembina -> menunggu keputusan; Pengurus -> draft/ditolak/berjalan/LPJ perlu revisi
        $statusTindakan = $user->isPembina() ? ['diajukan', 'lpj_diajukan'] : ['draft', 'ditolak', 'disetujui', 'lpj_ditolak'];
        $perluTindakan = $withTotals()->whereIn('status', $statusTindakan)->latest('updated_at')->limit(5)->get();
        $terbaru = $withTotals()->latest()->limit(5)->get();

        return $this->ok([
            'ringkasan' => $ringkasan,
            'anggaran' => [
                'rencana_disetujui' => $rencana,
                'realisasi' => $realisasi,
                'sisa' => $rencana - $realisasi,
                'serapan_persen' => $rencana > 0 ? round($realisasi / $rencana * 100, 1) : 0,
            ],
            'perlu_tindakan' => $perluTindakan->map(fn ($k) => $k->toApi())->values(),
            'terbaru' => $terbaru->map(fn ($k) => $k->toApi())->values(),
        ]);
    }
}
