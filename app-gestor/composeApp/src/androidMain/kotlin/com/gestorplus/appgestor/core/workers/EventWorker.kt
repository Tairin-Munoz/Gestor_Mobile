package com.gestorplus.appgestor.core.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gestorplus.appgestor.domain.repository.EventRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class EventWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val eventRepository: EventRepository by inject()

    override suspend fun doWork(): Result {
        val success = eventRepository.syncEvents()
        return if (success) Result.success() else Result.retry()
    }
}
