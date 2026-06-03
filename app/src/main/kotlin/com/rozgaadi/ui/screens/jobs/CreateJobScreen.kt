package com.rozgaadi.ui.screens.jobs

import android.Manifest
import android.app.Activity
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Geocoder
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import java.util.*

@Composable
fun CreateJobScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onJobPosted: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val settingsClient = remember { LocationServices.getSettingsClient(context) }

    val startDetection = {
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
                        jobViewModel.jobLatitude = location.latitude
                        jobViewModel.jobLongitude = location.longitude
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

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startDetection()
        }
    }

    val checkSettingsAndStartDetection = {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000).build()
        val settingsRequest = LocationSettingsRequest.Builder().addLocationRequest(locationRequest).build()
        
        settingsClient.checkLocationSettings(settingsRequest)
            .addOnSuccessListener {
                startDetection()
            }
            .addOnFailureListener { exception ->
                if (exception is ResolvableApiException) {
                    try {
                        val intentSenderRequest = IntentSenderRequest.Builder(exception.resolution.intentSender).build()
                        gpsLauncher.launch(intentSenderRequest)
                    } catch (sendEx: IntentSender.SendIntentException) {
                        Log.e("Location", "Error launching settings resolution", sendEx)
                    }
                } else {
                    Toast.makeText(context, "Location settings not satisfied.", Toast.LENGTH_SHORT).show()
                }
            }
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            checkSettingsAndStartDetection()
        }
    }

    val onPostJobAction = {
        jobViewModel.postJobWithRetry(context, authViewModel.currentUserId, authViewModel.currentUserName) { success ->
            if (success) {
                onJobPosted()
            } else if (jobViewModel.validationErrors.isNotEmpty()) {
                Toast.makeText(context, "Failed to create: Please provide all required details", Toast.LENGTH_LONG).show()
            }
        }
    }

    val onAutoDetectAddressAction = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        } else {
            checkSettingsAndStartDetection()
        }
        Unit
    }

    CreateJobContent(
        jobPosting = jobViewModel,
        userCity = jobViewModel.userCity,
        onPostJob = onPostJobAction,
        onAutoDetectAddress = onAutoDetectAddressAction,
        onBack = onBack,
        onAddressQueryChange = { query ->
            val geocoder = Geocoder(context, Locale.getDefault())
            jobViewModel.fetchAddressSuggestions(query, geocoder)
        }
    )
}
