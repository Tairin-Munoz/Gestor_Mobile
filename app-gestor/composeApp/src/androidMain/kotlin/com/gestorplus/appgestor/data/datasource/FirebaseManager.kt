package com.gestorplus.appgestor.data.datasource

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.tasks.await

actual class FirebaseManager actual constructor() {
    // Reemplaza la URL de abajo con la que copiaste de tu consola
    private val database = FirebaseDatabase.getInstance("https://gestorappta-default-rtdb.firebaseio.com/").reference
    private val remoteConfig = FirebaseRemoteConfig.getInstance()

    actual suspend fun saveData(path: String, value: String) {
        try {
            database.child(path).setValue(value).await()
            Log.d("Firebase_Debug", "Datos guardados correctamente en: $path")
        } catch (e: Exception) {
            Log.e("Firebase_Debug", "Error al guardar datos: ${e.message}")
            throw e
        }
    }

    actual suspend fun initializeRemoteConfig(defaultValues: Map<String, Any>) {
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 0 
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.setDefaultsAsync(defaultValues).await()
    }

    actual suspend fun fetchAndActivate(): Boolean {
        return try {
            val updated = remoteConfig.fetchAndActivate().await()
            Log.d("Firebase_Debug", "Remote Config actualizado: $updated")
            true
        } catch (e: Exception) {
            Log.e("Firebase_Debug", "Error en fetch Remote Config: ${e.message}")
            false
        }
    }

    actual fun getString(key: String): String {
        return remoteConfig.getString(key)
    }
}
