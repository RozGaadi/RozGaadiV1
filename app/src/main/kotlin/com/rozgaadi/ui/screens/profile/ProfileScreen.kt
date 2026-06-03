package com.rozgaadi.ui.screens.profile

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.util.*

@Composable
fun ProfileScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onLogout: () -> Unit, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val detectLocation = {
        authViewModel.isDetectingAddress = true
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    try {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        val address = addresses?.firstOrNull()?.getAddressLine(0) ?: "Lat: ${location.latitude}, Lon: ${location.longitude}"
                        authViewModel.userAddress = address
                        authViewModel.userLatitude = location.latitude
                        authViewModel.userLongitude = location.longitude
                    } catch (e: Exception) {
                        Toast.makeText(context, "Detection failed", Toast.LENGTH_SHORT).show()
                    } finally {
                        authViewModel.isDetectingAddress = false
                    }
                } else {
                    authViewModel.isDetectingAddress = false
                    Toast.makeText(context, "Could not get location", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                authViewModel.isDetectingAddress = false
                Toast.makeText(context, "Location request failed", Toast.LENGTH_SHORT).show()
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            detectLocation()
        }
    }

    val onAutoDetectAddress = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        } else {
            detectLocation()
        }
        Unit
    }

    LaunchedEffect(Unit) {
        authViewModel.fetchCurrentUserProfile()
    }

    ProfileContent(
        viewModel = authViewModel,
        userCity = jobViewModel.userCity,
        onAutoDetectAddress = onAutoDetectAddress,
        onLogout = onLogout,
        onChangeLocation = { onNavigate("LocationCapture") },
        onBack = onBack,
        onAddressQueryChange = { query ->
            val geocoder = Geocoder(context, Locale.getDefault())
            authViewModel.fetchAddressSuggestions(query, geocoder)
        }
    )
}
