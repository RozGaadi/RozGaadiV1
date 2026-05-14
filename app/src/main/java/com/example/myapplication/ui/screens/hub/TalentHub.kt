package com.example.myapplication.ui.screens.hub

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun TalentHub(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val currentUserId = authViewModel.currentUserId
    LaunchedEffect(currentUserId, jobViewModel.userCity) {
        if (currentUserId.isNotBlank()) {
            jobViewModel.fetchMyApplications(currentUserId)
            if (jobViewModel.userCity.isNotBlank()) {
                jobViewModel.fetchNearbyJobs(jobViewModel.userCity, currentUserId)
            }
        }
    }

    // Mark as viewed when this screen is opened
    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotBlank()) {
            jobViewModel.markEarnHubAsViewed(currentUserId)
        }
    }
    
    val onProfileClick = remember(onNavigate) { { onNavigate("Profile") } }
    val onViewProviderProfile = remember(onNavigate, jobViewModel) {
        { userId: String ->
            jobViewModel.viewingUserId = userId
            onNavigate("UserProfilePreview")
        }
    }
    
    TalentHubContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        myApplications = jobViewModel.myApplications,
        nearbyJobsCount = jobViewModel.nearbyJobs.size,
        onNavigate = onNavigate,
        onProfileClick = onProfileClick,
        onChangeLocation = { onNavigate("LocationCapture") },
        onViewProviderProfile = onViewProviderProfile,
        onBack = onBack
    )
}
