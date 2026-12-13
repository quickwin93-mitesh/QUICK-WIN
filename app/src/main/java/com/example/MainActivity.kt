package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.components.InternetConnectionGate
import com.example.ui.navigation.QuickWinNavHost
import com.example.ui.theme.QuickWinTheme
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdPreloader
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdPreloader
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.UnityAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object QuickWinAdConfig {
    const val ADMOB_APP_ID = "ca-app-pub-8949562296024873~8151803123"
    const val ADMOB_BANNER = "ca-app-pub-8949562296024873/5447562826"
    const val ADMOB_BANNER_TEST = "/21775744923/example/adaptive-banner"
    const val ADMOB_INTERSTITIAL = "ca-app-pub-8949562296024873/9614038546"
    const val ADMOB_REWARDED_PRIMARY = "ca-app-pub-8949562296024873/7785292419"
    const val ADMOB_REWARDED_SECONDARY = "ca-app-pub-8949562296024873/2951447335"
    const val ADMOB_NATIVE_ADVANCED = "ca-app-pub-8949562296024873/7714633516"
    const val ADMOB_APP_OPEN = "ca-app-pub-8949562296024873/7482040082"
    const val UNITY_GAME_ID = "800526726"
    const val UNITY_BANNER_PLACEMENT = "BP_Banner_Android"
    const val UNITY_INTERSTITIAL_PLACEMENT = "BP_Interstitial_Android"
    const val UNITY_REWARDED_PLACEMENT = "BP_Rewarded_Android"
    @Volatile var admobInitialized: Boolean = false
}

class MainActivity : ComponentActivity() {
    private var hasResumedOnce = false
    override fun onResume() {
        super.onResume()
        if (hasResumedOnce && QuickWinAdConfig.admobInitialized) {
            val appOpenId = if (BuildConfig.DEBUG) "/21775744923/example/app-open" else QuickWinAdConfig.ADMOB_APP_OPEN
            runCatching { AppOpenAdPreloader.pollAd(appOpenId) }.getOrNull()?.let { ad ->
                ad.adEventCallback = object : AppOpenAdEventCallback {
                    override fun onAdShowedFullScreenContent() {
                        android.util.Log.i("QuickWinAds", "App Open shown")
                    }
                    override fun onAdDismissedFullScreenContent() {
                        android.util.Log.i("QuickWinAds", "App Open dismissed")
                    }
                    override fun onAdFailedToShowFullScreenContent(error: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                        android.util.Log.e("QuickWinAds", "App Open failed to show: ${error.message}")
                    }
                    override fun onAdClicked() {
                        android.util.Log.i("QuickWinAds", "App Open clicked")
                    }
                    override fun onAdImpression() {
                        android.util.Log.i("QuickWinAds", "App Open impression")
                    }
                }
                runCatching { ad.show(this) }.onFailure {
                    android.util.Log.e("QuickWinAds", "App Open show failed", it)
                }
            }
        }
        hasResumedOnce = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Google Mobile Ads Next-Gen off the main thread.
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                MobileAds.initialize(
                    applicationContext,
                    InitializationConfig.Builder(QuickWinAdConfig.ADMOB_APP_ID).build()
                ) {
                    QuickWinAdConfig.admobInitialized = true
                    android.util.Log.i("QuickWinAds", "AdMob initialization complete")
                    val interstitialId = if (BuildConfig.DEBUG) "/21775744923/example/interstitial" else QuickWinAdConfig.ADMOB_INTERSTITIAL
                    val appOpenId = if (BuildConfig.DEBUG) "/21775744923/example/app-open" else QuickWinAdConfig.ADMOB_APP_OPEN
                    val rewardedId1 = if (BuildConfig.DEBUG) "/21775744923/example/rewarded" else QuickWinAdConfig.ADMOB_REWARDED_PRIMARY
                    val rewardedId2 = if (BuildConfig.DEBUG) "/21775744923/example/rewarded" else QuickWinAdConfig.ADMOB_REWARDED_SECONDARY
                    InterstitialAdPreloader.start(interstitialId, PreloadConfiguration(AdRequest.Builder(interstitialId).build()))
                    AppOpenAdPreloader.start(appOpenId, PreloadConfiguration(AdRequest.Builder(appOpenId).build()))
                    RewardedAdPreloader.start(rewardedId1, PreloadConfiguration(AdRequest.Builder(rewardedId1).build()))
                    RewardedAdPreloader.start(rewardedId2, PreloadConfiguration(AdRequest.Builder(rewardedId2).build()))
                }
            }
        }

        // Initialize Unity Ads early so its placements can be loaded by task screens.
        @Suppress("DEPRECATION")
        UnityAds.initialize(
            applicationContext,
            QuickWinAdConfig.UNITY_GAME_ID,
            BuildConfig.DEBUG,
            object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    android.util.Log.i("QuickWinAds", "Unity Ads initialized")
                }

                override fun onInitializationFailed(
                    error: UnityAds.UnityAdsInitializationError,
                    message: String
                ) {
                    android.util.Log.e("QuickWinAds", "Unity Ads initialization failed: $error - $message")
                }
            }
        )

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            QuickWinTheme {
                InternetConnectionGate {
                    QuickWinNavHost()
                }
            }
        }
    }
}