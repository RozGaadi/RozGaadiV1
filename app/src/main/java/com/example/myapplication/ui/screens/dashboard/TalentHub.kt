package com.example.myapplication.ui.screens.dashboard

import androidx.compose.runtime.Composable
import com.example.myapplication.ui.screens.dashboard.impl.WorkerDashboardContent
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun TalentHub(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    WorkerDashboardContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") },
        onBack = onBack
    )
}
