package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
    Splash, Login, Signup, RoleSelection, LocationCapture, TalentHub, RecruitHub, Calculator, GoogleSearch, SnakeAndLadder, RecordAudio, ForgotPassword, CreateJob, NearbyJobs, JobDetails, Profile
}

class NavigationState(initialScreen: Screen) {
    private val stack = mutableStateListOf(initialScreen)
    
    val currentScreen: Screen get() = stack.lastOrNull() ?: Screen.Login

    fun navigateTo(screen: Screen, clearStack: Boolean = false) {
        if (clearStack) {
            stack.clear()
        }
        stack.add(screen)
    }

    fun navigateBack() {
        if (stack.size > 1) {
            stack.removeAt(stack.size - 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel { AuthViewModel(FirebaseAuthRepository()) }
    val jobViewModel: JobViewModel = viewModel { JobViewModel(FirebaseJobRepository()) }
    
    val navigationState = remember { NavigationState(Screen.Splash) }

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
                            jobViewModel.userCity = "" 
                            navigationState.navigateTo(Screen.LocationCapture)
                        },
                        onNavigateToSignup = { navigationState.navigateTo(Screen.Signup) },
                        onNavigateToForgot = { navigationState.navigateTo(Screen.ForgotPassword) }
                    )
                    Screen.Signup -> SignupScreen(
                        viewModel = authViewModel,
                        onSignupSuccess = { 
                            Toast.makeText(context, "Account created! Verify your email.", Toast.LENGTH_LONG).show()
                            navigationState.navigateTo(Screen.Login)
                        },
                        onNavigateToLogin = { navigationState.navigateBack() }
                    )
                    Screen.ForgotPassword -> ForgotPasswordScreen(
                        viewModel = authViewModel,
                        onBackToLogin = { navigationState.navigateBack() }
                    )
                    Screen.RoleSelection -> RoleSelectionScreen(
                        authViewModel = authViewModel,
                        onNavigate = { screenName ->
                            val target = if (screenName == "WorkerHome") Screen.TalentHub else if (screenName == "ProviderHome") Screen.RecruitHub else Screen.valueOf(screenName)
                            navigationState.navigateTo(target)
                        }
                    )
                    Screen.LocationCapture -> LocationCaptureScreen(
                        jobViewModel = jobViewModel,
                        onLocationCaptured = { 
                            if (navigationState.currentScreen == Screen.LocationCapture) {
                                // If it was part of initial flow, go to RoleSelection
                                navigationState.navigateTo(Screen.RoleSelection, clearStack = true)
                            } else {
                                navigationState.navigateBack()
                            }
                        },
                        onBack = { navigationState.navigateBack() }
                    )
                    Screen.TalentHub -> WorkerDashboard(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = { screenName -> navigationState.navigateTo(Screen.valueOf(screenName)) },
                        onBack = { navigationState.navigateBack() }
                    )
                    Screen.RecruitHub -> ProviderDashboard(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = { screenName -> navigationState.navigateTo(Screen.valueOf(screenName)) },
                        onBack = { navigationState.navigateBack() }
                    )
                    Screen.Calculator -> CalculatorScreen(onBack = { navigationState.navigateBack() })
                    Screen.GoogleSearch -> GoogleSearchScreen(onBack = { navigationState.navigateBack() })
                    Screen.SnakeAndLadder -> SnakeAndLadderScreen(onBack = { navigationState.navigateBack() })
                    Screen.RecordAudio -> RecordAudioScreen(authViewModel = authViewModel, onBack = { navigationState.navigateBack() })
                    Screen.CreateJob -> CreateJobScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onJobPosted = { navigationState.navigateBack() },
                        onBack = { navigationState.navigateBack() }
                    )
                    Screen.NearbyJobs -> NearbyJobsScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onNavigate = { screenName -> navigationState.navigateTo(Screen.valueOf(screenName)) },
                        onBack = { navigationState.navigateBack() }
                    )
                    Screen.JobDetails -> JobDetailsScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onBack = { navigationState.navigateBack() }
                    )
                    Screen.Profile -> ProfileScreen(
                        authViewModel = authViewModel,
                        jobViewModel = jobViewModel,
                        onLogout = {
                            authViewModel.logout()
                            navigationState.navigateTo(Screen.Login, clearStack = true)
                        },
                        onNavigate = { screenName -> navigationState.navigateTo(Screen.valueOf(screenName)) },
                        onBack = { navigationState.navigateBack() }
                    )
                }
            }
        }
    }
}
