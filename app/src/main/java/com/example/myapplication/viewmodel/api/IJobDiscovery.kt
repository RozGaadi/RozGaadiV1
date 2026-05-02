package com.example.myapplication.viewmodel.api

import com.example.myapplication.model.impl.Job

interface IJobDiscovery {
    var nearbyJobs: List<Job>
    var isLoadingJobs: Boolean
    var selectedJob: Job?
    var myApplications: List<com.example.myapplication.model.impl.JobApplication>
    
    fun fetchNearbyJobs(city: String, currentUserId: String)
    fun fetchMyApplications(workerId: String)
    fun applyForJob(jobId: String, jobTitle: String, workerId: String, workerName: String, onComplete: (Boolean) -> Unit)
}
