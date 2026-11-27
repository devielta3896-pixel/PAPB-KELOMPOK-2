package com.ormawasmart.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.ormawasmart.app.data.*
import com.ormawasmart.app.databinding.FragmentProfilBinding
import com.ormawasmart.app.ui.auth.LoginActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class ProfilFragment : Fragment() {
    private var _b: FragmentProfilBinding? = null
    private val b get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentProfilBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val u = Session.user
        b.tvInitial.text = (u?.name?.firstOrNull() ?: '?').uppercase()
        b.tvName.text = u?.name
        b.tvEmail.text = u?.email
        b.tvRole.text = if (u?.isPembina == true) "Pembina" else "Pengurus"
        b.tvOrg.text = u?.organisasi?.label ?: "-"
        b.tvJabatan.text = "Jabatan: ${u?.jabatan ?: "-"}"
        b.rowRiwayat.setOnClickListener { startActivity(Intent(requireContext(), RiwayatActivity::class.java)) }
        b.rowTentang.setOnClickListener {
            com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("ORMAWASMART")
                .setMessage("Sistem pengelolaan kegiatan dan anggaran organisasi mahasiswa.\n\nProject UAS - Pemrograman Mobile.\nAndroid (Kotlin) + Laravel REST API + MySQL.")
                .setPositiveButton("Tutup", null).show()
        }
        b.tvServer.text = "Server: ${Session.serverUrl}"

        b.btnLogout.setOnClickListener {
            android.util.Log.d("Logout", "tombol Keluar diketuk")
            MaterialAlertDialogBuilder(requireActivity())
                .setTitle("Keluar")
                .setMessage("Anda yakin ingin keluar dari akun ini?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar") { _, _ -> logout() }
                .show()
        }
    }

    private fun logout() {
        android.util.Log.d("Logout", "logout() dijalankan")
        b.btnLogout.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            // Cabut token di server, tetapi maksimal 3 detik: server lambat/mati tidak boleh menahan logout.
            withTimeoutOrNull(3000) { apiCall { ApiClient.service.logout() } }
            Session.clear()
            val act = activity ?: return@launch
            act.startActivity(Intent(act, LoginActivity::class.java))
            @Suppress("DEPRECATION")
            act.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            act.finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
