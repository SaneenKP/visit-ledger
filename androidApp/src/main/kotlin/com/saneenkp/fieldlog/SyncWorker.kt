package com.saneenkp.fieldlog

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.saneenkp.fieldlog.sync.syncVisit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// WorkManager persists the fully qualified worker name across app upgrades.
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val id = inputData.getString("id") ?: return@withContext Result.failure()
        val app = applicationContext as VisitLedgerApp
        if (!app.network.refresh()) return@withContext Result.retry()
        if (syncVisit(app.store, id, app.endpoint::send)) Result.success() else Result.retry()
    }
}
