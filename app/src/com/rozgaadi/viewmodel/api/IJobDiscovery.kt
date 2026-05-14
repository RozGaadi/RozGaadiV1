package com.example.myapplication.viewmodel.api

import com.example.myapplication.model.impl.Job

interface IJobDiscovery {
    var nearbyJobs: List<Job>
    var isLoadingJobs: Boolean
    var selectedJob: Job?
    var selectedJobProvider: com.example.myapplication.model.impl.User?
    var selectedUserProfile: com.example.myapplication.model.impl.User?
    var viewingUserId: String
    var myApplications: List<com.example.myapplication.model.impl.JobApplication>
    val myApplicationsCount: Int
    
    fun fetchNearbyJobs(city: String, currentUserId: String)
    fun fetchProviderProfile(providerId: String)
    fun fetchUserProfile(userId: String)
    fun fetchMyApplications(workerId: String)
    fun applyForJob(job: com.example.myapplication.model.impl.Job, workerId: String, workerName: String, workerPhone: String, onComplete: (Boolean) -> Unit)
}
