package com.ormawasmart.app.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ormawasmart.app.data.Kegiatan
import com.ormawasmart.app.databinding.ItemKegiatanBinding
import com.ormawasmart.app.util.Fmt
import com.ormawasmart.app.util.setStatus
import com.ormawasmart.app.util.visible

/** Mengisi satu kartu kegiatan (dipakai di Dashboard & daftar Kegiatan). */
fun bindKegiatanCard(b: ItemKegiatanBinding, k: Kegiatan, mode: String? = null) {
    val (key, label) = Fmt.badgeFor(k, mode)
    b.tvJudul.text = k.judul
    b.tvStatus.setStatus(key, label = label)
    b.tvMeta.text = "${Fmt.tanggal(k.tanggal_mulai)} - ${Fmt.tanggal(k.tanggal_selesai)}" +
        (if (!k.lokasi.isNullOrBlank()) "  •  ${k.lokasi}" else "")
    val warna = ContextCompat.getColor(b.root.context, Fmt.statusColorRes(key))
    b.bar.background?.mutate()?.let { androidx.core.graphics.drawable.DrawableCompat.setTint(it, androidx.core.graphics.ColorUtils.setAlphaComponent(warna, 36)) }
    b.ivIcon.imageTintList = android.content.res.ColorStateList.valueOf(warna)
    b.pb.setIndicatorColor(warna)
    b.pb.setProgressCompat(k.serapan_persen.coerceIn(0.0, 100.0).toInt(), false)
    b.tvAngka.text = "${Fmt.rupiah(k.total_realisasi)} dari ${Fmt.rupiah(k.total_rencana)}"
    b.tvPersen.text = Fmt.persen(k.serapan_persen)
    b.tvPersen.setTextColor(ContextCompat.getColor(b.root.context, Fmt.statusTextColorRes(key)))
}

/** Keadaan mode pilih, dikirim ke Fragment setiap kali berubah. */
data class SelectionState(val active: Boolean, val selected: Int, val selectable: Int) {
    val allSelected get() = selectable > 0 && selected == selectable
}

class KegiatanAdapter(
    private val onClick: (Kegiatan) -> Unit,
    private val onSelectionChanged: (SelectionState) -> Unit,
    private val onBlocked: (Kegiatan) -> Unit,
    private val canDelete: (Kegiatan) -> Boolean,
    private val selectionEnabled: Boolean = true,
    private val mode: String? = null
) : RecyclerView.Adapter<KegiatanAdapter.VH>() {

    private var items: List<Kegiatan> = emptyList()
    private val selected = linkedSetOf<Int>()
    var selectionMode = false
        private set

    fun submit(list: List<Kegiatan>) {
        items = list
        // buang pilihan yang sudah tidak ada / tidak boleh dihapus lagi
        selected.retainAll(list.filter(canDelete).map { it.id }.toSet())
        if (list.none(canDelete)) selectionMode = false // tidak ada lagi yang bisa dipilih
        notifyDataSetChanged(); notifyState()
    }

    fun selectedIds(): List<Int> = selected.toList()
    fun selectedItems(): List<Kegiatan> = items.filter { it.id in selected }
    fun hasSelectable() = selectionEnabled && items.any(canDelete)

    /** Masuk mode pilih (checkbox muncul) tanpa langsung memilih item. */
    fun startSelection() {
        if (!selectionEnabled || selectionMode) return
        selectionMode = true
        notifyDataSetChanged(); notifyState()
    }

    /** Keluar dari mode pilih dan kosongkan pilihan. */
    fun clearSelection() {
        selected.clear(); selectionMode = false
        notifyDataSetChanged(); notifyState()
    }

    /** Pilih semua item yang BOLEH dihapus; bila semuanya sudah terpilih, kosongkan pilihan. */
    fun toggleSelectAll() {
        val ids = items.filter(canDelete).map { it.id }
        val semua = ids.isNotEmpty() && selected.size == ids.size
        selected.clear()
        if (!semua) selected.addAll(ids)
        selectionMode = true
        notifyDataSetChanged(); notifyState()
    }

    private fun toggle(k: Kegiatan) {
        if (!canDelete(k)) { onBlocked(k); return }
        if (!selected.add(k.id)) selected.remove(k.id)
        val idx = items.indexOfFirst { it.id == k.id }
        if (idx >= 0) notifyItemChanged(idx)
        notifyState()
    }

    fun state() = SelectionState(selectionMode, selected.size, items.count(canDelete))

    private fun notifyState() = onSelectionChanged(state())

    inner class VH(val b: ItemKegiatanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemKegiatanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val k = items[position]
        val b = holder.b
        val boleh = canDelete(k)
        val dipilih = k.id in selected
        bindKegiatanCard(b, k, mode)

        b.cb.visible(selectionMode)
        b.cb.setOnCheckedChangeListener(null)
        b.cb.isChecked = dipilih
        b.cb.isEnabled = boleh
        b.cb.setOnClickListener { toggle(k) }
        b.card.isChecked = dipilih
        b.card.alpha = if (selectionMode && !boleh) 0.5f else 1f

        b.card.setOnClickListener { if (selectionMode) toggle(k) else onClick(k) }
        b.card.setOnLongClickListener {
            if (!selectionEnabled) return@setOnLongClickListener false
            if (!selectionMode && !boleh) { onBlocked(k); return@setOnLongClickListener true }
            startSelection()
            toggle(k)
            true
        }
    }
}
