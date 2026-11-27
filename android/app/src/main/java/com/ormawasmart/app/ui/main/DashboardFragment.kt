package com.ormawasmart.app.ui.main

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.ormawasmart.app.R
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.FragmentDashboardBinding
import com.ormawasmart.app.databinding.ItemKegiatanBinding
import com.ormawasmart.app.databinding.ItemLogBinding
import com.ormawasmart.app.databinding.ItemStatTileBinding
import com.ormawasmart.app.ui.kegiatan.KegiatanDetailActivity
import com.ormawasmart.app.ui.kegiatan.KegiatanFormActivity
import com.ormawasmart.app.util.*
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {
    private var _b: FragmentDashboardBinding? = null
    private val b get() = _b!!
    private lateinit var state: StateController
    private var loadedOnce = false
    private val isPembina get() = Session.user?.isPembina == true

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentDashboardBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        state = StateController(b.state, b.swipe) { load() }
        val user = Session.user
        b.tvGreeting.text = "Halo, ${user?.name?.substringBefore(" ") ?: ""} 👋"
        b.tvOrg.text = "${if (isPembina) "Pembina" else "Pengurus"} • ${user?.organisasi?.pendek ?: "-"}"
        b.tvTindakanTitle.text = if (isPembina) "Menunggu keputusan Anda" else "Perlu tindakan Anda"
        b.swipe.setOnRefreshListener { load() }

        // elemen khusus peran
        b.cardSerapan.visible(!isPembina)
        b.cardQuick.visible(!isPembina)
        b.tvTerbaruTitle.visible(!isPembina)
        b.listTerbaru.visible(!isPembina)
        b.cardDonut.visible(isPembina)
        b.secAktivitas.visible(isPembina)

        val openRiwayat = View.OnClickListener { startActivity(Intent(requireContext(), RiwayatActivity::class.java)) }
        b.btnBell.setOnClickListener(openRiwayat)
        b.btnLihatAktivitas.setOnClickListener(openRiwayat)

        b.btnEmptyAction.setOnClickListener { startActivity(Intent(requireContext(), KegiatanFormActivity::class.java)) }
        b.qaProposal.setOnClickListener { startActivity(Intent(requireContext(), KegiatanFormActivity::class.java)) }
        b.qaRealisasi.setOnClickListener { (activity as? MainActivity)?.select(R.id.nav_realisasi) }
        b.qaDokumentasi.setOnClickListener {
            requireContext().toast("Pilih kegiatan yang sudah disetujui, lalu ketuk tombol Foto.")
            (activity as? MainActivity)?.select(R.id.nav_realisasi)
        }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        if (!loadedOnce) state.loading()
        viewLifecycleOwner.lifecycleScope.launch {
            val r = apiCall { ApiClient.service.dashboard() }
            if (_b == null) return@launch
            b.swipe.isRefreshing = false
            when (r) {
                is Resource.Success -> {
                    try {
                        render(r.data ?: DashboardData())
                        loadedOnce = true
                        state.content()
                        if (isPembina) loadAktivitas()
                    } catch (e: Exception) {
                        if (!loadedOnce) state.error("Gagal menampilkan dashboard: ${e.message}")
                    }
                }
                is Resource.Error -> if (!loadedOnce) state.error(r.message) else requireContext().toast(r.message)
            }
        }
    }

    private fun loadAktivitas() {
        viewLifecycleOwner.lifecycleScope.launch {
            val r = apiCall { ApiClient.service.riwayat(null) }
            if (_b == null || r !is Resource.Success) return@launch
            b.listAktivitas.removeAllViews()
            val list = r.data.orEmpty().take(3)
            list.forEach { a ->
                val ib = ItemLogBinding.inflate(layoutInflater, b.listAktivitas, false)
                ib.tvTitle.text = a.deskripsi + (a.kegiatan_judul?.let { " — $it" } ?: "")
                ib.tvSub.text = listOfNotNull(a.oleh, Fmt.waktu(a.created_at).ifEmpty { null }).joinToString(" • ")
                ib.dot.backgroundTintList = ContextCompat.getColorStateList(requireContext(), Fmt.aksiColorRes(a.aksi))
                b.listAktivitas.addView(ib.root)
            }
            b.secAktivitas.visible(list.isNotEmpty())
        }
    }

    private data class Tile(val count: Int, val label: String, val icon: Int, val color: Int)

    private fun render(d: DashboardData) {
        val ctx = requireContext()
        fun n(st: String) = d.ringkasan[st] ?: 0

        // anggaran (pengurus)
        b.tvSerapan.text = Fmt.persen(d.anggaran.serapan_persen)
        b.pbSerapan.setProgressCompat(d.anggaran.serapan_persen.coerceIn(0.0, 100.0).toInt(), true)
        b.tvRencana.text = Fmt.rupiah(d.anggaran.rencana_disetujui)
        b.tvRealisasi.text = Fmt.rupiah(d.anggaran.realisasi)
        b.tvSisa.text = Fmt.rupiah(d.anggaran.sisa)

        // kotak ringkasan
        // "total_kegiatan" sudah merupakan jumlah semua status; jangan dijumlahkan lagi (sebelumnya terhitung dobel)
        val total = d.ringkasan["total_kegiatan"] ?: 0
        val kosong = total == 0

        // Empty state bersih saat belum ada kegiatan sama sekali
        b.cardEmpty.visible(kosong)
        b.statusGrid.visible(!kosong)
        b.cardSerapan.visible(!isPembina && !kosong)
        b.cardQuick.visible(!isPembina && !kosong)
        b.cardDonut.visible(isPembina && !kosong)
        if (kosong) {
            b.tvEmptyDesc.text = if (isPembina) "Belum ada proposal atau LPJ dari pengurus.\nPengajuan baru akan muncul di sini untuk Anda tinjau."
            else "Mulai dengan membuat proposal kegiatan pertama organisasi Anda. Setelah disetujui Pembina, Anda dapat mencatat realisasi anggaran dan menyusun LPJ."
            b.btnEmptyAction.visible(!isPembina)
        }
        val tiles = if (isPembina) listOf(
            Tile(n("diajukan"), "Proposal menunggu persetujuan", R.drawable.ic_doc, R.color.st_diajukan),
            Tile(n("lpj_diajukan"), "LPJ menunggu validasi", R.drawable.ic_history, R.color.st_disetujui),
            Tile(n("disetujui"), "Kegiatan berjalan", R.drawable.ic_calendar, R.color.success_text),
            Tile(n("selesai"), "Kegiatan selesai", R.drawable.ic_check, R.color.st_lpj)
        ) else listOf(
            Tile(total, "Total kegiatan", R.drawable.ic_list, R.color.st_disetujui),
            Tile(n("diajukan"), "Menunggu persetujuan", R.drawable.ic_history, R.color.st_diajukan),
            Tile(n("disetujui"), "Disetujui / berjalan", R.drawable.ic_check, R.color.success_text),
            Tile(n("lpj_diajukan"), "LPJ menunggu validasi", R.drawable.ic_doc, R.color.st_lpj),
            Tile(n("lpj_ditolak"), "LPJ perlu revisi", R.drawable.ic_warning, R.color.st_ditolak),
            Tile(n("selesai"), "Selesai", R.drawable.ic_check, R.color.st_selesai)
        )
        b.statusGrid.removeAllViews()
        tiles.chunked(2).forEach { chunk ->
            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            chunk.forEach { t ->
                val tb = ItemStatTileBinding.inflate(layoutInflater, row, false)
                val c = ContextCompat.getColor(ctx, t.color)
                tb.tile.setCardBackgroundColor(ColorUtils.setAlphaComponent(c, 30))
                tb.ivIcon.setImageResource(t.icon)
                tb.ivIcon.imageTintList = ColorStateList.valueOf(c)
                tb.tvCount.text = t.count.toString()
                tb.tvLabel.text = t.label
                // klik kotak statistik -> halaman daftar Kegiatan (Proposal untuk Pembina)
                tb.tile.setOnClickListener { (activity as? MainActivity)?.select(R.id.nav_kegiatan) }
                row.addView(tb.root)
            }
            b.statusGrid.addView(row)
        }

        // donat (pembina)
        if (isPembina) renderDonut(d, total)

        fillList(b.listTindakan, d.perlu_tindakan)
        b.tvTindakanTitle.visible(d.perlu_tindakan.isNotEmpty())
        b.listTindakan.visible(d.perlu_tindakan.isNotEmpty())
        fillList(b.listTerbaru, d.terbaru)
        b.tvTerbaruTitle.visible(!isPembina && d.terbaru.isNotEmpty())
    }

    private fun renderDonut(d: DashboardData, total: Int) {
        val ctx = requireContext()
        val order = listOf("draft", "diajukan", "disetujui", "ditolak", "lpj_diajukan", "lpj_ditolak", "selesai")
        b.donut.setData(order.map { (d.ringkasan[it] ?: 0).toFloat() to ContextCompat.getColor(ctx, Fmt.statusColorRes(it)) })
        b.tvDonutTotal.text = total.toString()
        b.legend.removeAllViews()
        order.forEach { st ->
            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL; setPadding(0, ctx.dp(4), 0, ctx.dp(4)) }
            val dot = View(ctx).apply {
                background = ContextCompat.getDrawable(ctx, R.drawable.bg_dot)?.mutate()
                backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, Fmt.statusColorRes(st)))
            }
            row.addView(dot, LinearLayout.LayoutParams(ctx.dp(10), ctx.dp(10)))
            row.addView(TextView(ctx).apply { text = Fmt.statusLabel(st); textSize = 13f; setTextColor(ContextCompat.getColor(ctx, R.color.text_primary)); typeface = androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.inter_medium); setPadding(ctx.dp(8), 0, 0, 0) },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(TextView(ctx).apply { text = (d.ringkasan[st] ?: 0).toString(); textSize = 13f; setTextColor(ContextCompat.getColor(ctx, R.color.text_primary)); typeface = androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.inter_bold) })
            b.legend.addView(row)
        }
    }

    private fun fillList(container: LinearLayout, items: List<Kegiatan>) {
        container.removeAllViews()
        items.forEach { k ->
            val ib = ItemKegiatanBinding.inflate(layoutInflater, container, false)
            bindKegiatanCard(ib, k)
            ib.card.setOnClickListener {
                startActivity(Intent(requireContext(), KegiatanDetailActivity::class.java).putExtra("id", k.id))
            }
            container.addView(ib.root)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
