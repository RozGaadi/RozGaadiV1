package com.rozgaadi.ui.screens.jobs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.rozgaadi.ui.utils.LanguageUtils
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel

@Composable
fun NearbyJobsScreen(authViewModel: AuthViewModel, jobViewModel: JobViewModel, onNavigate: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val currentUserId = authViewModel.currentUserId
    val userCity = jobViewModel.userCity
    
    LaunchedEffect(userCity, currentUserId) { 
        if (currentUserId.isNotBlank()) {
            jobViewModel.fetchMyApplications(currentUserId)
        }
        if (userCity.isNotBlank()) {
            jobViewModel.fetchNearbyJobs(userCity, currentUserId) 
        }
    }

    LaunchedEffect(jobViewModel.nearbyJobs) {
        val currentLang = LanguageUtils.getAppLocale(context)
        if (currentLang == "hi" && jobViewModel.nearbyJobs.isNotEmpty()) {
            jobViewModel.nearbyJobs.forEach { job ->
                jobViewModel.translateJobDetails(job, "hi")
            }
        }
    }

    val onRefresh = remember(jobViewModel, userCity, currentUserId) {
        { jobViewModel.fetchNearbyJobs(userCity, currentUserId) }
    }

    NearbyJobsContent(
        jobDiscovery = jobViewModel,
        userCity = userCity,
        currentUserId = currentUserId,
        workerName = authViewModel.currentUserName,
        workerPhone = authViewModel.currentUserMobile,
        onNavigate = onNavigate,
        onRefresh = onRefresh,
        onChangeLocation = { onNavigate("LocationCapture") },
        onBack = onBack
    )
}
