package com.example.myapplication.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.Job
import com.example.myapplication.model.JobFactory
import com.example.myapplication.repository.JobRepository

class JobViewModel(private val repository: JobRepository) : ViewModel() {
    var jobTitle by mutableStateOf("")
    var jobDescription by mutableStateOf("")
    var userCity by mutableStateOf("")
    var jobType by mutableStateOf("General")
    var countOfPeople by mutableStateOf("1")
    var laborCostPerPerson by mutableStateOf("0")
    
    var isPosting by mutableStateOf(false)
    var isLoadingJobs by mutableStateOf(false)
    
    var myJobs by mutableStateOf<List<Job>>(emptyList())
    var nearbyJobs by mutableStateOf<List<Job>>(emptyList())

    fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit) {
        if (jobTitle.isBlank() || jobDescription.isBlank()) return
        isPosting = true
        
        val job = JobFactory.createJob(jobType).apply {
            title = jobTitle
            description = jobDescription
            city = userCity
            this.providerId = providerId
            this.providerName = providerName
            countOfPeople = this@JobViewModel.countOfPeople.toIntOrNull() ?: 1
            laborCostPerPerson = this@JobViewModel.laborCostPerPerson.toDoubleOrNull() ?: 0.0
        }
        
        repository.postJob(job) { success ->
            isPosting = false
            if (success) {
                jobTitle = ""
                jobDescription = ""
                countOfPeople = "1"
                laborCostPerPerson = "0"
                fetchMyJobs(providerId)
            }
            onComplete(success)
        }
    }

    fun fetchMyJobs(providerId: String) {
        Log.d("JobViewModel", "Fetching my jobs for: $providerId")
        isLoadingJobs = true
        myJobs = emptyList() // Clear previous state
        repository.getMyJobs(providerId) { jobs ->
            myJobs = jobs.filter { it.providerId == providerId }
            isLoadingJobs = false
            Log.d("JobViewModel", "Loaded ${myJobs.size} personal jobs")
        }
    }

    fun fetchNearbyJobs(city: String, currentUserId: String) {
        Log.d("JobViewModel", "Fetching nearby jobs for: $city")
        isLoadingJobs = true
        nearbyJobs = emptyList() // Clear previous state
        repository.getJobsByCity(city) { jobs ->
            // Filter to show ONLY jobs from OTHER providers in the same city
            nearbyJobs = jobs.filter { it.providerId != currentUserId }
            isLoadingJobs = false
            Log.d("JobViewModel", "Loaded ${nearbyJobs.size} nearby jobs (excluding self)")
        }
    }

    fun deleteJob(jobId: String, providerId: String) {
        repository.deleteJob(jobId) { success ->
            if (success) {
                fetchMyJobs(providerId)
            }
        }
    }
}
