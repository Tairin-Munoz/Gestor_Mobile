package com.gestorplus.appgestor.data.repository

import com.gestorplus.appgestor.data.datasource.FirebaseManager
import com.gestorplus.appgestor.data.local.FormDao
import com.gestorplus.appgestor.data.local.FormEntity
import com.gestorplus.appgestor.domain.repository.FormRepository
import kotlinx.datetime.Clock

class FormRepositoryImpl(
    private val formDao: FormDao,
    private val firebaseManager: FirebaseManager
) : FormRepository {

    override suspend fun autoSaveForm(id: String, content: String) {
        val entity = FormEntity(
            id = id,
            content = content,
            updatedAt = Clock.System.now().toEpochMilliseconds()
        )
        formDao.saveForm(entity)
    }

    override suspend fun getFormDraft(id: String): String? {
        return formDao.getFormById(id)?.content
    }

    override suspend fun submitForm(id: String, content: String): Result<Unit> = runCatching {
        firebaseManager.saveData("forms/$id", content)
        formDao.deleteForm(id)
    }
}
