package com.example.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.QuickWinAdConfig
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest

/**
 * Real AdMob Next-Gen anchored adaptive banner.
 * Uses the publisher's configured banner unit; test with Google's test unit before production.
 */
@Composable
fun QuickWinBannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val adView = remember(context) { AdView(context) }
    val widthDp = context.resources.displayMetrics.widthPixels /
        context.resources.displayMetrics.density
    val adSize = remember(widthDp) {
        AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, widthDp.toInt().coerceAtLeast(320))
    }

    LaunchedEffect(adView, adSize, isPreview) {
        if (!isPreview) {
            // Do not request a banner until the app-wide SDK initialization has finished.
            var waitedMs = 0
            while (!QuickWinAdConfig.admobInitialized && waitedMs < 30_000) {
                delay(250)
                waitedMs += 250
            }
            if (!QuickWinAdConfig.admobInitialized) {
                Log.e("QuickWinAds", "AdMob initialization did not complete within 30 seconds")
            } else {
                Log.i("QuickWinAds", "Requesting AdMob banner: ${QuickWinAdConfig.ADMOB_BANNER}")
                val request = BannerAdRequest.Builder(QuickWinAdConfig.ADMOB_BANNER, adSize).build()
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

    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }

    Box(modifier = modifier.fillMaxWidth().heightIn(min = 1.dp)) {
        AndroidView(
            modifier = Modifier.fillMaxWidth().wrapContentSize(),
            factory = { adView }
        )
    }
}
