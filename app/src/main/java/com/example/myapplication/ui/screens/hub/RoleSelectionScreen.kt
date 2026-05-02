package com.example.myapplication.ui.screens.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.myapplication.viewmodel.impl.AuthViewModel

@Composable
fun RoleSelectionScreen(authViewModel: AuthViewModel, onNavigate: (String) -> Unit) {
    val onProfileClick = remember(onNavigate) { { onNavigate("Profile") } }
    
    RoleSelectionContent(
        userName = authViewModel.currentUserName,
        onNavigate = onNavigate,
        onProfileClick = onProfileClick
    )
}
