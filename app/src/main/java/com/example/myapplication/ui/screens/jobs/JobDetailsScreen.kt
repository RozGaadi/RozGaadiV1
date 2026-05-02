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
    val currentUserId = authViewModel.currentUserId
    val currentUserName = authViewModel.currentUserName
    
    val onInterestClick = remember(job, currentUserId, currentUserName) {
        {
            if (job != null) {
                jobViewModel.applyForJob(
                    jobId = job.id,
                    jobTitle = job.title,
                    workerId = currentUserId,
                    workerName = currentUserName
                ) { /* Handle result if needed */ }
            }
        }
    }

    if (job != null) {
        JobDetailsContent(
            job = job, 
            onBack = onBack,
            onInterestClick = onInterestClick
        )
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Job details not found.")
        }
    }
}
