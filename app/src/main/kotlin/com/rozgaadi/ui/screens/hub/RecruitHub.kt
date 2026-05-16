package com.rozgaadi.ui.screens.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel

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
    val context = androidx.compose.ui.platform.LocalContext.current
    val onDeleteJob = remember(jobViewModel, currentUserId) {
        { jobId: String -> 
            jobViewModel.deleteJob(jobId, currentUserId) { success ->
                if (success) {
                    android.widget.Toast.makeText(context, "Job deleted successfully", android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(context, "Failed to delete job", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val onEditJob = remember(jobViewModel, onNavigate) {
        { job: com.rozgaadi.model.impl.Job ->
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
        { jobId: String, applicationId: String, newStatus: String, rejectionReason: String? ->
            jobViewModel.updateApplicationStatus(jobId, applicationId, newStatus, currentUserId, rejectionReason) { success ->
                if (success) {
                    val msg = if (newStatus == "Accepted") "Worker approved!" else "Interest rejected"
                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(context, "Failed to update status", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    val rejectedAppsCount = remember(jobViewModel.jobApplications) {
        jobViewModel.jobApplications.values.flatten().count { it.status == "Rejected" }
    }
    
    RecruitHubContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        isLoading = jobViewModel.isLoadingJobs,
        myJobs = jobViewModel.myJobs,
        jobApplications = jobViewModel.jobApplications,
        selectedTab = jobViewModel.recruitSelectedTab,
        onTabSelected = { jobViewModel.recruitSelectedTab = it },
        pendingAppsCount = jobViewModel.pendingApplicationsCount,
        approvedAppsCount = jobViewModel.approvedApplicationsCount,
        rejectedAppsCount = rejectedAppsCount,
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
