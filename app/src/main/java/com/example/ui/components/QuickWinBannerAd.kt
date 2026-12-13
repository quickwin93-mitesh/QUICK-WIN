package com.example.ui.components

import android.util.Log
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.QuickWinAdConfig
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import kotlinx.coroutines.delay

/**
 * AdMob Next-Gen adaptive banner. The request waits for SDK initialization
 * and uses the actual available Compose width, not the full device width.
 */
@Composable
fun QuickWinBannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val adView = remember(context) { AdView(context) }

    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(1)
        val adSize = remember(widthDp) {
            AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, widthDp)
        }

        LaunchedEffect(adView, adSize, isPreview) {
            if (!isPreview) {
                var waitedMs = 0
                while (!QuickWinAdConfig.admobInitialized && waitedMs < 30_000) {
                    delay(250)
                    waitedMs += 250
                }
                if (!QuickWinAdConfig.admobInitialized) {
                    Log.e("QuickWinAds", "AdMob initialization did not complete within 30 seconds")
                } else {
                    Log.i("QuickWinAds", "Requesting AdMob banner: ${QuickWinAdConfig.ADMOB_BANNER}, width=${widthDp}dp")
                    val adUnitId = if (BuildConfig.DEBUG) QuickWinAdConfig.ADMOB_BANNER_TEST else QuickWinAdConfig.ADMOB_BANNER
                    val request = BannerAdRequest.Builder(adUnitId, adSize).build()
                    adView.loadAd(request, object : AdLoadCallback<BannerAd> {
                        override fun onAdLoaded(ad: BannerAd) {
                            Log.i("QuickWinAds", "AdMob banner loaded successfully")
                        }

                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            Log.e("QuickWinAds", "AdMob banner failed to load: $adError")
                        }
                    })
                }
            }
        }

        AndroidView(
            modifier = Modifier.fillMaxWidth().height(90.dp),
            factory = { adView }
        )
    }
}
