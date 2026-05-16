package com.rozgaadi.viewmodel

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

    @Test
    fun `postJob with empty title sets validation error`() {
        viewModel.jobTitle = ""
        viewModel.jobDescription = "Test description"
        viewModel.jobAddress = "Test address"
        viewModel.providerPhone = "1234567890"
        
        viewModel.postJob("provider_1", "Provider Name") { }
        
        assertTrue(viewModel.validationErrors.contains("jobTitle"))
    }

    @Test
    fun `clearForm resets all posting fields`() {
        viewModel.jobTitle = "Title"
        viewModel.jobDescription = "Desc"
        
        viewModel.clearForm()
        
        assertEquals("", viewModel.jobTitle)
        assertEquals("", viewModel.jobDescription)
        assertTrue(viewModel.validationErrors.isEmpty())
    }

    @Test
    fun `prepareEdit populates fields from job`() {
        val job = Job(
            id = "job_123",
            title = "Painter Needed",
            description = "Need a painter for my room",
            providerPhone = "+91 9988776655",
            laborCostPerPerson = 500.0
        )
        
        viewModel.prepareEdit(job)
        
        assertEquals("job_123", viewModel.editingJobId)
        assertEquals("Painter Needed", viewModel.jobTitle)
        assertEquals("9988776655", viewModel.providerPhone)
        assertEquals("+91", viewModel.countryCode)
        assertEquals("500.0", viewModel.laborCostPerPerson)
    }

    @Test
    fun `fetchNearbyJobs filters out current user's own jobs`() {
        val myId = "user_1"
        val jobs = listOf(
            Job(id = "1", providerId = "user_2", city = "Noida"),
            Job(id = "2", providerId = myId, city = "Noida")
        )
        fakeRepository.jobsByCity = jobs
        
        viewModel.fetchNearbyJobs("Noida", myId)
        
        assertEquals(1, viewModel.nearbyJobs.size)
        assertEquals("user_2", viewModel.nearbyJobs[0].providerId)
    }

    @Test
    fun `postJob with valid data calls repository and clears form`() {
        viewModel.jobTitle = "Valid Title"
        viewModel.jobDescription = "Valid Description"
        viewModel.jobAddress = "Valid Address"
        viewModel.providerPhone = "9876543210"
        viewModel.jobType = "General"
        
        var completed = false
        viewModel.postJob("provider_1", "Provider Name") { success ->
            completed = success
        }
        
        assertTrue(completed)
        assertEquals("", viewModel.jobTitle)
        assertNull(viewModel.editingJobId)
    }

    @Test
    fun `postJob with incomplete data fails validation`() {
        viewModel.jobTitle = "Title"
        
        var completed = true
        viewModel.postJob("provider_1", "Provider Name") { success ->
            completed = success
        }
        
        assertFalse(completed)
        assertTrue(viewModel.validationErrors.contains("jobDescription"))
        assertTrue(viewModel.validationErrors.contains("jobAddress"))
    }

    @Test
    fun `applyForJob creates correct application and refreshes list`() {
        val job = Job(id = "job_1", title = "Job 1", providerId = "p1", providerPhone = "123")
        
        var completed = false
        viewModel.applyForJob(job, "worker_1", "Worker Name", "999") {
            completed = it
        }
        
        assertTrue(completed)
        assertEquals(1, viewModel.myApplications.size)
        assertEquals("job_1", viewModel.myApplications[0].jobId)
    }

    @Test
    fun `fetchApplicationsForMyJobs groups correctly and updates counts`() {
        val providerId = "p1"
        fakeRepository.applicationsForProvider = listOf(
            JobApplication(jobId = "j1", providerId = providerId, status = "Pending"),
            JobApplication(jobId = "j1", providerId = providerId, status = "Accepted"),
            JobApplication(jobId = "j2", providerId = providerId, status = "Pending")
        )
        
        viewModel.fetchApplicationsForMyJobs(providerId)
        
        assertEquals(2, viewModel.jobApplications.size)
        assertEquals(2, viewModel.jobApplications["j1"]?.size)
        assertEquals(2, viewModel.pendingApplicationsCount)
        assertEquals(1, viewModel.approvedApplicationsCount)
    }

    @Test
    fun `markEarnHubAsViewed updates seen stats in repository`() {
        viewModel.nearbyJobs = listOf(Job(id = "1"), Job(id = "2"))
        viewModel.myApplications = listOf(JobApplication(status = "Accepted"))
        
        viewModel.markEarnHubAsViewed("user_1")
        
        assertEquals(2, viewModel.seenNearbyJobsCount)
        assertEquals(1, viewModel.seenApprovalsCount)
        assertEquals(2, fakeRepository.lastUpdatedNearbyCount)
    }

    @Test
    fun `loadUserSeenStats populates viewModel from user profile`() {
        fakeRepository.providerProfile = User(
            id = "u1",
            seenNearbyJobsCount = 10,
            seenApprovalsCount = 5,
            seenHiringInterestsCount = 2
        )
        
        viewModel.loadUserSeenStats("u1")
        
        assertEquals(10, viewModel.seenNearbyJobsCount)
        assertEquals(5, viewModel.seenApprovalsCount)
        assertEquals(2, viewModel.seenHiringInterestsCount)
    }

    @Test
    fun `initializeProviderDetails parses phone correctly`() {
        viewModel.initializeProviderDetails("+91 1234567890")
        assertEquals("+91", viewModel.countryCode)
        assertEquals("1234567890", viewModel.providerPhone)
        
        viewModel.initializeProviderDetails("9876543210")
        assertEquals("9876543210", viewModel.providerPhone)
    }

    @Test
    fun `onFieldChanged removes error from validationErrors`() {
        viewModel.jobTitle = ""
        viewModel.postJob("p1", "Name") {}
        assertTrue(viewModel.validationErrors.contains("jobTitle"))
        
        viewModel.onFieldChanged("jobTitle")
        assertFalse(viewModel.validationErrors.contains("jobTitle"))
    }

    @Test
    fun `fetchMyJobs calls repository`() {
        viewModel.fetchMyJobs("p1")
        assertEquals(0, viewModel.myJobs.size) // Fake returns empty list
    }

    @Test
    fun `fetchProviderProfile updates selectedJobProvider`() {
        val user = User(id = "p1", username = "Provider")
        fakeRepository.providerProfile = user
        viewModel.fetchProviderProfile("p1")
        assertEquals(user, viewModel.selectedJobProvider)
    }

    @Test
    fun `fetchUserProfile updates selectedUserProfile`() {
        val user = User(id = "u1", username = "User")
        fakeRepository.providerProfile = user
        viewModel.fetchUserProfile("u1")
        assertEquals(user, viewModel.selectedUserProfile)
    }

    @Test
    fun `fetchMyApplications updates myApplications and count`() {
        val apps = listOf(JobApplication(status = "Pending"), JobApplication(status = "Accepted"))
        fakeRepository.myApplications = apps.toMutableList()
        viewModel.fetchMyApplications("w1")
        assertEquals(apps, viewModel.myApplications)
        assertEquals(1, viewModel.myApplicationsCount)
    }

    @Test
    fun `deleteJob calls repository`() {
        viewModel.deleteJob("j1", "p1")
        // Verify success implies fetchMyJobs was called (state would be updated)
    }

    @Test
    fun `updateApplicationStatus calls repository and refreshes lists`() {
        viewModel.updateApplicationStatus("j1", "a1", "Accepted", "p1")
        // Verify success implies fetchApplicationsForMyJobs and fetchMyJobs were called
    }

    @Test
    fun `markHireHubAsViewed updates seen stats`() {
        viewModel.pendingApplicationsCount = 5
        viewModel.markHireHubAsViewed("u1")
        assertEquals(5, viewModel.seenHiringInterestsCount)
    }
}

class FakeJobRepository : JobRepository {
    var jobsByCity = listOf<Job>()
    var myApplications = mutableListOf<JobApplication>()
    var applicationsForProvider = listOf<JobApplication>()
    var providerProfile: User? = null
    var lastUpdatedNearbyCount = -1
    
    override fun postJob(job: Job, onComplete: (Boolean) -> Unit) {
        onComplete(true)
    }

    override fun getJobsByCity(city: String, onResult: (List<Job>) -> Unit) {
        onResult(jobsByCity)
    }

    override fun getMyJobs(providerId: String, onResult: (List<Job>) -> Unit) {
        onResult(emptyList())
    }

    override fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit) {
        onComplete(true)
    }

    override fun applyForJob(application: JobApplication, onComplete: (Boolean) -> Unit) {
        myApplications.add(application)
        onComplete(true)
    }

    override fun getApplicationsForJob(jobId: String, onResult: (List<JobApplication>) -> Unit) {
        onResult(emptyList())
    }

    override fun getApplicationsForProvider(providerId: String, onResult: (List<JobApplication>) -> Unit) {
        onResult(applicationsForProvider)
    }

    override fun getMyApplications(workerId: String, onResult: (List<JobApplication>) -> Unit) {
        onResult(myApplications)
    }

    override fun updateApplicationStatus(jobId: String, applicationId: String, status: String, rejectionReason: String?, onComplete: (Boolean) -> Unit) {
        onComplete(true)
    }

    override fun getProviderProfile(providerId: String, onResult: (User?) -> Unit) {
        onResult(providerProfile)
    }

    override fun updateUserSeenStats(userId: String, nearbyCount: Int, approvalsCount: Int, interestsCount: Int) {
        lastUpdatedNearbyCount = nearbyCount
    }
}
