package com.ormawasmart.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ormawasmart.app.R
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.ActivityRegisterBinding
import com.ormawasmart.app.ui.main.MainActivity
import com.ormawasmart.app.util.toast
import com.ormawasmart.app.util.visible
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var b: ActivityRegisterBinding
    private var organisasi: List<Organisasi> = emptyList()
    private var selectedOrg: Organisasi? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(b.root)
        title = "Daftar"

        loadOrganisasi()
        // Mengetuk kolom (atau panah) membuka daftar organisasi; jika belum termuat, memuat ulang dari server
        b.etOrg.setOnClickListener { showOrgPicker() }
        b.tilOrg.setEndIconOnClickListener { showOrgPicker() }
        b.btnRegister.setOnClickListener { register() }
    }

    private fun loadOrganisasi() {
        b.tilOrg.error = null
        b.tilOrg.helperText = "Memuat daftar organisasi..."
        lifecycleScope.launch {
            when (val r = apiCall { ApiClient.service.organisasi() }) {
                is Resource.Success -> {
                    organisasi = r.data.orEmpty()
                    selectedOrg = null
                    b.etOrg.setText("")
                    b.tilOrg.helperText = null
                    // Empty state: server terhubung tetapi tabel organisasi belum terisi
                    if (organisasi.isEmpty()) b.tilOrg.error = "Daftar organisasi kosong. Ketuk kolom ini untuk memuat ulang."
                }
                is Resource.Error -> {
                    b.tilOrg.helperText = null
                    b.tilOrg.error = "Gagal memuat organisasi: ${r.message} Ketuk kolom ini untuk mencoba lagi."
                }
            }
        }
    }

    /** Dialog pilihan organisasi: nama panjang tampil utuh (mis. BEM FMIPA UNRI), tidak bergantung pada popup dropdown. */
    private fun showOrgPicker() {
        if (organisasi.isEmpty()) { loadOrganisasi(); return }
        val labels = organisasi.map { it.label }.toTypedArray()
        val terpilih = organisasi.indexOfFirst { it.id == selectedOrg?.id }
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih organisasi")
            .setSingleChoiceItems(labels, terpilih) { dialog, which ->
                selectedOrg = organisasi[which]
                b.etOrg.setText(organisasi[which].label)
                b.tilOrg.error = null
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun register() {
        listOf(b.tilName, b.tilEmail, b.tilOrg, b.tilPassword, b.tilPassword2).forEach { it.error = null }
        val name = b.etName.text.toString().trim()
        val email = b.etEmail.text.toString().trim()
        val pass = b.etPassword.text.toString()
        val pass2 = b.etPassword2.text.toString()

        var ok = true
        if (name.length < 3) { b.tilName.error = "Nama minimal 3 karakter"; ok = false }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { b.tilEmail.error = "Email tidak valid"; ok = false }
        if (selectedOrg == null) { b.tilOrg.error = "Pilih organisasi"; ok = false }
        if (pass.length < 6) { b.tilPassword.error = "Minimal 6 karakter"; ok = false }
        if (pass != pass2) { b.tilPassword2.error = "Password tidak sama"; ok = false }
        if (!ok) return

        b.progress.visible(true); b.btnRegister.isEnabled = false; b.btnRegister.text = ""
        lifecycleScope.launch {
            val req = RegisterRequest(name, email, pass, pass2, selectedOrg!!.id, b.etJabatan.text.toString().trim().ifEmpty { null })
            when (val r = apiCall { ApiClient.service.register(req) }) {
                is Resource.Success -> {
                    Session.token = r.data!!.token
                    Session.user = r.data.user
                    startActivity(Intent(this@RegisterActivity, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                is Resource.Error -> {
                    b.progress.visible(false); b.btnRegister.isEnabled = true; b.btnRegister.text = "Daftar"
                    r.fieldErrors["email"]?.let { b.tilEmail.error = it } ?: toast(r.message)
                }
            }
        }
    }
}
