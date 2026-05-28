package com.example.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.FirebaseAuthService
import com.example.firebase.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val session: UserSession) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(private val authService: FirebaseAuthService) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<UserSession?> = authService.currentUser

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            authService.loginWithEmail(email, password)
                .onSuccess { session ->
                    _uiState.value = AuthUiState.Success(session)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Erro desconhecido ao entrar.")
                }
        }
    }

    fun signUp(email: String, password: String, name: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            authService.registerWithEmail(email, password, name)
                .onSuccess { session ->
                    _uiState.value = AuthUiState.Success(session)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Erro desconhecido ao cadastrar.")
                }
        }
    }

    fun loginGoogle(email: String, name: String, photoUrl: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            authService.loginWithGoogle(email, name, photoUrl)
                .onSuccess { session ->
                    _uiState.value = AuthUiState.Success(session)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Erro ao entrar com Google.")
                }
        }
    }

    fun recoverPassword(email: String, onSent: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            authService.sendPasswordResetEmail(email)
                .onSuccess {
                    onSent("E-mail de recuperação enviado para $email! Verifique sua caixa de entrada.")
                }
                .onFailure { error ->
                    onError(error.message ?: "Erro ao redefinir senha.")
                }
        }
    }

    fun logout() {
        authService.logout()
        _uiState.value = AuthUiState.Idle
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            _uiState.value = AuthUiState.Idle
        }
    }
}
