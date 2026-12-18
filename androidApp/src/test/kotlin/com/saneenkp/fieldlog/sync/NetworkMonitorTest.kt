package com.saneenkp.fieldlog.sync

import android.net.NetworkCapabilities
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NetworkMonitorTest {
    @Test fun mobileDataCanSendEvenWhenCarrierValidationIsMissing() {
        for (transport in listOf(NetworkCapabilities.TRANSPORT_CELLULAR, NetworkCapabilities.TRANSPORT_WIFI)) {
            val network = ShadowNetworkCapabilities.newInstance()
            shadowOf(network).addTransportType(transport)
            shadowOf(network).addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
            assertFalse(network.usable())
            shadowOf(network).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            assertEquals(transport == NetworkCapabilities.TRANSPORT_CELLULAR, network.usable())
            shadowOf(network).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            assertTrue(network.usable())
            shadowOf(network).removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
            assertFalse(network.usable())
        }
    }
}
