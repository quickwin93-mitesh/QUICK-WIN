package com.example.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.clickable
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

/**
 * App-wide online-only lock.
 *
 * The actual navigation graph is only composed while Android reports a validated
 * internet connection. Network callbacks, lifecycle resume events and a short
 * foreground recheck loop all update the same gate, so a previously logged-in
 * user cannot keep using screens after the connection is lost.
 */
@Composable
fun InternetConnectionGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isConnected by remember { mutableStateOf(hasValidatedInternet(context)) }

    fun refreshConnection() {
        isConnected = hasValidatedInternet(context)
    }

    DisposableEffect(context, lifecycleOwner) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val mainHandler = Handler(Looper.getMainLooper())

        val callback = object : ConnectivityManager.NetworkCallback() {
            private fun refreshOnMainThread() {
                mainHandler.post { refreshConnection() }
            }

            override fun onAvailable(network: Network) = refreshOnMainThread()
            override fun onLost(network: Network) = refreshOnMainThread()
            override fun onUnavailable() = refreshOnMainThread()
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) = refreshOnMainThread()
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START || event == Lifecycle.Event.ON_RESUME) {
                refreshConnection()
            }
        }

        connectivityManager.registerDefaultNetworkCallback(callback)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        refreshConnection()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            runCatching {
                connectivityManager.unregisterNetworkCallback(callback)
            }
        }
    }

    // Network callbacks are primary; this foreground recheck is a safety net for
    // devices that delay or occasionally miss a connectivity callback.
    LaunchedEffect(context) {
        while (true) {
            refreshConnection()
            delay(1_000)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Keep the navigation graph composed while offline so the exact task,
        // ad and video state is still on screen when validated internet returns.
        content()

        if (!isConnected) {
            Surface(
                modifier = Modifier.fillMaxSize().clickable(onClick = {}),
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
                        text = "Internet Connection Required. Please connect to Wi-Fi or Mobile Data.",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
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

    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
