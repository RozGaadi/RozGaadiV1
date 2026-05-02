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
    jobViewModel.selectedJob?.let { job ->
        JobDetailsContent(
            job = job, 
            onBack = onBack,
            onInterestClick = {
                jobViewModel.applyForJob(
                    jobId = job.id,
                    jobTitle = job.title,
                    workerId = authViewModel.currentUserId,
                    workerName = authViewModel.currentUserName
                ) { /* Handle result if needed */ }
            }
        )
    } ?: run {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Job details not found.")
        }
    }
}
