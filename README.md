# ORMAWASMART

Sistem Pengelolaan Kegiatan dan Anggaran Organisasi Mahasiswa Berbasis Android (Project UAS no. 19).

Arsitektur: **Android (Kotlin + XML + Retrofit)** -> **REST API Laravel (Laragon)** -> **MySQL**.

```
ormawasmart/
├── backend/   File Laravel (migration, model, controller, routes, seeder) + setup.bat / setup.sh
└── android/   Project Android Studio (Kotlin, XML, Retrofit, ViewBinding)
```

> Status: kode ditulis dan diperiksa secara statis (sintaks PHP, kelengkapan resource & ID layout),
> tetapi belum pernah dikompilasi/dijalankan karena lingkungan penulisnya tidak bisa mengunduh Laravel
> dan Android SDK. Jalankan langkah di bawah, lalu laporkan error jika ada (baris error + file) agar diperbaiki.

## 1. Menjalankan backend (Laravel + MySQL di Laragon)

Prasyarat: Laragon (PHP 8.2+, MySQL, Composer) aktif.

1. Start semua layanan Laragon, buka **HeidiSQL/phpMyAdmin**, buat database kosong `ormawasmart`.
2. Buka terminal Laragon, masuk ke folder `backend`, lalu jalankan:
   - Windows: `setup.bat`
   - Linux/macOS: `./setup.sh`

   Skrip ini membuat project Laravel baru di `../ormawasmart-api`, memasang Sanctum (`php artisan install:api`),
   menyalin file aplikasi, mengatur `.env` ke MySQL, lalu menjalankan `migrate:fresh --seed` dan `storage:link`.
3. Jalankan server agar bisa diakses HP:
   ```
   cd ..\ormawasmart-api
   php artisan serve --host=0.0.0.0 --port=8000
   ```
4. Cari IP laptop (`ipconfig` -> IPv4, mis. `192.168.1.10`). Izinkan port 8000 di Windows Firewall bila diminta.
5. Uji di browser HP/laptop: `http://192.168.1.10:8000/api/organisasi` harus mengembalikan JSON.

Jika `.env` belum menyesuaikan otomatis, pastikan:
```
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3306
DB_DATABASE=ormawasmart
DB_USERNAME=root
DB_PASSWORD=
```

### Akun awal

Data awal **hanya** berisi 9 organisasi dan akun Pembina; **tidak ada data kegiatan** (kondisi awal kosong).

- **Pengurus**: daftar sendiri lewat tombol "Daftar sebagai Pengurus" di aplikasi dan pilih organisasi dari dropdown.
- **Pembina**: satu akun per organisasi, nama **Dr. Rika Permata Sari, S.kom., M.kom.**, password awal `password`
  (ubah dengan `PEMBINA_PASSWORD=...` di `.env` sebelum `db:seed`).

| Organisasi | Email Pembina |
|---|---|
| HIMASKA | pembina.himaska@ormawa.test |
| HIMAFI | pembina.himafi@ormawa.test |
| HIMAKI | pembina.himaki@ormawa.test |
| HIMABIO | pembina.himabio@ormawa.test |
| HIMALKOM | pembina.himalkom@ormawa.test |
| BEM FMIPA UNRI | pembina.bem@ormawa.test |
| DPM FMIPA UNRI | pembina.dpm@ormawa.test |
| EMC² | pembina.emc2@ormawa.test |
| PK Alkamil | pembina.pkalkamil@ormawa.test |

## 2. Menjalankan aplikasi Android

1. Buka folder `android/` dengan **Android Studio** (Hedgehog/Iguana atau lebih baru, JDK 17).
   Biarkan Gradle sync selesai (butuh internet untuk mengunduh dependensi).
2. Jalankan di emulator atau HP (Developer options + USB debugging).
3. Di layar login ketuk **Atur alamat server**:
   - Emulator: `http://10.0.2.2:8000/` (default)
   - HP fisik: `http://192.168.1.10:8000/` (IP laptop, **satu Wi-Fi** dengan laptop)
4. Login dengan akun demo.

Membuat APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**; hasil di `android/app/build/outputs/apk/debug/`.

## 3. Alur uji cepat (juga bahan tabel pengujian laporan)

| No | Skenario | Hasil yang diharapkan |
|---|---|---|
| 1 | Buka aplikasi | Dua splash animasi, lalu halaman login |
| 2 | Login salah password | Pesan "Email atau password salah." |
| 3 | Daftar sebagai pengurus (pilih organisasi), lalu login | Masuk dashboard dengan empty state "Belum ada kegiatan" |
| 4 | Tab Kegiatan saat belum ada data | Empty state: "Belum ada kegiatan. Ketuk Tambah Kegiatan..." |
| 5 | Setelah membuat proposal, filter chip "Draft" | Hanya kegiatan berstatus draft; kata pencarian tanpa hasil -> pesan data kosong |
| 6 | Tambah proposal (+) tanpa judul | Pesan validasi pada kolom judul |
| 7 | Tambah proposal valid | Masuk ke detail; tambah item RAB |
| 8 | Ajukan proposal tanpa item RAB | Ditolak: "Tambahkan minimal satu item..." |
| 9 | Ajukan proposal dengan RAB | Status menjadi Menunggu persetujuan; RAB terkunci |
| 10 | Login pembina organisasi yang sama, tolak tanpa catatan | Catatan wajib diisi |
| 11 | Pembina setujui proposal | Status Disetujui |
| 12 | Pengurus catat realisasi tanpa foto | Pesan "Foto nota wajib dilampirkan" |
| 13 | Realisasi melebihi total RAB | Ditolak server dengan sisa anggaran |
| 14 | Realisasi valid + foto | Progres serapan naik, foto bukti tampil |
| 15 | Ajukan LPJ tanpa dokumentasi | Ditolak: "LPJ belum lengkap..." |
| 16 | Unggah dokumentasi lalu ajukan LPJ | Status LPJ diajukan |
| 17 | Pembina setujui LPJ | Status Selesai |
| 18 | Tekan lama item kegiatan, pilih beberapa, hapus | Dialog konfirmasi; hasil menyebut yang dihapus/dilewati |
| 19 | Pengurus hapus kegiatan disetujui | Ditolak (hanya Pembina) |
| 20 | Matikan server / Wi-Fi lalu buka dashboard | Pesan gagal terhubung + tombol Coba lagi |
| 21 | Tab Riwayat | Aktivitas terurut terbaru, bisa dicari |
| 22 | Keluar | Kembali ke login; token tidak berlaku lagi |
| 23 | Pembina tolak LPJ (catatan wajib) | Status LPJ menjadi **LPJ ditolak**; Daftar LPJ menampilkan badge "LPJ ditolak", bukan "Disetujui" |
| 24 | Pengurus buka kegiatan dengan LPJ ditolak | Banner merah berisi catatan + tombol **Perbaiki LPJ**; realisasi, bukti, dan dokumentasi dapat diubah lagi |
| 25 | Pengurus tekan **Ajukan Ulang LPJ** | Status kembali **LPJ diajukan**; riwayat memuat "LPJ diajukan", "LPJ ditolak", dan "LPJ diajukan ulang (revisi)" |

## 4. Endpoint REST API (prefix `/api`, auth Bearer Sanctum kecuali tiga pertama)

| Method | Endpoint | Fungsi |
|---|---|---|
| POST | /login, /register | Autentikasi |
| GET | /organisasi | Daftar organisasi (publik) |
| POST | /logout | Hapus token |
| GET | /me, /dashboard, /riwayat | Profil, ringkasan, riwayat aktivitas |
| GET/POST | /kegiatan | Daftar (search, status) / buat proposal |
| GET/PUT/DELETE | /kegiatan/{id} | Detail / ubah / hapus |
| POST | /kegiatan/bulk-delete | Hapus massal (`ids`, `konfirmasi`) |
| POST | /kegiatan/{id}/ajukan, /setujui, /tolak | Alur proposal |
| GET | /kegiatan/{id}/lpj | LPJ otomatis + pemeriksaan kelengkapan |
| POST | /kegiatan/{id}/ajukan-lpj, /validasi-lpj | Alur LPJ |
| GET/POST | /kegiatan/{id}/anggaran | Daftar / tambah item RAB |
| PUT/DELETE | /anggaran/{id} | Ubah / hapus item RAB |
| POST | /anggaran/{id}/realisasi | Catat realisasi (multipart, `bukti`) |
| DELETE | /realisasi/{id} | Hapus realisasi |
| POST | /kegiatan/{id}/dokumentasi | Unggah foto (multipart, `foto`) |
| DELETE | /dokumentasi/{id} | Hapus foto |

Format sukses: `{"success":true,"message":"...","data":...}`. Error validasi: `{"message":"...","errors":{...}}`.

## 5. Pemecahan masalah

- **HP tidak bisa terhubung**: server harus dijalankan dengan `--host=0.0.0.0`, HP dan laptop satu Wi-Fi, port 8000 diizinkan firewall, alamat di aplikasi memakai IP laptop (bukan `localhost`).
- **Foto tidak tampil**: jalankan `php artisan storage:link`. URL foto mengikuti host yang dipakai HP, jadi tidak perlu mengatur `APP_URL`.
- **Gagal upload gambar**: batas server 4 MB; aplikasi sudah mengecilkan gambar otomatis. Cek `upload_max_filesize` dan `post_max_size` di php.ini bila perlu.
- **`install:api` meminta konfirmasi migrasi**: jawab ya, atau abaikan karena skrip menjalankan `migrate:fresh --seed` sesudahnya.
- **Cleartext HTTP diblokir**: sudah diizinkan lewat `usesCleartextTraffic` di AndroidManifest.


## Navigasi aplikasi (setelah redesain)
- **Pengurus** (5 tab): Dashboard, Kegiatan, Realisasi, LPJ, Profil.
- **Pembina** (4 tab): Dashboard, Proposal, LPJ, Profil.
- Ikon lonceng di Dashboard dan menu "Riwayat Aktivitas" di Profil membuka halaman riwayat.
- Backend tidak berubah; semua endpoint yang sama tetap dipakai.

## Identitas visual
- Logo: `res/drawable-nodpi/logo_ormawa.png` (dipakai di splash, login, register, dashboard, profil, dan ikon launcher).
- Font: Plus Jakarta Sans (`res/font/`), judul/angka SemiBold-Bold, teks biasa Regular-Medium.
- Semua kartu memakai sudut 20dp (`ShapeMedium` / style `Card`).


## Status Proposal vs LPJ

Kolom `kegiatans.status` tetap satu alur, tetapi API kini juga mengirim dua status turunan yang terpisah:

| Field | Nilai | Arti |
|---|---|---|
| `status_proposal` | draft / diajukan / ditolak / disetujui | Hanya tahap proposal. Tetap `disetujui` setelah masuk tahap LPJ. |
| `status_lpj` | null / belum / diajukan / ditolak / disetujui | Hanya tahap LPJ. `null` selama proposal belum disetujui. |

Alur LPJ: `disetujui` -> (ajukan-lpj) -> `lpj_diajukan` -> (validasi-lpj) -> `selesai` atau `lpj_ditolak`.
`lpj_ditolak` -> pengurus merevisi -> (ajukan-lpj) -> `lpj_diajukan`. Setiap pengajuan, penolakan, dan revisi dicatat di
tabel `persetujuans` (`keputusan`: setuju / tolak / ajukan / revisi) sehingga riwayat tidak hilang.

Database yang sudah berjalan: jalankan `php artisan migrate` (migrasi `2025_01_01_000009_add_lpj_ditolak_status`).
