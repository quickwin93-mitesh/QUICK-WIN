package com.example.ui.components

import android.app.Activity
import android.util.Log
import com.example.BuildConfig
import com.example.QuickWinAdConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions

/**
 * Shows one full-screen ad at a natural task transition.
 * AdMob is tried first; Unity is a fallback if AdMob has no ready ad.
 * If neither network has an ad, the task flow continues normally.
 */
object QuickWinAdManager {
    fun showTaskTransitionAd(activity: Activity, onFinished: () -> Unit) {
        val admobId = if (BuildConfig.DEBUG) {
            "/21775744923/example/interstitial"
        } else {
            QuickWinAdConfig.ADMOB_INTERSTITIAL
        }

        val ad = runCatching { InterstitialAdPreloader.pollAd(admobId) }.getOrNull()
        if (ad != null) {
            var completed = false
            fun finishOnce() {
                if (!completed) {
                    completed = true
                    onFinished()
                }
            }
            ad.adEventCallback = object : InterstitialAdEventCallback {
                override fun onAdShowedFullScreenContent() {
                    Log.i("QuickWinAds", "AdMob interstitial shown")
                }
                override fun onAdImpression() {
                    Log.i("QuickWinAds", "AdMob interstitial impression")
                }
                override fun onAdClicked() {
                    Log.i("QuickWinAds", "AdMob interstitial clicked")
                }
                override fun onAdDismissedFullScreenContent() {
                    finishOnce()
                }
                override fun onAdFailedToShowFullScreenContent(fullScreenContentError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    Log.e("QuickWinAds", "AdMob interstitial show failed: ${fullScreenContentError.message}")
                    finishOnce()
                }
            }
            runCatching { ad.show(activity) }.onFailure {
                Log.e("QuickWinAds", "AdMob interstitial exception", it)
                finishOnce()
            }
            return
        }

        showUnityFallback(activity, onFinished)
    }

    @Suppress("DEPRECATION")
    private fun showUnityFallback(activity: Activity, onFinished: () -> Unit) {
        if (!UnityAds.isInitialized) {
            onFinished()
            return
        }
        val placement = QuickWinAdConfig.UNITY_INTERSTITIAL_PLACEMENT
        UnityAds.load(placement, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(placementId: String) {
                activity.runOnUiThread {
                    UnityAds.show(activity, placement, UnityAdsShowOptions(), object : IUnityAdsShowListener {
                        override fun onUnityAdsShowFailure(id: String, error: UnityAds.UnityAdsShowError, message: String) {
                            Log.e("QuickWinAds", "Unity interstitial show failed: $error $message")
                            onFinished()
                        }
                        override fun onUnityAdsShowStart(id: String) {
                            Log.i("QuickWinAds", "Unity interstitial started")
                        }
                        override fun onUnityAdsShowClick(id: String) {
                            Log.i("QuickWinAds", "Unity interstitial clicked")
                        }
                        override fun onUnityAdsShowComplete(id: String, state: UnityAds.UnityAdsShowCompletionState) {
                            onFinished()
                        }
                    })
                }
            }
            override fun onUnityAdsFailedToLoad(id: String, error: UnityAds.UnityAdsLoadError, message: String) {
                Log.e("QuickWinAds", "Unity interstitial load failed: $error $message")
                activity.runOnUiThread { onFinished() }
            }
        })
    }
}
