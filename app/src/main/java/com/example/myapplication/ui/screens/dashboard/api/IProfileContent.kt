package com.example.myapplication.ui.screens.dashboard.api

import androidx.compose.runtime.Composable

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
