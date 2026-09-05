package com.rozgaadi.viewmodel.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.model.impl.JobFactory
import com.rozgaadi.repository.api.JobRepository
import com.rozgaadi.ui.utils.TranslationUtils
import com.rozgaadi.viewmodel.api.IJobViewModel
import kotlinx.coroutines.launch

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
    override var foodProvided by mutableStateOf(false)
    override var hiringType by mutableStateOf("One-time")
    override var selectedImageUri by mutableStateOf<android.net.Uri?>(null)
    override var isPosting by mutableStateOf(false)
    override var isDetectingAddress by mutableStateOf(false)
    override var editingJobId by mutableStateOf<String?>(null)
    override var validationErrors by mutableStateOf<Set<String>>(emptySet())

    // IJobDiscovery Implementation
    override var nearbyJobs by mutableStateOf<List<Job>>(emptyList())
    override var isLoadingJobs by mutableStateOf(false)
    override var selectedJob by mutableStateOf<Job?>(null)
    override var selectedJobProvider by mutableStateOf<com.rozgaadi.model.impl.User?>(null)
    override var selectedUserProfile by mutableStateOf<com.rozgaadi.model.impl.User?>(null)
    override var viewingUserId by mutableStateOf("")
    override var myApplications by mutableStateOf<List<JobApplication>>(emptyList())
    override var myApplicationsCount by mutableStateOf(0)
    override var talentSelectedTab by mutableStateOf("Summary")

    // IJobManagement Implementation
    override var myJobs by mutableStateOf<List<Job>>(emptyList())
    override var jobApplications by mutableStateOf<Map<String, List<JobApplication>>>(emptyMap())
    
    // Optimization: Store counts explicitly to avoid repeated flatten() operations
    override var pendingApplicationsCount by mutableStateOf(0)
    override var approvedApplicationsCount by mutableStateOf(0)
    override var recruitSelectedTab by mutableStateOf("Summary")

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

        val imageUri = selectedImageUri
        if (imageUri != null) {
            uploadJobImage(imageUri) { imageUrl ->
                if (imageUrl != null) {
                    performPost(providerId, providerName, imageUrl, onComplete)
                } else {
                    isPosting = false
                    onComplete(false)
                }
            }
        } else {
            performPost(providerId, providerName, null, onComplete)
        }
    }

    private fun performPost(providerId: String, providerName: String, imageUrl: String?, onComplete: (Boolean) -> Unit) {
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
            this.foodProvided = this@JobViewModel.foodProvided
            this.hiringType = this@JobViewModel.hiringType
            this.imageUrl = imageUrl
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

    override fun uploadJobImage(uri: android.net.Uri, onComplete: (String?) -> Unit) {
        repository.uploadJobImage(uri, onComplete)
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
        foodProvided = job.foodProvided
        hiringType = job.hiringType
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
        foodProvided = false
        hiringType = "One-time"
        selectedImageUri = null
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

    override fun deleteJob(jobId: String, providerId: String, onComplete: (Boolean) -> Unit) {
        // --- OPTIMISTIC UPDATE ---
        myJobs = myJobs.filter { it.id != jobId }
        
        repository.deleteJob(jobId) { success ->
            // Re-sync with server to ensure data integrity
            fetchMyJobs(providerId)
            fetchApplicationsForMyJobs(providerId)
            onComplete(success)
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
            providerName = job.providerName,
            workerId = workerId,
            workerName = finalWorkerName,
            workerPhone = workerPhone,
            providerPhone = job.providerPhone,
            status = "Pending",
            appliedAt = System.currentTimeMillis()
        )

        // --- OPTIMISTIC UPDATE (Instant UI Change) ---
        // 1. Instantly remove from local discovery list
        nearbyJobs = nearbyJobs.filter { it.id != job.id }
        
        // 2. Instantly update local applications list so the button "disables" immediately
        if (!myApplications.any { it.jobId == job.id }) {
            myApplications = myApplications + application
            myApplicationsCount++
        }

        repository.applyForJob(application) { success ->
            if (success) {
                // Refresh to get the actual server-generated IDs/data
                fetchMyApplications(workerId)
            } else {
                // FAILURE CASE: If network fails, re-sync to bring back the job
                // This will revert the UI to the truth on the server
                fetchMyApplications(workerId)
                if (userCity.isNotBlank()) {
                    fetchNearbyJobs(userCity, workerId)
                }
            }
            onComplete(success)
        }
    }

    override fun translateJobDetails(job: Job, targetLanguage: String) {
        if (targetLanguage == "hi") {
            viewModelScope.launch {
                val translatedTitle = TranslationUtils.translateToHindi(job.title)
                val translatedDesc = TranslationUtils.translateToHindi(job.description)
                val translatedReq = TranslationUtils.translateToHindi(job.requirements)
                
                // Update the job object with translated content (in-memory only)
                job.title = translatedTitle
                job.description = translatedDesc
                job.requirements = translatedReq
                
                // Trigger UI update by refreshing the list or selected job
                if (selectedJob?.id == job.id) {
                    selectedJob = null // Force recompose
                    selectedJob = job
                }
                
                // Update in nearby jobs list
                nearbyJobs = nearbyJobs.map { if (it.id == job.id) job else it }
            }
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

    override fun updateApplicationStatus(
        jobId: String, 
        applicationId: String, 
        newStatus: String, 
        providerId: String, 
        rejectionReason: String?,
        onComplete: (Boolean) -> Unit
    ) {
        // --- OPTIMISTIC UPDATE ---
        
        // 1. Update the application status in the local map immediately
        val updatedMap = jobApplications.toMutableMap()
        updatedMap[jobId] = updatedMap[jobId]?.map { app ->
            if (app.id == applicationId) {
                app.status = newStatus
                app.rejectionReason = rejectionReason
                app
            } else app
        } ?: emptyList()
        jobApplications = updatedMap
        
        // 2. If accepted, update the job status to 'Filled' locally to move it to the 'Closed' tab
        if (newStatus == "Accepted") {
            myJobs = myJobs.map { job ->
                if (job.id == jobId) {
                    job.status = "Filled"
                }
                job
            }
        }
        
        // 3. Update analytics counts locally for instant dashboard feedback
        var pending = 0
        var approved = 0
        jobApplications.values.flatten().forEach { app ->
            when (app.status) {
                "Pending" -> pending++
                "Accepted" -> approved++
            }
        }
        pendingApplicationsCount = pending
        approvedApplicationsCount = approved

        // --- ACTUAL NETWORK CALL ---
        repository.updateApplicationStatus(jobId, applicationId, newStatus, rejectionReason) { success ->
            // Re-sync with server truth to handle side-effects or multi-user changes
            fetchApplicationsForMyJobs(providerId)
            fetchMyJobs(providerId)
            onComplete(success)
        }
    }
}
