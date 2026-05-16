package com.rozgaadi.viewmodel.api

import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.JobApplication

interface IJobManagement {
    var myJobs: List<Job>
    var jobApplications: Map<String, List<JobApplication>>
    val pendingApplicationsCount: Int
    val approvedApplicationsCount: Int
    var recruitSelectedTab: String
    
    fun fetchMyJobs(providerId: String)
    fun deleteJob(jobId: String, providerId: String, onComplete: (Boolean) -> Unit = {})
    fun fetchApplicationsForMyJobs(providerId: String)
    fun updateApplicationStatus(
        jobId: String, 
        applicationId: String, 
        newStatus: String, 
        providerId: String, 
        rejectionReason: String? = null,
        onComplete: (Boolean) -> Unit = {}
    )
}
