package com.gestorplus.appgestor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.gestorplus.appgestor.core.work.InitialSyncWorker
import com.gestorplus.appgestor.core.work.LogScheduler
import com.gestorplus.appgestor.core.workers.WorkScheduler
import com.gestorplus.appgestor.domain.repository.EventRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val eventRepository: EventRepository by inject()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("FCM_LOG", "Permiso de notificaciones concedido")
        } else {
            Log.w("FCM_LOG", "Permiso de notificaciones denegado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Funcionalidad 1: Log Event "APP_OPEN"
        CoroutineScope(Dispatchers.IO).launch {
            eventRepository.logEvent("APP_OPEN")
            WorkScheduler.scheduleEventSync(this@MainActivity)
        }

        // Programar sincronización periódica de eventos
        WorkScheduler.schedulePeriodicEventSync(this)

        // Resto de inicializaciones existentes
        val scheduler = LogScheduler(this)
        scheduler.schedulePeriodicUpload()
        InitialSyncWorker.enqueue(this)
        fetchFcmToken()
        handleIntent(intent)

        setContent {
            // Restauramos el uso de App() que maneja la navegación interna
            App(
                onAutoSave = { content ->
                    WorkScheduler.scheduleAutoSave(this, "main_form", content)
                }
            )
        }
    }

    override fun onStop() {
        super.onStop()
        // Funcionalidad 1: Log Event "APP_CLOSE"
        CoroutineScope(Dispatchers.IO).launch {
            eventRepository.logEvent("APP_CLOSE")
            WorkScheduler.scheduleEventSync(this@MainActivity)
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                Log.d("FCM_LOG", "Permiso POST_NOTIFICATIONS ya estaba concedido")
            } else {
                Log.d("FCM_LOG", "Solicitando permiso POST_NOTIFICATIONS")
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun fetchFcmToken() {
        CoroutineScope(Dispatchers.IO).launch {
            var currentRetry = 0
            val maxRetries = 3
            var success = false

            while (currentRetry < maxRetries && !success) {
                try {
                    val token = FirebaseMessaging.getInstance().token.await()
                    Log.d("FCM_LOG", "MI TOKEN DE FIREBASE ES: $token")
                    success = true
                } catch (e: Exception) {
                    currentRetry++
                    if (currentRetry < maxRetries) {
                        delay(2000L * currentRetry)
                    }
                }
            }
        }
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let {
            val screenToOpen = it.getStringExtra("OPEN_SCREEN")
            if (screenToOpen != null) {
                Log.d("FCM_LOG", "Notificación abierta con acción: $screenToOpen")
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
