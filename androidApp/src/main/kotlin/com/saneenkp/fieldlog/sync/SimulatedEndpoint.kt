package com.saneenkp.fieldlog.sync

import com.saneenkp.fieldlog.model.Visit
import java.io.IOException
import kotlinx.coroutines.delay

class SimulatedEndpoint(private val network: NetworkMonitor) {
    suspend fun send(visit: Visit): String {
        delay(800)
        if (!network.refresh()) throw IOException("Offline")
        return visit.id
    }
}
