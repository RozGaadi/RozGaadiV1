package com.example.myapplication.ui.screens.hub

import androidx.compose.runtime.Composable
import com.example.myapplication.viewmodel.impl.AuthViewModel

@Composable
fun RoleSelectionScreen(authViewModel: AuthViewModel, onNavigate: (String) -> Unit) {
    RoleSelectionContent(
        userName = authViewModel.currentUserName,
        onNavigate = onNavigate,
        onProfileClick = { onNavigate("Profile") }
    )
}
