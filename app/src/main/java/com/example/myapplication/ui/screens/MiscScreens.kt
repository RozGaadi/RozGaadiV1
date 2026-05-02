package com.example.myapplication.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.airbnb.lottie.compose.*
import com.example.myapplication.ui.components.RozGaadiScreen
import com.example.myapplication.viewmodel.impl.AuthViewModel
import kotlinx.coroutines.delay
import java.io.File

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

@Composable
fun RecordAudioScreen(authViewModel: AuthViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    val audioFile = remember { File(context.filesDir, "temp_audio.mp4") }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (!isGranted) Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
    }

    RozGaadiScreen(
        title = "Voice Introduction",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp), 
            horizontalAlignment = Alignment.CenterHorizontally, 
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                color = if (isRecording) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic, 
                        contentDescription = null, 
                        modifier = Modifier.size(64.dp), 
                        tint = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = if (isRecording) "Recording Now..." else "Welcome Audio", 
                style = MaterialTheme.typography.headlineMedium, 
                fontWeight = FontWeight.Black
            )
            Text(
                text = if (isRecording) "Speak clearly about your skills." else "Record a short intro for providers to hear.", 
                style = MaterialTheme.typography.bodyLarge, 
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            if (isUploading) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Saving to cloud...", style = MaterialTheme.typography.labelMedium)
            } else {
                Button(
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            return@Button
                        }

                        if (!isRecording) {
                            try {
                                val recorder = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                    MediaRecorder(context)
                                } else {
                                    @Suppress("DEPRECATION")
                                    MediaRecorder()
                                }
                                recorder.apply {
                                    setAudioSource(MediaRecorder.AudioSource.MIC)
                                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                    setOutputFile(audioFile.absolutePath)
                                    prepare()
                                    start()
                                }
                                mediaRecorder = recorder
                                isRecording = true
                            } catch (e: Exception) {
                                Toast.makeText(context, "Recording failed", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            try {
                                mediaRecorder?.stop()
                                mediaRecorder?.release()
                                mediaRecorder = null
                                isRecording = false
                                isUploading = true
                                authViewModel.uploadAudio(audioFile) { success ->
                                    isUploading = false
                                    Toast.makeText(context, if (success) "Saved to Cloud!" else "Upload failed", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                mediaRecorder?.release()
                                mediaRecorder = null
                                isRecording = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary)
                ) {
                    Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(if (isRecording) "STOP RECORDING" else "START RECORDING", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
