package com.example.myapplication.ui.screens.dashboard.api

import androidx.compose.runtime.Composable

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
