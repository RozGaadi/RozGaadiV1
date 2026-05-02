package com.example.myapplication.ui.screens.jobs

import androidx.compose.runtime.Composable
import com.example.myapplication.viewmodel.impl.AuthViewModel
import com.example.myapplication.viewmodel.impl.JobViewModel

@Composable
fun CreateJobScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onJobPosted: () -> Unit, onBack: () -> Unit) {
    CreateJobContent(
        jobPosting = jobViewModel,
        userCity = jobViewModel.userCity,
        onPostJob = {
            jobViewModel.postJob(authViewModel.currentUserId, authViewModel.currentUserName) { success ->
                if (success) onJobPosted()
            }
        },
        onBack = onBack
    )
}
