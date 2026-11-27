package com.ormawasmart.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.ormawasmart.app.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.FragmentKegiatanBinding
import com.ormawasmart.app.ui.kegiatan.KegiatanDetailActivity
import com.ormawasmart.app.ui.kegiatan.KegiatanFormActivity
import com.ormawasmart.app.util.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class KegiatanFragment : Fragment() {
    private var _b: FragmentKegiatanBinding? = null
    private val b get() = _b!!
    private lateinit var state: StateController
    private lateinit var adapter: KegiatanAdapter
    private var statusFilter: String? = null
    private var searchJob: Job? = null
    private var hasData = false
    private var deleting = false

    companion object {
        const val MODE_KEGIATAN = "kegiatan"
        const val MODE_PROPOSAL = "proposal"
        const val MODE_REALISASI = "realisasi"
        const val MODE_LPJ = "lpj"
        fun newInstance(mode: String) = KegiatanFragment().apply { arguments = Bundle().apply { putString("mode", mode) } }
    }

    private val mode get() = arguments?.getString("mode") ?: MODE_KEGIATAN
    private val isPengurus get() = Session.user?.isPengurus == true

    /** Status yang boleh tampil pada mode tertentu (null = semua). Dipakai untuk memfilter di sisi aplikasi. */
    private val allowed: Set<String>? get() = when (mode) {
        MODE_REALISASI, MODE_LPJ -> setOf("disetujui", "lpj_diajukan", "lpj_ditolak", "selesai")
        MODE_PROPOSAL -> setOf("diajukan", "disetujui", "ditolak", "lpj_diajukan", "lpj_ditolak", "selesai") // draf belum untuk Pembina
        else -> null
    }
    private val canSelect get() = mode == MODE_KEGIATAN || mode == MODE_PROPOSAL

    private val statuses: List<Pair<String, String?>> get() = when (mode) {
        MODE_PROPOSAL -> listOf("Semua" to null, "Menunggu" to "diajukan", "Disetujui" to "disetujui", "Ditolak" to "ditolak")
        MODE_REALISASI -> listOf("Semua" to null, "Berjalan" to "disetujui", "Perlu revisi" to "lpj_ditolak", "LPJ diajukan" to "lpj_diajukan", "Selesai" to "selesai")
        MODE_LPJ -> listOf("Semua" to null, "Perlu LPJ" to "disetujui", "Menunggu validasi" to "lpj_diajukan", "Perlu revisi" to "lpj_ditolak", "Selesai" to "selesai")
        else -> listOf(
            "Semua" to null, "Draft" to "draft", "Diajukan" to "diajukan", "Disetujui" to "disetujui",
            "Ditolak" to "ditolak", "LPJ diajukan" to "lpj_diajukan", "LPJ ditolak" to "lpj_ditolak", "Selesai" to "selesai"
        )
    }

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = adapter.clearSelection()
    }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentKegiatanBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        state = StateController(b.state, b.swipe) { load() }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backCallback)

        adapter = KegiatanAdapter(
            onClick = { startActivity(Intent(requireContext(), KegiatanDetailActivity::class.java).putExtra("id", it.id)) },
            onSelectionChanged = { renderSelection(it) },
            onBlocked = {
                requireContext().toast(
                    if (Session.user?.isPembina == true) "Kegiatan ini tidak dapat dihapus."
                    else "Tidak dapat dipilih: hanya draf/ditolak milik Anda yang bisa dihapus. Kegiatan lain dihapus oleh Pembina."
                )
            },
            canDelete = { it.bolehDihapusOleh(Session.user) },
            selectionEnabled = canSelect,
            mode = mode
        )
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter

        // chip filter status
        statuses.forEachIndexed { idx, (label, value) ->
            val chip = Chip(requireContext()).apply {
                text = label; isCheckable = true; id = View.generateViewId(); isChecked = idx == 0
                val ctx = requireContext()
                val states = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
                chipBackgroundColor = android.content.res.ColorStateList(states, intArrayOf(androidx.core.content.ContextCompat.getColor(ctx, R.color.primary), androidx.core.content.ContextCompat.getColor(ctx, R.color.surface)))
                setTextColor(android.content.res.ColorStateList(states, intArrayOf(android.graphics.Color.WHITE, androidx.core.content.ContextCompat.getColor(ctx, R.color.text_primary))))
                chipStrokeColor = android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(ctx, R.color.divider))
                isCheckedIconVisible = false
                setOnClickListener { statusFilter = value; load() }
            }
            b.chipGroup.addView(chip)
        }

        // pencarian dengan debounce
        b.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b4: Int, c: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch { delay(400); load() }
            }
        })

        b.swipe.setOnRefreshListener { load() }
        b.fabAdd.visible(mode == MODE_KEGIATAN && isPengurus)
        b.tvTitle.text = when (mode) {
            MODE_PROPOSAL -> "Daftar Proposal"
            MODE_REALISASI -> "Realisasi"
            MODE_LPJ -> "Daftar LPJ"
            else -> "Kegiatan"
        }
        b.tvSubtitle.text = when (mode) {
            MODE_PROPOSAL -> "Tinjau dan putuskan pengajuan"
            MODE_REALISASI -> "Pilih kegiatan untuk mencatat realisasi & foto"
            MODE_LPJ -> if (isPengurus) "Susun dan ajukan laporan pertanggungjawaban" else "Validasi laporan pertanggungjawaban"
            else -> "Kelola proposal, RAB, dan LPJ"
        }
        b.cardTotal.visible(mode == MODE_REALISASI)
        b.fabAdd.setOnClickListener { startActivity(Intent(requireContext(), KegiatanFormActivity::class.java)) }

        b.btnSelect.setOnClickListener { adapter.startSelection() }
        b.btnCancelSel.setOnClickListener { adapter.clearSelection() }
        b.btnSelAll.setOnClickListener { adapter.toggleSelectAll() }
        b.btnDeleteSel.setOnClickListener { confirmDelete() }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        if (!hasData) state.loading()
        val q = b.etSearch.text?.toString()?.trim()?.ifEmpty { null }
        viewLifecycleOwner.lifecycleScope.launch {
            // Mode Proposal memfilter status PROPOSAL di aplikasi (kegiatan yang sudah masuk tahap LPJ tetap "Disetujui" sebagai proposal)
            val serverStatus = if (mode == MODE_PROPOSAL) null else statusFilter
            val r = apiCall { ApiClient.service.kegiatan(q, serverStatus) }
            if (_b == null) return@launch
            b.swipe.isRefreshing = false
            when (r) {
                is Resource.Success -> {
                    hasData = true
                    val list = r.data.orEmpty().filter {
                        (allowed == null || it.status in allowed!!) &&
                            (mode != MODE_PROPOSAL || statusFilter == null || it.statusProposalEff == statusFilter)
                    }
                    adapter.submit(list)
                    if (list.isEmpty()) {
                        state.empty(
                            if (q != null || statusFilter != null) "Tidak ada data yang cocok dengan pencarian/filter."
                            else when (mode) {
                                MODE_REALISASI -> "Belum ada kegiatan yang disetujui.\nRealisasi dapat dicatat setelah proposal disetujui Pembina."
                                MODE_LPJ -> if (isPengurus) "Belum ada LPJ.\nLPJ dapat diajukan setelah proposal disetujui dan realisasi tercatat."
                                else "Belum ada LPJ masuk.\nLPJ yang diajukan pengurus akan muncul di sini."
                                MODE_PROPOSAL -> "Belum ada proposal masuk.\nProposal yang diajukan pengurus akan muncul di sini."
                                else -> "Belum ada kegiatan.\nKetuk \"Tambah Kegiatan\" untuk membuat proposal pertama."
                            }
                        )
                    } else state.content()
                    if (mode == MODE_REALISASI) loadTotal()
                }
                is Resource.Error -> if (!hasData) state.error(r.message) else requireContext().toast(r.message)
            }
        }
    }

    private fun loadTotal() {
        viewLifecycleOwner.lifecycleScope.launch {
            val r = apiCall { ApiClient.service.dashboard() }
            if (_b == null || r !is Resource.Success) return@launch
            val a = (r.data ?: DashboardData()).anggaran
            b.tvTotalRealisasi.text = Fmt.rupiah(a.realisasi)
            b.tvTotalPersen.text = Fmt.persen(a.serapan_persen)
            b.pbTotal.setProgressCompat(a.serapan_persen.coerceIn(0.0, 100.0).toInt(), true)
            b.tvTotalRencana.text = "dari rencana ${Fmt.rupiah(a.rencana_disetujui)} • sisa ${Fmt.rupiah(a.sisa)}"
        }
    }

    /** Sinkronkan bar pilih, tombol "Pilih", FAB, dan tombol Back dengan keadaan adapter. */
    private fun renderSelection(st: SelectionState) {
        val v = _b ?: return
        v.selectionBar.visible(st.active)
        v.btnSelect.visible(canSelect && !st.active && st.selectable > 0)
        v.fabAdd.visible(!st.active && mode == MODE_KEGIATAN && isPengurus)
        v.tvSelCount.text = "${st.selected} dipilih"
        v.btnSelAll.text = if (st.allSelected) "Batal semua" else "Pilih semua"
        v.btnSelAll.isEnabled = st.selectable > 0 && !deleting
        v.btnDeleteSel.isEnabled = st.selected > 0 && !deleting
        v.btnDeleteSel.alpha = if (v.btnDeleteSel.isEnabled) 1f else 0.4f
        backCallback.isEnabled = st.active
    }

    /** Popup konfirmasi sebelum menghapus (satu atau banyak). */
    private fun confirmDelete() {
        if (deleting) return
        val items = adapter.selectedItems()
        if (items.isEmpty()) return
        val daftar = items.take(5).joinToString("\n") { "• ${it.judul}" } +
            if (items.size > 5) "\n• dan ${items.size - 5} lainnya" else ""
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(if (items.size == 1) "Hapus kegiatan ini?" else "Hapus ${items.size} kegiatan?")
            .setMessage("$daftar\n\nKegiatan beserta RAB, realisasi, dan foto buktinya akan dihapus permanen. Tindakan ini tidak dapat dibatalkan.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ -> deleteSelected(items) }
            .show()
    }

    private fun deleteSelected(items: List<Kegiatan>) {
        if (deleting) return
        deleting = true
        b.btnDeleteSel.isEnabled = false; b.btnSelAll.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Satu item: endpoint hapus tunggal. Banyak item: hapus massal.
                val hasil: BulkResult = if (items.size == 1) {
                    when (val r = apiCall { ApiClient.service.deleteKegiatan(items[0].id) }) {
                        is Resource.Success -> BulkResult(terhapus = 1)
                        is Resource.Error -> { if (_b != null) requireContext().toast(r.message); return@launch }
                    }
                } else {
                    when (val r = apiCall { ApiClient.service.bulkDelete(BulkDeleteRequest(items.map { it.id })) }) {
                        is Resource.Success -> r.data ?: BulkResult()
                        is Resource.Error -> { if (_b != null) requireContext().toast(r.message); return@launch }
                    }
                }
                if (_b == null) return@launch
                adapter.clearSelection()
                if (hasil.dilewati.isEmpty()) {
                    requireContext().toast("${hasil.terhapus} kegiatan dihapus.")
                } else {
                    val msg = buildString {
                        append("${hasil.terhapus} kegiatan dihapus.")
                        append("\n\nTidak dapat dihapus (${hasil.dilewati.size}):")
                        hasil.dilewati.forEach { append("\n• ${it.judul}: ${it.alasan}") }
                    }
                    MaterialAlertDialogBuilder(requireActivity()).setTitle("Hasil hapus").setMessage(msg)
                        .setPositiveButton("OK", null).show()
                }
                load()
            } finally {
                deleting = false
                if (_b != null) renderSelection(adapter.state())
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
