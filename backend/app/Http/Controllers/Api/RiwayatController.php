<?php

namespace App\Http\Controllers\Api;

use App\Models\Aktivitas;
use Illuminate\Http\Request;

class RiwayatController extends ApiController
{
    /** GET /api/riwayat?search=&kegiatan_id=&per_page=&page= */
    public function index(Request $request)
    {
        $query = Aktivitas::with('user')->where('organisasi_id', $request->user()->organisasi_id);

        if ($request->filled('kegiatan_id')) {
            $query->where('kegiatan_id', $request->query('kegiatan_id'));
        }
        if ($s = trim((string) $request->query('search'))) {
            $query->where(fn ($q) => $q->where('deskripsi', 'like', "%{$s}%")->orWhere('kegiatan_judul', 'like', "%{$s}%"));
        }

        $page = $query->latest()->paginate(min((int) $request->query('per_page', 50), 100));

        return $this->ok(
            collect($page->items())->map(fn ($a) => $a->toApi())->values(),
            'Berhasil',
            200,
            ['meta' => ['current_page' => $page->currentPage(), 'last_page' => $page->lastPage(), 'total' => $page->total()]]
        );
    }
}
