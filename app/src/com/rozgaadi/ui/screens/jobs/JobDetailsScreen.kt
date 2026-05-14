package com.example.myapplication.ui.screens.jobs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun JobDetailsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val job = jobViewModel.selectedJob
    val provider = jobViewModel.selectedJobProvider
    val currentUserId = authViewModel.currentUserId
    val currentUserName = authViewModel.currentUserName
    val currentUserMobile = authViewModel.currentUserMobile

    LaunchedEffect(job?.providerId) {
        job?.providerId?.let { jobViewModel.fetchProviderProfile(it) }
    }
    
    val onInterestClick = remember(job, currentUserId, currentUserName, currentUserMobile) {
        {
            if (job != null) {
                if (currentUserMobile.isBlank()) {
                    android.widget.Toast.makeText(context, "Profile incomplete: Please ensure your mobile number is set in Profile", android.widget.Toast.LENGTH_LONG).show()
                } else {
                    jobViewModel.applyForJob(
                        job = job,
                        workerId = currentUserId,
                        workerName = currentUserName,
                        workerPhone = currentUserMobile
                    ) { success ->
                        if (success) {
                            android.widget.Toast.makeText(context, "Interest sent successfully!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            android.widget.Toast.makeText(context, "Failed to send interest.", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    val hasApplied = remember(job, jobViewModel.myApplications) {
        jobViewModel.myApplications.any { it.jobId == job?.id }
    }

    if (job != null) {
        JobDetailsContent(
            job = job, 
            providerProfile = provider,
            hasApplied = hasApplied,
            onBack = onBack,
            onInterestClick = onInterestClick
        )
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Job details not found.")
        }
    }
}
