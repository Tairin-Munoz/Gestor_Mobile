package com.gestorplus.appgestor.domain.repository

import com.gestorplus.appgestor.data.local.ConfigEntity
import kotlinx.coroutines.flow.Flow

interface ConfigRepository {
    fun getConfigs(): Flow<List<ConfigEntity>>
    suspend fun syncWithRemote(): Result<Unit>
}
