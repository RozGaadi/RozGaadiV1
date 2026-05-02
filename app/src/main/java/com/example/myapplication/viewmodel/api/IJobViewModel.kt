package com.example.myapplication.viewmodel.api

import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.JobApplication

interface IJobViewModel {
    var jobTitle: String
    var jobDescription: String
    var jobAddress: String
    var jobRequirements: String
    var providerPhone: String
    var userCity: String
    var jobType: String
    var countOfPeople: String
    var laborCostPerPerson: String
    
    var isPosting: Boolean
    var isLoadingJobs: Boolean
    
    var myJobs: List<Job>
    var nearbyJobs: List<Job>
    var jobApplications: Map<String, List<JobApplication>>
    var selectedJob: Job?
    var editingJobId: String?

    fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit)
    fun updateJob(onComplete: (Boolean) -> Unit)
    fun prepareEdit(job: Job)
    fun clearForm()
    fun fetchMyJobs(providerId: String)
    fun fetchNearbyJobs(city: String, currentUserId: String)
    fun deleteJob(jobId: String, providerId: String)
    
    fun applyForJob(jobId: String, jobTitle: String, workerId: String, workerName: String, onComplete: (Boolean) -> Unit)
    fun fetchApplicationsForMyJobs(providerId: String)
}
