package com.gestorplus.appgestor.domain.repository

interface EventRepository {
    suspend fun logEvent(type: String)
    suspend fun syncEvents(): Boolean
}
