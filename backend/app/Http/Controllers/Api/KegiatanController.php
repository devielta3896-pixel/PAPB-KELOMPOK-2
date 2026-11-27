<?php

namespace App\Http\Controllers\Api;

use App\Models\Aktivitas;
use App\Models\Kegiatan;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class KegiatanController extends ApiController
{
    private const STATUS = ['draft', 'diajukan', 'disetujui', 'ditolak', 'lpj_diajukan', 'lpj_ditolak', 'selesai'];

    /** GET /api/kegiatan?search=&status=&per_page=&page= */
    public function index(Request $request)
    {
        $request->validate([
            'status' => ['nullable', 'in:' . implode(',', self::STATUS)],
            'per_page' => ['nullable', 'integer', 'min:1', 'max:100'],
        ]);

        $query = Kegiatan::where('organisasi_id', $request->user()->organisasi_id)
            ->with('pembuat')
            ->withSum('anggarans as total_rencana', 'subtotal')
            ->withSum('realisasis as total_realisasi', 'jumlah');

        if ($s = trim((string) $request->query('search'))) {
            $query->where(fn ($q) => $q->where('judul', 'like', "%{$s}%")->orWhere('lokasi', 'like', "%{$s}%"));
        }
        if ($request->filled('status')) {
            $query->where('status', $request->query('status'));
        }

        $page = $query->latest()->paginate((int) $request->query('per_page', 50));

        return $this->ok(
            collect($page->items())->map(fn ($k) => $k->toApi())->values(),
            'Berhasil',
            200,
            ['meta' => ['current_page' => $page->currentPage(), 'last_page' => $page->lastPage(), 'total' => $page->total()]]
        );
    }

    public function store(Request $request)
    {
        $this->wajibPengurus($request);
        $data = $this->validasi($request);

        $kegiatan = Kegiatan::create($data + [
            'organisasi_id' => $request->user()->organisasi_id,
            'user_id' => $request->user()->id,
            'status' => 'draft',
        ]);
        Aktivitas::catat($request->user(), 'buat_proposal', 'Membuat proposal kegiatan', $kegiatan);

        return $this->ok($kegiatan->load('pembuat')->toApi(), 'Kegiatan berhasil dibuat', 201);
    }

    public function show(Request $request, int $id)
    {
        $kegiatan = $this->kegiatanMilikOrg($request, $id);
        $kegiatan->load(['pembuat', 'anggarans' => fn ($q) => $q->withSum('realisasis as total_realisasi', 'jumlah'),
            'realisasis.anggaran', 'dokumentasis', 'persetujuans.user']);

        return $this->ok($kegiatan->toApi(true));
    }

    public function update(Request $request, int $id)
    {
        $this->wajibPengurus($request);
        $kegiatan = $this->kegiatanMilikOrg($request, $id);
        abort_unless($kegiatan->isEditable(), 422, 'Kegiatan yang sedang diproses/disetujui tidak dapat diubah.');

        $kegiatan->update($this->validasi($request));
        Aktivitas::catat($request->user(), 'ubah_proposal', 'Mengubah data proposal kegiatan', $kegiatan);

        return $this->ok($kegiatan->load('pembuat')->toApi(), 'Kegiatan berhasil diperbarui');
    }

    /** DELETE /api/kegiatan/{id} */
    public function destroy(Request $request, int $id)
    {
        $kegiatan = $this->kegiatanMilikOrg($request, $id);
        $alasan = $this->alasanTidakBolehHapus($request, $kegiatan);
        abort_if($alasan, 403, $alasan);

        $judul = $kegiatan->judul;
        $this->hapus($request, $kegiatan);

        return $this->ok(null, "Kegiatan \"{$judul}\" dihapus");
    }

    /** POST /api/kegiatan/bulk-delete  {ids:[1,2], konfirmasi:true} */
    public function bulkDestroy(Request $request)
    {
        $data = $request->validate([
            'ids' => ['required', 'array', 'min:1', 'max:100'],
            'ids.*' => ['integer'],
            'konfirmasi' => ['required', 'accepted'],
        ]);

        $terhapus = 0;
        $dilewati = [];

        $items = Kegiatan::where('organisasi_id', $request->user()->organisasi_id)
            ->whereIn('id', $data['ids'])->get();

        foreach ($items as $k) {
            if ($alasan = $this->alasanTidakBolehHapus($request, $k)) {
                $dilewati[] = ['id' => $k->id, 'judul' => $k->judul, 'alasan' => $alasan];
                continue;
            }
            $this->hapus($request, $k, false);
            $terhapus++;
        }

        if ($terhapus > 0) {
            Aktivitas::catat($request->user(), 'hapus_massal', "Menghapus {$terhapus} kegiatan sekaligus");
        }

        return $this->ok(['terhapus' => $terhapus, 'dilewati' => $dilewati], "{$terhapus} kegiatan dihapus");
    }

    /**
     * Otorisasi hapus:
     * - Pembina: boleh menghapus kegiatan apa pun di organisasinya.
     * - Pengurus: hanya kegiatan miliknya yang masih draft/ditolak.
     */
    private function alasanTidakBolehHapus(Request $request, Kegiatan $k): ?string
    {
        $user = $request->user();
        if ($user->isPembina()) {
            return null;
        }
        if ($k->user_id !== $user->id) {
            return 'Hanya pembuat proposal yang dapat menghapus.';
        }
        if (! $k->isEditable()) {
            return 'Kegiatan yang sudah diajukan/disetujui hanya dapat dihapus Pembina.';
        }

        return null;
    }

    private function hapus(Request $request, Kegiatan $k, bool $log = true): void
    {
        DB::transaction(function () use ($request, $k, $log) {
            $k->load(['realisasis', 'dokumentasis']);
            $k->hapusBerkas();
            if ($log) {
                Aktivitas::catat($request->user(), 'hapus_kegiatan', 'Menghapus kegiatan', $k);
            }
            $k->delete();
        });
    }

    private function validasi(Request $request): array
    {
        return $request->validate([
            'judul' => ['required', 'string', 'max:150'],
            'deskripsi' => ['nullable', 'string', 'max:2000'],
            'lokasi' => ['nullable', 'string', 'max:150'],
            'tanggal_mulai' => ['required', 'date'],
            'tanggal_selesai' => ['required', 'date', 'after_or_equal:tanggal_mulai'],
        ]);
    }
}
