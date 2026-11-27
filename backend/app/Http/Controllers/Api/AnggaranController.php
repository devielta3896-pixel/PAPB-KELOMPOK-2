<?php

namespace App\Http\Controllers\Api;

use App\Models\Aktivitas;
use App\Models\Anggaran;
use Illuminate\Http\Request;

class AnggaranController extends ApiController
{
    public function index(Request $request, int $kegiatanId)
    {
        $kegiatan = $this->kegiatanMilikOrg($request, $kegiatanId);
        $items = $kegiatan->anggarans()->withSum('realisasis as total_realisasi', 'jumlah')->get();

        return $this->ok($items->map(fn ($a) => $a->toApi())->values());
    }

    public function store(Request $request, int $kegiatanId)
    {
        $this->wajibPengurus($request);
        $kegiatan = $this->kegiatanMilikOrg($request, $kegiatanId);
        abort_unless($kegiatan->isEditable(), 422, 'Rencana anggaran hanya dapat diubah saat draft atau setelah ditolak.');

        $data = $this->validasi($request);
        $item = $kegiatan->anggarans()->create($data + ['subtotal' => $data['volume'] * $data['harga_satuan']]);
        Aktivitas::catat($request->user(), 'tambah_anggaran', "Menambah item RAB: {$item->nama_item}", $kegiatan);

        return $this->ok($item->toApi(), 'Item anggaran ditambahkan', 201);
    }

    public function update(Request $request, int $id)
    {
        $this->wajibPengurus($request);
        $item = Anggaran::with('kegiatan')->findOrFail($id);
        abort_unless($item->kegiatan->organisasi_id === $request->user()->organisasi_id, 404);
        abort_unless($item->kegiatan->isEditable(), 422, 'Rencana anggaran hanya dapat diubah saat draft atau setelah ditolak.');

        $data = $this->validasi($request);
        $item->update($data + ['subtotal' => $data['volume'] * $data['harga_satuan']]);
        Aktivitas::catat($request->user(), 'ubah_anggaran', "Mengubah item RAB: {$item->nama_item}", $item->kegiatan);

        return $this->ok($item->toApi(), 'Item anggaran diperbarui');
    }

    public function destroy(Request $request, int $id)
    {
        $this->wajibPengurus($request);
        $item = Anggaran::with('kegiatan')->findOrFail($id);
        abort_unless($item->kegiatan->organisasi_id === $request->user()->organisasi_id, 404);
        abort_unless($item->kegiatan->isEditable(), 422, 'Rencana anggaran hanya dapat diubah saat draft atau setelah ditolak.');

        Aktivitas::catat($request->user(), 'hapus_anggaran', "Menghapus item RAB: {$item->nama_item}", $item->kegiatan);
        $item->delete();

        return $this->ok(null, 'Item anggaran dihapus');
    }

    private function validasi(Request $request): array
    {
        return $request->validate([
            'nama_item' => ['required', 'string', 'max:120'],
            'kategori' => ['required', 'in:Konsumsi,Perlengkapan,Transportasi,Publikasi,Honor,Sewa,Lainnya'],
            'volume' => ['required', 'integer', 'min:1', 'max:100000'],
            'satuan' => ['required', 'string', 'max:30'],
            'harga_satuan' => ['required', 'integer', 'min:0', 'max:1000000000'],
        ]);
    }
}
