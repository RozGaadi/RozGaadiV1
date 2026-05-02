package com.example.myapplication.ui.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.ui.screens.dashboard.impl.JobDetailsContent
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun JobDetailsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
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
                ) { success ->
                    if (success) {
                        Toast.makeText(context, "Interest sent to provider!", Toast.LENGTH_SHORT).show()
                        onBack()
                    } else {
                        Toast.makeText(context, "Failed to send interest.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    } ?: run {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Job details not found.")
        }
    }
}
