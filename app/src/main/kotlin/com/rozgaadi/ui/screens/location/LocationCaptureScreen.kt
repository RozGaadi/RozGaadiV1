package com.rozgaadi.ui.screens.location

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

@Composable
fun LocationCaptureScreen(
    authViewModel: AuthViewModel,
    jobViewModel: JobViewModel,
    onNavigate: (String) -> Unit,
    onLocationCaptured: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isFetching by remember { mutableStateOf(false) }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val settingsClient = remember { LocationServices.getSettingsClient(context) }

    val startDetection = {
        isFetching = true
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    scope.launch {
                        val detectedCity = withContext(Dispatchers.IO) {
                            val geocoder = Geocoder(context, Locale.getDefault())
                            try {
                                @Suppress("DEPRECATION")
                                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                addresses?.firstOrNull()?.let {
                                    it.locality ?: it.subAdminArea ?: it.adminArea
                                } ?: "Current City"
                            } catch (e: Exception) {
                                Log.e("Location", "Geocoder failed", e)
                                null
                            }
                        }

                        if (detectedCity != null) {
                            jobViewModel.userCity = detectedCity
                            jobViewModel.searchLatitude = location.latitude
                            jobViewModel.searchLongitude = location.longitude
                            val prefsManager = com.rozgaadi.ui.utils.PreferencesManager(context)
                            prefsManager.saveUserCity(detectedCity)
                            prefsManager.saveUserCoordinates(location.latitude, location.longitude)
                            Toast.makeText(context, "Detected: $detectedCity", Toast.LENGTH_SHORT).show()
                            isFetching = false
                            onLocationCaptured()
                        } else {
                            isFetching = false
                            Toast.makeText(context, "Automatic detection failed. Please enter manually.", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    isFetching = false
                    Toast.makeText(context, "Could not retrieve location. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                isFetching = false
                Toast.makeText(context, "Location Error: ${e.message}", Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(context, "Location settings are not satisfied.", Toast.LENGTH_SHORT).show()
                }
            }
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            checkSettingsAndStartDetection()
        } else {
            Toast.makeText(context, "Permission Denied. Please enter city manually.", Toast.LENGTH_LONG).show()
        }
    }

    val onAutoDetectAction = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        } else {
            checkSettingsAndStartDetection()
        }
        Unit
    }

    val onSetManualCityAction = { city: String ->
        val trimmedCity = city.trim()
        jobViewModel.userCity = trimmedCity
        val geocoder = Geocoder(context, Locale.getDefault())
        jobViewModel.resolveAddress(trimmedCity, geocoder) {
            val prefsManager = com.rozgaadi.ui.utils.PreferencesManager(context)
            prefsManager.saveUserCity(trimmedCity)
            jobViewModel.searchLatitude?.let { lat ->
                jobViewModel.searchLongitude?.let { lon ->
                    prefsManager.saveUserCoordinates(lat, lon)
                }
            }
            onLocationCaptured()
        }
    }

    LocationCaptureContent(
        userCity = jobViewModel.userCity,
        isFetching = isFetching,
        onAutoDetect = onAutoDetectAction,
        onSetManualCity = onSetManualCityAction,
        onBack = onBack,
        suggestions = jobViewModel.addressSuggestions,
        onQueryChange = { query ->
            val geocoder = Geocoder(context, Locale.getDefault())
            jobViewModel.fetchAddressSuggestions(query, geocoder)
        }
    )
}
