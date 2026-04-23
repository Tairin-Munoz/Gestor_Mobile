package com.gestorplus.appgestor.domain.repository

interface FormRepository {
    suspend fun autoSaveForm(id: String, content: String)
    suspend fun getFormDraft(id: String): String?
    suspend fun submitForm(id: String, content: String): Result<Unit>
}
