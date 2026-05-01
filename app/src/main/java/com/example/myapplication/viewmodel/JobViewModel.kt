package com.example.myapplication.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.Job
import com.example.myapplication.repository.JobRepository

class JobViewModel(private val repository: JobRepository) : ViewModel() {
    var jobTitle by mutableStateOf("")
    var jobDescription by mutableStateOf("")
    var userCity by mutableStateOf("")
    
    var isPosting by mutableStateOf(false)
    var isLoadingJobs by mutableStateOf(false)
    
    var myJobs by mutableStateOf<List<Job>>(emptyList())
    var nearbyJobs by mutableStateOf<List<Job>>(emptyList())

    fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit) {
        if (jobTitle.isBlank() || jobDescription.isBlank()) return
        isPosting = true
        val job = Job(
            title = jobTitle,
            description = jobDescription,
            city = userCity,
            providerId = providerId,
            providerName = providerName
        )
        repository.postJob(job) { success ->
            isPosting = false
            if (success) {
                jobTitle = ""
                jobDescription = ""
                fetchMyJobs(providerId)
            }
            onComplete(success)
        }
    }

    fun fetchMyJobs(providerId: String) {
        Log.d("JobViewModel", "Fetching my jobs for: $providerId")
        isLoadingJobs = true
        repository.getMyJobs(providerId) { jobs ->
            myJobs = jobs
            isLoadingJobs = false
            Log.d("JobViewModel", "Loaded ${jobs.size} personal jobs")
        }
    }

    fun fetchNearbyJobs(city: String) {
        Log.d("JobViewModel", "Fetching nearby jobs for: $city")
        isLoadingJobs = true
        repository.getJobsByCity(city) { jobs ->
            nearbyJobs = jobs
            isLoadingJobs = false
            Log.d("JobViewModel", "Loaded ${jobs.size} nearby jobs")
        }
    }
}
