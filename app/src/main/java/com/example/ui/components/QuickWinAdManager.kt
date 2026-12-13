package com.example.ui.components

import android.app.Activity
import android.os.Handler
import android.os.Looper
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
 * Shows at most one full-screen ad at a natural task transition.
 * AdMob is tried first; Unity is a fallback. A safety timeout prevents
 * a dismissed/misbehaving SDK ad from trapping the user on the same task.
 */
object QuickWinAdManager {
    private const val TRANSITION_TIMEOUT_MS = 45_000L

    fun showTaskTransitionAd(activity: Activity, onFinished: () -> Unit) {
        val handler = Handler(Looper.getMainLooper())
        var completed = false
        fun finishOnce() {
            if (completed) return
            completed = true
            handler.removeCallbacksAndMessages(null)
            activity.runOnUiThread { onFinished() }
        }
        handler.postDelayed({
            Log.e("QuickWinAds", "Task transition ad timed out; allowing task flow to continue")
            finishOnce()
        }, TRANSITION_TIMEOUT_MS)

        val admobId = if (BuildConfig.DEBUG) {
            "/21775744923/example/interstitial"
        } else {
            QuickWinAdConfig.ADMOB_INTERSTITIAL
        }
        val ad = runCatching { InterstitialAdPreloader.pollAd(admobId) }.getOrNull()
        if (ad != null) {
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
                    Log.i("QuickWinAds", "AdMob interstitial dismissed")
                    finishOnce()
                }
                override fun onAdFailedToShowFullScreenContent(
                    fullScreenContentError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
                ) {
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
        showUnityFallback(activity, ::finishOnce)
    }

    @Suppress("DEPRECATION")
    private fun showUnityFallback(activity: Activity, onFinished: () -> Unit) {
        if (!UnityAds.isInitialized) {
            Log.w("QuickWinAds", "Unity not initialized; continue task flow")
            onFinished()
            return
        }
        val placement = QuickWinAdConfig.UNITY_INTERSTITIAL_PLACEMENT
        UnityAds.load(placement, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(placementId: String) {
                activity.runOnUiThread {
                    runCatching {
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
                                Log.i("QuickWinAds", "Unity interstitial completed: $state")
                                onFinished()
                            }
                        })
                    }.onFailure {
                        Log.e("QuickWinAds", "Unity interstitial exception", it)
                        onFinished()
                    }
                }
            }
            override fun onUnityAdsFailedToLoad(id: String, error: UnityAds.UnityAdsLoadError, message: String) {
                Log.e("QuickWinAds", "Unity interstitial load failed: $error $message")
                activity.runOnUiThread { onFinished() }
            }
        })
    }
}
