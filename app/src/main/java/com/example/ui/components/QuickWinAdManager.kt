package com.example.ui.components

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.QuickWinAdConfig
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions

/**
 * Serial interstitial sequences used by the QUICK WIN flow.
 * A transition is allowed only after every requested ad has been shown and dismissed.
 * If a provider cannot supply an ad, the sequence reports failure so the user can retry.
 */
object QuickWinAdManager {
    private const val AD_LOAD_TIMEOUT_MS = 30_000L
    private const val SEQUENCE_TIMEOUT_MS = 300_000L

    fun showLoginAd(activity: Activity, onFinished: (Boolean) -> Unit) {
        showSequence(activity, unityCount = 1, admobCount = 0, onFinished = onFinished)
    }

    fun showGoAds(activity: Activity, onFinished: (Boolean) -> Unit) {
        showSequence(activity, unityCount = 2, admobCount = 1, onFinished = onFinished)
    }

    fun showTaskTransitionAds(activity: Activity, onFinished: (Boolean) -> Unit) {
        showSequence(activity, unityCount = 3, admobCount = 3, onFinished = onFinished)
    }

    fun showSubmitAds(activity: Activity, onFinished: (Boolean) -> Unit) {
        showSequence(activity, unityCount = 2, admobCount = 1, onFinished = onFinished)
    }

    private fun showSequence(
        activity: Activity,
        unityCount: Int,
        admobCount: Int,
        onFinished: (Boolean) -> Unit
    ) {
        val handler = Handler(Looper.getMainLooper())
        var finished = false
        var unityIndex = 0
        var admobIndex = 0

        fun finish(success: Boolean) {
            if (finished) return
            finished = true
            handler.removeCallbacksAndMessages(null)
            activity.runOnUiThread { onFinished(success) }
        }

        handler.postDelayed({
            Log.e("QuickWinAds", "Ad sequence timed out")
            finish(false)
        }, SEQUENCE_TIMEOUT_MS)

        lateinit var showUnityNext: () -> Unit
        lateinit var showAdMobNext: () -> Unit

        showAdMobNext = {
            if (finished) {
                Unit
            } else if (admobIndex >= admobCount) {
                finish(true)
            } else if (!QuickWinAdConfig.admobInitialized) {
                Log.e("QuickWinAds", "AdMob is not initialized")
                finish(false)
            } else {
                var loadWaitMs = 0L
                fun pollReadyAd() {
                    if (finished) return
                    val ad = runCatching {
                        InterstitialAdPreloader.pollAd(QuickWinAdConfig.ADMOB_INTERSTITIAL)
                    }.getOrNull()

                    if (ad == null) {
                        if (loadWaitMs == 0L) {
                            runCatching {
                                InterstitialAdPreloader.start(
                                    QuickWinAdConfig.ADMOB_INTERSTITIAL,
                                    PreloadConfiguration(
                                        AdRequest.Builder(QuickWinAdConfig.ADMOB_INTERSTITIAL).build()
                                    )
                                )
                            }.onFailure {
                                Log.e("QuickWinAds", "Could not start AdMob preload", it)
                            }
                        }
                        if (loadWaitMs >= AD_LOAD_TIMEOUT_MS) {
                            Log.e("QuickWinAds", "AdMob interstitial ${admobIndex + 1} not ready")
                            finish(false)
                        } else {
                            loadWaitMs += 1_000L
                            handler.postDelayed({ pollReadyAd() }, 1_000L)
                        }
                    } else {
                        ad.adEventCallback = object : InterstitialAdEventCallback {
                            override fun onAdShowedFullScreenContent() {
                                Log.i("QuickWinAds", "AdMob interstitial ${admobIndex + 1} shown")
                            }

                            override fun onAdImpression() {
                                Log.i("QuickWinAds", "AdMob interstitial ${admobIndex + 1} impression")
                            }

                            override fun onAdClicked() {
                                Log.i("QuickWinAds", "AdMob interstitial ${admobIndex + 1} clicked")
                            }

                            override fun onAdDismissedFullScreenContent() {
                                if (finished) return
                                admobIndex++
                                showAdMobNext()
                            }

                            override fun onAdFailedToShowFullScreenContent(
                                fullScreenContentError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
                            ) {
                                Log.e(
                                    "QuickWinAds",
                                    "AdMob interstitial failed: ${fullScreenContentError.message}"
                                )
                                finish(false)
                            }
                        }
                        runCatching { ad.show(activity) }.onFailure {
                            Log.e("QuickWinAds", "AdMob show exception", it)
                            finish(false)
                        }
                    }
                }
                pollReadyAd()
            }
        }

        @Suppress("DEPRECATION")
        showUnityNext = {
            if (finished) {
                Unit
            } else if (unityIndex >= unityCount) {
                showAdMobNext()
            } else if (!UnityAds.isInitialized) {
                Log.e("QuickWinAds", "Unity Ads is not initialized")
                finish(false)
            } else {
                val currentIndex = unityIndex + 1
                val placement = QuickWinAdConfig.UNITY_INTERSTITIAL_PLACEMENT
                UnityAds.load(placement, object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        activity.runOnUiThread {
                            if (finished) return@runOnUiThread
                            runCatching {
                                UnityAds.show(
                                    activity,
                                    placement,
                                    UnityAdsShowOptions(),
                                    object : IUnityAdsShowListener {
                                        override fun onUnityAdsShowFailure(
                                            id: String,
                                            error: UnityAds.UnityAdsShowError,
                                            message: String
                                        ) {
                                            Log.e(
                                                "QuickWinAds",
                                                "Unity interstitial $currentIndex failed: $error $message"
                                            )
                                            finish(false)
                                        }

                                        override fun onUnityAdsShowStart(id: String) {
                                            Log.i("QuickWinAds", "Unity interstitial $currentIndex shown")
                                        }

                                        override fun onUnityAdsShowClick(id: String) {
                                            Log.i("QuickWinAds", "Unity interstitial $currentIndex clicked")
                                        }

                                        override fun onUnityAdsShowComplete(
                                            id: String,
                                            state: UnityAds.UnityAdsShowCompletionState
                                        ) {
                                            Log.i(
                                                "QuickWinAds",
                                                "Unity interstitial $currentIndex dismissed: $state"
                                            )
                                            if (finished) return
                                            unityIndex++
                                            showUnityNext()
                                        }
                                    }
                                )
                            }.onFailure {
                                Log.e("QuickWinAds", "Unity show exception", it)
                                finish(false)
                            }
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        id: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        Log.e("QuickWinAds", "Unity load failed: $error $message")
                        finish(false)
                    }
                })
            }
        }

        showUnityNext()
    }
}
