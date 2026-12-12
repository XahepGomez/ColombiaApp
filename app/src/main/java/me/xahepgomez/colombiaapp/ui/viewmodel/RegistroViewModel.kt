package me.xahepgomez.colombiaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.xahepgomez.colombiaapp.data.repository.AuthRepository
import javax.inject.Inject

data class RegistroUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRegistered: Boolean = false
)

sealed interface RegistroEvent {
    data class FullNameChanged(val value: String) : RegistroEvent
    data class EmailChanged(val value: String) : RegistroEvent
    data class PasswordChanged(val value: String) : RegistroEvent
    data object TogglePasswordVisibility : RegistroEvent
    data object SubmitRegister : RegistroEvent
    data object DismissError : RegistroEvent
}

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onEvent(event: RegistroEvent) {
        when (event) {
            is RegistroEvent.FullNameChanged -> {
                _uiState.update { it.copy(fullName = event.value, errorMessage = null) }
            }
            is RegistroEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.value, errorMessage = null) }
            }
            is RegistroEvent.PasswordChanged -> {
                _uiState.update { it.copy(password = event.value, errorMessage = null) }
            }
            RegistroEvent.TogglePasswordVisibility -> {
                _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
            }
            RegistroEvent.DismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            RegistroEvent.SubmitRegister -> submitRegister()
        }
    }

    private fun submitRegister() {
        val state = _uiState.value
        if (state.fullName.isBlank() || state.email.isBlank() || state.password.length < 6) {
            _uiState.update {
                it.copy(
                    errorMessage = "Completa tu nombre, correo y una contraseña de al menos 6 caracteres."
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.signUp(state.fullName, state.email, state.password)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage
                                ?: "No se pudo crear la cuenta."
                        )
                    }
                }
        }
    }
}
