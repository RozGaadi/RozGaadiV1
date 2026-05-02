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
    val job = jobViewModel.selectedJob
    val provider = jobViewModel.selectedJobProvider
    val currentUserId = authViewModel.currentUserId
    val currentUserName = authViewModel.currentUserName

    LaunchedEffect(job?.providerId) {
        job?.providerId?.let { jobViewModel.fetchProviderProfile(it) }
    }
    
    val onInterestClick = remember(job, currentUserId, currentUserName, authViewModel.currentUserMobile) {
        {
            if (job != null) {
                jobViewModel.applyForJob(
                    job = job,
                    workerId = currentUserId,
                    workerName = currentUserName,
                    workerPhone = authViewModel.currentUserMobile
                ) { /* Handle result if needed */ }
            }
        }
    }

    if (job != null) {
        JobDetailsContent(
            job = job, 
            providerProfile = provider,
            onBack = onBack,
            onInterestClick = onInterestClick
        )
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Job details not found.")
        }
    }
}
