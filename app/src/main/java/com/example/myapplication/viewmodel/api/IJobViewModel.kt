package com.example.myapplication.viewmodel.api

import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication

/**
 * Interface Segregation Principle: Split Job ViewModel into functional interfaces
 */

interface IJobPosting {
    var jobTitle: String
    var jobDescription: String
    var jobAddress: String
    var jobRequirements: String
    var providerPhone: String
    var jobType: String
    var countOfPeople: String
    var laborCostPerPerson: String
    var isPosting: Boolean
    var editingJobId: String?

    fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit)
    fun prepareEdit(job: Job)
    fun clearForm()
}

interface IJobDiscovery {
    var nearbyJobs: List<Job>
    var isLoadingJobs: Boolean
    var selectedJob: Job?
    
    fun fetchNearbyJobs(city: String, currentUserId: String)
    fun applyForJob(jobId: String, jobTitle: String, workerId: String, workerName: String, onComplete: (Boolean) -> Unit)
}

interface IJobManagement {
    var myJobs: List<Job>
    var jobApplications: Map<String, List<JobApplication>>
    
    fun fetchMyJobs(providerId: String)
    fun deleteJob(jobId: String, providerId: String)
    fun fetchApplicationsForMyJobs(providerId: String)
}

interface IJobViewModel : IJobPosting, IJobDiscovery, IJobManagement {
    var userCity: String
}
