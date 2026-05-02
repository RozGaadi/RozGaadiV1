package com.example.myapplication.ui.screens.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.myapplication.ui.screens.dashboard.impl.ProviderDashboardContent
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun RecruitHub(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    LaunchedEffect(Unit) { 
        jobViewModel.fetchMyJobs(authViewModel.currentUserId)
        jobViewModel.fetchApplicationsForMyJobs(authViewModel.currentUserId)
    }
    
    ProviderDashboardContent(
        userName = authViewModel.currentUserName,
        isLoading = jobViewModel.isLoadingJobs,
        myJobs = jobViewModel.myJobs,
        jobApplications = jobViewModel.jobApplications,
        onDeleteJob = { jobId -> jobViewModel.deleteJob(jobId, authViewModel.currentUserId) },
        onEditJob = { job ->
            jobViewModel.prepareEdit(job)
            onNavigate("CreateJob")
        },
        onPostNewClick = {
            jobViewModel.clearForm()
            onNavigate("CreateJob")
        },
        onProfileClick = { onNavigate("Profile") },
        onBack = onBack
    )
}
