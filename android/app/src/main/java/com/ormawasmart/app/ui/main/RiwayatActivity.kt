package com.ormawasmart.app.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ormawasmart.app.R
import com.ormawasmart.app.databinding.ActivityRiwayatBinding

/** Halaman penuh Riwayat Aktivitas (dibuka dari ikon lonceng dashboard / menu Profil). */
class RiwayatActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivityRiwayatBinding.inflate(layoutInflater).root)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().replace(R.id.container, RiwayatFragment()).commit()
        }
    }
}
