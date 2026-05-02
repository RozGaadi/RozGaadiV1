package com.example.myapplication.viewmodel.api

import com.example.myapplication.model.impl.Job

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
    var selectedJob: Job?

    fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit)
    fun fetchMyJobs(providerId: String)
    fun fetchNearbyJobs(city: String, currentUserId: String)
    fun deleteJob(jobId: String, providerId: String)
}
