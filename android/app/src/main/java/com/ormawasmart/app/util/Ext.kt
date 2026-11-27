package com.ormawasmart.app.util

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ormawasmart.app.R
import com.ormawasmart.app.databinding.LayoutStateBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val ID = Locale("id", "ID")

object Fmt {
    fun rupiah(v: Long): String = "Rp " + NumberFormat.getNumberInstance(ID).format(v)

    fun persen(v: Double): String = (if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()) + "%"

    /** "2026-11-20" -> "20 Nov 2026" */
    fun tanggal(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        return runCatching {
            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso.take(10))!!
            SimpleDateFormat("d MMM yyyy", ID).format(d)
        }.getOrDefault(iso)
    }

    /** ISO-8601 dari server -> "20 Nov 2026 14:05" (zona waktu perangkat) */
    fun waktu(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        return runCatching {
            val d = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso)!!
            SimpleDateFormat("d MMM yyyy HH:mm", ID).apply { timeZone = TimeZone.getDefault() }.format(d)
        }.getOrDefault(iso)
    }

    fun statusLabel(s: String) = when (s) {
        "draft" -> "Draft"
        "diajukan" -> "Menunggu persetujuan"
        "disetujui" -> "Disetujui"
        "ditolak" -> "Ditolak"
        "lpj_diajukan" -> "LPJ diajukan"
        "lpj_ditolak" -> "LPJ ditolak"
        "selesai" -> "Selesai"
        else -> s
    }

    /** Kunci warna/label status LPJ ("belum|diajukan|ditolak|disetujui") untuk chip. */
    fun lpjKey(lpj: String) = when (lpj) {
        "diajukan" -> "lpj_diajukan"
        "ditolak" -> "lpj_ditolak"
        "disetujui" -> "selesai"
        else -> "draft"
    }

    fun lpjLabel(lpj: String) = when (lpj) {
        "belum" -> "Belum diajukan"
        "diajukan" -> "Menunggu validasi"
        "ditolak" -> "Ditolak"
        "disetujui" -> "Disetujui"
        else -> lpj
    }

    fun proposalLabelPendek(s: String) = when (s) {
        "draft" -> "Draft"
        "diajukan" -> "Menunggu"
        "disetujui" -> "Disetujui"
        "ditolak" -> "Ditolak"
        else -> s
    }

    /**
     * Badge status sesuai KONTEKS daftar, supaya status Proposal dan LPJ tidak tertukar:
     *  - proposal  : hanya status proposal (Draft/Menunggu/Disetujui/Ditolak)
     *  - lpj       : status LPJ terkini (Belum diajukan/Menunggu validasi/LPJ ditolak/LPJ disetujui)
     *  - realisasi : Berjalan / Perlu revisi / ...
     * Pair(kunci warna, teks).
     */
    fun badgeFor(k: com.ormawasmart.app.data.Kegiatan, mode: String?): Pair<String, String> = when (mode) {
        "proposal" -> k.statusProposalEff.let { it to statusLabel(it) }
        "lpj" -> k.status to when (k.status) {
            "disetujui" -> "Belum diajukan"
            "lpj_diajukan" -> "Menunggu validasi"
            "lpj_ditolak" -> "LPJ ditolak"
            "selesai" -> "LPJ disetujui"
            else -> statusLabel(k.status)
        }
        "realisasi" -> k.status to when (k.status) {
            "disetujui" -> "Berjalan"
            "lpj_ditolak" -> "Perlu revisi"
            else -> statusLabel(k.status)
        }
        else -> k.status to statusLabel(k.status)
    }

    fun aksiColorRes(aksi: String) = when {
        aksi.endsWith("_tolak") -> R.color.danger
        aksi.endsWith("_setuju") -> R.color.success
        aksi == "revisi_lpj" -> R.color.st_lpj
        aksi.startsWith("hapus") -> R.color.danger
        aksi == "setuju" || aksi.startsWith("tambah") || aksi.startsWith("buat") -> R.color.success
        aksi.startsWith("ajukan") -> R.color.st_diajukan
        aksi.contains("realisasi") || aksi.contains("dokumentasi") -> R.color.secondary
        else -> R.color.primary
    }

    /** Warna TEKS status (lebih gelap dari [statusColorRes]) agar terbaca di atas chip transparan. */
    fun statusTextColorRes(s: String) = when (s) {
        "diajukan" -> R.color.st_diajukan_text
        "disetujui" -> R.color.st_disetujui_text
        "ditolak", "lpj_ditolak" -> R.color.st_ditolak_text
        "lpj_diajukan" -> R.color.st_lpj_text
        "selesai" -> R.color.st_selesai_text
        else -> R.color.st_draft_text
    }

    fun statusColorRes(s: String) = when (s) {
        "diajukan" -> R.color.st_diajukan
        "disetujui" -> R.color.st_disetujui
        "ditolak", "lpj_ditolak" -> R.color.st_ditolak
        "lpj_diajukan" -> R.color.st_lpj
        "selesai" -> R.color.st_selesai
        else -> R.color.st_draft
    }
}

/**
 * Badge status: latar tint solid + garis tepi berwarna status + teks gelap (kontras >= 4,5:1),
 * sehingga tetap tegas di atas latar terang. [label] opsional untuk menimpa teks bawaan.
 */
fun TextView.setStatus(status: String, onDark: Boolean = false, label: String? = null) {
    text = label ?: Fmt.statusLabel(status)
    val c = ContextCompat.getColor(context, Fmt.statusColorRes(status))
    val bg = background?.mutate()
    if (onDark) {
        if (bg is GradientDrawable) bg.setColor(0x33FFFFFF)
        setTextColor(Color.WHITE)
    } else {
        if (bg is GradientDrawable) {
            bg.setColor(ColorUtils.compositeColors(ColorUtils.setAlphaComponent(c, 31), Color.WHITE))
            bg.setStroke(context.dp(1), ColorUtils.setAlphaComponent(c, 150))
        }
        setTextColor(ContextCompat.getColor(context, Fmt.statusTextColorRes(status)))
    }
}

fun View.visible(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.GONE
}

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun Context.confirm(title: String, message: String, positive: String = "Ya", onYes: () -> Unit) {
    MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setMessage(message)
        .setNegativeButton("Batal", null)
        .setPositiveButton(positive) { _, _ -> onYes() }
        .show()
}

fun Context.pickDate(initial: String?, onPicked: (String) -> Unit) {
    val cal = Calendar.getInstance()
    runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(initial ?: "")?.let { cal.time = it }
    }
    DatePickerDialog(this, { _, y, m, d ->
        onPicked(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d))
    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
}

fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

fun String.textBody(): RequestBody = toRequestBody("text/plain".toMediaType())

/**
 * Mengecilkan gambar (maks. 1600px, JPEG 80%) lalu membungkusnya sebagai bagian multipart
 * sehingga aman di bawah batas unggah 4 MB di server.
 */
suspend fun Context.imagePart(uri: Uri, field: String): MultipartBody.Part = withContext(Dispatchers.IO) {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2

    val bmp = contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    } ?: throw IllegalStateException("Gambar tidak dapat dibaca")

    val file = File.createTempFile("upload_", ".jpg", cacheDir)
    FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, 80, it) }
    bmp.recycle()
    MultipartBody.Part.createFormData(field, "foto.jpg", file.asRequestBody("image/jpeg".toMediaType()))
}

/** Mengatur 4 kondisi tampilan: loading, konten, data kosong, dan error/jaringan. */
class StateController(
    private val s: LayoutStateBinding,
    private val content: View,
    onRetry: () -> Unit
) {
    init {
        s.btnRetry.setOnClickListener { onRetry() }
    }

    fun loading() {
        s.progress.visible(true); s.emptyGroup.visible(false); s.errorGroup.visible(false); content.visible(false)
    }

    fun content() {
        s.progress.visible(false); s.emptyGroup.visible(false); s.errorGroup.visible(false); content.visible(true)
    }

    fun empty(message: String) {
        s.tvEmpty.text = message
        s.progress.visible(false); s.emptyGroup.visible(true); s.errorGroup.visible(false); content.visible(false)
    }

    fun error(message: String) {
        s.tvError.text = message
        s.progress.visible(false); s.emptyGroup.visible(false); s.errorGroup.visible(true); content.visible(false)
    }
}
