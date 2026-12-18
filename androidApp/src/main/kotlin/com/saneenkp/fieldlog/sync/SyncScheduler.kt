package com.saneenkp.fieldlog.sync

import android.content.Context
import androidx.work.*
import com.saneenkp.fieldlog.SyncWorker
import java.util.concurrent.TimeUnit

// Android can withhold CONNECTED on an active cellular route. Let the worker
// check the route itself and use persistent backoff when the phone is offline.
class SyncScheduler(private val context: Context) {
    fun schedule(id: String, retryNow: Boolean = false) {
        val work = OneTimeWorkRequestBuilder<SyncWorker>()
            .setInputData(workDataOf("id" to id))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        val policy = if (retryNow) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP
        WorkManager.getInstance(context).enqueueUniqueWork("visit-$id", policy, work)
    }
}
