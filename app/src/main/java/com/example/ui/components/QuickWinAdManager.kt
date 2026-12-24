package com.example.ui.components

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.QuickWinAdConfig
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions

/**
 * All fullscreen ad sequences use Unity Ads only.
 * The flow continues only after every requested Unity interstitial completes.
 */
object QuickWinAdManager {
    private const val SEQUENCE_TIMEOUT_MS = 300_000L

    fun showSingleTaskAd(activity: Activity, onFinished: (Boolean) -> Unit) {
        showUnitySequence(activity, adCount = 1, placementId = QuickWinAdConfig.UNITY_REWARDED_PLACEMENT, onFinished = onFinished)
    }

    fun showTaskRewardedVideo(activity: Activity, onFinished: (Boolean) -> Unit) {
        showUnitySequence(activity, adCount = 1, placementId = QuickWinAdConfig.UNITY_REWARDED_PLACEMENT, onFinished = onFinished)
    }

    fun showTaskRewardedInterstitial(activity: Activity, onFinished: (Boolean) -> Unit) {
        showUnitySequence(activity, adCount = 1, placementId = QuickWinAdConfig.UNITY_INTERSTITIAL_PLACEMENT, onFinished = onFinished)
    }

    fun showGoAds(activity: Activity, onFinished: (Boolean) -> Unit) {
        showTaskRewardedInterstitial(activity, onFinished)
    }

    fun showTaskTransitionAds(activity: Activity, onFinished: (Boolean) -> Unit) {
        showUnitySequence(activity, adCount = 4, onFinished = onFinished)
    }

    fun showNextCycleAds(activity: Activity, onFinished: (Boolean) -> Unit) {
        showUnitySequence(activity, adCount = 3, onFinished = onFinished)
    }

    @Suppress("DEPRECATION")
    private fun showUnitySequence(
        activity: Activity,
        adCount: Int,
        placementId: String = QuickWinAdConfig.UNITY_INTERSTITIAL_PLACEMENT,
        onFinished: (Boolean) -> Unit
    ) {
        val handler = Handler(Looper.getMainLooper())
        if (activity.isFinishing || activity.isDestroyed) {
            onFinished(false)
            return
        }
        var finished = false
        var currentAd = 0
        var showStarted = false

        fun finish(success: Boolean) {
            if (finished) return
            finished = true
            handler.removeCallbacksAndMessages(null)
            if (!activity.isFinishing && !activity.isDestroyed) {
                activity.runOnUiThread {
                    if (!activity.isFinishing && !activity.isDestroyed) onFinished(success)
                }
            }
        }

        handler.postDelayed({
            Log.e("QuickWinAds", "Unity ad sequence timed out after $currentAd/$adCount ads")
            finish(false)
        }, SEQUENCE_TIMEOUT_MS)

        lateinit var showNext: () -> Unit
        showNext = {
            if (finished) {
                Unit
            } else if (currentAd >= adCount) {
                Log.i("QuickWinAds", "Unity sequence completed: $currentAd/$adCount")
                finish(true)
            } else if (!UnityAds.isInitialized) {
                Log.e("QuickWinAds", "Unity Ads is not initialized")
                finish(false)
            } else {
                showStarted = false
                val adNumber = currentAd + 1
                val placement = placementId
                Log.i("QuickWinAds", "Loading Unity ad $adNumber/$adCount from $placement")
                UnityAds.load(placement, object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        activity.runOnUiThread {
                            if (finished || showStarted) return@runOnUiThread
                            showStarted = true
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
                                            Log.e("QuickWinAds", "Unity ad $adNumber failed to show: $error $message")
                                            finish(false)
                                        }

                                        override fun onUnityAdsShowStart(id: String) {
                                            Log.i("QuickWinAds", "Unity interstitial $adNumber/$adCount shown")
                                        }

                                        override fun onUnityAdsShowClick(id: String) {
                                            Log.i("QuickWinAds", "Unity interstitial $adNumber clicked")
                                        }

                                        override fun onUnityAdsShowComplete(
                                            id: String,
                                            state: UnityAds.UnityAdsShowCompletionState
                                        ) {
                                            if (finished) return
                                            if (state != UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                                                Log.e("QuickWinAds", "Unity interstitial $adNumber was not fully completed: $state")
                                                finish(false)
                                                return
                                            }
                                            Log.i("QuickWinAds", "Unity interstitial $adNumber completed")
                                            currentAd++
                                            showNext()
                                        }
                                    }
                                )
                            }.onFailure {
                                Log.e("QuickWinAds", "Unity show exception for ad $adNumber", it)
                                finish(false)
                            }
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        id: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        Log.e("QuickWinAds", "Unity interstitial $adNumber failed to load: $error $message")
                        finish(false)
                    }
                })
            }
        }

        showNext()
    }
}
