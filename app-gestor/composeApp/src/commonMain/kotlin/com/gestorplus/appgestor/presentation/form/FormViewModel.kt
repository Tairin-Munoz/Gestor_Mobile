package com.gestorplus.appgestor.presentation.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gestorplus.appgestor.domain.repository.FormRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

data class FormState(
    val name: String = "",
    val email: String = "",
    val message: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class FormViewModel(
    private val repository: FormRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FormState())
    val state = _state.asStateFlow()

    init {
        loadDraft()
    }

    private fun loadDraft() {
        viewModelScope.launch {
            repository.getFormDraft("main_form")?.let { content ->
                val parts = content.split("|")
                if (parts.size == 3) {
                    _state.update { it.copy(
                        name = parts[0],
                        email = parts[1],
                        message = parts[2]
                    )}
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _state.update { it.copy(name = name, error = null) }
    }

    fun onEmailChange(email: String) {
        _state.update { it.copy(email = email, error = null) }
    }

    fun onMessageChange(message: String) {
        _state.update { it.copy(message = message, error = null) }
    }

    fun getSerializedContent(): String {
        return "${_state.value.name}|${_state.value.email}|${_state.value.message}"
    }

    fun submit() {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }
            try {
                // Aumentamos el tiempo de espera a 20 segundos y manejamos mejor el error
                val result = withTimeoutOrNull(20000L) {
                    repository.submitForm("main_form", getSerializedContent())
                }
                
                if (result == null) {
                    _state.update { it.copy(isSubmitting = false, error = "La conexión con Firebase tarda demasiado. Revisa tu internet.") }
                } else if (result.isSuccess) {
                    _state.update { it.copy(isSubmitting = false, isSuccess = true, name = "", email = "", message = "") }
                } else {
                    _state.update { it.copy(isSubmitting = false, error = "Error al enviar: ${result.exceptionOrNull()?.message}") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isSubmitting = false, error = "Error inesperado: ${e.message}") }
            }
        }
    }
    
    fun clearError() {
        _state.update { it.copy(error = null) }
    }
    
    fun resetSuccess() {
        _state.update { it.copy(isSuccess = false) }
    }
}
