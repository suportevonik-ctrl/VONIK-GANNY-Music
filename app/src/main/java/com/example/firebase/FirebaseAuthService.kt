package com.example.firebase

import android.content.Context
import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val token: String
)

class FirebaseAuthService(private val context: Context) {
    private val sharedPrefs = context.getSharedPreferences("vonik_ganny_prefs", Context.MODE_PRIVATE)
    
    private val _currentUser = MutableStateFlow<UserSession?>(null)
    val currentUser: StateFlow<UserSession?> = _currentUser.asStateFlow()

    init {
        // Detect active logins on initialization
        val savedEmail = sharedPrefs.getString("user_email", null)
        val savedName = sharedPrefs.getString("user_name", null)
        val savedPhoto = sharedPrefs.getString("user_photo", null)
        val savedToken = sharedPrefs.getString("user_token", null)
        
        if (savedEmail != null && savedToken != null) {
            _currentUser.value = UserSession(
                email = savedEmail,
                displayName = savedName ?: "Membro VONIK",
                photoUrl = savedPhoto,
                token = savedToken
            )
            Log.d("FirebaseAuthService", "Detected active session for $savedEmail")
        }
    }

    suspend fun loginWithEmail(email: String, password: String): Result<UserSession> {
        delay(1200) // Realistic network latency
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(Exception("E-mail e senha são obrigatórios."))
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(Exception("E-mail inválido."))
        }
        if (password.length < 6) {
            return Result.failure(Exception("A senha deve ter pelo menos 6 caracteres."))
        }
        
        val displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
        val session = UserSession(
            email = email,
            displayName = displayName,
            token = "fake_jwt_token_${System.currentTimeMillis()}"
        )
        
        saveSession(session)
        _currentUser.value = session
        return Result.success(session)
    }

    suspend fun registerWithEmail(email: String, password: String, name: String): Result<UserSession> {
        delay(1500) // Realistic latency
        if (email.isBlank() || password.isBlank() || name.isBlank()) {
            return Result.failure(Exception("Todos os campos são obrigatórios."))
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(Exception("E-mail inválido."))
        }
        if (password.length < 6) {
            return Result.failure(Exception("A senha deve ter pelo menos 6 caracteres."))
        }

        val session = UserSession(
            email = email,
            displayName = name,
            token = "fake_jwt_token_${System.currentTimeMillis()}"
        )
        
        saveSession(session)
        _currentUser.value = session
        return Result.success(session)
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        delay(1000)
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(Exception("Por favor, digite um e-mail válido para redefinição."))
        }
        Log.d("FirebaseAuthService", "Simulated Firebase Auth: Send password reset to $email")
        return Result.success(Unit)
    }

    suspend fun loginWithGoogle(email: String, name: String, photoUrl: String): Result<UserSession> {
        delay(1000)
        val session = UserSession(
            email = email,
            displayName = name,
            photoUrl = photoUrl,
            token = "google_firebase_token_${System.currentTimeMillis()}"
        )
        saveSession(session)
        _currentUser.value = session
        return Result.success(session)
    }

    fun logout() {
        sharedPrefs.edit().clear().apply()
        _currentUser.value = null
    }

    private fun saveSession(session: UserSession) {
        sharedPrefs.edit().apply {
            putString("user_email", session.email)
            putString("user_name", session.displayName)
            putString("user_photo", session.photoUrl)
            putString("user_token", session.token)
            apply()
        }
    }
}
