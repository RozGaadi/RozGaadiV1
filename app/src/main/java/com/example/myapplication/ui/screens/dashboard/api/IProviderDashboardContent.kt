package com.example.myapplication.ui.screens.dashboard.api

import androidx.compose.runtime.Composable
import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication

@Composable
fun ProviderDashboardContent(
    userName: String,
    isLoading: Boolean,
    myJobs: List<Job>,
    jobApplications: Map<String, List<JobApplication>>,
    onDeleteJob: (String) -> Unit,
    onEditJob: (Job) -> Unit,
    onPostNewClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit
) {
    // Stateless definition to be implemented in impl/
}
