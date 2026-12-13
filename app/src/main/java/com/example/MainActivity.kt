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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Google Mobile Ads Next-Gen off the main thread.
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                MobileAds.initialize(
                    applicationContext,
                    InitializationConfig.Builder("ca-app-pub-8949562296024873~8151803123").build()
                )
            }
        }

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
