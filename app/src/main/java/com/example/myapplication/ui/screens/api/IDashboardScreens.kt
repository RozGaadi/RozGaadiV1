package com.example.myapplication.ui.screens.api

import androidx.compose.runtime.Composable
import com.example.myapplication.model.impl.Job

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
    onDeleteJob: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    // Stateless definition to be implemented in impl/
}
