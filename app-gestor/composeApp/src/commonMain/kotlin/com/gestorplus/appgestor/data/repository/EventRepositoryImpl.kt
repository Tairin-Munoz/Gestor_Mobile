package com.gestorplus.appgestor.data.repository

import com.gestorplus.appgestor.data.datasource.FirebaseManager
import com.gestorplus.appgestor.data.local.EventDao
import com.gestorplus.appgestor.data.local.EventEntity
import com.gestorplus.appgestor.domain.repository.EventRepository
import kotlinx.datetime.Clock

class EventRepositoryImpl(
    private val eventDao: EventDao,
    private val firebaseManager: FirebaseManager
) : EventRepository {

    override suspend fun logEvent(type: String) {
        val event = EventEntity(
            type = type,
            timestamp = Clock.System.now().toEpochMilliseconds()
        )
        eventDao.insertEvent(event)
    }

    override suspend fun syncEvents(): Boolean {
        val events = eventDao.getAllEvents()
        if (events.isEmpty()) return true

        return try {
            events.forEach { event ->
                firebaseManager.saveData("events/${event.timestamp}", "{\"type\": \"${event.type}\", \"timestamp\": ${event.timestamp}}")
                eventDao.deleteEvent(event.id)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
