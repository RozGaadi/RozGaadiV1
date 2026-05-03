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
    override var selectedUserProfile by mutableStateOf<com.example.myapplication.model.impl.User?>(null)
    override var viewingUserId by mutableStateOf("")
    override var myApplications by mutableStateOf<List<JobApplication>>(emptyList())
    override var myApplicationsCount by mutableStateOf(0)

    // IJobManagement Implementation
    override var myJobs by mutableStateOf<List<Job>>(emptyList())
    override var jobApplications by mutableStateOf<Map<String, List<JobApplication>>>(emptyMap())
    
    // Optimization: Store counts explicitly to avoid repeated flatten() operations
    override var pendingApplicationsCount by mutableStateOf(0)
    override var approvedApplicationsCount by mutableStateOf(0)

    // Unified State
    override var userCity by mutableStateOf("")
    override var seenNearbyJobsCount by mutableStateOf(0)
    override var seenApprovalsCount by mutableStateOf(0)
    override var seenHiringInterestsCount by mutableStateOf(0)

    override fun markEarnHubAsViewed(userId: String) {
        seenNearbyJobsCount = nearbyJobs.size
        seenApprovalsCount = myApplications.count { it.status == "Accepted" }
        repository.updateUserSeenStats(userId, seenNearbyJobsCount, seenApprovalsCount, seenHiringInterestsCount)
    }

    override fun markHireHubAsViewed(userId: String) {
        seenHiringInterestsCount = pendingApplicationsCount
        repository.updateUserSeenStats(userId, seenNearbyJobsCount, seenApprovalsCount, seenHiringInterestsCount)
    }

    override fun loadUserSeenStats(userId: String) {
        if (userId.isBlank()) return
        repository.getProviderProfile(userId) { user ->
            user?.let {
                seenNearbyJobsCount = it.seenNearbyJobsCount
                seenApprovalsCount = it.seenApprovalsCount
                seenHiringInterestsCount = it.seenHiringInterestsCount
            }
        }
    }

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
            // Filter: 
            // 1. Not my own job
            // 2. I haven't applied for it yet
            val appliedJobIds = myApplications.map { it.jobId }.toSet()
            nearbyJobs = jobs.filter { it.providerId != currentUserId && !appliedJobIds.contains(it.id) }
            isLoadingJobs = false
        }
    }

    override fun fetchProviderProfile(providerId: String) {
        repository.getProviderProfile(providerId) { user ->
            selectedJobProvider = user
        }
    }

    override fun fetchUserProfile(userId: String) {
        repository.getProviderProfile(userId) { user ->
            selectedUserProfile = user
        }
    }

    override fun fetchMyApplications(workerId: String) {
        repository.getMyApplications(workerId) { apps ->
            myApplications = apps
            myApplicationsCount = apps.count { it.status == "Pending" }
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
            providerId = job.providerId,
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
        if (providerId.isBlank()) return
        repository.getApplicationsForProvider(providerId) { allApplications ->
            // Group applications by jobId for the Map structure
            jobApplications = allApplications.groupBy { it.jobId }
            
            // Update counts in a single pass to optimize CPU
            var pending = 0
            var approved = 0
            allApplications.forEach { app ->
                when (app.status) {
                    "Pending" -> pending++
                    "Accepted" -> approved++
                }
            }
            pendingApplicationsCount = pending
            approvedApplicationsCount = approved
        }
    }

    override fun updateApplicationStatus(jobId: String, applicationId: String, newStatus: String, providerId: String) {
        repository.updateApplicationStatus(jobId, applicationId, newStatus) { success ->
            if (success) {
                fetchApplicationsForMyJobs(providerId)
                fetchMyJobs(providerId)
            }
        }
    }
}
