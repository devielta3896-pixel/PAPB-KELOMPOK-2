package com.ormawasmart.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.ActivityLoginBinding
import com.ormawasmart.app.databinding.DialogServerBinding
import com.ormawasmart.app.ui.main.MainActivity
import com.ormawasmart.app.util.toast
import com.ormawasmart.app.util.visible
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class LoginActivity : AppCompatActivity() {
    private lateinit var b: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        if (intent.getBooleanExtra("expired", false)) toast("Sesi berakhir, silakan masuk kembali.")

        b.btnLogin.setOnClickListener { login() }
        b.btnRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
        b.btnServer.setOnClickListener { showServerDialog() }
    }

    private fun login() {
        val email = b.etEmail.text.toString().trim()
        val pass = b.etPassword.text.toString()
        b.tilEmail.error = null
        b.tilPassword.error = null

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            b.tilEmail.error = "Masukkan email yang valid"; return
        }
        if (pass.isEmpty()) {
            b.tilPassword.error = "Password wajib diisi"; return
        }

        setLoading(true)
        lifecycleScope.launch {
            when (val r = apiCall { ApiClient.service.login(LoginRequest(email, pass)) }) {
                is Resource.Success -> {
                    val data = r.data
                    if (data == null) {
                        setLoading(false); toast("Respon server tidak valid. Coba lagi."); return@launch
                    }
                    Session.token = data.token
                    Session.user = data.user
                    goToMain()
                }
                is Resource.Error -> {
                    setLoading(false)
                    r.fieldErrors["email"]?.let { b.tilEmail.error = it } ?: toast(r.message)
                }
            }
        }
    }

    /** Pola yang sama dengan SplashTwoActivity (yang terbukti normal): startActivity biasa + finish(), tanpa CLEAR_TASK. */
    private fun goToMain() {
        currentFocus?.let { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(it.windowToken, 0) }
        startActivity(Intent(this, MainActivity::class.java))
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun setLoading(loading: Boolean) {
        b.progress.visible(loading)
        b.btnLogin.text = if (loading) "" else "Masuk"
        b.btnLogin.isEnabled = !loading
    }

    private fun showServerDialog() {
        val d = DialogServerBinding.inflate(LayoutInflater.from(this))
        d.etUrl.setText(Session.serverUrl)
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Alamat server Laravel")
            .setView(d.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .show()
        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val url = d.etUrl.text.toString().trim()
            if (url.toHttpUrlOrNull() == null) {
                d.etUrl.error = "Format harus http://alamat:port/"
            } else {
                Session.serverUrl = url
                toast("Server disimpan: ${Session.serverUrl}")
                dialog.dismiss()
            }
        }
    }
}
