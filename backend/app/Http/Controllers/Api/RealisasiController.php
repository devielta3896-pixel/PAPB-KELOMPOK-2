<?php

namespace App\Http\Controllers\Api;

use App\Models\Aktivitas;
use App\Models\Anggaran;
use App\Models\Realisasi;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class RealisasiController extends ApiController
{
    /** POST /api/anggaran/{anggaran}/realisasi  (multipart: tanggal, jumlah, keterangan, bukti) */
    public function store(Request $request, int $anggaranId)
    {
        $this->wajibPengurus($request);
        $anggaran = Anggaran::with('kegiatan')->findOrFail($anggaranId);
        $kegiatan = $anggaran->kegiatan;
        abort_unless($kegiatan->organisasi_id === $request->user()->organisasi_id, 404);
        abort_unless($kegiatan->isBerjalan(), 422, 'Realisasi hanya dapat dicatat pada kegiatan yang sudah disetujui dan belum mengajukan LPJ.');

        $data = $request->validate([
            'tanggal' => ['required', 'date'],
            'jumlah' => ['required', 'integer', 'min:1', 'max:1000000000'],
            'keterangan' => ['nullable', 'string', 'max:255'],
            'bukti' => ['required', 'image', 'mimes:jpg,jpeg,png', 'max:4096'],
        ]);

        // FITUR UNGGULAN - Budget Guard: total realisasi tidak boleh melebihi total RAB yang disetujui.
        $totalRencana = $kegiatan->totalRencana();
        $totalBaru = $kegiatan->totalRealisasi() + $data['jumlah'];
        abort_if($totalBaru > $totalRencana, 422, 'Realisasi melebihi total anggaran yang disetujui (sisa Rp ' .
            number_format($totalRencana - $kegiatan->totalRealisasi(), 0, ',', '.') . ').');

        $path = $request->file('bukti')->store("bukti/{$kegiatan->id}", 'public');

        $realisasi = Realisasi::create([
            'kegiatan_id' => $kegiatan->id,
            'anggaran_id' => $anggaran->id,
            'user_id' => $request->user()->id,
            'tanggal' => $data['tanggal'],
            'jumlah' => $data['jumlah'],
            'keterangan' => $data['keterangan'] ?? null,
            'bukti_path' => $path,
        ])->load('anggaran');

        $totalItem = (int) $anggaran->realisasis()->sum('jumlah');
        $peringatan = $totalItem > $anggaran->subtotal
            ? "Item \"{$anggaran->nama_item}\" melebihi rencana Rp " . number_format($totalItem - $anggaran->subtotal, 0, ',', '.') . '.'
            : null;

        Aktivitas::catat($request->user(), 'catat_realisasi',
            'Mencatat realisasi Rp ' . number_format($data['jumlah'], 0, ',', '.') . " untuk {$anggaran->nama_item}", $kegiatan);

        return $this->ok($realisasi->toApi(), 'Realisasi dicatat', 201, ['peringatan' => $peringatan]);
    }

    public function destroy(Request $request, int $id)
    {
        $this->wajibPengurus($request);
        $realisasi = Realisasi::with(['kegiatan', 'anggaran'])->findOrFail($id);
        abort_unless($realisasi->kegiatan->organisasi_id === $request->user()->organisasi_id, 404);
        abort_unless($realisasi->kegiatan->isBerjalan(), 422, 'Realisasi tidak dapat dihapus pada status kegiatan saat ini.');

        Storage::disk('public')->delete($realisasi->bukti_path);
        Aktivitas::catat($request->user(), 'hapus_realisasi', 'Menghapus realisasi ' . $realisasi->anggaran->nama_item, $realisasi->kegiatan);
        $realisasi->delete();

        return $this->ok(null, 'Realisasi dihapus');
    }
}
