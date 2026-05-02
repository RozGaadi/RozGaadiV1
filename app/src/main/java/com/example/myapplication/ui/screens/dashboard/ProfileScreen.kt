package com.example.myapplication.ui.screens.dashboard

import androidx.compose.runtime.Composable
import com.example.myapplication.ui.screens.dashboard.impl.ProfileContent
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun ProfileScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onLogout: () -> Unit, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    ProfileContent(
        userName = authViewModel.currentUserName,
        userEmail = authViewModel.currentUserEmail,
        userCity = jobViewModel.userCity,
        onLogout = onLogout,
        onChangeLocation = { onNavigate("LocationCapture") },
        onBack = onBack
    )
}
