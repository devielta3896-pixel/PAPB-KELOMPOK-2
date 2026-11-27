package com.ormawasmart.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ormawasmart.app.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Splashscreen animasi #1: logo membesar (overshoot) + cincin berdenyut + judul naik. */
class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.logoWrap.animate().scaleX(1f).scaleY(1f).setDuration(800)
            .setInterpolator(OvershootInterpolator(2f)).start()
        b.ring.animate().alpha(0.9f).scaleX(1.5f).scaleY(1.5f).setDuration(1200).setStartDelay(300)
            .withEndAction { b.ring.animate().alpha(0f).setDuration(500).start() }.start()

        b.tvName.translationY = 48f
        b.tvName.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(600).start()
        b.tvTag.translationY = 32f
        b.tvTag.animate().alpha(1f).translationY(0f).setDuration(600).setStartDelay(900).start()

        lifecycleScope.launch {
            delay(2400)
            startActivity(Intent(this@SplashActivity, SplashTwoActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}
