package com.example

import android.graphics.Color
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.components.InternetConnectionGate
import com.example.ui.navigation.QuickWinNavHost
import com.example.ui.state.QuickWinLanguage
import com.example.ui.theme.QuickWinTheme
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.UnityAds

object QuickWinLocalStore {
    private var appContext: Context? = null

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    fun preferences(): SharedPreferences? =
        appContext?.getSharedPreferences("quick_win_local_state", Context.MODE_PRIVATE)
}

object QuickWinAdConfig {
    const val UNITY_GAME_ID = "800526726"
    const val UNITY_BANNER_PLACEMENT = "BP_Banner_Android"
    const val UNITY_INTERSTITIAL_PLACEMENT = "BP_Interstitial_Android"
    const val UNITY_REWARDED_PLACEMENT = "BP_Rewarded_Android"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        QuickWinLocalStore.initialize(applicationContext)
        QuickWinLanguage.initialize()

        // Initialize Unity Ads. QUICK WIN uses Unity as its only ad provider.
        @Suppress("DEPRECATION")
        UnityAds.initialize(
            applicationContext,
            QuickWinAdConfig.UNITY_GAME_ID,
            false,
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
