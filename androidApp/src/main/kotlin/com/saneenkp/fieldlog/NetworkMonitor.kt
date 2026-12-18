package com.saneenkp.fieldlog

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// One callback for the application lifetime, shared by the screen and sync jobs.
class NetworkMonitor(app: Application) {
    private val manager = app.getSystemService(ConnectivityManager::class.java)
    private val connected = MutableStateFlow(manager.getNetworkCapabilities(manager.activeNetwork).usable())
    val online = connected.asStateFlow()

    init {
        // No transport or unmetered constraint. Keep mobile data eligible during Wi-Fi handoff.
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        manager.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            private val validated = mutableSetOf<Network>()

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                if (caps.usable()) validated.add(network) else validated.remove(network)
                connected.value = validated.isNotEmpty()
            }

            override fun onLost(network: Network) {
                validated.remove(network)
                connected.value = validated.isNotEmpty()
            }
        })
    }
}

internal fun NetworkCapabilities?.usable() =
    this != null && hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
