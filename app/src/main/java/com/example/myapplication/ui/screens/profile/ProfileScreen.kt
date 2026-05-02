package com.example.myapplication.ui.screens.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun ProfileScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onLogout: () -> Unit, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        authViewModel.fetchCurrentUserProfile()
    }

    ProfileContent(
        userName = authViewModel.currentUserName,
        userEmail = authViewModel.currentUserEmail,
        userMobile = authViewModel.currentUserMobile,
        userCity = jobViewModel.userCity,
        onLogout = onLogout,
        onChangeLocation = { onNavigate("LocationCapture") },
        onBack = onBack
    )
}
