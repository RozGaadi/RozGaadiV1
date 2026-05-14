package com.example.myapplication.ui.screens.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun RoleSelectionScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit) {
    val onProfileClick = remember(onNavigate) { { onNavigate("Profile") } }
    
    val userId = authViewModel.currentUserId
    val userCity = jobViewModel.userCity
    
    LaunchedEffect(userId, userCity) {
        if (userId.isNotBlank()) {
            jobViewModel.loadUserSeenStats(userId)
            jobViewModel.fetchMyJobs(userId)
            jobViewModel.fetchMyApplications(userId)
            jobViewModel.fetchApplicationsForMyJobs(userId)
            if (userCity.isNotBlank()) {
                jobViewModel.fetchNearbyJobs(userCity, userId)
            }
        }
    }
    
    val earnBadgeCount = remember(jobViewModel.myApplications, jobViewModel.nearbyJobs, jobViewModel.seenNearbyJobsCount, jobViewModel.seenApprovalsCount) {
        val currentApprovals = jobViewModel.myApplications.count { it.status == "Accepted" }
        val currentOpenings = jobViewModel.nearbyJobs.size
        
        val newApprovals = (currentApprovals - jobViewModel.seenApprovalsCount).coerceAtLeast(0)
        val newOpenings = (currentOpenings - jobViewModel.seenNearbyJobsCount).coerceAtLeast(0)
        
        newApprovals + newOpenings
    }

    val hireBadgeCount = remember(jobViewModel.pendingApplicationsCount, jobViewModel.seenHiringInterestsCount) {
        (jobViewModel.pendingApplicationsCount - jobViewModel.seenHiringInterestsCount).coerceAtLeast(0)
    }
    
    RoleSelectionContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        earnBadgeCount = earnBadgeCount,
        hireBadgeCount = hireBadgeCount,
        onNavigate = onNavigate,
        onProfileClick = onProfileClick
    )
}
