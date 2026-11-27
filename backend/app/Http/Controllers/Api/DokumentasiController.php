<?php

namespace App\Http\Controllers\Api;

use App\Models\Aktivitas;
use App\Models\Dokumentasi;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class DokumentasiController extends ApiController
{
    public function store(Request $request, int $kegiatanId)
    {
        $this->wajibPengurus($request);
        $kegiatan = $this->kegiatanMilikOrg($request, $kegiatanId);
        abort_unless($kegiatan->isBerjalan(), 422, 'Dokumentasi hanya dapat diunggah pada kegiatan yang sudah disetujui dan belum mengajukan LPJ.');

        $data = $request->validate([
            'keterangan' => ['nullable', 'string', 'max:255'],
            'foto' => ['required', 'image', 'mimes:jpg,jpeg,png', 'max:4096'],
        ]);

        $dok = Dokumentasi::create([
            'kegiatan_id' => $kegiatan->id,
            'user_id' => $request->user()->id,
            'keterangan' => $data['keterangan'] ?? null,
            'foto_path' => $request->file('foto')->store("dokumentasi/{$kegiatan->id}", 'public'),
        ]);
        Aktivitas::catat($request->user(), 'unggah_dokumentasi', 'Mengunggah foto dokumentasi', $kegiatan);

        return $this->ok($dok->toApi(), 'Dokumentasi diunggah', 201);
    }

    public function destroy(Request $request, int $id)
    {
        $this->wajibPengurus($request);
        $dok = Dokumentasi::with('kegiatan')->findOrFail($id);
        abort_unless($dok->kegiatan->organisasi_id === $request->user()->organisasi_id, 404);
        abort_unless($dok->kegiatan->isBerjalan(), 422, 'Dokumentasi tidak dapat dihapus pada status kegiatan saat ini.');

        Storage::disk('public')->delete($dok->foto_path);
        Aktivitas::catat($request->user(), 'hapus_dokumentasi', 'Menghapus foto dokumentasi', $dok->kegiatan);
        $dok->delete();

        return $this->ok(null, 'Dokumentasi dihapus');
    }
}
