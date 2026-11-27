package com.ormawasmart.app.data

// Nama properti mengikuti JSON dari Laravel (snake_case) agar Gson dapat memetakan langsung.

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val meta: Meta? = null,
    val peringatan: String? = null
)

data class Meta(val current_page: Int = 1, val last_page: Int = 1, val total: Int = 0)

data class ErrorBody(val message: String? = null, val errors: Map<String, List<String>>? = null)

data class Organisasi(val id: Int, val nama: String, val singkatan: String? = null) {
    /** "HIMASKA – Himpunan Mahasiswa Matematika" (dipakai di dropdown & profil). */
    val label: String get() = if (singkatan.isNullOrBlank()) nama else "$singkatan – $nama"

    /** Nama pendek untuk header, mis. "HIMASKA". */
    val pendek: String get() = singkatan?.takeIf { it.isNotBlank() } ?: nama
}

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val jabatan: String? = null,
    val no_hp: String? = null,
    val organisasi: Organisasi? = null
) {
    val isPembina get() = role == "pembina"
    val isPengurus get() = role == "pengurus"
}

data class AuthData(val token: String, val user: User)

data class Kegiatan(
    val id: Int,
    val judul: String,
    val deskripsi: String? = null,
    val lokasi: String? = null,
    val tanggal_mulai: String? = null,
    val tanggal_selesai: String? = null,
    val status: String,
    val catatan_pembina: String? = null,
    val total_rencana: Long = 0,
    val total_realisasi: Long = 0,
    val serapan_persen: Double = 0.0,
    val pembuat: String? = null,
    val created_at: String? = null,
    val anggarans: List<Anggaran>? = null,
    val realisasis: List<Realisasi>? = null,
    val dokumentasis: List<Dokumentasi>? = null,
    val persetujuans: List<Persetujuan>? = null,
    // Status dipisah: PROPOSAL vs LPJ (dikirim backend; bila kosong diturunkan dari [status])
    val status_proposal: String? = null,
    val status_lpj: String? = null,
    // Hak hapus: keputusan server untuk pengguna yang sedang login (null bila server lama)
    val pembuat_id: Int? = null,
    val bisa_dihapus: Boolean? = null
) {
    /**
     * Apakah [u] boleh menghapus kegiatan ini. Mengikuti keputusan server (`bisa_dihapus`);
     * fallback (server lama) memakai aturan yang sama dengan backend. Validasi final tetap di server.
     */
    fun bolehDihapusOleh(u: User?): Boolean = bisa_dihapus ?: when {
        u == null -> false
        u.isPembina -> true
        else -> u.isPengurus && status in setOf("draft", "ditolak") &&
            (pembuat_id?.let { it == u.id } ?: (pembuat == u.name))
    }

    /** draft | diajukan | ditolak | disetujui — status PROPOSAL saja. */
    val statusProposalEff: String
        get() = status_proposal ?: when (status) {
            "draft", "diajukan", "ditolak" -> status
            else -> "disetujui"
        }

    /** null (proposal belum disetujui) | belum | diajukan | ditolak | disetujui — status LPJ saja. */
    val statusLpjEff: String?
        get() = status_lpj ?: when (status) {
            "disetujui" -> "belum"
            "lpj_diajukan" -> "diajukan"
            "lpj_ditolak" -> "ditolak"
            "selesai" -> "disetujui"
            else -> null
        }

    val lpjDitolak: Boolean get() = status == "lpj_ditolak"
}

data class Anggaran(
    val id: Int,
    val kegiatan_id: Int,
    val nama_item: String,
    val kategori: String,
    val volume: Int,
    val satuan: String,
    val harga_satuan: Long,
    val subtotal: Long,
    val total_realisasi: Long = 0,
    val selisih: Long = 0,
    val overbudget: Boolean = false
)

data class Realisasi(
    val id: Int,
    val kegiatan_id: Int,
    val anggaran_id: Int,
    val nama_item: String? = null,
    val tanggal: String? = null,
    val jumlah: Long,
    val keterangan: String? = null,
    val bukti_url: String
)

data class Dokumentasi(
    val id: Int,
    val kegiatan_id: Int,
    val keterangan: String? = null,
    val foto_url: String,
    val created_at: String? = null
)

data class Persetujuan(
    val id: Int,
    val jenis: String,
    val keputusan: String,
    val label: String? = null,
    val catatan: String? = null,
    val oleh: String? = null,
    val created_at: String? = null
)

data class Aktivitas(
    val id: Int,
    val aksi: String,
    val deskripsi: String,
    val kegiatan_id: Int? = null,
    val kegiatan_judul: String? = null,
    val oleh: String? = null,
    val created_at: String? = null
)

data class AnggaranSummary(
    val rencana_disetujui: Long = 0,
    val realisasi: Long = 0,
    val sisa: Long = 0,
    val serapan_persen: Double = 0.0
)

data class DashboardData(
    val ringkasan: Map<String, Int> = emptyMap(),
    val anggaran: AnggaranSummary = AnggaranSummary(),
    val perlu_tindakan: List<Kegiatan> = emptyList(),
    val terbaru: List<Kegiatan> = emptyList()
)

data class LpjKegiatan(val id: Int, val judul: String, val status: String, val tanggal_mulai: String? = null, val tanggal_selesai: String? = null)
data class KategoriSum(val kategori: String, val rencana: Long, val realisasi: Long)

data class Lpj(
    val kegiatan: LpjKegiatan,
    val total_rencana: Long = 0,
    val total_realisasi: Long = 0,
    val sisa_anggaran: Long = 0,
    val serapan_persen: Double = 0.0,
    val per_kategori: List<KategoriSum> = emptyList(),
    val item: List<Anggaran> = emptyList(),
    val jumlah_dokumentasi: Int = 0,
    val item_tanpa_realisasi: Int = 0,
    val item_overbudget: List<String> = emptyList(),
    val kekurangan: List<String> = emptyList(),
    val siap_diajukan: Boolean = false
)

data class Skipped(val id: Int, val judul: String, val alasan: String)
data class BulkResult(val terhapus: Int = 0, val dilewati: List<Skipped> = emptyList())

// ---- Request body ----
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(
    val name: String, val email: String, val password: String, val password_confirmation: String,
    val organisasi_id: Int, val jabatan: String?
)
data class KegiatanRequest(
    val judul: String, val deskripsi: String?, val lokasi: String?,
    val tanggal_mulai: String, val tanggal_selesai: String
)
data class AnggaranRequest(
    val nama_item: String, val kategori: String, val volume: Int, val satuan: String, val harga_satuan: Long
)
data class BulkDeleteRequest(val ids: List<Int>, val konfirmasi: Boolean = true)
data class CatatanRequest(val catatan: String?)
data class KeputusanLpjRequest(val keputusan: String, val catatan: String?)
