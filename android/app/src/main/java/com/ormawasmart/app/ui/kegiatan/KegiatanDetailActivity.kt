package com.ormawasmart.app.ui.kegiatan

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ormawasmart.app.R
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.*
import com.ormawasmart.app.ui.lpj.LpjActivity
import com.ormawasmart.app.util.*
import kotlinx.coroutines.launch

class KegiatanDetailActivity : AppCompatActivity() {
    private lateinit var b: ActivityKegiatanDetailBinding
    private lateinit var state: StateController
    private var kegiatanId = -1
    private var kegiatan: Kegiatan? = null
    private var loadedOnce = false

    private val user get() = Session.user
    private val isPengurus get() = user?.isPengurus == true
    private val isPembina get() = user?.isPembina == true
    private val editable get() = kegiatan?.status.let { it == "draft" || it == "ditolak" }
    /** Realisasi/bukti/dokumentasi boleh diubah saat kegiatan berjalan DAN saat LPJ ditolak (tahap revisi). */
    private val berjalan get() = kegiatan?.status.let { it == "disetujui" || it == "lpj_ditolak" }

    // pemilih gambar (tanpa izin storage), hasilnya diteruskan ke dialog yang sedang terbuka
    private var onImagePicked: ((Uri) -> Unit)? = null
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onImagePicked?.invoke(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityKegiatanDetailBinding.inflate(layoutInflater)
        setContentView(b.root)
        kegiatanId = intent.getIntExtra("id", -1)

        b.toolbar.title = "Detail Kegiatan"
        b.toolbar.setNavigationOnClickListener { finish() }
        b.toolbar.inflateMenu(R.menu.detail)
        b.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_delete) confirmDelete()
            true
        }
        b.toolbar.menu.findItem(R.id.action_delete).isVisible = false

        state = StateController(b.state, b.swipe) { load() }
        b.swipe.setOnRefreshListener { load() }
        b.btnAddAnggaran.setOnClickListener { showAnggaranDialog(null) }
        b.btnAddDok.setOnClickListener { showDokumentasiDialog() }
        b.rvDok.layoutManager = GridLayoutManager(this, 2)
        b.btnRevisi.setOnClickListener { fokusKeRevisi() }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    // ------------------------------------------------------------------ load & render

    private fun load() {
        if (!loadedOnce) state.loading()
        lifecycleScope.launch {
            when (val r = apiCall { ApiClient.service.kegiatanDetail(kegiatanId) }) {
                is Resource.Success -> {
                    b.swipe.isRefreshing = false
                    kegiatan = r.data
                    loadedOnce = true
                    render()
                    state.content()
                }
                is Resource.Error -> {
                    b.swipe.isRefreshing = false
                    if (!loadedOnce) state.error(r.message) else toast(r.message)
                }
            }
        }
    }

    private fun render() {
        val k = kegiatan ?: return
        // Status dipisah: badge PROPOSAL dan badge LPJ tidak saling menimpa
        b.tvStatus.setStatus(k.statusProposalEff, label = "Proposal • " + Fmt.proposalLabelPendek(k.statusProposalEff))
        val lpj = k.statusLpjEff
        b.tvStatusLpj.visible(lpj != null)
        if (lpj != null) b.tvStatusLpj.setStatus(Fmt.lpjKey(lpj), label = "LPJ • " + Fmt.lpjLabel(lpj))
        val foto = k.dokumentasis.orEmpty().firstOrNull()?.foto_url
        b.ivBanner.visible(foto != null)
        if (foto != null) Glide.with(this).load(foto).centerCrop().into(b.ivBanner)
        b.tvJudul.text = k.judul
        b.tvDeskripsi.text = k.deskripsi ?: "Tidak ada deskripsi."
        b.tvMeta.text = "Tanggal: ${Fmt.tanggal(k.tanggal_mulai)} - ${Fmt.tanggal(k.tanggal_selesai)}\n" +
            "Lokasi: ${k.lokasi ?: "-"}\nDiajukan oleh: ${k.pembuat ?: "-"}"
        b.tvCatatan.visible(!k.lpjDitolak && !k.catatan_pembina.isNullOrBlank())
        b.tvCatatan.text = "Catatan Pembina:\n${k.catatan_pembina}"

        // Banner "LPJ ditolak - perlu revisi" (catatan penolakan + tombol Perbaiki LPJ untuk pengurus)
        b.bannerRevisi.visible(k.lpjDitolak)
        if (k.lpjDitolak) {
            b.tvBannerNote.text = k.catatan_pembina?.takeIf { it.isNotBlank() }?.let { "Catatan Pembina: \"$it\"" } ?: "Pembina meminta perbaikan LPJ."
            b.tvBannerHint.text = if (isPengurus) "Perbaiki realisasi, bukti nota, atau dokumentasi di bawah, lalu ajukan ulang LPJ."
            else "Menunggu pengurus memperbaiki dan mengajukan ulang LPJ."
            b.btnRevisi.visible(isPengurus)
        }

        // Monitor anggaran
        b.tvSerapan.text = "${Fmt.persen(k.serapan_persen)} terserap"
        b.pb.setProgressCompat(k.serapan_persen.coerceIn(0.0, 100.0).toInt(), true)
        b.tvRencana.text = Fmt.rupiah(k.total_rencana)
        b.tvRealisasi.text = Fmt.rupiah(k.total_realisasi)
        b.tvSisa.text = Fmt.rupiah(k.total_rencana - k.total_realisasi)

        renderAnggaran(k)
        renderRealisasi(k)
        renderDokumentasi(k)
        renderPersetujuan(k)
        renderActions(k)

        val canDelete = k.bolehDihapusOleh(user)
        b.toolbar.menu.findItem(R.id.action_delete).isVisible = canDelete
    }

    private fun renderAnggaran(k: Kegiatan) {
        b.btnAddAnggaran.visible(isPengurus && editable)
        b.listAnggaran.removeAllViews()
        val list = k.anggarans.orEmpty()
        b.tvAnggaranKosong.visible(list.isEmpty())
        list.forEach { a ->
            val ib = ItemAnggaranBinding.inflate(layoutInflater, b.listAnggaran, false)
            ib.tvNama.text = a.nama_item
            ib.tvDetail.text = "${a.kategori} • ${a.volume} ${a.satuan} × ${Fmt.rupiah(a.harga_satuan)}"
            ib.tvSubtotal.text = Fmt.rupiah(a.subtotal)
            val pct = if (a.subtotal > 0) (a.total_realisasi * 100.0 / a.subtotal) else 0.0
            ib.pb.setProgressCompat(pct.coerceIn(0.0, 100.0).toInt(), false)
            ib.pb.setIndicatorColor(ContextCompat.getColor(this, if (a.overbudget) R.color.danger else R.color.primary))
            ib.tvRealisasi.text = "Realisasi ${Fmt.rupiah(a.total_realisasi)}" + if (a.overbudget) "  ⚠ melebihi rencana" else ""
            ib.tvRealisasi.setTextColor(ContextCompat.getColor(this, if (a.overbudget) R.color.danger else R.color.text_secondary))
            ib.btnEdit.visible(isPengurus && editable)
            ib.btnDelete.visible(isPengurus && editable)
            ib.btnRealisasi.visible(isPengurus && berjalan)
            ib.btnEdit.setOnClickListener { showAnggaranDialog(a) }
            ib.btnDelete.setOnClickListener {
                confirm("Hapus item?", "\"${a.nama_item}\" akan dihapus dari RAB.", "Hapus") {
                    aksi({ ApiClient.service.deleteAnggaran(a.id) })
                }
            }
            ib.btnRealisasi.setOnClickListener { showRealisasiDialog(a) }
            b.listAnggaran.addView(ib.root)
        }
    }

    private fun renderRealisasi(k: Kegiatan) {
        b.listRealisasi.removeAllViews()
        val list = k.realisasis.orEmpty()
        b.tvRealisasiKosong.visible(list.isEmpty())
        b.tvRealisasiKosong.text = if (k.status in setOf("disetujui", "lpj_diajukan", "lpj_ditolak", "selesai"))
            "Belum ada realisasi. Catat dari item RAB di atas." else "Realisasi dapat dicatat setelah proposal disetujui."
        list.forEach { r ->
            val ib = ItemRealisasiBinding.inflate(layoutInflater, b.listRealisasi, false)
            ib.tvNama.text = r.nama_item ?: "-"
            ib.tvJumlah.text = Fmt.rupiah(r.jumlah)
            ib.tvKet.text = Fmt.tanggal(r.tanggal) + (r.keterangan?.let { " • $it" } ?: "")
            Glide.with(this).load(r.bukti_url).centerCrop().into(ib.ivBukti)
            ib.ivBukti.setOnClickListener { showImage(r.bukti_url) }
            ib.btnDelete.visible(isPengurus && berjalan)
            ib.btnDelete.setOnClickListener {
                confirm("Hapus realisasi?", "Realisasi ${Fmt.rupiah(r.jumlah)} beserta foto buktinya akan dihapus.", "Hapus") {
                    aksi({ ApiClient.service.deleteRealisasi(r.id) })
                }
            }
            b.listRealisasi.addView(ib.root)
        }
    }

    private fun renderDokumentasi(k: Kegiatan) {
        b.btnAddDok.visible(isPengurus && berjalan)
        val list = k.dokumentasis.orEmpty()
        b.tvDokKosong.visible(list.isEmpty())
        b.rvDok.visible(list.isNotEmpty())
        b.rvDok.adapter = DokAdapter(list)
    }

    private fun renderPersetujuan(k: Kegiatan) {
        b.listPersetujuan.removeAllViews()
        val list = k.persetujuans.orEmpty()
        b.tvPersetujuanKosong.visible(list.isEmpty())
        list.reversed().forEach { p ->
            val ib = ItemLogBinding.inflate(layoutInflater, b.listPersetujuan, false)
            val jenis = if (p.jenis == "lpj") "LPJ" else "Proposal"
            ib.tvTitle.text = p.label ?: "$jenis " + when (p.keputusan) {
                "setuju" -> "disetujui"; "tolak" -> "ditolak"; "revisi" -> "diajukan ulang (revisi)"; "ajukan" -> "diajukan"; else -> p.keputusan
            }
            ib.dot.backgroundTintList = ContextCompat.getColorStateList(this, when (p.keputusan) {
                "setuju" -> R.color.success
                "tolak" -> R.color.danger
                "revisi" -> R.color.st_lpj
                else -> R.color.st_diajukan
            })
            ib.tvSub.text = listOfNotNull(p.oleh, Fmt.waktu(p.created_at).ifEmpty { null }, p.catatan?.let { "\"$it\"" }).joinToString(" • ")
            b.listPersetujuan.addView(ib.root)
        }
    }

    // ------------------------------------------------------------------ tombol aksi per peran & status

    private fun renderActions(k: Kegiatan) {
        b.actionBar.removeAllViews()
        val buttons = mutableListOf<MaterialButton>()

        // kind: "primary" (biru), "outline", "success" (hijau), "danger" (merah muda)
        fun btn(text: String, kind: String, onClick: () -> Unit) {
            val style = if (kind == "outline" || kind == "danger") com.google.android.material.R.attr.materialButtonOutlinedStyle else com.google.android.material.R.attr.materialButtonStyle
            buttons += MaterialButton(this, null, style).apply {
                this.text = text
                when (kind) {
                    "success" -> backgroundTintList = ContextCompat.getColorStateList(context, R.color.success)
                    "danger" -> {
                        // Outline merah tebal di atas putih: tegas, tidak "pink di atas pink"
                        strokeColor = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.danger))
                        rippleColor = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.tint_red))
                        setTextColor(ContextCompat.getColor(context, R.color.st_ditolak_text))
                    }
                }
                setOnClickListener { onClick() }
            }
        }

        if (isPengurus) {
            when (k.status) {
                "draft", "ditolak" -> {
                    btn("Ubah data", "outline") { startActivity(Intent(this, KegiatanFormActivity::class.java).putExtra("id", k.id)) }
                    btn("Ajukan ke Pembina", "primary") {
                        confirm("Ajukan proposal?", "Setelah diajukan, proposal dan RAB tidak dapat diubah sampai ada keputusan.", "Ajukan") {
                            aksi({ ApiClient.service.ajukan(k.id) })
                        }
                    }
                }
                "disetujui" -> {
                    btn("Lihat LPJ", "outline") { openLpj() }
                    btn("Ajukan LPJ", "primary") {
                        confirm("Ajukan LPJ?", "Pastikan seluruh realisasi dan dokumentasi sudah lengkap.", "Ajukan") {
                            aksi({ ApiClient.service.ajukanLpj(k.id) })
                        }
                    }
                }
                "lpj_ditolak" -> {
                    btn("Lihat LPJ", "outline") { openLpj() }
                    btn("Ajukan Ulang LPJ", "primary") {
                        confirm("Ajukan ulang LPJ?", "Pastikan perbaikan sudah selesai. Catatan penolakan sebelumnya tetap tersimpan di riwayat.", "Ajukan ulang") {
                            aksi({ ApiClient.service.ajukanLpj(k.id) })
                        }
                    }
                }
                "lpj_diajukan", "selesai" -> btn("Lihat LPJ", "primary") { openLpj() }
            }
        } else if (isPembina) {
            when (k.status) {
                "diajukan" -> {
                    btn("Tolak", "danger") {
                        askCatatan("Tolak proposal", wajib = true) { c -> aksi({ ApiClient.service.tolak(k.id, CatatanRequest(c)) }) }
                    }
                    btn("Setujui", "success") {
                        confirm("Setujui proposal?", "Anggaran ${Fmt.rupiah(k.total_rencana)} akan disetujui.", "Setujui") {
                            aksi({ ApiClient.service.setujui(k.id, CatatanRequest(null)) })
                        }
                    }
                }
                "lpj_diajukan" -> {
                    btn("Lihat LPJ", "outline") { openLpj() }
                    btn("Tolak", "danger") {
                        askCatatan("Tolak LPJ (kembali untuk revisi)", wajib = true) { c ->
                            aksi({ ApiClient.service.validasiLpj(k.id, KeputusanLpjRequest("tolak", c)) })
                        }
                    }
                    btn("Setujui", "success") {
                        confirm("Setujui LPJ?", "Kegiatan akan ditandai selesai.", "Setujui") {
                            aksi({ ApiClient.service.validasiLpj(k.id, KeputusanLpjRequest("setuju", null)) })
                        }
                    }
                }
                "disetujui", "lpj_ditolak", "selesai" -> btn("Lihat LPJ", "primary") { openLpj() }
            }
        }

        b.actionBar.visible(buttons.isNotEmpty())
        buttons.forEach {
            b.actionBar.addView(it, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginStart = dp(4); marginEnd = dp(4) })
        }
    }

    /** Tombol "Perbaiki LPJ": gulir ke bagian Realisasi & Bukti, tempat pengurus memperbaiki data lalu mengajukan ulang. */
    private fun fokusKeRevisi() {
        val r = Rect()
        b.tvRealisasiTitle.getDrawingRect(r)
        b.content.offsetDescendantRectToMyCoords(b.tvRealisasiTitle, r)
        b.content.smoothScrollTo(0, (r.top - dp(12)).coerceAtLeast(0))
        toast("Perbaiki realisasi/bukti nota atau dokumentasi, lalu tekan \"Ajukan Ulang LPJ\".")
    }

    private fun openLpj() = startActivity(Intent(this, LpjActivity::class.java).putExtra("id", kegiatanId))

    // ------------------------------------------------------------------ helper aksi

    /** Menjalankan aksi API lalu memuat ulang halaman; menampilkan pesan sukses/gagal. */
    private fun <T> aksi(call: suspend () -> retrofit2.Response<ApiResponse<T>>, onDone: ((Resource.Success<T>) -> Unit)? = null) {
        lifecycleScope.launch {
            when (val r = apiCall(call)) {
                is Resource.Success -> {
                    r.message?.let { toast(it) }
                    r.peringatan?.let { MaterialAlertDialogBuilder(this@KegiatanDetailActivity).setTitle("Peringatan anggaran").setMessage(it).setPositiveButton("OK", null).show() }
                    onDone?.invoke(r)
                    load()
                }
                is Resource.Error -> MaterialAlertDialogBuilder(this@KegiatanDetailActivity)
                    .setTitle("Tidak dapat diproses").setMessage(r.message).setPositiveButton("OK", null).show()
            }
        }
    }

    private fun askCatatan(title: String, wajib: Boolean, onOk: (String?) -> Unit) {
        val d = DialogCatatanBinding.inflate(LayoutInflater.from(this))
        val dialog = MaterialAlertDialogBuilder(this).setTitle(title).setView(d.root)
            .setNegativeButton("Batal", null).setPositiveButton("Kirim", null).show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val c = d.et.text.toString().trim()
            if (wajib && c.isEmpty()) d.til.error = "Catatan wajib diisi"
            else { dialog.dismiss(); onOk(c.ifEmpty { null }) }
        }
    }

    private fun confirmDelete() {
        val k = kegiatan ?: return
        confirm("Hapus kegiatan?", "\"${k.judul}\" beserta seluruh RAB, realisasi, dan foto akan dihapus permanen.", "Hapus") {
            lifecycleScope.launch {
                when (val r = apiCall { ApiClient.service.deleteKegiatan(k.id) }) {
                    is Resource.Success -> { toast(r.message ?: "Dihapus"); finish() }
                    is Resource.Error -> toast(r.message)
                }
            }
        }
    }

    private fun showImage(url: String) {
        val d = DialogImageBinding.inflate(LayoutInflater.from(this))
        Glide.with(this).load(url).into(d.iv)
        MaterialAlertDialogBuilder(this).setView(d.root).setPositiveButton("Tutup", null).show()
    }

    // ------------------------------------------------------------------ dialog RAB

    private fun showAnggaranDialog(edit: Anggaran?) {
        val d = DialogAnggaranBinding.inflate(LayoutInflater.from(this))
        val kategori = listOf("Konsumsi", "Perlengkapan", "Transportasi", "Publikasi", "Honor", "Sewa", "Lainnya")
        d.acKategori.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, kategori))
        d.acKategori.setText(edit?.kategori ?: kategori[0], false)
        edit?.let {
            d.etNama.setText(it.nama_item); d.etVolume.setText(it.volume.toString())
            d.etSatuan.setText(it.satuan); d.etHarga.setText(it.harga_satuan.toString())
        }

        fun total(): Long = (d.etVolume.text.toString().toLongOrNull() ?: 0) * (d.etHarga.text.toString().toLongOrNull() ?: 0)
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b4: Int, c: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { d.tvTotal.text = "Subtotal: ${Fmt.rupiah(total())}" }
        }
        d.etVolume.addTextChangedListener(watcher); d.etHarga.addTextChangedListener(watcher)
        watcher.afterTextChanged(null)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (edit == null) "Tambah item RAB" else "Ubah item RAB").setView(d.root)
            .setNegativeButton("Batal", null).setPositiveButton("Simpan", null).show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            listOf(d.tilNama, d.tilVolume, d.tilSatuan, d.tilHarga).forEach { it.error = null }
            val nama = d.etNama.text.toString().trim()
            val vol = d.etVolume.text.toString().toIntOrNull()
            val satuan = d.etSatuan.text.toString().trim()
            val harga = d.etHarga.text.toString().toLongOrNull()
            var ok = true
            if (nama.isEmpty()) { d.tilNama.error = "Wajib diisi"; ok = false }
            if (vol == null || vol < 1) { d.tilVolume.error = "Min. 1"; ok = false }
            if (satuan.isEmpty()) { d.tilSatuan.error = "Wajib diisi"; ok = false }
            if (harga == null || harga < 0) { d.tilHarga.error = "Angka tidak valid"; ok = false }
            if (!ok) return@setOnClickListener

            val req = AnggaranRequest(nama, d.acKategori.text.toString(), vol!!, satuan, harga!!)
            dialog.dismiss()
            if (edit == null) aksi({ ApiClient.service.addAnggaran(kegiatanId, req) })
            else aksi({ ApiClient.service.updateAnggaran(edit.id, req) })
        }
    }

    // ------------------------------------------------------------------ dialog realisasi (upload bukti)

    private fun showRealisasiDialog(a: Anggaran) {
        val d = DialogRealisasiBinding.inflate(LayoutInflater.from(this))
        var tanggal = todayIso()
        var uri: Uri? = null
        d.etTanggal.setText(tanggal)
        d.tvInfo.text = "${a.nama_item}\nRencana ${Fmt.rupiah(a.subtotal)} • sudah terealisasi ${Fmt.rupiah(a.total_realisasi)}"
        d.etTanggal.setOnClickListener { pickDate(tanggal) { tanggal = it; d.etTanggal.setText(it) } }
        d.btnPilih.setOnClickListener {
            onImagePicked = { u ->
                uri = u
                d.ivPreview.visible(true)
                Glide.with(this).load(u).centerCrop().into(d.ivPreview)
                d.tvErrFoto.visible(false)
            }
            pickImage.launch("image/*")
        }

        val dialog = MaterialAlertDialogBuilder(this).setTitle("Catat realisasi").setView(d.root)
            .setNegativeButton("Batal", null).setPositiveButton("Simpan", null).show()
        val positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE)

        positive.setOnClickListener {
            d.tilJumlah.error = null
            val jumlah = d.etJumlah.text.toString().toLongOrNull()
            var ok = true
            if (jumlah == null || jumlah < 1) { d.tilJumlah.error = "Masukkan jumlah > 0"; ok = false }
            if (uri == null) { d.tvErrFoto.text = "Foto nota/kwitansi wajib dilampirkan"; d.tvErrFoto.visible(true); ok = false }
            if (!ok) return@setOnClickListener

            positive.isEnabled = false; positive.text = "Mengunggah..."
            lifecycleScope.launch {
                val part = runCatching { imagePart(uri!!, "bukti") }.getOrElse {
                    toast(it.message ?: "Gagal memproses gambar"); positive.isEnabled = true; positive.text = "Simpan"; return@launch
                }
                val r = apiCall {
                    ApiClient.service.addRealisasi(a.id, tanggal.textBody(), jumlah.toString().textBody(), d.etKet.text.toString().trim().textBody(), part)
                }
                when (r) {
                    is Resource.Success -> {
                        dialog.dismiss()
                        toast(r.message ?: "Tersimpan")
                        r.peringatan?.let { MaterialAlertDialogBuilder(this@KegiatanDetailActivity).setTitle("Peringatan anggaran").setMessage(it).setPositiveButton("OK", null).show() }
                        load()
                    }
                    is Resource.Error -> {
                        positive.isEnabled = true; positive.text = "Simpan"
                        d.tilJumlah.error = r.fieldErrors["jumlah"]
                        if (r.fieldErrors["bukti"] != null) { d.tvErrFoto.text = r.fieldErrors["bukti"]; d.tvErrFoto.visible(true) }
                        if (r.fieldErrors.isEmpty()) d.tilJumlah.error = r.message
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ dialog dokumentasi

    private fun showDokumentasiDialog() {
        val d = DialogDokumentasiBinding.inflate(LayoutInflater.from(this))
        var uri: Uri? = null
        d.btnPilih.setOnClickListener {
            onImagePicked = { u ->
                uri = u
                d.ivPreview.visible(true)
                Glide.with(this).load(u).centerCrop().into(d.ivPreview)
                d.tvErrFoto.visible(false)
            }
            pickImage.launch("image/*")
        }
        val dialog = MaterialAlertDialogBuilder(this).setTitle("Unggah dokumentasi").setView(d.root)
            .setNegativeButton("Batal", null).setPositiveButton("Unggah", null).show()
        val positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        positive.setOnClickListener {
            if (uri == null) { d.tvErrFoto.text = "Pilih foto terlebih dahulu"; d.tvErrFoto.visible(true); return@setOnClickListener }
            positive.isEnabled = false; positive.text = "Mengunggah..."
            lifecycleScope.launch {
                val part = runCatching { imagePart(uri!!, "foto") }.getOrElse {
                    toast(it.message ?: "Gagal memproses gambar"); positive.isEnabled = true; positive.text = "Unggah"; return@launch
                }
                when (val r = apiCall { ApiClient.service.addDokumentasi(kegiatanId, d.etKet.text.toString().trim().textBody(), part) }) {
                    is Resource.Success -> { dialog.dismiss(); toast(r.message ?: "Terunggah"); load() }
                    is Resource.Error -> { positive.isEnabled = true; positive.text = "Unggah"; d.tvErrFoto.text = r.message; d.tvErrFoto.visible(true) }
                }
            }
        }
    }

    // ------------------------------------------------------------------ adapter foto dokumentasi

    private inner class DokAdapter(private val items: List<Dokumentasi>) : RecyclerView.Adapter<DokAdapter.VH>() {
        inner class VH(val ib: ItemDokumentasiBinding) : RecyclerView.ViewHolder(ib.root)

        override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(ItemDokumentasiBinding.inflate(LayoutInflater.from(p.context), p, false))
        override fun getItemCount() = items.size
        override fun onBindViewHolder(h: VH, pos: Int) {
            val d = items[pos]
            Glide.with(h.ib.iv).load(d.foto_url).centerCrop().into(h.ib.iv)
            h.ib.iv.setOnClickListener { showImage(d.foto_url) }
            h.ib.iv.setOnLongClickListener {
                if (isPengurus && berjalan) {
                    confirm("Hapus foto?", d.keterangan ?: "Foto dokumentasi ini akan dihapus.", "Hapus") {
                        aksi({ ApiClient.service.deleteDokumentasi(d.id) })
                    }
                }
                true
            }
        }
    }
}
