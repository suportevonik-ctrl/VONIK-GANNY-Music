package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.auth.AuthViewModel
import com.example.firebase.FirebaseAuthService
import com.example.player.AudioPlayerController
import com.example.player.MusicViewModel
import com.example.screens.DashboardScreen
import com.example.screens.LoginScreen
import com.example.screens.SplashScreen
import com.example.services.VonikDatabase
import com.example.supabase.SupabaseService
import com.example.ui.theme.DeepMatteBlack
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    
    private lateinit var database: VonikDatabase
    private lateinit var firebaseAuthService: FirebaseAuthService
    private lateinit var supabaseService: SupabaseService
    private lateinit var audioController: AudioPlayerController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge to edge immersive displays
        enableEdgeToEdge()

        // Core singletons initializations
        database = Room.databaseBuilder(
            applicationContext,
            VonikDatabase::class.java,
            "vonik_ganny_music_db"
        ).fallbackToDestructiveMigration().build()

        firebaseAuthService = FirebaseAuthService(applicationContext)
        supabaseService = SupabaseService()
        audioController = AudioPlayerController(applicationContext, database.trackDao())

        val factory = ViewModelFactory(
            firebaseAuthService,
            supabaseService,
            database,
            audioController
        )

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepMatteBlack
                ) {
                    val authViewModel: AuthViewModel = viewModel(factory = factory)
                    val musicViewModel: MusicViewModel = viewModel(factory = factory)

                    val currentUser by authViewModel.currentUser.collectAsState()

                    // Visual screen routing state tracking
                    var appScreenState by remember { mutableStateOf("splash") }

                    // Automatically detect active persistent user login session!
                    LaunchedEffect(currentUser) {
                        if (currentUser != null) {
                            appScreenState = "dashboard"
                        } else {
                            // If they sign out, take them back to login
                            if (appScreenState == "dashboard") {
                                appScreenState = "login"
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = appScreenState,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
                        },
                        label = "AppScreenNavigation"
                    ) { screen ->
                        when (screen) {
                            "splash" -> SplashScreen(
                                onNavigateToLogin = { appScreenState = "login" }
                            )
                            "login" -> LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = { appScreenState = "dashboard" }
                            )
                            "dashboard" -> DashboardScreen(
                                authViewModel = authViewModel,
                                musicViewModel = musicViewModel
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        audioController.release()
    }
}

class ViewModelFactory(
    private val firebaseAuthService: FirebaseAuthService,
    private val supabaseService: SupabaseService,
    private val database: VonikDatabase,
    private val audioController: AudioPlayerController
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(firebaseAuthService) as T
        }
        if (modelClass.isAssignableFrom(MusicViewModel::class.java)) {
            return MusicViewModel(supabaseService, database.trackDao(), audioController) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class representation: ${modelClass.name}")
    }
}
