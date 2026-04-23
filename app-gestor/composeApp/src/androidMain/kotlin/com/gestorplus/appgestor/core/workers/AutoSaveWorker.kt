package com.gestorplus.appgestor.core.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gestorplus.appgestor.domain.repository.FormRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class AutoSaveWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams), KoinComponent {

    private val formRepository: FormRepository by inject()

    override suspend fun doWork(): Result {
        val formId = inputData.getString("form_id") ?: return Result.failure()
        val content = inputData.getString("content") ?: return Result.failure()
        
        formRepository.autoSaveForm(formId, content)
        return Result.success()
    }
}
