package com.example.myapplication.ui.screens.hub

import androidx.compose.runtime.Composable
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun TalentHub(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    TalentHubContent(
        userName = authViewModel.currentUserName,
        userCity = jobViewModel.userCity,
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") },
        onBack = onBack
    )
}
