package com.example.ui.components

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.QuickWinAdConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions

/**
 * GO flow: attempt two Unity interstitial placements in sequence, then one
 * AdMob interstitial. SDK fill is not guaranteed; unavailable ads are skipped.
 * The same transition method is used between tasks to preserve the existing flow.
 */
object QuickWinAdManager {
    private const val TRANSITION_TIMEOUT_MS = 180_000L

    fun showTaskTransitionAd(activity: Activity, onFinished: () -> Unit) {
        val handler = Handler(Looper.getMainLooper())
        var finished = false
        fun finishOnce() {
            if (finished) return
            finished = true
            handler.removeCallbacksAndMessages(null)
            activity.runOnUiThread { onFinished() }
        }
        handler.postDelayed({
            Log.e("QuickWinAds", "Ad sequence timed out; continuing task flow")
            finishOnce()
        }, TRANSITION_TIMEOUT_MS)

        fun showAdMob() {
            val ad = runCatching {
                InterstitialAdPreloader.pollAd(QuickWinAdConfig.ADMOB_INTERSTITIAL)
            }.getOrNull()
            if (ad == null) {
                Log.w("QuickWinAds", "AdMob interstitial not ready; no fill available")
                finishOnce()
                return
            }
            ad.adEventCallback = object : InterstitialAdEventCallback {
                override fun onAdShowedFullScreenContent() {
                    Log.i("QuickWinAds", "AdMob GO interstitial shown")
                }
                override fun onAdImpression() {
                    Log.i("QuickWinAds", "AdMob GO interstitial impression")
                }
                override fun onAdClicked() {
                    Log.i("QuickWinAds", "AdMob GO interstitial clicked")
                }
                override fun onAdDismissedFullScreenContent() = finishOnce()
                override fun onAdFailedToShowFullScreenContent(
                    fullScreenContentError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
                ) {
                    Log.e("QuickWinAds", "AdMob interstitial failed: ${fullScreenContentError.message}")
                    finishOnce()
                }
            }
            runCatching { ad.show(activity) }.onFailure {
                Log.e("QuickWinAds", "AdMob show exception", it)
                finishOnce()
            }
        }

        @Suppress("DEPRECATION")
        fun showUnityAd(index: Int) {
            if (index >= 2) {
                showAdMob()
                return
            }
            if (!UnityAds.isInitialized) {
                Log.w("QuickWinAds", "Unity not initialized; skipping remaining Unity ads")
                showAdMob()
                return
            }
            val placement = QuickWinAdConfig.UNITY_INTERSTITIAL_PLACEMENT
            UnityAds.load(placement, object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String) {
                    activity.runOnUiThread {
                        runCatching {
                            UnityAds.show(activity, placement, UnityAdsShowOptions(),
                                object : IUnityAdsShowListener {
                                    override fun onUnityAdsShowFailure(
                                        id: String,
                                        error: UnityAds.UnityAdsShowError,
                                        message: String
                                    ) {
                                        Log.e("QuickWinAds", "Unity ad ${index + 1} show failed: $error $message")
                                        showUnityAd(index + 1)
                                    }
                                    override fun onUnityAdsShowStart(id: String) {
                                        Log.i("QuickWinAds", "Unity GO ad ${index + 1} shown")
                                    }
                                    override fun onUnityAdsShowClick(id: String) {
                                        Log.i("QuickWinAds", "Unity GO ad ${index + 1} clicked")
                                    }
                                    override fun onUnityAdsShowComplete(
                                        id: String,
                                        state: UnityAds.UnityAdsShowCompletionState
                                    ) {
                                        Log.i("QuickWinAds", "Unity GO ad ${index + 1} complete: $state")
                                        showUnityAd(index + 1)
                                    }
                                })
                        }.onFailure {
                            Log.e("QuickWinAds", "Unity ad ${index + 1} exception", it)
                            showUnityAd(index + 1)
                        }
                    }
                }
                override fun onUnityAdsFailedToLoad(
                    id: String,
                    error: UnityAds.UnityAdsLoadError,
                    message: String
                ) {
                    Log.e("QuickWinAds", "Unity ad ${index + 1} load failed: $error $message")
                    activity.runOnUiThread { showUnityAd(index + 1) }
                }
            })
        }
        showUnityAd(0)
    }
}
