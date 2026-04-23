package com.gestorplus.appgestor.data.repository

import com.gestorplus.appgestor.data.datasource.FirebaseManager
import com.gestorplus.appgestor.data.local.ConfigDao
import com.gestorplus.appgestor.data.local.ConfigEntity
import com.gestorplus.appgestor.domain.repository.ConfigRepository
import kotlinx.coroutines.flow.Flow

class ConfigRepositoryImpl(
    private val configDao: ConfigDao,
    private val firebaseManager: FirebaseManager
) : ConfigRepository {

    override fun getConfigs(): Flow<List<ConfigEntity>> = configDao.getAllConfigs()

    override suspend fun syncWithRemote(): Result<Unit> = runCatching {
        // Inicializar con valores por defecto si es necesario
        val defaults = mapOf(
            "welcome_text" to "Bienvenido a Gestor Plus",
            "show_extra_feature" to "false"
        )
        firebaseManager.initializeRemoteConfig(defaults)

        val success = firebaseManager.fetchAndActivate()
        if (success) {
            val keys = listOf("welcome_text", "show_extra_feature")
            val entities = keys.map { key ->
                ConfigEntity(key, firebaseManager.getString(key))
            }
            configDao.saveConfigs(entities)
        } else {
            throw Exception("Fallo al obtener datos de Firebase")
        }
    }
}
