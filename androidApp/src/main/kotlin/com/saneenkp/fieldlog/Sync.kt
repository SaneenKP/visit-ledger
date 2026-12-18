package com.saneenkp.fieldlog

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.TimeUnit

fun Context.online(): Boolean {
    val manager = getSystemService(ConnectivityManager::class.java)
    return manager.getNetworkCapabilities(manager.activeNetwork)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
}

// One persistent job per visit. KEEP preserves the backoff across app restarts.
fun Context.schedule(id: String) {
    val work = OneTimeWorkRequestBuilder<SyncWorker>()
        .setInputData(workDataOf("id" to id))
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
        .build()
    WorkManager.getInstance(this).enqueueUniqueWork("visit-$id", ExistingWorkPolicy.KEEP, work)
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
        val store = (applicationContext as VisitLedgerApp).store
        val complete = sync(store, id) { visit ->
            // Local endpoint. Simulate an acknowledgement only while still online.
            delay(800)
            if (!applicationContext.online()) throw IOException("Offline")
            visit.id
        }
        if (complete) Result.success() else Result.retry()
    }
}
