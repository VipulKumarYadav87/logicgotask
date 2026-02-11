package com.timetracker.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.ViewGroup
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.ktx.Firebase
import com.timetracker.R

class AdsManager(private val context: Context) {

    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
    private var interstitialAd: InterstitialAd? = null
    private var nativeAd: NativeAd? = null
    private var interstitialCounter = 0

    init {
        MobileAds.initialize(context)
        fetchRemoteConfig()
    }

    private fun fetchRemoteConfig() {
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Remote Config fetched and activated successfully.")
                } else {
                    Log.w(TAG, "Remote Config fetch failed.")
                }
            }
    }

    //region Remote Config getters
    val isAdsGlobalEnable: Boolean
        get() = remoteConfig.getBoolean("ads_global_enable")

    val splashAdType: String
        get() = remoteConfig.getString("splash_ad_type")

    val isHomeInterstitialEnable: Boolean
        get() = remoteConfig.getBoolean("home_interstitial_enable")

    val homeInterstitialCounter: Int
        get() = remoteConfig.getLong("home_interstitial_counter").toInt()

    val isBannerEnable: Boolean
        get() = remoteConfig.getBoolean("banner_enable")

    val isNativeEnable: Boolean
        get() = remoteConfig.getBoolean("native_enable")

    val adPriority: String
        get() = remoteConfig.getString("ad_priority")
    //endregion

    fun loadBannerAd(adViewContainer: ViewGroup) {
        if (!isAdsGlobalEnable || !isBannerEnable) return

        val adView = AdView(context)
        adView.adUnitId = "ca-app-pub-3940256099942544/6300978111" // Test ID
        adView.setAdSize(AdSize.BANNER)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
        adViewContainer.addView(adView)
    }

    fun loadInterstitialAd() {
        if (!isAdsGlobalEnable) return

        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(context, "ca-app-pub-3940256099942544/1033173712", adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, "Interstitial ad failed to load: ${adError.message}")
                    interstitialAd = null
                    // Fallback to Facebook Ads
                }

                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded successfully.")
                    interstitialAd = ad
                }
            })
    }

    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit) {
        if (interstitialAd != null) {
            interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    loadInterstitialAd()
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    interstitialAd = null
                    loadInterstitialAd()
                }

                override fun onAdShowedFullScreenContent() {}
            }
            interstitialAd?.show(activity)
        } else {
            loadInterstitialAd()
            onAdDismissed()
        }
    }

    fun handleInterstitialCounter(activity: Activity, onAdDismissed: () -> Unit) {
        if (!isHomeInterstitialEnable) return

        interstitialCounter++
        if (interstitialCounter >= homeInterstitialCounter) {
            showInterstitialAd(activity, onAdDismissed)
            interstitialCounter = 0
        }
    }


    fun loadNativeAd(onNativeAdLoaded: (NativeAd) -> Unit, onAdFailedToLoad: () -> Unit) {
        if (!isAdsGlobalEnable || !isNativeEnable) {
            onAdFailedToLoad()
            return
        }

        val builder = AdLoader.Builder(context, "ca-app-pub-3940256099942544/2247696110") // Test ID
        builder.forNativeAd { ad ->
            nativeAd = ad
            onNativeAdLoaded(ad)
        }
        val adLoader = builder.withAdListener(object : AdListener() {
            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                Log.e(TAG, "Native ad failed to load: ${loadAdError.message}")
                // Fallback to Facebook Ads
                onAdFailedToLoad()
            }
        }).withNativeAdOptions(
            NativeAdOptions.Builder()
                .build()
        ).build()
        adLoader.loadAd(AdRequest.Builder().build())
    }

    companion object {
        private const val TAG = "AdsManager"
    }
}
