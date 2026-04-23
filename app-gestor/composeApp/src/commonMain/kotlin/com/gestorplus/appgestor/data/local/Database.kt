package com.gestorplus.appgestor.data.local

import androidx.room.*
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.Flow

// --- Config ---
@Entity(tableName = "app_config")
data class ConfigEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Dao
interface ConfigDao {
    @Query("SELECT * FROM app_config")
    fun getAllConfigs(): Flow<List<ConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfigs(configs: List<ConfigEntity>)

    @Query("SELECT * FROM app_config WHERE `key` = :key")
    suspend fun getConfigByKey(key: String): ConfigEntity?
}

// --- Eventos (Funcionalidad 1) ---
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val timestamp: Long
)

@Dao
interface EventDao {
    @Insert
    suspend fun insertEvent(event: EventEntity)

    @Query("SELECT * FROM events ORDER BY timestamp DESC")
    suspend fun getAllEvents(): List<EventEntity>

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEvent(id: Long)
}

// --- Formulario (Funcionalidad 2) ---
@Entity(tableName = "form_drafts")
data class FormEntity(
    @PrimaryKey val id: String,
    val content: String, // Guardaremos como JSON string
    val updatedAt: Long
)

@Dao
interface FormDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveForm(form: FormEntity)

    @Query("SELECT * FROM form_drafts WHERE id = :id")
    suspend fun getFormById(id: String): FormEntity?

    @Query("DELETE FROM form_drafts WHERE id = :id")
    suspend fun deleteForm(id: String)
}

@Database(entities = [ConfigEntity::class, EventEntity::class, FormEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun configDao(): ConfigDao
    abstract fun eventDao(): EventDao
    abstract fun formDao(): FormDao
}

fun getRoomDatabase(
    builder: RoomDatabase.Builder<AppDatabase>
): AppDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .fallbackToDestructiveMigration(true)
        .build()
}
