package com.example.myapplication.ui.screens.misc

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.example.myapplication.viewmodel.impl.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(authViewModel: AuthViewModel, onFinished: (Boolean) -> Unit) {
    val context = LocalContext.current
    val words = listOf("RozGaadi", "Hunar", "aur", "Avsar", "ka", "Sangam")
    var visibleWords by remember { mutableStateOf(0) }
    val composition by rememberLottieComposition(LottieCompositionSpec.Url("https://assets10.lottiefiles.com/packages/lf20_96bovdur.json"))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    LaunchedEffect(Unit) {
        val prefsManager = com.example.myapplication.ui.utils.PreferencesManager(context)
        val savedUser = prefsManager.getSavedUsername()
        val savedPass = prefsManager.getSavedPassword()
        
        var loginSuccess = false
        if (!savedUser.isNullOrBlank() && !savedPass.isNullOrBlank() && prefsManager.isRememberMeEnabled()) {
            // Attempt auto-login in background while animation plays
            authViewModel.login(savedUser, savedPass) { 
                loginSuccess = true
            }
        }

        // Play word animation
        for (i in 1..words.size) { 
            delay(350) // Slightly faster animation for premium feel
            visibleWords = i 
        }
        
        // If we have saved credentials, wait for the login process to finalize
        if (!savedUser.isNullOrBlank()) {
            val timeout = 4000L // 4 seconds max wait for network
            var waited = 0L
            while (waited < timeout && !loginSuccess) {
                if (authViewModel.currentUserId.isNotEmpty()) {
                    loginSuccess = true
                    break
                }
                delay(100)
                waited += 100
            }
        }
        
        // Transition directly to the dashboard if loginSuccess is true
        onFinished(loginSuccess && authViewModel.currentUserId.isNotEmpty())
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LottieAnimation(composition = composition, progress = { progress }, modifier = Modifier.size(200.dp))
            Spacer(modifier = Modifier.height(24.dp))
            Row {
                words.take(1).forEach { word ->
                    Text(text = "$word ", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                words.drop(1).forEachIndexed { index, word ->
                    AnimatedVisibility(visible = index < visibleWords - 1, enter = fadeIn() + slideInVertically()) {
                        Text(
                            text = "$word ", 
                            fontSize = 20.sp, 
                            fontWeight = FontWeight.Medium, 
                            color = MaterialTheme.colorScheme.primary // Blue only
                        )
                    }
                }
            }
        }
    }
}
