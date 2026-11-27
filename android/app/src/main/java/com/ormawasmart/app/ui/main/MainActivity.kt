package com.ormawasmart.app.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ormawasmart.app.R
import com.ormawasmart.app.data.Session
import com.ormawasmart.app.databinding.ActivityMainBinding
import com.ormawasmart.app.ui.auth.LoginActivity

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Session.isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            finish(); return
        }
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Menu bawah berbeda per peran: pengurus (5 tab), pembina (4 tab)
        val pembina = Session.user?.isPembina == true
        b.bottomNav.inflateMenu(if (pembina) R.menu.nav_pembina else R.menu.nav_pengurus)

        b.bottomNav.setOnItemSelectedListener {
            val f: Fragment = when (it.itemId) {
                R.id.nav_kegiatan -> KegiatanFragment.newInstance(if (pembina) KegiatanFragment.MODE_PROPOSAL else KegiatanFragment.MODE_KEGIATAN)
                R.id.nav_realisasi -> KegiatanFragment.newInstance(KegiatanFragment.MODE_REALISASI)
                R.id.nav_lpj -> KegiatanFragment.newInstance(KegiatanFragment.MODE_LPJ)
                R.id.nav_profil -> ProfilFragment()
                else -> DashboardFragment()
            }
            supportFragmentManager.beginTransaction().replace(R.id.container, f).commit()
            true
        }
        if (savedInstanceState == null) b.bottomNav.selectedItemId = R.id.nav_dashboard
    }

    /** Dipakai fragment untuk berpindah tab (mis. aksi cepat di dashboard). */
    fun select(id: Int) {
        b.bottomNav.selectedItemId = id
    }
}
