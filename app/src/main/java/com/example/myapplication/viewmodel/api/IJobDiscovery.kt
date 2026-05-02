package com.example.myapplication.viewmodel.api

import com.example.myapplication.model.impl.Job

interface IJobDiscovery {
    var nearbyJobs: List<Job>
    var isLoadingJobs: Boolean
    var selectedJob: Job?
    
    fun fetchNearbyJobs(city: String, currentUserId: String)
    fun applyForJob(jobId: String, jobTitle: String, workerId: String, workerName: String, onComplete: (Boolean) -> Unit)
}
