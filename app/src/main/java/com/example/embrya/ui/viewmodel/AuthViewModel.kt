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
    data class Success(val userId: Long, val role: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _pakarList = MutableStateFlow<List<UserEntity>>(emptyList())
    val pakarList: StateFlow<List<UserEntity>> = _pakarList.asStateFlow()

    init {
        loadPakar()
    }

    fun loadPakar() {
        viewModelScope.launch {
            try {
                _pakarList.value = authRepository.getListPakar()
            } catch (_: Exception) {}
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.login(email, password)
            result.fold(
                onSuccess = { user ->
                    sessionManager.saveUserId(user.id)
                    _uiState.value = AuthUiState.Success(user.id, user.role)
                },
                onFailure = { _ ->
                    // Pesan error login sama untuk email salah dan password salah (keamanan)
                    _uiState.value = AuthUiState.Error("Email atau kata sandi salah")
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
        if (password != confirmPassword) {
            _uiState.value = AuthUiState.Error("Konfirmasi kata sandi tidak cocok")
            return
        }
        if (role == "PAKAR" && invitationCode != com.example.embrya.BuildConfig.EXPERT_INVITATION_CODE) {
            _uiState.value = AuthUiState.Error("Kode undangan pakar tidak valid")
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
                pakarId = pakarId
            )
            result.fold(
                onSuccess = { id ->
                    sessionManager.saveUserId(id)
                    _uiState.value = AuthUiState.Success(id, role)
                },
                onFailure = { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "Registrasi gagal")
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _uiState.value = AuthUiState.Idle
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
