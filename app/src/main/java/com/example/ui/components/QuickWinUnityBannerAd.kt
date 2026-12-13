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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.QuickWinAdConfig
import com.unity3d.ads.BannerAd
import com.unity3d.ads.BannerConfiguration
import com.unity3d.ads.BannerShowListener
import com.unity3d.ads.BannerSize
import com.unity3d.ads.LoadListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsError
import kotlinx.coroutines.delay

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
        val widthPx = (context.resources.displayMetrics.widthPixels - (76 * density).toInt())
            .coerceAtLeast((300 * density).toInt())
        val heightPx = (50 * density).toInt()
        val showListener = object : BannerShowListener {
            override fun onImpression(ad: BannerAd) {
                Log.i("QuickWinAds", "Unity banner impression")
            }

            override fun onClicked(ad: BannerAd) {
                Log.i("QuickWinAds", "Unity banner clicked")
            }

            override fun onFailedToShow(ad: BannerAd, error: UnityAdsError) {
                Log.e("QuickWinAds", "Unity banner failed to show: ${error.message}")
            }
        }
        val config = BannerConfiguration.Builder(
            QuickWinAdConfig.UNITY_BANNER_PLACEMENT,
            BannerSize(widthPx, heightPx),
            showListener
        ).build()

        BannerAd.load(config, object : LoadListener<BannerAd> {
            override fun onAdLoaded(ad: BannerAd?, error: UnityAdsError?) {
                if (ad == null) {
                    Log.e("QuickWinAds", "Unity banner failed to load: ${error?.message}")
                    return
                }
                val adView = ad.view
                if (adView == null) {
                    Log.e("QuickWinAds", "Unity banner loaded without a view")
                    return
                }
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
            }
        })
    }
}
