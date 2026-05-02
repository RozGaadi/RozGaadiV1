package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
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
import com.example.myapplication.utils.LocaleHelper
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

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }
}

enum class Screen {
    Splash, LanguageSelection, Login, Signup, RoleSelection, LocationCapture, WorkerHome, ProviderHome, Calculator, GoogleSearch, SnakeAndLadder, RecordAudio, ForgotPassword, CreateJob, NearbyJobs, JobDetails, Profile
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val savedLanguage = remember { LocaleHelper.getLocale(context) }
    var currentScreen by remember { mutableStateOf(if (savedLanguage.isEmpty()) Screen.LanguageSelection else Screen.Splash) }
    
    // Manual DI for simplicity in this refactor
    val authViewModel: AuthViewModel = viewModel { AuthViewModel(FirebaseAuthRepository()) }
    val jobViewModel: JobViewModel = viewModel { JobViewModel(FirebaseJobRepository()) }

    Scaffold(
        topBar = {
            if (currentScreen != Screen.Login && currentScreen != Screen.Signup && currentScreen != Screen.Splash && currentScreen != Screen.ForgotPassword && currentScreen != Screen.LanguageSelection) {
                TopAppBar(
                    title = { Text(if (currentScreen == Screen.RoleSelection) "RozGaadi" else currentScreen.name, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        if (currentScreen != Screen.RoleSelection && currentScreen != Screen.LocationCapture) {
                            IconButton(onClick = { 
                                when(currentScreen) {
                                    Screen.WorkerHome, Screen.ProviderHome -> currentScreen = Screen.RoleSelection
                                    Screen.Calculator, Screen.GoogleSearch, Screen.SnakeAndLadder, Screen.RecordAudio, Screen.NearbyJobs -> currentScreen = Screen.WorkerHome
                                    Screen.JobDetails -> currentScreen = Screen.NearbyJobs
                                    Screen.CreateJob -> currentScreen = Screen.ProviderHome
                                    Screen.Profile -> {
                                        // Go back to wherever we came from
                                        currentScreen = Screen.RoleSelection
                                    }
                                    else -> currentScreen = Screen.RoleSelection
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    actions = {
                        // Logout is now handled in the Profile Screen for a cleaner UI
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.LanguageSelection -> LanguageSelectionScreen(onLanguageSelected = { langCode ->
                    LocaleHelper.setLocale(context, langCode)
                    // Recreate activity to apply language change
                    (context as? ComponentActivity)?.recreate()
                })
                Screen.Splash -> SplashScreen(onFinished = { currentScreen = Screen.Login })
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
                    onNavigate = { screenName -> currentScreen = Screen.valueOf(screenName) }
                )
                Screen.ProviderHome -> ProviderDashboard(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = { screenName -> currentScreen = Screen.valueOf(screenName) }
                )
                Screen.Calculator -> CalculatorScreen()
                Screen.GoogleSearch -> GoogleSearchScreen()
                Screen.SnakeAndLadder -> SnakeAndLadderScreen()
                Screen.RecordAudio -> RecordAudioScreen(authViewModel = authViewModel)
                Screen.CreateJob -> CreateJobScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onJobPosted = { currentScreen = Screen.ProviderHome }
                )
                Screen.NearbyJobs -> NearbyJobsScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = { screenName -> currentScreen = Screen.valueOf(screenName) }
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
                    onChangeLanguage = {
                        currentScreen = Screen.LanguageSelection
                    },
                    onBack = { 
                        // Logic to return to previous dashboard
                        currentScreen = Screen.RoleSelection 
                    }
                )
            }
        }
    }
}
