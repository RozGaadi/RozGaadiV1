package com.example.myapplication.ui.screens.location

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.myapplication.viewmodel.impl.JobViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.*

@Composable
fun LocationCaptureScreen(jobViewModel: JobViewModel, onLocationCaptured: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var isFetching by remember { mutableStateOf(false) }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            Toast.makeText(context, "Permission Granted. Click Auto-Detect again.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permission Denied. Please enter city manually.", Toast.LENGTH_LONG).show()
        }
    }

    val onAutoDetectAction = remember(jobViewModel, context, fusedLocationClient, permissionLauncher) {
        {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            } else {
                isFetching = true
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            val geocoder = Geocoder(context, Locale.getDefault())
                            try {
                                @Suppress("DEPRECATION")
                                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                val detectedCity = addresses?.firstOrNull()?.locality 
                                    ?: addresses?.firstOrNull()?.subAdminArea 
                                    ?: addresses?.firstOrNull()?.adminArea
                                    ?: "Current City"
                                jobViewModel.userCity = detectedCity
                                Toast.makeText(context, "Detected: $detectedCity", Toast.LENGTH_SHORT).show()
                                onLocationCaptured()
                            } catch (e: Exception) {
                                Log.e("Location", "Geocoder failed", e)
                                Toast.makeText(context, "Automatic detection failed. Please enter manually.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "Location unavailable. Ensure GPS is ON.", Toast.LENGTH_LONG).show()
                        }
                        isFetching = false
                    }
                    .addOnFailureListener { e ->
                        Log.e("Location", "Failed to get location", e)
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        isFetching = false
                    }
            }
            Unit
        }
    }

    val onSetManualCityAction = remember(jobViewModel, onLocationCaptured) {
        { city: String ->
            jobViewModel.userCity = city.trim()
            onLocationCaptured()
        }
    }

    LocationCaptureContent(
        userCity = jobViewModel.userCity,
        isFetching = isFetching,
        onAutoDetect = onAutoDetectAction,
        onSetManualCity = onSetManualCityAction,
        onBack = onBack
    )
}
