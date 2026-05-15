package com.rozgaadi.viewmodel.api

import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication

interface IJobManagement {
    var myJobs: List<Job>
    var jobApplications: Map<String, List<JobApplication>>
    val pendingApplicationsCount: Int
    val approvedApplicationsCount: Int
    
    fun fetchMyJobs(providerId: String)
    fun deleteJob(jobId: String, providerId: String)
    fun fetchApplicationsForMyJobs(providerId: String)
    fun updateApplicationStatus(jobId: String, applicationId: String, newStatus: String, providerId: String)
}
