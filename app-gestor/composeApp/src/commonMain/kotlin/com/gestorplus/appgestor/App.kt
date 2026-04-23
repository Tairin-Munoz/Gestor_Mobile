package com.gestorplus.appgestor

import androidx.compose.runtime.*
import com.gestorplus.appgestor.presentation.booking.BookingScreen
import com.gestorplus.appgestor.presentation.form.SimpleFormScreen
import com.gestorplus.appgestor.presentation.booking.theme.BookingTheme

enum class Screen {
    WELCOME,
    FORM
}

@Composable
fun App(
    onAutoSave: (String) -> Unit = {}
) {
    var currentScreen by remember { mutableStateOf(Screen.WELCOME) }

    BookingTheme {
        when (currentScreen) {
            Screen.WELCOME -> {
                // Usamos la pantalla principal que ya tenías
                // Pero le pasamos una acción para ir al formulario
                WelcomeScreen(
                    onNavigateToForm = { currentScreen = Screen.FORM }
                )
            }
            Screen.FORM -> {
                SimpleFormScreen(
                    onBack = { currentScreen = Screen.WELCOME },
                    onAutoSave = onAutoSave
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(onNavigateToForm: () -> Unit) {
    // Reutilizamos BookingScreen como tu pantalla de bienvenida/principal
    // Pero podrías envolverla o modificarla para que tenga el botón de acceso
    BookingScreen(
        onOpenForm = onNavigateToForm
    )
}
