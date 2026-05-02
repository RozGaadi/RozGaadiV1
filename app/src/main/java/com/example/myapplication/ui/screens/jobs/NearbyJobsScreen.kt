package com.example.myapplication.ui.screens.jobs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun NearbyJobsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    LaunchedEffect(Unit) { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) }

    NearbyJobsContent(
        jobDiscovery = jobViewModel,
        userCity = jobViewModel.userCity,
        currentUserId = authViewModel.currentUserId,
        workerName = authViewModel.currentUserName,
        onNavigate = onNavigate,
        onRefresh = { jobViewModel.fetchNearbyJobs(jobViewModel.userCity, authViewModel.currentUserId) },
        onBack = onBack
    )
}
