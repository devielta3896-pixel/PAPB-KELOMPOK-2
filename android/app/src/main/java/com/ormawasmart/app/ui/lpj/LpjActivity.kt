package com.ormawasmart.app.ui.lpj

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import com.ormawasmart.app.R
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.ActivityLpjBinding
import com.ormawasmart.app.util.*
import kotlinx.coroutines.launch

/** FITUR UNGGULAN: Laporan Pertanggungjawaban (LPJ) tersusun otomatis dari RAB, realisasi, dan dokumentasi. */
class LpjActivity : AppCompatActivity() {
    private lateinit var b: ActivityLpjBinding
    private lateinit var state: StateController
    private var id = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLpjBinding.inflate(layoutInflater)
        setContentView(b.root)
        id = intent.getIntExtra("id", -1)
        b.toolbar.title = "Laporan Pertanggungjawaban"
        b.toolbar.setNavigationOnClickListener { finish() }
        state = StateController(b.state, b.content) { load() }
        load()
    }

    private fun load() {
        state.loading()
        lifecycleScope.launch {
            when (val r = apiCall { ApiClient.service.lpj(id) }) {
                is Resource.Success -> { r.data?.let { render(it) }; state.content() }
                is Resource.Error -> state.error(r.message)
            }
        }
    }

    private fun render(l: Lpj) {
        b.body.removeAllViews()

        // 1. Ringkasan
        card { c ->
            c.addView(text(l.kegiatan.judul, 18f, bold = true))
            c.addView(TextView(this).apply { setPadding(dp(10), dp(3), dp(10), dp(3)); setTextColor(ContextCompat.getColor(context, R.color.white)); textSize = 12f; typeface = font(R.font.inter_semibold); background = ContextCompat.getDrawable(context, R.drawable.bg_status); setStatus(l.kegiatan.status) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            c.addView(text("${Fmt.tanggal(l.kegiatan.tanggal_mulai)} - ${Fmt.tanggal(l.kegiatan.tanggal_selesai)}", 12f, R.color.text_secondary))
            c.addView(text(Fmt.persen(l.serapan_persen) + " terserap", 28f, R.color.primary, bold = true).apply { setPadding(0, dp(12), 0, 0) })
            c.addView(row("Total rencana", Fmt.rupiah(l.total_rencana)))
            c.addView(row("Total realisasi", Fmt.rupiah(l.total_realisasi)))
            c.addView(row("Sisa anggaran", Fmt.rupiah(l.sisa_anggaran), bold = true, color = R.color.success_text))
        }

        // 2. Kelengkapan
        card { c ->
            c.addView(text("Pemeriksaan kelengkapan", 16f, bold = true))
            val punyaRealisasi = l.total_realisasi > 0
            c.addView(check(punyaRealisasi, "Realisasi anggaran tercatat dengan bukti nota"))
            c.addView(check(l.jumlah_dokumentasi > 0, "Dokumentasi kegiatan (${l.jumlah_dokumentasi} foto)"))
            c.addView(check(l.item_overbudget.isEmpty(), if (l.item_overbudget.isEmpty()) "Tidak ada item melebihi rencana" else "Melebihi rencana: ${l.item_overbudget.joinToString(", ")}", warn = true))
            if (l.item_tanpa_realisasi > 0) c.addView(text("ℹ ${l.item_tanpa_realisasi} item RAB belum memiliki realisasi.", 12f, R.color.text_secondary).apply { setPadding(0, dp(6), 0, 0) })
            c.addView(text(if (l.siap_diajukan) "LPJ siap diajukan ke Pembina." else "LPJ belum dapat diajukan: ${l.kekurangan.joinToString("; ")}.", 13f,
                if (l.siap_diajukan) R.color.success_text else R.color.danger, bold = true).apply { setPadding(0, dp(10), 0, 0) })
        }

        // 3. Rekap per kategori
        card { c ->
            c.addView(text("Rekap per kategori", 16f, bold = true))
            c.addView(row("Kategori", "Rencana / Realisasi", bold = true))
            l.per_kategori.forEach { c.addView(row(it.kategori, "${Fmt.rupiah(it.rencana)} / ${Fmt.rupiah(it.realisasi)}")) }
        }

        // 4. Rincian item
        card { c ->
            c.addView(text("Rincian per item", 16f, bold = true))
            l.item.forEach {
                c.addView(row(it.nama_item, Fmt.rupiah(it.total_realisasi), bold = true).apply { setPadding(0, dp(8), 0, 0) })
                c.addView(row("  Rencana ${Fmt.rupiah(it.subtotal)}", (if (it.selisih >= 0) "Sisa " else "Lebih ") + Fmt.rupiah(kotlin.math.abs(it.selisih)),
                    color = if (it.overbudget) R.color.danger else R.color.text_secondary))
            }
            if (l.item.isEmpty()) c.addView(text("Belum ada item RAB.", 13f, R.color.text_secondary))
        }
    }

    // ---- helper UI programatik ----

    private fun card(build: (LinearLayout) -> Unit) {
        val c = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        build(c)
        b.body.addView(c, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(12) })
    }

    private fun font(res: Int): Typeface = ResourcesCompat.getFont(this, res) ?: Typeface.DEFAULT

    /** [bold] = Bold 700 (judul/angka penting), [semibold] = SemiBold 600 (nominal), selain itu Medium/Regular. */
    private fun text(t: String, size: Float, color: Int = R.color.text_primary, bold: Boolean = false, semibold: Boolean = false) = TextView(this).apply {
        text = t; textSize = size; setTextColor(ContextCompat.getColor(context, color))
        typeface = font(when {
            bold -> R.font.inter_bold
            semibold -> R.font.inter_semibold
            else -> R.font.inter_medium
        })
    }

    /** Baris label-nilai: label = abu-abu kontras (#475569), nilai/nominal = SemiBold (atau Bold bila [bold]). */
    private fun row(left: String, right: String, bold: Boolean = false, color: Int? = null) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(4), 0, dp(4))
        val leftColor = color ?: if (bold) R.color.text_primary else R.color.text_secondary
        addView(text(left, 13f, leftColor, bold = bold), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        addView(text(right, 13f, color ?: R.color.text_primary, bold = bold, semibold = !bold).apply { gravity = Gravity.END; fontFeatureSettings = "tnum" })
    }

    private fun check(ok: Boolean, label: String, warn: Boolean = false): View {
        val sym = if (ok) "✓" else if (warn) "⚠" else "✗"
        val col = if (ok) R.color.success_text else if (warn) R.color.warning_text else R.color.danger
        return text("$sym  $label", 13f, col, semibold = true).apply { setPadding(0, dp(6), 0, 0) }
    }
}
