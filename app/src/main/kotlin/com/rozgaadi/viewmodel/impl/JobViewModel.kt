package com.rozgaadi.viewmodel.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.location.Geocoder
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.model.impl.JobFactory
import com.rozgaadi.repository.api.JobRepository
import com.rozgaadi.viewmodel.api.IJobViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JobViewModel(private val repository: JobRepository) : ViewModel(), IJobViewModel {
    
    // IJobPosting Implementation
    override var jobTitle by mutableStateOf("")
    override var jobDescription by mutableStateOf("")
    override var jobAddress by mutableStateOf("")
    override var jobLatitude by mutableStateOf<Double?>(null)
    override var jobLongitude by mutableStateOf<Double?>(null)
    var jobCity by mutableStateOf("")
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
    override var addressSuggestions by mutableStateOf<List<String>>(emptyList())
    override var editingJobId by mutableStateOf<String?>(null)
    override var validationErrors by mutableStateOf<Set<String>>(emptySet())
    
    var isFetchingSuggestions by mutableStateOf(false)

    // IJobDiscovery Implementation
    override var nearbyJobs by mutableStateOf<List<Job>>(emptyList())
    override var isLoadingJobs by mutableStateOf(false)
    override var selectedJob by mutableStateOf<Job?>(null)
    override var selectedJobProvider by mutableStateOf<com.rozgaadi.model.impl.User?>(null)
    override var selectedUserProfile by mutableStateOf<com.rozgaadi.model.impl.User?>(null)
    override var viewingUserId by mutableStateOf("")
    override var myApplications by mutableStateOf<List<JobApplication>>(emptyList())
    override var myApplicationsCount by mutableStateOf(0)
    override var talentSelectedTab by mutableStateOf("Explore")
    override var searchRadius by mutableStateOf(15.0)
    override var searchLatitude by mutableStateOf<Double?>(null)
    override var searchLongitude by mutableStateOf<Double?>(null)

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
        repository.updateUserSeenStats(userId, seenNearbyJobsCount, seenApprovalsCount, seenHiringInterestsCount)
    }

    override fun markHireHubAsViewed(userId: String) {
        seenApprovalsCount = approvedApplicationsCount
        seenHiringInterestsCount = pendingApplicationsCount
        repository.updateUserSeenStats(userId, seenNearbyJobsCount, seenApprovalsCount, seenHiringInterestsCount)
    }

    override fun loadUserSeenStats(userId: String) {
        // This would typically come from repository
        // For now initialized to current state in individual fetch methods
    }

    override fun validatePosting(): Boolean {
        val errors = mutableSetOf<String>()
        if (jobTitle.isBlank()) errors.add("jobTitle")
        if (jobDescription.isBlank()) errors.add("jobDescription")
        if (jobAddress.isBlank()) errors.add("jobAddress")
        if (providerPhone.isBlank()) errors.add("providerPhone")
        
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
            city = jobCity.ifBlank { userCity }
            address = jobAddress
            latitude = jobLatitude
            longitude = jobLongitude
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
    
    fun postJobWithRetry(context: android.content.Context, providerId: String, providerName: String, onComplete: (Boolean) -> Unit) {
        if (jobLatitude == null && jobAddress.isNotBlank()) {
            val geocoder = Geocoder(context, java.util.Locale.getDefault())
            resolveAddress(jobAddress, geocoder) {
                postJob(providerId, providerName, onComplete)
            }
        } else {
            postJob(providerId, providerName, onComplete)
        }
    }

    override fun initializeProviderDetails(phone: String) {
        if (phone.isNotBlank()) {
            val parts = phone.split(" ")
            if (parts.size >= 2) {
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

    override fun fetchAddressSuggestions(query: String, geocoder: Geocoder) {
        if (query.length < 3) {
            addressSuggestions = emptyList()
            return
        }
        
        viewModelScope.launch {
            isFetchingSuggestions = true
            val suggestions = withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocationName(query, 5)?.mapNotNull { it.getAddressLine(0) } ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                }
            }
            addressSuggestions = suggestions
            isFetchingSuggestions = false
        }
    }

    override fun resolveAddress(address: String, geocoder: Geocoder, onResolved: () -> Unit) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocationName(address, 1)
                    addresses?.firstOrNull()?.let {
                        val city = it.locality ?: it.subAdminArea ?: it.adminArea
                        Triple(it.latitude, it.longitude, city)
                    }
                } catch (_: Exception) {
                    null
                }
            }
            result?.let { (lat, lon, city) ->
                // If the address passed in matches userCity (search center), also update search center
                if (address.equals(userCity, ignoreCase = true)) {
                    searchLatitude = lat
                    searchLongitude = lon
                    if (city != null) userCity = city
                }
                // Always update the posting coordinates when resolving
                jobLatitude = lat
                jobLongitude = lon
                if (city != null) jobCity = city
            }
            onResolved()
        }
    }

    override fun prepareEdit(job: Job) {
        editingJobId = job.id
        jobTitle = job.title
        jobDescription = job.description
        jobAddress = job.address
        jobLatitude = job.latitude
        jobLongitude = job.longitude
        jobRequirements = job.requirements
        jobType = job.type
        countOfPeople = job.countOfPeople.toString()
        laborCostPerPerson = job.laborCostPerPerson.toString()
        
        // Handle phone parsing
        if (job.providerPhone.startsWith("+")) {
            val parts = job.providerPhone.split(" ")
            if (parts.size >= 2) {
                countryCode = parts[0]
                providerPhone = parts[1]
            }
        } else {
            providerPhone = job.providerPhone
        }
        
        if (job.secondaryPhone.startsWith("+")) {
            val parts = job.secondaryPhone.split(" ")
            if (parts.size >= 2) {
                secondaryCountryCode = parts[0]
                secondaryPhone = parts[1]
            }
        } else {
            secondaryPhone = job.secondaryPhone
        }
        
        validationErrors = emptySet()
    }

    override fun clearForm() {
        editingJobId = null
        jobTitle = ""
        jobDescription = ""
        jobAddress = ""
        jobLatitude = null
        jobLongitude = null
        jobCity = ""
        jobRequirements = ""
        jobType = "General"
        providerPhone = ""
        countryCode = "+91"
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
        
        // 1. Try GPS Radius Search first (Uber style)
        if (searchLatitude != null && searchLongitude != null) {
            repository.getJobsByLocation(searchLatitude!!, searchLongitude!!, searchRadius) { jobs ->
                val appliedJobIds = myApplications.map { it.jobId }.toSet()
                nearbyJobs = jobs.filter { it.providerId != currentUserId && !appliedJobIds.contains(it.id) }
                
                // If no GPS jobs found, and we haven't tried city-name fallback yet, do it now
                if (nearbyJobs.isEmpty() && city.isNotBlank()) {
                    repository.getJobsByCity(city) { cityJobs ->
                        val filteredCityJobs = cityJobs.filter { it.providerId != currentUserId && !appliedJobIds.contains(it.id) }
                        if (filteredCityJobs.isNotEmpty()) {
                            nearbyJobs = filteredCityJobs
                        }
                        isLoadingJobs = false
                    }
                } else {
                    isLoadingJobs = false
                }
            }
            return
        }

        // 2. Fallback to City Name if GPS coordinates are missing
        repository.getJobsByCity(city) { jobs ->
            val appliedJobIds = myApplications.map { it.jobId }.toSet()
            nearbyJobs = jobs.filter { it.providerId != currentUserId && !appliedJobIds.contains(it.id) }
            isLoadingJobs = false
        }
    }

    override fun fetchJobsByLocation(latitude: Double, longitude: Double, currentUserId: String) {
        if (isLoadingJobs) return 
        isLoadingJobs = true
        repository.getJobsByLocation(latitude, longitude, searchRadius) { jobs ->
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
            if (!success) {
                // Rollback on failure
                myApplications = myApplications.filter { it.jobId != job.id }
                myApplicationsCount--
            }
            onComplete(success)
        }
    }

    override fun fetchApplicationsForMyJobs(providerId: String) {
        repository.getApplicationsForProvider(providerId) { allApplications ->
            // Group by jobId
            jobApplications = allApplications.groupBy { it.jobId }
            
            // Re-calculate derived counts
            pendingApplicationsCount = allApplications.count { it.status == "Pending" }
            approvedApplicationsCount = allApplications.count { it.status == "Accepted" }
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
        val currentAppsMap = jobApplications.toMutableMap()
        val jobAppsList = currentAppsMap[jobId]?.toMutableList() ?: mutableListOf()
        val index = jobAppsList.indexOfFirst { it.id == applicationId }
        
        if (index != -1) {
            // 1. Update the application status in the local map immediately
            val updatedApp = jobAppsList[index].copy(status = newStatus, rejectionReason = rejectionReason)
            jobAppsList[index] = updatedApp
            currentAppsMap[jobId] = jobAppsList
            jobApplications = currentAppsMap
            
            // 2. If accepted, update the job status to 'Filled' locally to move it to the 'Closed' tab
            if (newStatus == "Accepted") {
                myJobs = myJobs.map { job ->
                    if (job.id == jobId) {
                        job.status = "Filled"
                    }
                    job
                }
            }

            // Re-calc counts instantly
            val allFlattened = jobApplications.values.flatten()
            pendingApplicationsCount = allFlattened.count { it.status == "Pending" }
            approvedApplicationsCount = allFlattened.count { it.status == "Accepted" }
        }

        repository.updateApplicationStatus(jobId, applicationId, newStatus, rejectionReason) { success ->
            // Re-sync with server
            fetchApplicationsForMyJobs(providerId)
            onComplete(success)
        }
    }
}
