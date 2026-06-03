package com.rozgaadi.viewmodel.api

import com.rozgaadi.model.impl.Job

interface IJobDiscovery {
    var nearbyJobs: List<Job>
    var isLoadingJobs: Boolean
    var selectedJob: Job?
    var selectedJobProvider: com.rozgaadi.model.impl.User?
    var selectedUserProfile: com.rozgaadi.model.impl.User?
    var viewingUserId: String
    var myApplications: List<com.rozgaadi.model.impl.JobApplication>
    val myApplicationsCount: Int
    var talentSelectedTab: String
    var searchRadius: Double
    var searchLatitude: Double?
    var searchLongitude: Double?
    
    fun fetchNearbyJobs(city: String, currentUserId: String)
    fun fetchJobsByLocation(latitude: Double, longitude: Double, currentUserId: String)
    fun fetchProviderProfile(providerId: String)
    fun fetchUserProfile(userId: String)
    fun fetchMyApplications(workerId: String)
    fun applyForJob(job: com.rozgaadi.model.impl.Job, workerId: String, workerName: String, workerPhone: String, onComplete: (Boolean) -> Unit)
}
