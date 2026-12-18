package com.saneenkp.fieldlog

import android.content.Context
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.TimeUnit

// Android can withhold CONNECTED on an active cellular route. Let the worker
// check the route itself and use persistent backoff when the phone is offline.
fun Context.schedule(id: String, retryNow: Boolean = false) {
    val work = OneTimeWorkRequestBuilder<SyncWorker>()
        .setInputData(workDataOf("id" to id))
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
        .build()
    val policy = if (retryNow) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
    WorkManager.getInstance(this).enqueueUniqueWork("visit-$id", policy, work)
}

suspend fun sync(store: VisitStore, id: String, send: suspend (Visit) -> String): Boolean {
    val visit = store.pending(id) ?: return true
    val receipt = try {
        send(visit)
    } catch (_: IOException) {
        return false
    }
    if (receipt != id) return false
    store.acknowledge(id)
    return true
}

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val id = inputData.getString("id") ?: return@withContext Result.failure()
        val app = applicationContext as VisitLedgerApp
        if (!app.network.refresh()) return@withContext Result.retry()
        val complete = sync(app.store, id) { visit ->
            // Local endpoint. Simulate an acknowledgement only while still online.
            delay(800)
            if (!app.network.refresh()) throw IOException("Offline")
            visit.id
        }
        if (complete) Result.success() else Result.retry()
    }
}
