package com.ormawasmart.app.ui

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ormawasmart.app.data.Session
import com.ormawasmart.app.databinding.ActivitySplashTwoBinding
import com.ormawasmart.app.ui.auth.LoginActivity
import com.ormawasmart.app.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Splashscreen animasi #2: tiga langkah alur kerja meluncur masuk + progress bar, lalu menuju Login/Main. */
class SplashTwoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySplashTwoBinding.inflate(layoutInflater)
        setContentView(b.root)

        listOf<View>(b.chip1, b.chip2, b.chip3).forEachIndexed { i, v ->
            v.translationX = -120f
            v.animate().alpha(1f).translationX(0f).setDuration(500).setStartDelay(250L + i * 450L)
                .setInterpolator(DecelerateInterpolator()).start()
        }

        ValueAnimator.ofInt(0, 100).apply {
            duration = 2200
            addUpdateListener {
                val p = it.animatedValue as Int
                b.bar.progress = p
                b.tvLoad.text = if (p < 100) "Menyiapkan aplikasi... $p%" else "Siap!"
            }
            start()
        }

        lifecycleScope.launch {
            delay(2500)
            val next = if (Session.isLoggedIn) MainActivity::class.java else LoginActivity::class.java
            startActivity(Intent(this@SplashTwoActivity, next))
            @Suppress("DEPRECATION")
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}
