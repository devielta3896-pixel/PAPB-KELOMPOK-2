<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Kegiatan;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

abstract class ApiController extends Controller
{
    protected function ok(mixed $data = null, string $message = 'Berhasil', int $status = 200, array $extra = []): JsonResponse
    {
        return response()->json(array_merge(['success' => true, 'message' => $message, 'data' => $data], $extra), $status);
    }

    /** Hanya kegiatan milik organisasi pengguna yang bisa diakses (selain itu 404). */
    protected function kegiatanMilikOrg(Request $request, int|string $id): Kegiatan
    {
        return Kegiatan::where('organisasi_id', $request->user()->organisasi_id)->findOrFail($id);
    }

    protected function wajibPengurus(Request $request): void
    {
        abort_unless($request->user()->isPengurus(), 403, 'Aksi ini hanya untuk Pengurus.');
    }

    protected function wajibPembina(Request $request): void
    {
        abort_unless($request->user()->isPembina(), 403, 'Aksi ini hanya untuk Pembina.');
    }
}
