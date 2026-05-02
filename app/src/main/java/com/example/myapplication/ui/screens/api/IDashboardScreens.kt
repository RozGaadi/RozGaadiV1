package com.example.myapplication.ui.screens.api

import androidx.compose.runtime.Composable
import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication

@Composable
fun RoleSelectionContent(
    userName: String,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit
) {
    // Stateless definition to be implemented in impl/
}

@Composable
fun LocationCaptureContent(
    userCity: String,
    isFetching: Boolean,
    onAutoDetect: () -> Unit,
    onSetManualCity: (String) -> Unit,
    onBack: () -> Unit
) {
    // Stateless definition to be implemented in impl/
}

@Composable
fun WorkerDashboardContent(
    userName: String,
    userCity: String,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit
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
    onEditJob: (Job) -> Unit,
    onPostNewClick: () -> Unit,
    onNavigate: (String) -> Unit,
    onProfileClick: () -> Unit,
    onBack: () -> Unit
) {
    // Stateless definition to be implemented in impl/
}

@Composable
fun ProfileContent(
    userName: String,
    userEmail: String,
    userCity: String,
    onLogout: () -> Unit,
    onChangeLocation: () -> Unit,
    onBack: () -> Unit
) {
    // Stateless definition to be implemented in impl/
}
