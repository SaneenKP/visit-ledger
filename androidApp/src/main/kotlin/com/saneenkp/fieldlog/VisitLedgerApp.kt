package com.saneenkp.fieldlog

import android.app.Application
import com.saneenkp.fieldlog.data.VisitRepository
import com.saneenkp.fieldlog.data.VisitStore
import com.saneenkp.fieldlog.sync.NetworkMonitor
import com.saneenkp.fieldlog.sync.SimulatedEndpoint
import com.saneenkp.fieldlog.sync.SyncScheduler

class VisitLedgerApp : Application() {
    val network by lazy { NetworkMonitor(this) }
    val store by lazy { VisitStore(this) }
    val endpoint by lazy { SimulatedEndpoint(network) }
    val visits by lazy { VisitRepository(store, SyncScheduler(this), network) }
}
