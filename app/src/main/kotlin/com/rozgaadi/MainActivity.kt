package com.rozgaadi

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rozgaadi.repository.impl.FirebaseAuthRepository
import com.rozgaadi.repository.impl.FirebaseJobRepository
import com.rozgaadi.ui.screens.auth.*
import com.rozgaadi.ui.screens.hub.*
import com.rozgaadi.ui.screens.jobs.*
import com.rozgaadi.ui.screens.location.*
import com.rozgaadi.ui.screens.profile.*
import com.rozgaadi.ui.screens.misc.*
import com.rozgaadi.ui.screens.tools.*
import com.rozgaadi.ui.theme.RozGaadiTheme
import com.rozgaadi.ui.utils.NavigationState
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RozGaadiTheme {
                AppNavigation()
            }
        }
    }
}

enum class Screen {
    Splash, Login, Signup, RoleSelection, LocationCapture, TalentHub, RecruitHub, Calculator, GoogleSearch, SnakeAndLadder, RecordAudio, ForgotPassword, CreateJob, NearbyJobs, JobDetails, Profile, UserProfilePreview
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel { AuthViewModel(FirebaseAuthRepository()) }
    val jobViewModel: JobViewModel = viewModel { JobViewModel(FirebaseJobRepository()) }
    
    // REMOVED duplicate notificationHandler to prevent conflict with NotificationService
    
    LaunchedEffect(authViewModel.currentUserId, jobViewModel.userCity) {
        val userId = authViewModel.currentUserId
        val city = jobViewModel.userCity
        
        Log.d("MainActivity", "Service Check - UID: '$userId', City: '$city'")
        
        if (userId.isNotBlank() && city.isNotBlank()) {
            Log.d("MainActivity", "Starting NotificationService...")
            val intent = Intent(context, com.rozgaadi.service.NotificationService::class.java).apply {
                putExtra("userId", userId)
                putExtra("city", city)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    LaunchedEffect(authViewModel.currentUserId) {
        if (authViewModel.currentUserId.isNotBlank()) {
            authViewModel.fetchCurrentUserProfile()
        }
    }
    
    // Cleanup - NotificationService handles its own lifecycle
    
    // Request permission for Android 13+
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
        ) { _ -> }
        LaunchedEffect(Unit) {
            launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        val prefsManager = com.rozgaadi.ui.utils.PreferencesManager(context)
        val savedCity = prefsManager.getUserCity()
        if (!savedCity.isNullOrBlank()) {
            jobViewModel.userCity = savedCity
        }
    }
    
    LaunchedEffect(authViewModel.currentUserId) {
        if (authViewModel.currentUserId.isNotBlank()) {
            authViewModel.fetchCurrentUserProfile()
        }
    }

    val navigationState = remember { NavigationState(Screen.Splash) }
    
    // Enable system back gesture/button to navigate back
    BackHandler(enabled = navigationState.hasPrevious()) {
        navigationState.navigateBack()
    }
    
    val onNavigateToLogin = remember { { navigationState.navigateTo(Screen.Login) } }
    val onNavigateBack = remember { { navigationState.navigateBack() } }
    
    val onGenericNavigate = remember(navigationState) {
        { screenName: String ->
            val target = when(screenName) {
                "WorkerHome" -> Screen.TalentHub
                "ProviderHome" -> Screen.RecruitHub
                else -> try { Screen.valueOf(screenName) } catch (e: Exception) { Screen.Login }
            }
            navigationState.navigateTo(target)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AnimatedContent(
                targetState = navigationState.currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    Screen.Splash -> SplashScreen(
                        authViewModel = authViewModel,
                        onFinished = { isLoggedIn -> 
                            navigationState.navigateTo(
                                if (isLoggedIn) Screen.RoleSelection else Screen.Login,
                                clearStack = true
                            )
                        }
                    )
                    Screen.Login -> LoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = { 
                            if (jobViewModel.userCity.isBlank()) {
                                navigationState.navigateTo(Screen.LocationCapture)
                            } else {
                                navigationState.navigateTo(Screen.RoleSelection, clearStack = true)
                            }
                        },
                        onNavigateToSignup = { navigationState.navigateTo(Screen.Signup) },
                        onNavigateToForgot = { navigationState.navigateTo(Screen.ForgotPassword) }
                    )
                    Screen.Signup -> SignupScreen(
                        viewModel = authViewModel,
                        onSignupSuccess = { 
                            Toast.makeText(context, "Account created! Verify your email.", Toast.LENGTH_LONG).show()
                            onNavigateToLogin()
                        },
                        onNavigateToLogin = onNavigateToLogin
                    )
                    Screen.ForgotPassword -> ForgotPasswordScreen(
                        viewModel = authViewModel,
                        onBackToLogin = onNavigateBack
                    )
                    Screen.RoleSelection -> RoleSelectionScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = onGenericNavigate
                    )
                    Screen.LocationCapture -> LocationCaptureScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = onGenericNavigate,
                        onLocationCaptured = { 
                            val previous = navigationState.getPrevious()
                            if (previous == Screen.Login || previous == Screen.Splash) {
                                navigationState.navigateTo(Screen.RoleSelection, clearStack = true)
                            } else {
                                navigationState.navigateBack()
                            }
                        },
                        onBack = { 
                            if (navigationState.hasPrevious()) {
                                navigationState.navigateBack()
                            } else {
                                navigationState.navigateTo(Screen.Login, clearStack = true)
                            }
                        }
                    )
                    Screen.TalentHub -> TalentHub(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = onGenericNavigate,
                        onBack = onNavigateBack
                    )
                    Screen.RecruitHub -> RecruitHub(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = onGenericNavigate,
                        onBack = onNavigateBack
                    )
                    Screen.Calculator -> CalculatorScreen(onBack = onNavigateBack)
                    Screen.GoogleSearch -> GoogleSearchScreen(onBack = onNavigateBack)
                    Screen.SnakeAndLadder -> SnakeAndLadderScreen(onBack = onNavigateBack)
                    Screen.RecordAudio -> RecordAudioScreen(authViewModel = authViewModel, onBack = onNavigateBack)
                    Screen.CreateJob -> CreateJobScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onJobPosted = onNavigateBack,
                        onBack = onNavigateBack
                    )
                    Screen.NearbyJobs -> NearbyJobsScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = onGenericNavigate,
                        onBack = onNavigateBack
                    )
                    Screen.JobDetails -> JobDetailsScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onBack = onNavigateBack
                    )
                    Screen.Profile -> ProfileScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onLogout = {
                            authViewModel.logout()
                            navigationState.navigateTo(Screen.Login, clearStack = true)
                        },
                        onNavigate = onGenericNavigate,
                        onBack = onNavigateBack
                    )
                    Screen.UserProfilePreview -> UserProfilePreviewScreen(
                        userId = jobViewModel.viewingUserId,
                        jobViewModel = jobViewModel,
                        onBack = onNavigateBack
                    )
                }
            }
        }
    }
}
