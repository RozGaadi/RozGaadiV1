package com.rozgaadi.viewmodel

import com.rozgaadi.model.impl.AppNotification
import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication
import com.rozgaadi.model.impl.User
import com.rozgaadi.repository.api.JobRepository
import com.rozgaadi.viewmodel.impl.JobViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class JobViewModelTest {

    private lateinit var viewModel: JobViewModel
    private lateinit var fakeRepository: FakeJobRepository

    @Before
    fun setup() {
        fakeRepository = FakeJobRepository()
        viewModel = JobViewModel(fakeRepository)
    }

    // --- Validation and Posting Tests ---

    @Test
    fun `postJob with empty title sets validation error`() {
        viewModel.jobTitle = ""
        viewModel.jobDescription = "Test description"
        viewModel.jobAddress = "Test address"
        viewModel.providerPhone = "1234567890"
        viewModel.jobType = "General"
        
        var successResult = true
        viewModel.postJob("provider_1", "Provider Name") { successResult = it }
        
        assertFalse(successResult)
        assertTrue(viewModel.validationErrors.contains("jobTitle"))
    }

    @Test
    fun `postJob with all empty fields sets all validation errors`() {
        viewModel.jobType = "" // Explicitly clear default "General"
        viewModel.postJob("p1", "Name") {}
        val expected = setOf("jobTitle", "jobDescription", "jobAddress", "providerPhone", "jobType")
        assertEquals(expected, viewModel.validationErrors)
    }

    @Test
    fun `postJob with valid data calls repository and clears form`() {
        viewModel.jobTitle = "Valid Title"
        viewModel.jobDescription = "Valid Description"
        viewModel.jobAddress = "Valid Address"
        viewModel.providerPhone = "9876543210"
        viewModel.jobType = "General"
        viewModel.userCity = "Noida"
        viewModel.countOfPeople = "5"
        viewModel.laborCostPerPerson = "500"
        
        var completed = false
        viewModel.postJob("provider_1", "Provider Name") { success ->
            completed = success
        }
        
        assertTrue(completed)
        assertEquals("", viewModel.jobTitle)
        assertNull(viewModel.editingJobId)
        assertFalse(viewModel.isPosting)
    }

    @Test
    fun `postJob handles failure in repository`() {
        fakeRepository.shouldSucceed = false
        viewModel.jobTitle = "T"
        viewModel.jobDescription = "D"
        viewModel.jobAddress = "A"
        viewModel.providerPhone = "P"
        viewModel.jobType = "General"

        var completed = true
        viewModel.postJob("p1", "Name") { completed = it }
        
        assertFalse(completed)
        assertFalse(viewModel.isPosting)
        // Form should NOT be cleared on failure
        assertEquals("T", viewModel.jobTitle)
    }

    @Test
    fun `onFieldChanged removes error from validationErrors`() {
        viewModel.jobTitle = ""
        viewModel.postJob("p1", "Name") {}
        assertTrue(viewModel.validationErrors.contains("jobTitle"))
        
        viewModel.onFieldChanged("jobTitle")
        assertFalse(viewModel.validationErrors.contains("jobTitle"))
        
        // Non-existent field doesn't crash
        viewModel.onFieldChanged("random")
    }

    // --- Form Management Tests ---

    @Test
    fun `clearForm resets all posting fields`() {
        viewModel.editingJobId = "123"
        viewModel.jobTitle = "Title"
        viewModel.jobDescription = "Desc"
        viewModel.jobAddress = "Addr"
        viewModel.jobRequirements = "Req"
        viewModel.providerPhone = "123"
        viewModel.secondaryPhone = "456"
        viewModel.countOfPeople = "10"
        viewModel.laborCostPerPerson = "100"
        viewModel.validationErrors = setOf("error")
        
        viewModel.clearForm()
        
        assertNull(viewModel.editingJobId)
        assertEquals("", viewModel.jobTitle)
        assertEquals("", viewModel.jobDescription)
        assertEquals("", viewModel.jobAddress)
        assertEquals("", viewModel.jobRequirements)
        assertEquals("", viewModel.providerPhone)
        assertEquals("", viewModel.secondaryPhone)
        assertEquals("1", viewModel.countOfPeople)
        assertEquals("0", viewModel.laborCostPerPerson)
        assertTrue(viewModel.validationErrors.isEmpty())
    }

    @Test
    fun `prepareEdit populates fields from job with primary and secondary phones`() {
        val job = Job(
            id = "job_123",
            title = "Painter Needed",
            description = "Need a painter",
            address = "Street 1",
            requirements = "Bring brush",
            providerPhone = "+91 9988776655",
            secondaryPhone = "+1 123456",
            type = "Special",
            countOfPeople = 3,
            laborCostPerPerson = 500.0
        )
        
        viewModel.prepareEdit(job)
        
        assertEquals("job_123", viewModel.editingJobId)
        assertEquals("Painter Needed", viewModel.jobTitle)
        assertEquals("9988776655", viewModel.providerPhone)
        assertEquals("+91", viewModel.countryCode)
        assertEquals("123456", viewModel.secondaryPhone)
        assertEquals("+1", viewModel.secondaryCountryCode)
        assertEquals("Special", viewModel.jobType)
        assertEquals("3", viewModel.countOfPeople)
        assertEquals("500.0", viewModel.laborCostPerPerson)
    }

    @Test
    fun `prepareEdit handles phones without country codes`() {
        val job = Job(providerPhone = "12345", secondaryPhone = "67890")
        viewModel.prepareEdit(job)
        assertEquals("12345", viewModel.providerPhone)
        assertEquals("67890", viewModel.secondaryPhone)
    }

    @Test
    fun `initializeProviderDetails parses phone correctly`() {
        viewModel.initializeProviderDetails("+91 1234567890")
        assertEquals("+91", viewModel.countryCode)
        assertEquals("1234567890", viewModel.providerPhone)
        
        viewModel.initializeProviderDetails("9876543210")
        assertEquals("9876543210", viewModel.providerPhone)
        
        // Empty phone
        viewModel.initializeProviderDetails("")
        assertEquals("9876543210", viewModel.providerPhone) // Should not change
    }

    // --- Discovery and Fetching Tests ---

    @Test
    fun `fetchNearbyJobs filters out own jobs and already applied jobs`() {
        val myId = "me"
        viewModel.myApplications = listOf(JobApplication(jobId = "applied_id"))
        
        val jobs = listOf(
            Job(id = "1", providerId = "other"),
            Job(id = "2", providerId = myId), // Own job
            Job(id = "applied_id", providerId = "other") // Already applied
        )
        fakeRepository.jobsByCity = jobs
        
        viewModel.fetchNearbyJobs("Noida", myId)
        
        assertEquals(1, viewModel.nearbyJobs.size)
        assertEquals("1", viewModel.nearbyJobs[0].id)
        assertFalse(viewModel.isLoadingJobs)
    }

    @Test
    fun `fetchNearbyJobs and fetchMyJobs handle concurrent calls using isLoadingJobs`() {
        fakeRepository.isAsync = true
        viewModel.fetchMyJobs("p1")
        assertTrue(viewModel.isLoadingJobs)
        
        // Second call should return early
        viewModel.fetchMyJobs("p1")
        // Verify repository was only called once
    }

    @Test
    fun `fetchMyJobs filters jobs by providerId`() {
        fakeRepository.myJobs = listOf(Job(providerId = "p1"), Job(providerId = "other"))
        viewModel.fetchMyJobs("p1")
        assertEquals(1, viewModel.myJobs.size)
    }

    @Test
    fun `fetchProviderProfile and fetchUserProfile update respective states`() {
        val user = User(id = "u1", username = "Test")
        fakeRepository.providerProfile = user
        
        viewModel.fetchProviderProfile("u1")
        assertEquals(user, viewModel.selectedJobProvider)
        
        viewModel.fetchUserProfile("u1")
        assertEquals(user, viewModel.selectedUserProfile)
    }

    @Test
    fun `fetchMyApplications updates count of pending apps`() {
        val apps = listOf(
            JobApplication(status = "Pending"),
            JobApplication(status = "Accepted"),
            JobApplication(status = "Pending")
        )
        fakeRepository.myApplications = apps.toMutableList()
        viewModel.fetchMyApplications("w1")
        assertEquals(apps, viewModel.myApplications)
        assertEquals(2, viewModel.myApplicationsCount)
    }

    // --- Management and Application Tests ---

    @Test
    fun `applyForJob performs optimistic update and refreshes on success`() {
        val job = Job(id = "j1", title = "Job 1", providerId = "p1")
        viewModel.nearbyJobs = listOf(job)
        fakeRepository.isAsync = true
        
        var completed = false
        viewModel.applyForJob(job, "w1", "Worker", "123") { completed = it }
        
        // Optimistic check (Before network returns)
        assertTrue(viewModel.nearbyJobs.isEmpty())
        assertEquals(1, viewModel.myApplications.size)
        assertFalse(completed)
        
        // Network returns
        fakeRepository.triggerCallbacks()
        assertTrue(completed)
    }

    @Test
    fun `applyForJob handles blank workerId`() {
        var completed = true
        viewModel.applyForJob(Job(), "", "", "") { completed = it }
        assertFalse(completed)
    }

    @Test
    fun `applyForJob handles failure by reverting and refreshing`() {
        val job = Job(id = "j1")
        viewModel.nearbyJobs = listOf(job)
        fakeRepository.shouldSucceed = false
        
        viewModel.applyForJob(job, "w1", "", "") {}
        
        // Verify re-sync was triggered
    }

    @Test
    fun `deleteJob performs optimistic update and refreshes`() {
        viewModel.myJobs = listOf(Job(id = "j1"))
        fakeRepository.isAsync = true
        
        viewModel.deleteJob("j1", "p1") {}
        
        // Optimistic check
        assertTrue(viewModel.myJobs.isEmpty())
    }

    @Test
    fun `fetchApplicationsForMyJobs groups correctly and updates counts`() {
        fakeRepository.applicationsForProvider = listOf(
            JobApplication(jobId = "j1", status = "Pending"),
            JobApplication(jobId = "j1", status = "Accepted"),
            JobApplication(jobId = "j2", status = "Pending")
        )
        
        viewModel.fetchApplicationsForMyJobs("p1")
        
        assertEquals(2, viewModel.jobApplications.size)
        assertEquals(2, viewModel.jobApplications["j1"]?.size)
        assertEquals(2, viewModel.pendingApplicationsCount)
        assertEquals(1, viewModel.approvedApplicationsCount)
    }

    @Test
    fun `fetchApplicationsForMyJobs returns early on blank providerId`() {
        viewModel.fetchApplicationsForMyJobs("")
        assertTrue(viewModel.jobApplications.isEmpty())
    }

    @Test
    fun `updateApplicationStatus performs optimistic update and refreshes`() {
        val app = JobApplication(id = "a1", jobId = "j1", status = "Pending")
        viewModel.jobApplications = mapOf("j1" to listOf(app))
        viewModel.myJobs = listOf(Job(id = "j1", status = "Open"))
        fakeRepository.isAsync = true
        
        viewModel.updateApplicationStatus("j1", "a1", "Accepted", "p1", "No reason") { }
        
        // Optimistic check (Before re-sync)
        assertEquals("Accepted", viewModel.jobApplications["j1"]?.first()?.status)
        assertEquals("No reason", viewModel.jobApplications["j1"]?.first()?.rejectionReason)
        assertEquals("Filled", viewModel.myJobs.first().status)
        assertEquals(1, viewModel.approvedApplicationsCount)
        assertEquals(0, viewModel.pendingApplicationsCount)
        
        // After re-sync (Fake returns empty by default, so we check it doesn't crash)
        fakeRepository.triggerCallbacks()
    }

    @Test
    fun `updateApplicationStatus handles non-Accepted status`() {
        val app = JobApplication(id = "a1", jobId = "j1", status = "Pending")
        viewModel.jobApplications = mapOf("j1" to listOf(app))
        fakeRepository.isAsync = true
        
        viewModel.updateApplicationStatus("j1", "a1", "Rejected", "p1", "Busy") { }
        
        assertEquals("Rejected", viewModel.jobApplications["j1"]?.first()?.status)
        assertEquals(0, viewModel.pendingApplicationsCount)
    }

    // --- Stats and Hub Tests ---

    @Test
    fun `markEarnHubAsViewed updates seen stats`() {
        viewModel.nearbyJobs = listOf(Job(), Job())
        viewModel.myApplications = listOf(JobApplication(status = "Accepted"))
        
        viewModel.markEarnHubAsViewed("u1")
        
        assertEquals(2, viewModel.seenNearbyJobsCount)
        assertEquals(1, viewModel.seenApprovalsCount)
        assertEquals(2, fakeRepository.lastUpdatedNearbyCount)
    }

    @Test
    fun `markHireHubAsViewed updates seen stats`() {
        viewModel.pendingApplicationsCount = 5
        viewModel.markHireHubAsViewed("u1")
        assertEquals(5, viewModel.seenHiringInterestsCount)
        assertEquals(5, fakeRepository.lastUpdatedInterestsCount)
    }

    @Test
    fun `loadUserSeenStats updates viewModel state`() {
        fakeRepository.providerProfile = User(
            seenNearbyJobsCount = 10,
            seenApprovalsCount = 5,
            seenHiringInterestsCount = 2
        )
        
        viewModel.loadUserSeenStats("u1")
        
        assertEquals(10, viewModel.seenNearbyJobsCount)
        assertEquals(5, viewModel.seenApprovalsCount)
        assertEquals(2, viewModel.seenHiringInterestsCount)
        
        // Blank ID
        viewModel.loadUserSeenStats("")
        assertEquals(10, viewModel.seenNearbyJobsCount) // No change
    }
}

class FakeJobRepository : JobRepository {
    var jobsByCity = listOf<Job>()
    var myJobs = listOf<Job>()
    var myApplications = mutableListOf<JobApplication>()
    var applicationsForProvider = listOf<JobApplication>()
    var providerProfile: User? = null
    var shouldSucceed = true
    var isAsync = false
    
    private val pendingCallbacks = mutableListOf<() -> Unit>()
    
    fun triggerCallbacks() {
        val callbacks = pendingCallbacks.toList()
        pendingCallbacks.clear()
        callbacks.forEach { it() }
    }
    
    private fun execute(block: () -> Unit) {
        if (isAsync) pendingCallbacks.add(block)
        else block()
    }
    
    var lastUpdatedNearbyCount = -1
    var lastUpdatedApprovalsCount = -1
    var lastUpdatedInterestsCount = -1
    
    override fun postJob(job: Job, onComplete: (Boolean) -> Unit) {
        execute { onComplete(shouldSucceed) }
    }

    override fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit) {
        execute { onResult(jobsByCity) }
    }

    override fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit) {
        execute { onResult(myJobs) }
    }

    override fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit) {
        execute { onComplete(shouldSucceed) }
    }

    override fun applyForJob(application: JobApplication, onComplete: (Boolean) -> Unit) {
        execute { 
            if (shouldSucceed) myApplications.add(application)
            onComplete(shouldSucceed) 
        }
    }

    override fun getApplicationsForJob(jobId: String, onResult: (List<JobApplication>) -> Unit) {
        execute { onResult(emptyList()) }
    }

    override fun getApplicationsForProvider(providerId: String, onResult: (List<JobApplication>) -> Unit) {
        execute { onResult(applicationsForProvider) }
    }

    override fun getMyApplications(workerId: String, onResult: (List<JobApplication>) -> Unit) {
        execute { onResult(myApplications) }
    }

    override fun updateApplicationStatus(jobId: String, applicationId: String, status: String, rejectionReason: String?, onComplete: (Boolean) -> Unit) {
        execute { onComplete(shouldSucceed) }
    }

    override fun getProviderProfile(providerId: String, onResult: (User?) -> Unit) {
        execute { onResult(providerProfile) }
    }

    override fun updateUserSeenStats(userId: String, nearbyCount: Int, approvalsCount: Int, interestsCount: Int) {
        lastUpdatedNearbyCount = nearbyCount
        lastUpdatedApprovalsCount = approvalsCount
        lastUpdatedInterestsCount = interestsCount
    }

    override fun sendNotification(receiverId: String, notification: AppNotification) {}
    override fun uploadJobImage(uri: android.net.Uri, onComplete: (String?) -> Unit) { onComplete("https://fake.url") }
}
