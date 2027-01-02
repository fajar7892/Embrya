package com.example.embrya.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.embrya.data.AuthRepository
import com.example.embrya.data.SessionManager
import com.example.embrya.data.local.UserEntity
import com.example.embrya.util.PasswordHasher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Confirmation(val email: String) : AuthUiState
    data class Success(val userId: Long, val role: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun dismissConfirmation() {
        if (_uiState.value is AuthUiState.Confirmation) _uiState.value = AuthUiState.Idle
    }

    fun login(email: String, password: String) {
        if (_uiState.value is AuthUiState.Loading) return
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess = { user ->
                    sessionManager.saveUserId(user.id)
                    _uiState.value = AuthUiState.Success(user.id, user.role)
                },
                onFailure = { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Gagal masuk")
                }
            )
        }
    }

    fun register(
        role: String,
        namaLengkap: String,
        email: String,
        password: String,
        confirmPassword: String,
        noWhatsApp: String?,
        hpht: Long?,
        pakarId: Long?,
        invitationCode: String
    ) {
        if (_uiState.value is AuthUiState.Loading) return
        if (password != confirmPassword) {
            _uiState.value = AuthUiState.Error("Konfirmasi kata sandi tidak cocok")
            return
        }
        if (role == "PAKAR" && !Regex("(?i)[a-f0-9]{8}-(?:[a-f0-9]{4}-){3}[a-f0-9]{12}").matches(invitationCode.trim())) {
            _uiState.value = AuthUiState.Error("Salin kode undangan Pakar lengkap beserta tanda hubungnya.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.register(
                role = role,
                namaLengkap = namaLengkap,
                email = email,
                password = password,
                noWhatsApp = noWhatsApp,
                hpht = hpht,
                pakarId = pakarId,
                invitationCode = invitationCode.trim()
            )
            result.fold(
                onSuccess = { id ->
                    sessionManager.saveUserId(id)
                    _uiState.value = AuthUiState.Success(id, role)
                },
                onFailure = { err ->
                    _uiState.value = if (err is com.example.embrya.data.CloudFailure && err.status == 202)
                        AuthUiState.Confirmation(email.trim())
                    else AuthUiState.Error(err.message ?: "Registrasi gagal")
                }
            )
        }
    }

    fun logout(onCleared: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Idle
            authRepository.disconnect()
            sessionManager.clearSession()
            onCleared()
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AuthViewModel(authRepository, sessionManager)
            }
        }
    }
}
