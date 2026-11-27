<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Laravel\Sanctum\HasApiTokens;

class User extends Authenticatable
{
    use HasApiTokens, HasFactory, Notifiable;

    protected $fillable = ['name', 'email', 'password', 'role', 'organisasi_id', 'jabatan', 'no_hp'];

    protected $hidden = ['password', 'remember_token'];

    protected function casts(): array
    {
        return [
            'email_verified_at' => 'datetime',
            'password' => 'hashed',
        ];
    }

    public function organisasi(): BelongsTo
    {
        return $this->belongsTo(Organisasi::class);
    }

    public function isPembina(): bool
    {
        return $this->role === 'pembina';
    }

    public function isPengurus(): bool
    {
        return $this->role === 'pengurus';
    }

    public function toApi(): array
    {
        return [
            'id' => $this->id,
            'name' => $this->name,
            'email' => $this->email,
            'role' => $this->role,
            'jabatan' => $this->jabatan,
            'no_hp' => $this->no_hp,
            'organisasi' => $this->organisasi ? [
                'id' => $this->organisasi->id,
                'nama' => $this->organisasi->nama,
                'singkatan' => $this->organisasi->singkatan,
            ] : null,
        ];
    }
}
