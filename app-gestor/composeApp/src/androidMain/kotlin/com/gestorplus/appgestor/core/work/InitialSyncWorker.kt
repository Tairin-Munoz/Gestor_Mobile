package com.gestorplus.appgestor.core.work

import android.content.Context
import androidx.work.*
import com.gestorplus.appgestor.domain.repository.ConfigRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class InitialSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), KoinComponent {

    private val repository: ConfigRepository by inject()

    override suspend fun doWork(): Result {
        return try {
            val syncResult = repository.syncWithRemote()
            if (syncResult.isSuccess) Result.success() else Result.retry()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<InitialSyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30000, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "initial_sync_work",
                ExistingWorkPolicy.KEEP, // Mantener la tarea si ya existe
                request
            )
        }
    }
}
