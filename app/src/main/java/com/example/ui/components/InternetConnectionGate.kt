package com.example.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

/**
 * App-wide online-only lock.
 *
 * The navigation graph stays composed behind the lock so the customer's exact
 * screen, task, ad and video progress is retained. The opaque full-screen layer
 * blocks all app interaction while the default network has no validated
 * internet connection. Connectivity callbacks, lifecycle events and polling
 * all re-check the real default network.
 */
@Composable
fun InternetConnectionGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasInternet by remember { mutableStateOf(hasValidatedInternet(context)) }

    fun refreshConnection() {
        hasInternet = hasValidatedInternet(context)
    }

    DisposableEffect(context, lifecycleOwner) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val mainHandler = Handler(Looper.getMainLooper())

        fun postRefresh(delayMillis: Long = 0L) {
            mainHandler.postDelayed({ refreshConnection() }, delayMillis)
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // Allow Android to finish selecting/validating the default route.
                postRefresh(250L)
            }

            override fun onLost(network: Network) {
                // Re-check after route handover; mobile data may replace Wi-Fi.
                postRefresh(250L)
            }

            override fun onUnavailable() {
                postRefresh()
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                postRefresh()
            }

            override fun onBlockedStatusChanged(network: Network, blocked: Boolean) {
                postRefresh()
            }
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                postRefresh()
            }
        }

        connectivityManager.registerDefaultNetworkCallback(callback)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        refreshConnection()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            runCatching { connectivityManager.unregisterNetworkCallback(callback) }
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    // Polling is a fallback for devices that delay or miss network callbacks.
    LaunchedEffect(context) {
        while (true) {
            refreshConnection()
            delay(500L)
        }
    }

    // Do not let Android Back navigate through the locked app while offline.
    BackHandler(enabled = !hasInternet) { }

    Box(modifier = Modifier.fillMaxSize()) {
        // Keep this composed: removing the NavHost offline could reset transient
        // task/ad/video state. The modal lock prevents customer interaction.
        content()

        if (!hasInternet) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(10f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No Internet Connection",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "QUICK WIN requires an active internet connection. Please turn on Wi-Fi or Mobile Data to continue.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Button(
                        onClick = { refreshConnection() },
                        modifier = Modifier.padding(top = 20.dp)
                    ) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}

private fun hasValidatedInternet(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork = connectivityManager.activeNetwork ?: return false
    val capabilities =
        connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false

    // Wi-Fi OR mobile data is acceptable, but a connected network without
    // validated internet (for example, captive portal/no service) is not.
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
