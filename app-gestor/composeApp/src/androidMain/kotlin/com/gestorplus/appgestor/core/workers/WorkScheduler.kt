package com.gestorplus.appgestor.core.workers

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object WorkScheduler {

    fun scheduleEventSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<EventWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "event_sync",
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }

    fun scheduleAutoSave(context: Context, formId: String, content: String) {
        val data = workDataOf(
            "form_id" to formId,
            "content" to content
        )

        val saveRequest = OneTimeWorkRequestBuilder<AutoSaveWorker>()
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(saveRequest)
    }
    
    fun schedulePeriodicEventSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<EventWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "periodic_event_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }
}
