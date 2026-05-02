package com.example.myapplication.viewmodel.impl

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication
import com.example.myapplication.model.impl.JobFactory
import com.example.myapplication.repository.api.JobRepository
import com.example.myapplication.viewmodel.api.IJobViewModel

class JobViewModel(private val repository: JobRepository) : ViewModel(), IJobViewModel {
    override var jobTitle by mutableStateOf("")
    override var jobDescription by mutableStateOf("")
    override var jobAddress by mutableStateOf("")
    override var jobRequirements by mutableStateOf("")
    override var providerPhone by mutableStateOf("")
    override var userCity by mutableStateOf("")
    override var jobType by mutableStateOf("General")
    override var countOfPeople by mutableStateOf("1")
    override var laborCostPerPerson by mutableStateOf("0")
    
    override var isPosting by mutableStateOf(false)
    override var isLoadingJobs by mutableStateOf(false)
    
    override var myJobs by mutableStateOf<List<Job>>(emptyList())
    override var nearbyJobs by mutableStateOf<List<Job>>(emptyList())
    override var jobApplications by mutableStateOf<Map<String, List<JobApplication>>>(emptyMap())
    override var selectedJob by mutableStateOf<Job?>(null)
    override var editingJobId by mutableStateOf<String?>(null)

    override fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit) {
        if (jobTitle.isBlank() || jobDescription.isBlank()) return
        isPosting = true
        
        val job = JobFactory.createJob(jobType).apply {
            id = editingJobId ?: "" // Use existing ID if editing
            title = jobTitle
            description = jobDescription
            city = userCity
            address = jobAddress
            requirements = jobRequirements
            this.providerPhone = this@JobViewModel.providerPhone
            this.providerId = providerId
            this.providerName = providerName
            countOfPeople = this@JobViewModel.countOfPeople.toIntOrNull() ?: 1
            laborCostPerPerson = this@JobViewModel.laborCostPerPerson.toDoubleOrNull() ?: 0.0
        }
        
        repository.postJob(job) { success ->
            isPosting = false
            if (success) {
                clearForm()
                fetchMyJobs(providerId)
            }
            onComplete(success)
        }
    }

    override fun updateJob(onComplete: (Boolean) -> Unit) {
        // Since Firebase setValue replaces at the path, postJob with existing ID will work as update
        // if we modify the repository
    }

    override fun prepareEdit(job: Job) {
        editingJobId = job.id
        jobTitle = job.title
        jobDescription = job.description
        jobAddress = job.address
        jobRequirements = job.requirements
        providerPhone = job.providerPhone
        jobType = job.type
        countOfPeople = job.countOfPeople.toString()
        laborCostPerPerson = job.laborCostPerPerson.toString()
    }

    override fun clearForm() {
        editingJobId = null
        jobTitle = ""
        jobDescription = ""
        jobAddress = ""
        jobRequirements = ""
        providerPhone = ""
        countOfPeople = "1"
        laborCostPerPerson = "0"
    }

    override fun fetchMyJobs(providerId: String) {
        if (isLoadingJobs) return // Prevent concurrent fetches
        Log.d("JobViewModel", "Fetching my jobs for: $providerId")
        isLoadingJobs = true
        myJobs = emptyList() // Clear previous state
        repository.getMyJobs(providerId) { jobs ->
            myJobs = jobs.filter { it.providerId == providerId }
            isLoadingJobs = false
            Log.d("JobViewModel", "Loaded ${myJobs.size} personal jobs")
        }
    }

    override fun fetchNearbyJobs(city: String, currentUserId: String) {
        if (isLoadingJobs) return // Prevent concurrent fetches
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

    override fun deleteJob(jobId: String, providerId: String) {
        repository.deleteJob(jobId) { success ->
            if (success) {
                fetchMyJobs(providerId)
            }
        }
    }

    override fun applyForJob(
        jobId: String,
        jobTitle: String,
        workerId: String,
        workerName: String,
        onComplete: (Boolean) -> Unit
    ) {
        val application = JobApplication(
            jobId = jobId,
            jobTitle = jobTitle,
            workerId = workerId,
            workerName = workerName
        )
        repository.applyForJob(application) { success ->
            onComplete(success)
        }
    }

    override fun fetchApplicationsForMyJobs(providerId: String) {
        // First get the jobs
        repository.getMyJobs(providerId) { jobs ->
            val providerJobs = jobs.filter { it.providerId == providerId }
            val appsMap = mutableMapOf<String, List<JobApplication>>()
            var fetchedCount = 0
            
            if (providerJobs.isEmpty()) {
                jobApplications = emptyMap()
                return@getMyJobs
            }

            providerJobs.forEach { job ->
                repository.getApplicationsForJob(job.id) { applications ->
                    appsMap[job.id] = applications
                    fetchedCount++
                    if (fetchedCount == providerJobs.size) {
                        jobApplications = appsMap.toMap()
                    }
                }
            }
        }
    }
}
