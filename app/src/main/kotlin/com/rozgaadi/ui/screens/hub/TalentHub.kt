package com.rozgaadi.ui.screens.hub

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel

@Composable
fun TalentHub(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val currentUserId = authViewModel.currentUserId
    LaunchedEffect(currentUserId, jobViewModel.userCity, jobViewModel.searchLatitude, jobViewModel.searchLongitude, jobViewModel.searchRadius) {
        if (currentUserId.isNotBlank()) {
            jobViewModel.fetchMyApplications(currentUserId)
            if (jobViewModel.searchLatitude != null && jobViewModel.searchLongitude != null) {
                jobViewModel.fetchJobsByLocation(jobViewModel.searchLatitude!!, jobViewModel.searchLongitude!!, currentUserId)
            } else if (jobViewModel.userCity.isNotBlank()) {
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
        selectedTab = jobViewModel.talentSelectedTab,
        onTabSelected = { jobViewModel.talentSelectedTab = it },
        nearbyJobsCount = jobViewModel.nearbyJobs.size,
        searchRadius = jobViewModel.searchRadius,
        onRadiusChange = { jobViewModel.searchRadius = it },
        onNavigate = onNavigate,
        onProfileClick = onProfileClick,
        onChangeLocation = { onNavigate("LocationCapture") },
        onViewProviderProfile = onViewProviderProfile,
        onBack = onBack
    )
}
