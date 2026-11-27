# Fitur hapus kegiatan (tunggal & massal) - ORMAWASMART

Salin file di folder ini ke project (path sama). Jika project Anda juga memakai folder `backend/`,
salin file `ormawasmart-api/...` yang sama ke sana (isinya identik).

## Aturan hak hapus (satu sumber: `Kegiatan::alasanTidakBolehHapus()`)
| Peran | Boleh menghapus |
|---|---|
| Pembina | Semua kegiatan di organisasinya (status apa pun) |
| Pengurus | Hanya kegiatan miliknya yang berstatus draft / ditolak |
| Organisasi lain | Tidak boleh (tunggal: 404, massal: dilewati "Tidak ditemukan") |

Aturan ini dicek ulang di server untuk SETIAP id, sehingga aplikasi yang dimodifikasi tetap tidak bisa menembusnya.

## Backend
- `DELETE /api/kegiatan/{id}` dan `POST /api/kegiatan/bulk-delete {ids:[..], konfirmasi:true}` (maks 100 id).
- Massal: tiap id dicek sendiri; yang tidak boleh dilewati dan dilaporkan di `data.dilewati`, yang lain tetap terhapus.
- Berkas fisik (bukti nota, foto dokumentasi) dihapus SETELAH transaksi DB berhasil.
- Riwayat aktivitas mencatat satu baris per kegiatan (dengan judul) untuk jejak audit.
- API daftar/detail kegiatan kini mengirim `bisa_dihapus` dan `pembuat_id`.
- Test: `php artisan test --filter=KegiatanHapusTest`

## Android
- Tombol "Pilih" di header daftar kegiatan (atau tekan lama sebuah kartu) membuka mode pilih dengan checkbox.
- Bar atas: tombol batal (X), jumlah "N dipilih", "Pilih semua / Batal semua", tombol hapus (nonaktif bila 0 dipilih).
- "Pilih semua" hanya memilih kegiatan yang boleh dihapus; item lain redup dan menampilkan alasan saat diketuk.
- Popup konfirmasi menampilkan daftar judul sebelum menghapus; hasil sebagian ditampilkan di dialog.
- Hapus satu juga tersedia di layar detail (ikon tempat sampah), memakai flag `bisa_dihapus` dari server.
