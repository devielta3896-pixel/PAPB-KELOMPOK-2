package com.ormawasmart.app.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.ormawasmart.app.R
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.FragmentRiwayatBinding
import com.ormawasmart.app.databinding.ItemLogBinding
import com.ormawasmart.app.util.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RiwayatFragment : Fragment() {
    private var _b: FragmentRiwayatBinding? = null
    private val b get() = _b!!
    private lateinit var state: StateController
    private val adapter = LogAdapter()
    private var searchJob: Job? = null
    private var hasData = false

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentRiwayatBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        state = StateController(b.state, b.swipe) { load() }
        b.btnBack.setOnClickListener { requireActivity().finish() }
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter
        b.swipe.setOnRefreshListener { load() }
        b.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b4: Int, c: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch { delay(400); load() }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    private fun load() {
        if (!hasData) state.loading()
        val q = b.etSearch.text?.toString()?.trim()?.ifEmpty { null }
        viewLifecycleOwner.lifecycleScope.launch {
            val r = apiCall { ApiClient.service.riwayat(q) }
            if (_b == null) return@launch
            b.swipe.isRefreshing = false
            when (r) {
                is Resource.Success -> {
                    hasData = true
                    val list = r.data.orEmpty()
                    adapter.items = list
                    if (list.isEmpty()) state.empty("Belum ada riwayat aktivitas.") else state.content()
                }
                is Resource.Error -> if (!hasData) state.error(r.message) else requireContext().toast(r.message)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }

    private class LogAdapter : RecyclerView.Adapter<LogAdapter.VH>() {
        var items: List<Aktivitas> = emptyList()
            set(v) { field = v; notifyDataSetChanged() }

        class VH(val b: ItemLogBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemLogBinding.inflate(LayoutInflater.from(p.context), p, false))
        override fun getItemCount() = items.size
        override fun onBindViewHolder(h: VH, pos: Int) {
            val a = items[pos]
            h.b.tvTitle.text = a.deskripsi + (a.kegiatan_judul?.let { " — $it" } ?: "")
            val warna = Fmt.aksiColorRes(a.aksi)
            h.b.dot.backgroundTintList = ContextCompat.getColorStateList(h.b.root.context, warna)
            h.b.tvSub.text = listOfNotNull(a.oleh, Fmt.waktu(a.created_at).ifEmpty { null }).joinToString(" • ")
        }
    }
}
