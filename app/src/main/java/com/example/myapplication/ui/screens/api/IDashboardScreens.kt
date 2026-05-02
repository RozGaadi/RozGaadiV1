package com.example.myapplication.ui.screens.api

import androidx.compose.runtime.Composable
import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication

@Composable
fun RoleSelectionContent(onNavigate: (String) -> Unit) {
    // Stateless definition to be implemented in impl/
}

@Composable
fun WorkerDashboardContent(
    userName: String,
    userCity: String,
    onNavigate: (String) -> Unit
) {
    // Stateless definition to be implemented in impl/
}

@Composable
fun ProviderDashboardContent(
    userName: String,
    userCity: String,
    isLoading: Boolean,
    myJobs: List<Job>,
    jobApplications: Map<String, List<JobApplication>>,
    onDeleteJob: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    // Stateless definition to be implemented in impl/
}
