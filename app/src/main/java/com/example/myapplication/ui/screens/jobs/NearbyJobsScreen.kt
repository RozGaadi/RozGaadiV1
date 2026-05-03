package com.example.myapplication.ui.screens.jobs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun NearbyJobsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val currentUserId = authViewModel.currentUserId
    val userCity = jobViewModel.userCity
    
    LaunchedEffect(userCity, currentUserId) { 
        if (currentUserId.isNotBlank()) {
            jobViewModel.fetchMyApplications(currentUserId)
        }
        if (userCity.isNotBlank()) {
            jobViewModel.fetchNearbyJobs(userCity, currentUserId) 
        }
    }

    val onRefresh = remember(jobViewModel, userCity, currentUserId) {
        { jobViewModel.fetchNearbyJobs(userCity, currentUserId) }
    }

    NearbyJobsContent(
        jobDiscovery = jobViewModel,
        userCity = userCity,
        currentUserId = currentUserId,
        workerName = authViewModel.currentUserName,
        workerPhone = authViewModel.currentUserMobile,
        onNavigate = onNavigate,
        onRefresh = onRefresh,
        onChangeLocation = { onNavigate("LocationCapture") },
        onBack = onBack
    )
}
