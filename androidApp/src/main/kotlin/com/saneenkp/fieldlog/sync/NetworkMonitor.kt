package com.saneenkp.fieldlog.sync

import android.app.Application
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Only the default route carries app traffic. A separate carrier IMS network can
// stay connected for calls even after the user switches mobile data off.
class NetworkMonitor(app: Application) {
    private val manager = app.getSystemService(ConnectivityManager::class.java)
    private val connected = MutableStateFlow(manager.getNetworkCapabilities(manager.activeNetwork).usable())
    val online = connected.asStateFlow()

    init {
        manager.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            private var current: Network? = manager.activeNetwork

            override fun onAvailable(network: Network) {
                current = network
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                if (network == current) connected.value = caps.usable()
            }

            override fun onLost(network: Network) {
                if (network == current) {
                    current = null
                    connected.value = false
                }
            }
        })
    }

    fun refresh(): Boolean {
        val usable = manager.getNetworkCapabilities(manager.activeNetwork).usable()
        connected.value = usable
        return usable
    }
}

internal fun NetworkCapabilities?.usable(): Boolean {
    if (this == null || !hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
        hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)) return false
    if (Build.VERSION.SDK_INT >= 28 && !hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)) {
        return false
    }
    // Some carriers never pass Android's validation probe. Allow a send attempt
    // over the default cellular route. Only the endpoint receipt marks a row synced.
    return hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
