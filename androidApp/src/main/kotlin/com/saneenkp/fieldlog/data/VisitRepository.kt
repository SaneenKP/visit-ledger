package com.saneenkp.fieldlog.data

import android.database.SQLException
import com.saneenkp.fieldlog.model.Outcome
import com.saneenkp.fieldlog.model.Visit
import com.saneenkp.fieldlog.sync.NetworkMonitor
import com.saneenkp.fieldlog.sync.SyncScheduler
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VisitRepository(
    private val store: VisitStore,
    private val scheduler: SyncScheduler,
    private val network: NetworkMonitor
) {
    val online = network.online
    val changes = store.changes

    suspend fun today() = withContext(Dispatchers.IO) { store.today() }

    fun refresh() = store.refresh()
    fun refreshConnection() = network.refresh()

    suspend fun save(shop: String, outcome: Outcome, note: String, photo: String?) =
        withContext(Dispatchers.IO) {
            val visit = Visit(
                id = UUID.randomUUID().toString(),
                shop = shop,
                outcome = outcome,
                note = note,
                createdAt = System.currentTimeMillis(),
                photo = photo
            )
            store.save(visit)
            scheduler.schedule(visit.id)
        }

    suspend fun recoverPendingVisits(): Unit = withContext(Dispatchers.IO) {
        online.collect { connected ->
            // Recover inserts interrupted before scheduling, including previous days.
            val pending = try {
                store.pendingIds()
            } catch (_: SQLException) {
                // The day query reports storage failures to the UI.
                return@collect
            }
            pending.forEach { scheduler.schedule(it, retryNow = connected) }
        }
    }
}
