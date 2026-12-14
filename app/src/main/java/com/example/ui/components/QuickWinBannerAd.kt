package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Backward-compatible banner slot. All former AdMob banner placements now
 * render the Unity banner implementation.
 */
@Composable
fun QuickWinBannerAd(modifier: Modifier = Modifier) {
    QuickWinUnityBannerAd(modifier = modifier)
}
