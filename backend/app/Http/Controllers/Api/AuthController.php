<?php

namespace App\Http\Controllers\Api;

use App\Models\Organisasi;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Validation\ValidationException;

class AuthController extends ApiController
{
    public function login(Request $request)
    {
        $data = $request->validate([
            'email' => ['required', 'email'],
            'password' => ['required', 'string'],
        ]);

        $user = User::with('organisasi')->where('email', $data['email'])->first();

        if (! $user || ! Hash::check($data['password'], $user->password)) {
            throw ValidationException::withMessages(['email' => ['Email atau password salah.']]);
        }

        $token = $user->createToken('android')->plainTextToken;

        return $this->ok(['token' => $token, 'user' => $user->toApi()], 'Login berhasil');
    }

    /** Registrasi mandiri hanya untuk role Pengurus. Pembina dibuat oleh admin/seeder. */
    public function register(Request $request)
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:100'],
            'email' => ['required', 'email', 'unique:users,email'],
            'password' => ['required', 'string', 'min:6', 'confirmed'],
            'organisasi_id' => ['required', 'exists:organisasis,id'],
            'jabatan' => ['nullable', 'string', 'max:60'],
            'no_hp' => ['nullable', 'string', 'max:20'],
        ]);

        $user = User::create($data + ['role' => 'pengurus']);
        $user->load('organisasi');

        return $this->ok(['token' => $user->createToken('android')->plainTextToken, 'user' => $user->toApi()], 'Registrasi berhasil', 201);
    }

    public function logout(Request $request)
    {
        $request->user()->currentAccessToken()->delete();

        return $this->ok(null, 'Logout berhasil');
    }

    public function me(Request $request)
    {
        return $this->ok($request->user()->load('organisasi')->toApi());
    }

    /** Daftar organisasi untuk dropdown registrasi (publik). */
    public function organisasi()
    {
        // Urutan sesuai seeder (id), bukan alfabet, agar sama dengan daftar yang ditetapkan
        return $this->ok(Organisasi::orderBy('id')->get(['id', 'nama', 'singkatan']));
    }
}
