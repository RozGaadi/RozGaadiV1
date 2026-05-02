package com.example.myapplication.ui.screens.jobs

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.*

@Composable
fun CreateJobScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onJobPosted: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            Toast.makeText(context, "Permission Granted. Click again to detect.", Toast.LENGTH_SHORT).show()
        }
    }

    val onPostJobAction = remember(jobViewModel, authViewModel, onJobPosted) {
        {
            jobViewModel.postJob(authViewModel.currentUserId, authViewModel.currentUserName) { success ->
                if (success) onJobPosted()
            }
        }
    }

    val onAutoDetectAddressAction = remember(jobViewModel, context, fusedLocationClient, permissionLauncher) {
        {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            } else {
                jobViewModel.isDetectingAddress = true
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            val geocoder = Geocoder(context, Locale.getDefault())
                            try {
                                @Suppress("DEPRECATION")
                                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                val address = addresses?.firstOrNull()?.getAddressLine(0) ?: "Lat: ${location.latitude}, Lon: ${location.longitude}"
                                jobViewModel.jobAddress = address
                            } catch (e: Exception) {
                                Toast.makeText(context, "Detection failed", Toast.LENGTH_SHORT).show()
                            } finally {
                                jobViewModel.isDetectingAddress = false
                            }
                        } else {
                            jobViewModel.isDetectingAddress = false
                            Toast.makeText(context, "Could not get location", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener {
                        jobViewModel.isDetectingAddress = false
                        Toast.makeText(context, "Location request failed", Toast.LENGTH_SHORT).show()
                    }
            }
            Unit
        }
    }

    CreateJobContent(
        jobPosting = jobViewModel,
        userCity = jobViewModel.userCity,
        onPostJob = onPostJobAction,
        onAutoDetectAddress = onAutoDetectAddressAction,
        onBack = onBack
    )
}
