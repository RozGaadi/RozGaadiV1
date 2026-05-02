package com.example.myapplication.viewmodel.impl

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
    
    // IJobPosting Implementation
    override var jobTitle by mutableStateOf("")
    override var jobDescription by mutableStateOf("")
    override var jobAddress by mutableStateOf("")
    override var jobRequirements by mutableStateOf("")
    override var providerPhone by mutableStateOf("")
    override var countryCode by mutableStateOf("+91")
    override var secondaryPhone by mutableStateOf("")
    override var secondaryCountryCode by mutableStateOf("+91")
    override var jobType by mutableStateOf("General")
    override var countOfPeople by mutableStateOf("1")
    override var laborCostPerPerson by mutableStateOf("0")
    override var isPosting by mutableStateOf(false)
    override var isDetectingAddress by mutableStateOf(false)
    override var editingJobId by mutableStateOf<String?>(null)
    override var validationErrors by mutableStateOf<Set<String>>(emptySet())

    // IJobDiscovery Implementation
    override var nearbyJobs by mutableStateOf<List<Job>>(emptyList())
    override var isLoadingJobs by mutableStateOf(false)
    override var selectedJob by mutableStateOf<Job?>(null)
    override var selectedJobProvider by mutableStateOf<com.example.myapplication.model.impl.User?>(null)
    override var myApplications by mutableStateOf<List<JobApplication>>(emptyList())

    // IJobManagement Implementation
    override var myJobs by mutableStateOf<List<Job>>(emptyList())
    override var jobApplications by mutableStateOf<Map<String, List<JobApplication>>>(emptyMap())

    // Unified State
    override var userCity by mutableStateOf("")

    private fun validatePosting(): Boolean {
        val errors = mutableSetOf<String>()
        if (jobTitle.isBlank()) errors.add("jobTitle")
        if (jobDescription.isBlank()) errors.add("jobDescription")
        if (jobAddress.isBlank()) errors.add("jobAddress")
        if (providerPhone.isBlank()) errors.add("providerPhone")
        if (jobType.isBlank()) errors.add("jobType")
        validationErrors = errors
        return errors.isEmpty()
    }

    override fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit) {
        if (!validatePosting()) {
            onComplete(false)
            return
        }
        isPosting = true
        
        val job = JobFactory.createJob(jobType).apply {
            id = editingJobId ?: "" 
            title = jobTitle
            description = jobDescription
            city = userCity
            address = jobAddress
            requirements = jobRequirements
            this.providerPhone = "${this@JobViewModel.countryCode} ${this@JobViewModel.providerPhone}"
            this.secondaryPhone = if (this@JobViewModel.secondaryPhone.isNotBlank()) 
                "${this@JobViewModel.secondaryCountryCode} ${this@JobViewModel.secondaryPhone}" 
                else ""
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

    override fun initializeProviderDetails(phone: String) {
        if (phone.isNotBlank()) {
            val parts = phone.split(" ", limit = 2)
            if (parts.size == 2) {
                countryCode = parts[0]
                providerPhone = parts[1]
            } else {
                providerPhone = phone
            }
        }
    }

    override fun onFieldChanged(field: String) {
        if (validationErrors.contains(field)) {
            validationErrors = validationErrors.toMutableSet().apply { remove(field) }
        }
    }

    override fun prepareEdit(job: Job) {
        editingJobId = job.id
        jobTitle = job.title
        jobDescription = job.description
        jobAddress = job.address
        jobRequirements = job.requirements
        
        // Parse primary phone
        val primaryParts = job.providerPhone.split(" ", limit = 2)
        if (primaryParts.size == 2) {
            countryCode = primaryParts[0]
            providerPhone = primaryParts[1]
        } else {
            providerPhone = job.providerPhone
        }

        // Parse secondary phone
        if (job.secondaryPhone.isNotBlank()) {
            val secondaryParts = job.secondaryPhone.split(" ", limit = 2)
            if (secondaryParts.size == 2) {
                secondaryCountryCode = secondaryParts[0]
                secondaryPhone = secondaryParts[1]
            } else {
                secondaryPhone = job.secondaryPhone
            }
        } else {
            secondaryPhone = ""
        }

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
        secondaryPhone = ""
        countOfPeople = "1"
        laborCostPerPerson = "0"
        validationErrors = emptySet()
    }

    override fun fetchMyJobs(providerId: String) {
        if (isLoadingJobs) return 
        isLoadingJobs = true
        repository.getMyJobs(providerId) { jobs ->
            myJobs = jobs.filter { it.providerId == providerId }
            isLoadingJobs = false
        }
    }

    override fun fetchNearbyJobs(city: String, currentUserId: String) {
        if (isLoadingJobs) return 
        isLoadingJobs = true
        repository.getJobsByCity(city) { jobs ->
            nearbyJobs = jobs.filter { it.providerId != currentUserId }
            isLoadingJobs = false
        }
    }

    override fun fetchProviderProfile(providerId: String) {
        repository.getProviderProfile(providerId) { user ->
            selectedJobProvider = user
        }
    }

    override fun fetchMyApplications(workerId: String) {
        repository.getMyApplications(workerId) { apps ->
            myApplications = apps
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
        job: Job,
        workerId: String,
        workerName: String,
        workerPhone: String,
        onComplete: (Boolean) -> Unit
    ) {
        if (workerId.isBlank()) {
            onComplete(false)
            return
        }
        val finalWorkerName = if (workerName.isBlank()) "Anonymous Talent" else workerName
        val application = JobApplication(
            jobId = job.id,
            jobTitle = job.title,
            workerId = workerId,
            workerName = finalWorkerName,
            workerPhone = workerPhone,
            providerPhone = job.providerPhone,
            status = "Pending",
            appliedAt = System.currentTimeMillis()
        )
        repository.applyForJob(application) { success ->
            if (success) {
                fetchMyApplications(workerId)
            }
            onComplete(success)
        }
    }

    override fun fetchApplicationsForMyJobs(providerId: String) {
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

    override fun updateApplicationStatus(jobId: String, applicationId: String, newStatus: String, providerId: String) {
        repository.updateApplicationStatus(jobId, applicationId, newStatus) { success ->
            if (success) {
                fetchApplicationsForMyJobs(providerId)
            }
        }
    }
}
