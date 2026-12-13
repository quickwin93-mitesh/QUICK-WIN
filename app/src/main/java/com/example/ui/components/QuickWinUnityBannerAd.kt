package com.example.ui.components

import android.util.Log
import android.view.Gravity
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import com.example.QuickWinAdConfig
import com.unity3d.ads.BannerAd
import com.unity3d.ads.BannerConfiguration
import com.unity3d.ads.LoadListener
import com.unity3d.ads.BannerShowListener
import com.unity3d.ads.BannerSize
import com.unity3d.ads.UnityAds
import kotlinx.coroutines.delay

/**
 * Unity Ads banner using the current BannerAd API (SDK 4.19+).
 * This is independent of the AdMob banner so either network can fill its own slot.
 */
@Composable
fun QuickWinUnityBannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val container = remember(context) { FrameLayout(context) }

    DisposableEffect(container) {
        onDispose { container.removeAllViews() }
    }

    AndroidView(
        modifier = modifier.fillMaxWidth().height(60.dp),
        factory = { container }
    )

    LaunchedEffect(container) {
        var waitedMs = 0
        while (!UnityAds.isInitialized && waitedMs < 25_000) {
            delay(250)
            waitedMs += 250
        }

        if (!UnityAds.isInitialized) {
            Log.e("QuickWinAds", "Unity Ads initialization timed out; banner not requested")
            return@LaunchedEffect
        }

        val density = context.resources.displayMetrics.density
        val widthPx = (context.resources.displayMetrics.widthPixels - (76 * density).toInt()).coerceAtLeast((300 * density).toInt())
        val heightPx = (50 * density).toInt()
        val size = BannerSize(widthPx, heightPx)
        val showListener = object : BannerShowListener {
            override fun onImpression(bannerAd: BannerAd) {
                Log.i("QuickWinAds", "Unity banner shown")
            }

            override fun onClicked(bannerAd: BannerAd) {
                Log.i("QuickWinAds", "Unity banner clicked")
            }

            override fun onFailedToShow(bannerAd: BannerAd, error: com.unity3d.ads.UnityAdsError) {
                Log.e("QuickWinAds", "Unity banner failed to show: ${error.message}")
            }
        }
        val config = BannerConfiguration.Builder(
            QuickWinAdConfig.UNITY_BANNER_PLACEMENT,
            size,
            showListener
        ).build()

        BannerAd.load(config, object : LoadListener<BannerAd> {
            override fun onAdLoaded(bannerAd: BannerAd?, error: com.unity3d.ads.UnityAdsError?) {
            if (bannerAd != null) {
                val adView = bannerAd.view
                if (adView != null) {
                    container.post {
                        container.removeAllViews()
                        container.addView(
                            adView,
                            FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.WRAP_CONTENT,
                                Gravity.CENTER
                            )
                        )
                    }
                    Log.i("QuickWinAds", "Unity banner loaded successfully")
                } else {
                    Log.e("QuickWinAds", "Unity banner loaded but returned a null view")
                }
            } else {
                Log.e("QuickWinAds", "Unity banner failed to load: ${error?.message}")
            }
            }
        })
    }
}
