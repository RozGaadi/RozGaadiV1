package com.example.myapplication.viewmodel

import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication
import com.example.myapplication.model.impl.User
import com.example.myapplication.repository.api.JobRepository
import com.example.myapplication.viewmodel.impl.JobViewModel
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
}

class FakeJobRepository : JobRepository {
    var jobsByCity = listOf<Job>()
    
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
        onComplete(true)
    }

    override fun getApplicationsForJob(jobId: String, onResult: (List<JobApplication>) -> Unit) {
        onResult(emptyList())
    }

    override fun getApplicationsForProvider(providerId: String, onResult: (List<JobApplication>) -> Unit) {
        onResult(emptyList())
    }

    override fun getMyApplications(workerId: String, onResult: (List<JobApplication>) -> Unit) {
        onResult(emptyList())
    }

    override fun updateApplicationStatus(jobId: String, applicationId: String, status: String, onComplete: (Boolean) -> Unit) {
        onComplete(true)
    }

    override fun getProviderProfile(providerId: String, onResult: (User?) -> Unit) {
        onResult(null)
    }

    override fun updateUserSeenStats(userId: String, nearbyCount: Int, approvalsCount: Int, interestsCount: Int) {
    }
}
