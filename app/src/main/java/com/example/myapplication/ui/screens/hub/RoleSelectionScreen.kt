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
    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            jobViewModel.fetchMyJobs(userId)
            jobViewModel.fetchMyApplications(userId)
            jobViewModel.fetchApplicationsForMyJobs(userId)
        }
    }
    
    RoleSelectionContent(
        userName = authViewModel.currentUserName,
        activePostsCount = jobViewModel.myJobs.count { it.status == "Open" },
        myApplicationsCount = jobViewModel.myApplicationsCount,
        hiringInterestsCount = jobViewModel.pendingApplicationsCount,
        onNavigate = onNavigate,
        onProfileClick = onProfileClick
    )
}
