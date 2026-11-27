<?php

use App\Http\Controllers\Api\AlurController;
use App\Http\Controllers\Api\AnggaranController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\DashboardController;
use App\Http\Controllers\Api\DokumentasiController;
use App\Http\Controllers\Api\KegiatanController;
use App\Http\Controllers\Api\RealisasiController;
use App\Http\Controllers\Api\RiwayatController;
use Illuminate\Support\Facades\Route;

// Publik
Route::post('/login', [AuthController::class, 'login'])->middleware('throttle:10,1');
Route::post('/register', [AuthController::class, 'register'])->middleware('throttle:10,1');
Route::get('/organisasi', [AuthController::class, 'organisasi']);

// Terautentikasi (Bearer token Sanctum)
Route::middleware('auth:sanctum')->group(function () {
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/me', [AuthController::class, 'me']);
    Route::get('/dashboard', [DashboardController::class, 'index']);
    Route::get('/riwayat', [RiwayatController::class, 'index']);

    // Kegiatan (CRUD + hapus massal)
    Route::post('/kegiatan/bulk-delete', [KegiatanController::class, 'bulkDestroy']);
    Route::get('/kegiatan', [KegiatanController::class, 'index']);
    Route::post('/kegiatan', [KegiatanController::class, 'store']);
    Route::get('/kegiatan/{id}', [KegiatanController::class, 'show'])->whereNumber('id');
    Route::put('/kegiatan/{id}', [KegiatanController::class, 'update'])->whereNumber('id');
    Route::delete('/kegiatan/{id}', [KegiatanController::class, 'destroy'])->whereNumber('id');

    // Alur persetujuan & LPJ
    Route::post('/kegiatan/{id}/ajukan', [AlurController::class, 'ajukan']);
    Route::post('/kegiatan/{id}/setujui', [AlurController::class, 'setujui']);
    Route::post('/kegiatan/{id}/tolak', [AlurController::class, 'tolak']);
    Route::get('/kegiatan/{id}/lpj', [AlurController::class, 'lpj']);
    Route::post('/kegiatan/{id}/ajukan-lpj', [AlurController::class, 'ajukanLpj']);
    Route::post('/kegiatan/{id}/validasi-lpj', [AlurController::class, 'validasiLpj']);

    // Rencana anggaran (RAB)
    Route::get('/kegiatan/{id}/anggaran', [AnggaranController::class, 'index']);
    Route::post('/kegiatan/{id}/anggaran', [AnggaranController::class, 'store']);
    Route::put('/anggaran/{id}', [AnggaranController::class, 'update']);
    Route::delete('/anggaran/{id}', [AnggaranController::class, 'destroy']);

    // Realisasi (+ bukti nota) & dokumentasi (upload gambar)
    Route::post('/anggaran/{id}/realisasi', [RealisasiController::class, 'store']);
    Route::delete('/realisasi/{id}', [RealisasiController::class, 'destroy']);
    Route::post('/kegiatan/{id}/dokumentasi', [DokumentasiController::class, 'store']);
    Route::delete('/dokumentasi/{id}', [DokumentasiController::class, 'destroy']);
});
