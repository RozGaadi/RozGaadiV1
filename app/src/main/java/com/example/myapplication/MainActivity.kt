package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.repository.impl.FirebaseAuthRepository
import com.example.myapplication.repository.impl.FirebaseJobRepository
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.CalculatorTheme
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                AppNavigation()
            }
        }
    }
}

enum class Screen {
    Splash, Login, Signup, RoleSelection, LocationCapture, WorkerHome, ProviderHome, Calculator, GoogleSearch, SnakeAndLadder, RecordAudio, ForgotPassword, CreateJob, NearbyJobs, JobDetails, Profile
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel { AuthViewModel(FirebaseAuthRepository()) }
    val jobViewModel: JobViewModel = viewModel { JobViewModel(FirebaseJobRepository()) }
    
    // Check for saved credentials immediately on launch
    val prefsManager = remember { com.example.myapplication.ui.utils.PreferencesManager(context) }
    val hasSavedCredentials = prefsManager.isRememberMeEnabled() && 
                             !prefsManager.getSavedUsername().isNullOrBlank() && 
                             !prefsManager.getSavedPassword().isNullOrBlank()

    var currentScreen by remember { 
        mutableStateOf(if (hasSavedCredentials) Screen.Splash else Screen.Splash) 
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    Screen.Splash -> SplashScreen(
                        authViewModel = authViewModel,
                        onFinished = { isLoggedIn -> 
                            currentScreen = if (isLoggedIn) Screen.RoleSelection else Screen.Login 
                        }
                    )
                    Screen.Login -> LoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = { 
                            // Always force location capture on login as requested
                            jobViewModel.userCity = "" 
                            currentScreen = Screen.LocationCapture
                        },
                        onNavigateToSignup = { currentScreen = Screen.Signup },
                        onNavigateToForgot = { currentScreen = Screen.ForgotPassword }
                    )
                    Screen.Signup -> SignupScreen(
                        viewModel = authViewModel,
                        onSignupSuccess = { 
                            Toast.makeText(context, "Account created! Verify your email.", Toast.LENGTH_LONG).show()
                            currentScreen = Screen.Login 
                        },
                        onNavigateToLogin = { currentScreen = Screen.Login }
                    )
                    Screen.ForgotPassword -> ForgotPasswordScreen(
                        viewModel = authViewModel,
                        onBackToLogin = { currentScreen = Screen.Login }
                    )
                    Screen.RoleSelection -> RoleSelectionScreen(
                        authViewModel = authViewModel,
                        onNavigate = { screenName ->
                            currentScreen = Screen.valueOf(screenName)
                        }
                    )
                    Screen.LocationCapture -> LocationCaptureScreen(
                        jobViewModel = jobViewModel,
                        onLocationCaptured = { currentScreen = Screen.RoleSelection }
                    )
                    Screen.WorkerHome -> WorkerDashboard(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = { screenName -> currentScreen = Screen.valueOf(screenName) },
                        onBack = { currentScreen = Screen.RoleSelection }
                    )
                    Screen.ProviderHome -> ProviderDashboard(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = { screenName -> 
                            currentScreen = Screen.valueOf(screenName) 
                        },
                        onBack = { currentScreen = Screen.RoleSelection }
                    )
                    Screen.Calculator -> CalculatorScreen(onBack = { currentScreen = Screen.WorkerHome })
                    Screen.GoogleSearch -> GoogleSearchScreen(onBack = { currentScreen = Screen.WorkerHome })
                    Screen.SnakeAndLadder -> SnakeAndLadderScreen(onBack = { currentScreen = Screen.WorkerHome })
                    Screen.RecordAudio -> RecordAudioScreen(authViewModel = authViewModel, onBack = { currentScreen = Screen.WorkerHome })
                    Screen.CreateJob -> CreateJobScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onJobPosted = { currentScreen = Screen.ProviderHome },
                        onBack = { currentScreen = Screen.ProviderHome }
                    )
                    Screen.NearbyJobs -> NearbyJobsScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = { screenName -> currentScreen = Screen.valueOf(screenName) },
                        onBack = { currentScreen = Screen.WorkerHome }
                    )
                    Screen.JobDetails -> JobDetailsScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onBack = { currentScreen = Screen.NearbyJobs }
                    )
                    Screen.Profile -> ProfileScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onLogout = {
                            authViewModel.logout()
                            currentScreen = Screen.Login
                        },
                        onNavigate = { screenName -> currentScreen = Screen.valueOf(screenName) },
                        onBack = { 
                            // Logic to return to previous dashboard
                            currentScreen = Screen.RoleSelection 
                        }
                    )
                }
            }
        }
    }
}
