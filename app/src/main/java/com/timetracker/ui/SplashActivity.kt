package com.timetracker.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.timetracker.MainActivity
import com.timetracker.R
import com.timetracker.ads.AdsManager

class SplashActivity : AppCompatActivity() {

    private lateinit var adsManager: AdsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        adsManager = AdsManager(this)

        if (adsManager.isAdsGlobalEnable) {
            when (adsManager.splashAdType) {
                "interstitial" -> {
                    adsManager.loadInterstitialAd()
                    adsManager.showInterstitialAd(this) {
                        navigateToMain()
                    }
                }
                else -> navigateToMain() // For "app_open" or other types, not implemented yet
            }
        } else {
            navigateToMain()
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
