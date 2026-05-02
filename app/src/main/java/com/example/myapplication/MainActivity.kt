package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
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
import com.example.myapplication.repository.impl.FirebaseAuthRepository
import com.example.myapplication.repository.impl.FirebaseJobRepository
import com.example.myapplication.ui.screens.auth.*
import com.example.myapplication.ui.screens.hub.*
import com.example.myapplication.ui.screens.jobs.*
import com.example.myapplication.ui.screens.location.*
import com.example.myapplication.ui.screens.profile.*
import com.example.myapplication.ui.screens.misc.*
import com.example.myapplication.ui.screens.tools.*
import com.example.myapplication.ui.theme.CalculatorTheme
import com.example.myapplication.ui.utils.NavigationState
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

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
                            val target = when(screenName) {
                                "WorkerHome" -> Screen.TalentHub
                                "ProviderHome" -> Screen.RecruitHub
                                else -> Screen.valueOf(screenName)
                            }
                            navigationState.navigateTo(target)
                        }
                    )
                    Screen.LocationCapture -> LocationCaptureScreen(
                        jobViewModel = jobViewModel,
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
                        onNavigate = { screenName -> navigationState.navigateTo(Screen.valueOf(screenName)) },
                        onBack = { navigationState.navigateBack() }
                    )
                    Screen.RecruitHub -> RecruitHub(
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
