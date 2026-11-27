package com.ormawasmart.app.ui.kegiatan

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.ActivityKegiatanFormBinding
import com.ormawasmart.app.util.pickDate
import com.ormawasmart.app.util.toast
import com.ormawasmart.app.util.visible
import kotlinx.coroutines.launch

/** Tambah / ubah proposal kegiatan. Extra "id" = id kegiatan untuk mode ubah. */
class KegiatanFormActivity : AppCompatActivity() {
    private lateinit var b: ActivityKegiatanFormBinding
    private var editId = -1
    private var mulai: String? = null
    private var selesai: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityKegiatanFormBinding.inflate(layoutInflater)
        setContentView(b.root)

        editId = intent.getIntExtra("id", -1)
        b.toolbar.title = if (editId > 0) "Ubah Proposal" else "Proposal Baru"
        b.toolbar.setNavigationOnClickListener { finish() }

        b.etMulai.setOnClickListener { pickDate(mulai) { mulai = it; b.etMulai.setText(it); b.tilMulai.error = null } }
        b.etSelesai.setOnClickListener { pickDate(selesai ?: mulai) { selesai = it; b.etSelesai.setText(it); b.tilSelesai.error = null } }
        b.btnSimpan.setOnClickListener { simpan() }

        if (editId > 0) prefill()
    }

    private fun prefill() {
        setBusy(true)
        lifecycleScope.launch {
            when (val r = apiCall { ApiClient.service.kegiatanDetail(editId) }) {
                is Resource.Success -> r.data?.let {
                    b.etJudul.setText(it.judul); b.etDeskripsi.setText(it.deskripsi); b.etLokasi.setText(it.lokasi)
                    mulai = it.tanggal_mulai; selesai = it.tanggal_selesai
                    b.etMulai.setText(mulai); b.etSelesai.setText(selesai)
                }
                is Resource.Error -> { toast(r.message); finish() }
            }
            setBusy(false)
        }
    }

    private fun simpan() {
        listOf(b.tilJudul, b.tilMulai, b.tilSelesai).forEach { it.error = null }
        val judul = b.etJudul.text.toString().trim()
        var ok = true
        if (judul.length < 3) { b.tilJudul.error = "Judul minimal 3 karakter"; ok = false }
        if (mulai.isNullOrEmpty()) { b.tilMulai.error = "Pilih tanggal mulai"; ok = false }
        if (selesai.isNullOrEmpty()) { b.tilSelesai.error = "Pilih tanggal selesai"; ok = false }
        if (ok && selesai!! < mulai!!) { b.tilSelesai.error = "Tidak boleh sebelum tanggal mulai"; ok = false }
        if (!ok) return

        val req = KegiatanRequest(
            judul, b.etDeskripsi.text.toString().trim().ifEmpty { null },
            b.etLokasi.text.toString().trim().ifEmpty { null }, mulai!!, selesai!!
        )
        setBusy(true)
        lifecycleScope.launch {
            val r = if (editId > 0) apiCall { ApiClient.service.updateKegiatan(editId, req) }
            else apiCall { ApiClient.service.createKegiatan(req) }
            when (r) {
                is Resource.Success -> {
                    toast(r.message ?: "Tersimpan")
                    if (editId <= 0) {
                        // lanjut ke detail agar pengurus langsung menyusun RAB
                        r.data?.let { startActivity(Intent(this@KegiatanFormActivity, KegiatanDetailActivity::class.java).putExtra("id", it.id)) }
                    }
                    setResult(RESULT_OK)
                    finish()
                }
                is Resource.Error -> {
                    setBusy(false)
                    r.fieldErrors["judul"]?.let { b.tilJudul.error = it }
                    r.fieldErrors["tanggal_selesai"]?.let { b.tilSelesai.error = it }
                    if (r.fieldErrors.isEmpty()) toast(r.message)
                }
            }
        }
    }

    private fun setBusy(busy: Boolean) {
        b.progress.visible(busy)
        b.btnSimpan.isEnabled = !busy
        b.btnSimpan.text = if (busy) "" else "Simpan"
    }
}
