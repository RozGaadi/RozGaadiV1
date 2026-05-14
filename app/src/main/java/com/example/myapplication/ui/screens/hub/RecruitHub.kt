package com.example.myapplication.ui.screens.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun RecruitHub(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val currentUserId = authViewModel.currentUserId
    LaunchedEffect(currentUserId) { 
        if (currentUserId.isNotBlank()) {
            jobViewModel.fetchMyJobs(currentUserId)
            jobViewModel.fetchApplicationsForMyJobs(currentUserId)
        }
    }

    // Mark as viewed when this screen is opened
    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotBlank()) {
            jobViewModel.markHireHubAsViewed(currentUserId)
        }
    }
    val onDeleteJob = remember(jobViewModel, currentUserId) {
        { jobId: String -> jobViewModel.deleteJob(jobId, currentUserId) }
    }
    val onEditJob = remember(jobViewModel, onNavigate) {
        { job: com.example.myapplication.model.impl.Job ->
            jobViewModel.prepareEdit(job)
            onNavigate("CreateJob")
        }
    }
    val onPostNewClick = remember(jobViewModel, onNavigate, authViewModel.currentUserMobile) {
        {
            jobViewModel.clearForm()
            jobViewModel.initializeProviderDetails(authViewModel.currentUserMobile)
            onNavigate("CreateJob")
        }
    }
    val onProfileClick = remember(onNavigate) { { onNavigate("Profile") } }
    val onViewWorkerProfile = remember(onNavigate, jobViewModel) {
        { userId: String ->
            jobViewModel.viewingUserId = userId
            onNavigate("UserProfilePreview")
        }
    }
    val onUpdateStatus = remember(jobViewModel, currentUserId) {
        { jobId: String, applicationId: String, newStatus: String ->
            jobViewModel.updateApplicationStatus(jobId, applicationId, newStatus, currentUserId)
        }
    }
    
    RecruitHubContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        isLoading = jobViewModel.isLoadingJobs,
        myJobs = jobViewModel.myJobs,
        jobApplications = jobViewModel.jobApplications,
        pendingAppsCount = jobViewModel.pendingApplicationsCount,
        approvedAppsCount = jobViewModel.approvedApplicationsCount,
        onDeleteJob = onDeleteJob,
        onEditJob = onEditJob,
        onUpdateApplicationStatus = onUpdateStatus,
        onPostNewClick = onPostNewClick,
        onProfileClick = onProfileClick,
        onChangeLocation = { onNavigate("LocationCapture") },
        onViewWorkerProfile = onViewWorkerProfile,
        onBack = onBack
    )
}
